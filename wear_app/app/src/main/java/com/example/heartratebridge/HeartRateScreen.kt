package com.example.heartratebridge

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HeartRateScreen(
    state: StateFlow<HeartRateUiState>,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onSwitchTransport: (Boolean) -> Unit,
    onSwitchDemo: (Boolean) -> Unit
) {
    val ui by state.collectAsStateWithLifecycle()

    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Card(onClick = {}, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Text("Heart Rate", style = MaterialTheme.typography.title3)
                Text("${ui.bpm} bpm", style = MaterialTheme.typography.display2)
                Text("Status: ${ui.status}", style = MaterialTheme.typography.caption2)
                Text("Mode: ${ui.sourceMode}", style = MaterialTheme.typography.caption2)
            }
        }

        item {
            Card(onClick = {}, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Text("Transport")
                Switch(
                    checked = ui.transport == "WebSocket",
                    onCheckedChange = onSwitchTransport
                )
                Text("Current: ${ui.transport}")
            }
        }

        item {
            Card(onClick = {}, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Text("Demo Mode")
                Switch(
                    checked = ui.sourceMode == "DEMO",
                    onCheckedChange = onSwitchDemo
                )
                Text("DEMO=가상 심박수 / OFF=MeasureClient")
            }
        }

        item {
            Card(onClick = {}, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Text("Recent HR")
                MiniHrChart(points = ui.recent)
            }
        }

        item {
            if (ui.isMeasuring) {
                Button(onClick = onStop, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    Text("Stop")
                }
            } else {
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    Text("Start")
                }
            }
        }
    }
}

@Composable
private fun MiniHrChart(points: List<Int>) {
    val normalized = if (points.isEmpty()) listOf(80, 85, 78, 92, 88) else points

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(top = 4.dp)
    ) {
        val min = normalized.minOrNull()?.toFloat() ?: 60f
        val max = normalized.maxOrNull()?.toFloat() ?: 160f
        val range = (max - min).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (normalized.size - 1).coerceAtLeast(1)

        for (i in 1 until normalized.size) {
            val x1 = (i - 1) * stepX
            val y1 = size.height - ((normalized[i - 1] - min) / range) * size.height
            val x2 = i * stepX
            val y2 = size.height - ((normalized[i] - min) / range) * size.height
            drawLine(
                color = MaterialTheme.colors.primary,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }

        drawRect(
            color = MaterialTheme.colors.onSurface,
            style = Stroke(width = 1f)
        )
    }
}
