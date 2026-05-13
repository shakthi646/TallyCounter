package com.ksp.tallycounter.presentation.navigation

object Routes {
    const val Onboarding = "onboarding"
    const val Dashboard = "dashboard"
    const val Detail = "detail/{counterId}"
    const val AddEdit = "addedit?counterId={counterId}"
    const val History = "history/{counterId}"
    const val Insights = "insights"
    const val Settings = "settings"
    const val Paywall = "paywall"
    const val CustomerCenter = "customer_center"

    fun detail(id: Long) = "detail/$id"
    fun addEdit(id: Long? = null) = "addedit?counterId=${id ?: -1L}"
    fun history(id: Long) = "history/$id"
}
