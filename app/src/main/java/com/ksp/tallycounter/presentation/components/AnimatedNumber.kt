package com.ksp.tallycounter.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AnimatedNumber(
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displaySmall.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
    ),
) {
    AnimatedContent(
        targetState = value,
        modifier = modifier,
        transitionSpec = {
            val up = targetState > initialState
            val dir = if (up) 1 else -1
            (slideInVertically(tween(220)) { it / 2 * dir } + fadeIn(tween(180))) togetherWith
                (slideOutVertically(tween(180)) { -it / 2 * dir } + fadeOut(tween(140)))
        },
        label = "animated-number",
    ) { target ->
        Text(text = target.toString(), color = color, style = style)
    }
}
