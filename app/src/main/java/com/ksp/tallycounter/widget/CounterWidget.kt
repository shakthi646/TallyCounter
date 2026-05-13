package com.ksp.tallycounter.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ksp.tallycounter.data.local.CountZenDatabase
import com.ksp.tallycounter.domain.model.TimeRange
import com.ksp.tallycounter.domain.model.window
import com.ksp.tallycounter.domain.repository.CounterRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

class CounterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CounterWidget()
}

class CounterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val accessor = EntryPointAccessors.fromApplication(
            context.applicationContext, WidgetEntryPoint::class.java
        )
        val db = accessor.database()
        val counters = db.counterDao().observeAll().first()
        val counter = counters.firstOrNull()
        val w = TimeRange.TODAY.window()
        val sum = counter?.let { db.entryDao().sum(it.id, w.startMillis, w.endMillisExclusive) } ?: 0

        provideContent {
            GlanceTheme {
                WidgetContent(
                    name = counter?.name ?: "Add a counter",
                    value = sum,
                    counterId = counter?.id ?: -1L,
                    step = counter?.stepValue ?: 1,
                )
            }
        }
    }
}

@Composable
private fun WidgetContent(name: String, value: Int, counterId: Long, step: Int) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(Color(0xFF14141B))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            style = TextStyle(
                color = ColorProvider(Color(0xFFA2A2B0)),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = value.toString(),
            style = TextStyle(
                color = ColorProvider(Color(0xFFF5F5F8)),
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            WidgetButton(
                label = "−",
                bg = Color(0xFF24242F),
                fg = Color(0xFFF5F5F8),
                modifier = GlanceModifier.defaultWeight().padding(end = 6.dp),
                onClick = actionRunCallback<DeltaAction>(
                    actionParametersOf(
                        DeltaAction.CounterIdParam to counterId,
                        DeltaAction.DeltaParam to -step,
                    )
                ),
            )
            WidgetButton(
                label = "+$step",
                bg = Color(0xFFB69CFF),
                fg = Color.Black,
                modifier = GlanceModifier.defaultWeight().padding(start = 6.dp),
                onClick = actionRunCallback<DeltaAction>(
                    actionParametersOf(
                        DeltaAction.CounterIdParam to counterId,
                        DeltaAction.DeltaParam to step,
                    )
                ),
            )
        }
    }
}

@Composable
private fun WidgetButton(
    label: String,
    bg: Color,
    fg: Color,
    modifier: GlanceModifier,
    onClick: Action,
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .cornerRadius(16.dp)
            .background(bg)
            .clickable(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = TextStyle(color = ColorProvider(fg), fontSize = 18.sp, fontWeight = FontWeight.Bold))
    }
}

class DeltaAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val counterId = parameters[CounterIdParam] ?: return
        val delta = parameters[DeltaParam] ?: return
        if (counterId <= 0L) return
        val accessor = EntryPointAccessors.fromApplication(
            context.applicationContext, WidgetEntryPoint::class.java
        )
        accessor.repository().addEntry(counterId, delta)
        CounterWidget().updateAll(context)
    }

    companion object {
        val CounterIdParam = ActionParameters.Key<Long>("counterId")
        val DeltaParam = ActionParameters.Key<Int>("delta")
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun database(): CountZenDatabase
    fun repository(): CounterRepository
}
