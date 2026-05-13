package com.ksp.tallycounter.data.mapper

import com.ksp.tallycounter.data.local.entity.CounterEntity
import com.ksp.tallycounter.data.local.entity.EntryEntity
import com.ksp.tallycounter.domain.model.Counter
import com.ksp.tallycounter.domain.model.CounterEntry
import com.ksp.tallycounter.domain.model.CountType

fun CounterEntity.toDomain() = Counter(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    unit = unit,
    stepValue = stepValue,
    countType = runCatching { CountType.valueOf(countType) }.getOrDefault(CountType.WHOLE),
    goal = goal,
    category = category,
    createdAt = createdAt,
    sortOrder = sortOrder,
    archived = archived,
)

fun Counter.toEntity() = CounterEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    colorHex = colorHex,
    unit = unit,
    stepValue = stepValue,
    countType = countType.name,
    goal = goal,
    category = category,
    createdAt = createdAt,
    sortOrder = sortOrder,
    archived = archived,
)

fun EntryEntity.toDomain() = CounterEntry(
    id = id,
    counterId = counterId,
    delta = delta,
    timestamp = timestamp,
    note = note,
)

fun CounterEntry.toEntity() = EntryEntity(
    id = id,
    counterId = counterId,
    delta = delta,
    timestamp = timestamp,
    note = note,
)
