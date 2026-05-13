package com.ksp.tallycounter.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.tallycounter.ui.theme.CountZenColors

private data class OnboardPage(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val icon: ImageVector,
)

private val pages = listOf(
    OnboardPage(
        title = "Track Anything\nInstantly",
        subtitle = "Simple counters for habits, goals, routines, and everyday life.",
        accent = CountZenColors.Primary,
        icon = Icons.Outlined.AutoAwesome,
    ),
    OnboardPage(
        title = "One Tap.\nDone.",
        subtitle = "Increment or decrement counters instantly with large touch-friendly controls.",
        accent = CountZenColors.Accent,
        icon = Icons.Outlined.Speed,
    ),
    OnboardPage(
        title = "See Your\nProgress",
        subtitle = "Track today, this week, last week, and monthly activity in a clean grid layout.",
        accent = CountZenColors.Info,
        icon = Icons.Outlined.CalendarMonth,
    ),
    OnboardPage(
        title = "Count Without\nOpening the App",
        subtitle = "Use home screen widgets for instant tracking.",
        accent = CountZenColors.Success,
        icon = Icons.Outlined.GridView,
    ),
    OnboardPage(
        title = "Unlock\nCountZen Pro",
        subtitle = "Unlimited counters, widgets, themes, backup, and advanced history.",
        accent = CountZenColors.Primary,
        icon = Icons.Outlined.WorkspacePremium,
    ),
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    onShowPaywall: () -> Unit,
    vm: OnboardingViewModel = hiltViewModel(),
) {
    var index by rememberSaveable { mutableStateOf(0) }
    val page = pages[index]
    val isLast = index == pages.lastIndex
    val isPaywallPage = index == pages.lastIndex // last page = premium pitch

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = 28.dp, vertical = 24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressDots(count = pages.size, active = index, accent = page.accent, modifier = Modifier.weight(1f))
            Text(
                "Skip",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        vm.finishOnboarding()
                        onFinish()
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(40.dp))

        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val forward = targetState > initialState
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(300)) { it * dir } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(280)) { -it * dir } + fadeOut(tween(180)))
            },
            label = "onboarding-page",
            modifier = Modifier.weight(1f),
        ) { i ->
            val p = pages[i]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(p.accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        p.icon,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(56.dp),
                    )
                }
                Spacer(Modifier.height(32.dp))
                Text(
                    p.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, lineHeight = 42.sp),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    p.subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )

                if (isPaywallPage && i == pages.lastIndex) {
                    Spacer(Modifier.height(28.dp))
                    PremiumPreviewChips(accent = p.accent)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        PrimaryButton(
            label = when {
                isLast -> "Start Tracking"
                else -> "Continue"
            },
            accent = page.accent,
            onClick = {
                if (isLast) {
                    vm.finishOnboarding()
                    onFinish()
                } else index++
            },
        )

        if (isLast) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Try Pro free",
                color = page.accent,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShowPaywall() }
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ProgressDots(count: Int, active: Int, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            val isActive = i == active
            Box(
                Modifier
                    .height(6.dp)
                    .width(if (isActive) 28.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (isActive) accent else MaterialTheme.colorScheme.surfaceContainerHighest)
            )
        }
    }
}

@Composable
private fun PrimaryButton(label: String, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(accent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = Color.Black,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun PremiumPreviewChips(accent: Color) {
    val features = listOf("Unlimited counters", "Widgets", "Themes", "Backup", "Advanced history")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        features.forEach { f ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(12.dp))
                Text(f, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
