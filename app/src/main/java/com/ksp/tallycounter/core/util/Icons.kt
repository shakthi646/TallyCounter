package com.ksp.tallycounter.core.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.SmokeFree
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

object CounterIcons {
    val available: List<Pair<String, ImageVector>> = listOf(
        "circle" to Icons.Outlined.Circle,
        "water" to Icons.Outlined.WaterDrop,
        "bolt" to Icons.Outlined.Bolt,
        "book" to Icons.Outlined.Book,
        "fire" to Icons.Outlined.LocalFireDepartment,
        "run" to Icons.Outlined.DirectionsRun,
        "heart" to Icons.Outlined.FavoriteBorder,
        "flag" to Icons.Outlined.Flag,
        "money" to Icons.Outlined.MonetizationOn,
        "music" to Icons.Outlined.MusicNote,
        "sleep" to Icons.Outlined.NightsStay,
        "nosmoke" to Icons.Outlined.SmokeFree,
        "pets" to Icons.Outlined.Pets,
        "meditate" to Icons.Outlined.SelfImprovement,
        "phone" to Icons.Outlined.Smartphone,
        "spa" to Icons.Outlined.Spa,
        "star" to Icons.Outlined.Star,
        "coffee" to Icons.Outlined.LocalCafe,
    )

    fun forKey(key: String): ImageVector =
        available.firstOrNull { it.first == key }?.second ?: Icons.Outlined.Circle
}
