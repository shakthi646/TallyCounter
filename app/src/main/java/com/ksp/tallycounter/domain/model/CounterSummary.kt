package com.ksp.tallycounter.domain.model

data class CounterSummary(
    val counter: Counter,
    val rangeTotal: Int,
    val todayTotal: Int,
    val currentStreak: Int,
    val bestStreak: Int,
)
