package com.ksp.tallycounter.core.haptic

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

object Haptics {
    fun tap(haptic: HapticFeedback) = haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    fun confirm(haptic: HapticFeedback) = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
}
