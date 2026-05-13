package com.ksp.tallycounter.billing

import android.app.Activity
import android.content.Context
import com.ksp.tallycounter.BuildConfig
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Offering
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesErrorCode
import com.revenuecat.purchases.PurchasesException
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitOfferings
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitRestore
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.models.StoreReplacementMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

const val PRO_ENTITLEMENT = "Tally Counter Pro"

/** Maximum number of counters non-Pro users may create. */
const val FREE_COUNTER_LIMIT = 2

data class EntitlementSnapshot(
    val isPro: Boolean = false,
    val activeSubProductId: String? = null,
    val hasLifetime: Boolean = false,
)

sealed interface PurchaseOutcome {
    data class Success(val isPro: Boolean) : PurchaseOutcome
    data object UserCancelled : PurchaseOutcome
    data class Error(val message: String) : PurchaseOutcome
}

sealed interface RestoreResult {
    data class Success(val isPro: Boolean) : RestoreResult
    data class Error(val message: String) : RestoreResult
}

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val preferences: PreferencesRepository,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _entitlement = MutableStateFlow(EntitlementSnapshot())
    val entitlement: StateFlow<EntitlementSnapshot> = _entitlement.asStateFlow()

    fun initialize() {
        if (Purchases.isConfigured) return

        Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.WARN else LogLevel.ERROR
        Purchases.configure(
            PurchasesConfiguration.Builder(appContext, BuildConfig.REVENUECAT_KEY).build()
        )

        Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { info ->
            syncEntitlement(info)
        }

        scope.launch { runCatching { syncEntitlement(Purchases.sharedInstance.awaitCustomerInfo()) } }
    }

    suspend fun currentOffering(): Offering? = runCatching {
        Purchases.sharedInstance.awaitOfferings().current
    }.onFailure { e ->
        android.util.Log.w("BillingManager", "awaitOfferings failed", e)
    }.getOrNull()

    /**
     * Buy a package. For an in-flight subscription → subscription upgrade pass
     * [oldProductId] (the Play product id of the existing sub). For cross-type
     * (sub → lifetime) leave it null — Play doesn't support that as a replacement;
     * caller must prompt the user to cancel the old sub afterwards.
     */
    suspend fun purchase(
        activity: Activity,
        pkg: Package,
        oldProductId: String? = null,
    ): PurchaseOutcome {
        val params = PurchaseParams.Builder(activity, pkg)
            .apply {
                if (oldProductId != null) {
                    oldProductId(oldProductId)
                    replacementMode(StoreReplacementMode.CHARGE_PRORATED_PRICE)
                }
            }
            .build()
        return try {
            val result = Purchases.sharedInstance.awaitPurchase(params)
            syncEntitlement(result.customerInfo)
            PurchaseOutcome.Success(result.customerInfo.entitlements[PRO_ENTITLEMENT]?.isActive == true)
        } catch (e: PurchasesException) {
            if (e.code == PurchasesErrorCode.PurchaseCancelledError) PurchaseOutcome.UserCancelled
            else PurchaseOutcome.Error(e.error.message)
        } catch (e: Exception) {
            PurchaseOutcome.Error(e.message ?: "Purchase failed")
        }
    }

    suspend fun restore(): RestoreResult = runCatching {
        val info = Purchases.sharedInstance.awaitRestore()
        syncEntitlement(info)
        RestoreResult.Success(info.entitlements[PRO_ENTITLEMENT]?.isActive == true)
    }.getOrElse { e ->
        RestoreResult.Error(e.message ?: "Restore failed")
    }

    private fun syncEntitlement(info: CustomerInfo) {
        val active = info.entitlements[PRO_ENTITLEMENT]?.isActive == true
        val activeSub = info.activeSubscriptions.firstOrNull()
        // lifetime is the only one-time product in this app, so any non-sub purchase
        // means the user owns it — even if a sub is still auto-renewing in parallel.
        val ownsLifetime = info.nonSubscriptionTransactions.isNotEmpty()
        _entitlement.value = EntitlementSnapshot(
            isPro = active,
            activeSubProductId = activeSub,
            hasLifetime = ownsLifetime,
        )
        scope.launch { preferences.setPro(active) }
    }
}
