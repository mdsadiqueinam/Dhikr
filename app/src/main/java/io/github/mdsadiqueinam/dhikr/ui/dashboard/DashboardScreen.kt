package io.github.mdsadiqueinam.dhikr.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mdsadiqueinam.dhikr.data.model.DhikrEntry
import io.github.mdsadiqueinam.dhikr.ui.components.SettingsDialog
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val entries by viewModel.lastSevenDaysEntries.collectAsState()
    val stats by viewModel.detailedStats.collectAsState()
    val currentGoal by viewModel.goal.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance") },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Weekly Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    DetailedGraph(entries = entries.reversed())
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    GraphLegend()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Detailed Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
            )

            val statItems = listOf(
                StatData("Total Count", stats.totalCount.toString(), MaterialTheme.colorScheme.primary),
                StatData("Total Goal", stats.totalGoal.toString(), MaterialTheme.colorScheme.secondary),
                StatData("Daily Avg", String.format(LocalLocale.current.platformLocale, "%.1f", stats.averageCount), MaterialTheme.colorScheme.tertiary),
                StatData("Goal Meet %", String.format(LocalLocale.current.platformLocale, "%.0f%%", stats.completionRate), Color(0xFF4CAF50)),
                StatData("Best Count", stats.bestDayCount.toString(), Color(0xFFFF9800)),
                StatData("Best Day", stats.bestDayDate.substringAfter("-", stats.bestDayDate), MaterialTheme.colorScheme.outline)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(statItems) { item ->
                    StatCard(item.label, item.value, item.color)
                }
            }
        }

        if (showSettings) {
            SettingsDialog(
                currentGoal = currentGoal,
                onDismiss = { showSettings = false },
                onSave = { viewModel.updateGoal(it) }
            )
        }
    }
}

@Composable
fun DetailedGraph(entries: List<DhikrEntry>) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 40.dp, bottom = 30.dp, end = 10.dp)
        ) {
            val width = size.width
            val height = size.height
            val spacing = width / (if (entries.size > 1) entries.size - 1 else 1).toFloat()
            val maxVal = (entries.maxOfOrNull { maxOf(it.count, it.goal) } ?: 100).coerceAtLeast(1).toFloat()

            // Draw Y-Axis Labels and Grid Lines
            val gridLines = 4
            val paint = android.graphics.Paint().apply {
                color = labelColor.toArgb()
                textSize = 10.dp.toPx()
                textAlign = android.graphics.Paint.Align.RIGHT
            }

            for (i in 0..gridLines) {
                val y = height - (i * height / gridLines)
                val value = (i * maxVal / gridLines).roundToInt()
                
                // Draw Grid Line
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )

                // Draw Y-Axis Label
                drawContext.canvas.nativeCanvas.drawText(
                    value.toString(),
                    -10.dp.toPx(),
                    y + 4.dp.toPx(),
                    paint
                )
            }

            if (entries.isNotEmpty()) {
                val countPoints = entries.mapIndexed { index, entry ->
                    Offset(index * spacing, height - (entry.count / maxVal * height))
                }
                val goalPoints = entries.mapIndexed { index, entry ->
                    Offset(index * spacing, height - (entry.goal / maxVal * height))
                }

                // Draw Goal Line
                val goalPath = Path().apply {
                    goalPoints.forEachIndexed { index, offset ->
                        if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }
                drawPath(
                    path = goalPath,
                    color = secondaryColor.copy(alpha = 0.5f),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f))
                )

                // Draw Count Line (Smooth)
                val countPath = Path().apply {
                    if (countPoints.size > 1) {
                        moveTo(countPoints[0].x, countPoints[0].y)
                        for (i in 0 until countPoints.size - 1) {
                            val p0 = countPoints[i]
                            val p1 = countPoints[i + 1]
                            val controlPoint1 = Offset(p0.x + (p1.x - p0.x) / 2f, p0.y)
                            val controlPoint2 = Offset(p0.x + (p1.x - p0.x) / 2f, p1.y)
                            cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
                        }
                    } else if (countPoints.size == 1) {
                        moveTo(0f, countPoints[0].y)
                        lineTo(width, countPoints[0].y)
                    }
                }

                // Draw Area
                val fillPath = Path().apply {
                    addPath(countPath)
                    if (countPoints.isNotEmpty()) {
                        lineTo(countPoints.last().x, height)
                        lineTo(countPoints.first().x, height)
                        close()
                    }
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
                    )
                )

                // Draw the line
                drawPath(
                    path = countPath,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Draw X-Axis Labels
                paint.textAlign = android.graphics.Paint.Align.CENTER
                entries.forEachIndexed { index, entry ->
                    val x = index * spacing
                    val dateLabel = entry.date.substringAfterLast("-") // Just day
                    drawContext.canvas.nativeCanvas.drawText(
                        dateLabel,
                        x,
                        height + 20.dp.toPx(),
                        paint
                    )
                }

                // Draw points
                countPoints.forEach { point ->
                    drawCircle(color = Color.White, radius = 4.dp.toPx(), center = point)
                    drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = point, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
    }
}

@Composable
fun GraphLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem("Count", MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        LegendItem("Goal", MaterialTheme.colorScheme.secondary, isDashed = true)
    }
}

@Composable
fun LegendItem(label: String, color: Color, isDashed: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 20.dp, height = 4.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

data class StatData(val label: String, val value: String, val color: Color)

@Composable
fun StatCard(label: String, value: String, color: Color) {
    Card(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
