package com.ksp.tallycounter.presentation.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.billing.BillingManager
import com.ksp.tallycounter.billing.PurchaseOutcome
import com.ksp.tallycounter.billing.RestoreResult
import com.revenuecat.purchases.Package
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PlanTier { Monthly, Yearly, Lifetime }

data class PlanOption(
    val tier: PlanTier,
    val pkg: Package,
    val title: String,
    val price: String,
    val per: String,
    val tag: String?,
)

data class PaywallUiState(
    val loading: Boolean = true,
    val plans: List<PlanOption> = emptyList(),
    val selected: PlanTier? = null,
    val purchasing: Boolean = false,
    val errorMessage: String? = null,
    val isUpgradeFlow: Boolean = false,
    val hasLifetime: Boolean = false,
)

sealed interface PaywallEvent {
    data object PurchaseSuccess : PaywallEvent
    data object SubscriptionUpgradeReminder : PaywallEvent
    data class RestoreSuccess(val isPro: Boolean) : PaywallEvent
    data class Toast(val message: String) : PaywallEvent
}

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billing: BillingManager,
) : ViewModel() {

    private val _state = MutableStateFlow(PaywallUiState())
    val state: StateFlow<PaywallUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<PaywallEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<PaywallEvent> = _events.asSharedFlow()

    private var monthlyProductId: String? = null
    private var yearlyProductId: String? = null

    init { loadOffering() }

    fun loadOffering() {
        _state.update { it.copy(loading = true, errorMessage = null) }
        viewModelScope.launch {
            val offering = billing.currentOffering()
            if (offering == null) {
                _state.update { it.copy(loading = false, errorMessage = "Unable to load plans") }
                return@launch
            }

            monthlyProductId = offering.monthly?.product?.id
            yearlyProductId = offering.annual?.product?.id

            val all = buildList {
                offering.monthly?.let { add(it.toPlan(PlanTier.Monthly, "Monthly", "/ month", null)) }
                offering.annual?.let { add(it.toPlan(PlanTier.Yearly, "Yearly", "/ year", "BEST VALUE")) }
                offering.lifetime?.let { add(it.toPlan(PlanTier.Lifetime, "Lifetime", "one-time", null)) }
            }

            val snapshot = billing.entitlement.value
            val visible = when {
                snapshot.hasLifetime -> emptyList()
                snapshot.activeSubProductId == yearlyProductId -> all.filter { it.tier == PlanTier.Lifetime }
                snapshot.activeSubProductId == monthlyProductId -> all.filter { it.tier != PlanTier.Monthly }
                else -> all
            }

            if (visible.isEmpty() && !snapshot.hasLifetime) {
                _state.update { it.copy(loading = false, errorMessage = "No plans available") }
                return@launch
            }

            val default = visible.firstOrNull { it.tier == PlanTier.Lifetime && snapshot.activeSubProductId != null }?.tier
                ?: visible.firstOrNull { it.tier == PlanTier.Yearly }?.tier
                ?: visible.firstOrNull()?.tier

            _state.update {
                it.copy(
                    loading = false,
                    plans = visible,
                    selected = default,
                    isUpgradeFlow = snapshot.isPro && !snapshot.hasLifetime,
                    hasLifetime = snapshot.hasLifetime,
                    errorMessage = null,
                )
            }
        }
    }

    fun select(tier: PlanTier) {
        _state.update { it.copy(selected = tier) }
    }

    fun purchase(activity: Activity) {
        val current = _state.value
        val plan = current.plans.firstOrNull { it.tier == current.selected } ?: return
        if (current.purchasing) return

        val snapshot = billing.entitlement.value
        // Sub → sub: pass the existing Play product id so Play does an atomic replacement.
        // Sub → lifetime: leave oldProductId null (cross-type replacement isn't supported).
        val oldProductId = if (plan.tier != PlanTier.Lifetime) snapshot.activeSubProductId else null

        _state.update { it.copy(purchasing = true, errorMessage = null) }
        viewModelScope.launch {
            when (val outcome = billing.purchase(activity, plan.pkg, oldProductId)) {
                is PurchaseOutcome.Success -> {
                    _state.update { it.copy(purchasing = false) }
                    if (outcome.isPro) {
                        if (plan.tier == PlanTier.Lifetime && snapshot.activeSubProductId != null) {
                            _events.emit(PaywallEvent.SubscriptionUpgradeReminder)
                        } else {
                            _events.emit(PaywallEvent.PurchaseSuccess)
                        }
                    }
                }
                PurchaseOutcome.UserCancelled -> _state.update { it.copy(purchasing = false) }
                is PurchaseOutcome.Error -> {
                    _state.update { it.copy(purchasing = false, errorMessage = outcome.message) }
                    _events.emit(PaywallEvent.Toast(outcome.message))
                }
            }
        }
    }

    fun restore() {
        if (_state.value.purchasing) return
        _state.update { it.copy(purchasing = true) }
        viewModelScope.launch {
            when (val r = billing.restore()) {
                is RestoreResult.Success -> {
                    _state.update { it.copy(purchasing = false) }
                    _events.emit(PaywallEvent.RestoreSuccess(r.isPro))
                }
                is RestoreResult.Error -> {
                    _state.update { it.copy(purchasing = false, errorMessage = r.message) }
                    _events.emit(PaywallEvent.Toast(r.message))
                }
            }
        }
    }
}

private fun Package.toPlan(tier: PlanTier, title: String, per: String, tag: String?): PlanOption =
    PlanOption(
        tier = tier,
        pkg = this,
        title = title,
        price = product.price.formatted,
        per = per,
        tag = tag,
    )
