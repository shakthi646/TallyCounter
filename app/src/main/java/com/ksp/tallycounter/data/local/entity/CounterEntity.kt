package com.ksp.tallycounter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "counters")
data class CounterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorHex: String,
    val unit: String,
    val stepValue: Int,
    val countType: String,
    val goal: Int?,
    val category: String,
    val createdAt: Long,
    val sortOrder: Int,
    val archived: Boolean,
)
