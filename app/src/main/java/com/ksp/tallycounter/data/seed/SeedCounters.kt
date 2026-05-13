package com.ksp.tallycounter.data.seed

import com.ksp.tallycounter.domain.model.Counter

object SeedCounters {
    val defaults = listOf(
        Counter(name = "Water",     iconKey = "water",     colorHex = "#FF93C6FF", unit = "glasses", stepValue = 1, sortOrder = 0),
        Counter(name = "Pushups",   iconKey = "bolt",      colorHex = "#FFB69CFF", unit = "reps",    stepValue = 5, sortOrder = 1),
        Counter(name = "Pages read", iconKey = "book",     colorHex = "#FFFFD66B", unit = "pages",   stepValue = 1, sortOrder = 2),
    )
}
