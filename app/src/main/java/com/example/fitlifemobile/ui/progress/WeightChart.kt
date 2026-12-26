package com.example.fitlifemobile.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.fitlifemobile.data.model.WeightLogDto

@Composable
fun WeightChart(
    logs: List<WeightLogDto>,
    modifier: Modifier = Modifier
) {
    if (logs.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tambahkan minimal 2 catatan berat untuk menampilkan grafik.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.secondary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        val minW = logs.minOf { it.weightKg }
        val maxW = logs.maxOf { it.weightKg }
        val range = (maxW - minW).takeIf { it > 0.0 } ?: 1.0

        val stepX = size.width / (logs.size - 1).coerceAtLeast(1)
        val path = Path()

        logs.forEachIndexed { index, log ->
            val x = index * stepX
            val normalizedY = ((log.weightKg - minW) / range).toFloat()
            val y = size.height - (normalizedY * size.height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = dotColor, radius = 8f, center = Offset(x, y))
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
}