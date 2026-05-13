package com.ksp.tallycounter.domain.model

data class CounterEntry(
    val id: Long = 0,
    val counterId: Long,
    val delta: Int,
    val timestamp: Long,
    val note: String? = null,
)
