package com.ksp.tallycounter.domain.model

data class Counter(
    val id: Long = 0,
    val name: String,
    val iconKey: String = "circle",
    val colorHex: String = "#FFB69CFF",
    val unit: String = "",
    val stepValue: Int = 1,
    val countType: CountType = CountType.WHOLE,
    val goal: Int? = null,
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
    val archived: Boolean = false,
)

enum class CountType { WHOLE, DECIMAL, TIMER, STEPS, MONEY }
