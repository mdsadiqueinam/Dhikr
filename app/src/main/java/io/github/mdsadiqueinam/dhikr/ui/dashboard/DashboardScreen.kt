package io.github.mdsadiqueinam.dhikr.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.mdsadiqueinam.dhikr.ui.components.SettingsDialog
import java.util.Locale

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
                title = { Text("Dashboard") },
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
            Text(
                text = "7-Day Progress",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Graph
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxVal = (entries.maxOfOrNull { maxOf(it.count, it.goal) } ?: 100).coerceAtLeast(1)

                entries.reversed().forEach { entry ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .height(150.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .fillMaxHeight((entry.count.toFloat() / maxVal).coerceAtMost(1f))
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .fillMaxHeight((entry.goal.toFloat() / maxVal).coerceAtMost(1f))
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                            )
                        }
                        Text(
                            text = entry.date.substring(5),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.color
            )

            Text(
                text = "Detailed Statistics",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
            )

            val statItems = listOf(
                StatData("Total Count", stats.totalCount.toString(), MaterialTheme.colorScheme.primary),
                StatData("Total Goal", stats.totalGoal.toString(), MaterialTheme.colorScheme.secondary),
                StatData("Daily Avg", String.format(Locale.getDefault(), "%.1f", stats.averageCount), MaterialTheme.colorScheme.tertiary),
                StatData("Goal Meet %", String.format(Locale.getDefault(), "%.0f%%", stats.completionRate), Color(0xFF4CAF50)),
                StatData("Best Count", stats.bestDayCount.toString(), Color(0xFFFF9800)),
                StatData("Best Day", stats.bestDayDate.substringAfter("-", stats.bestDayDate), MaterialTheme.colorScheme.outline)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(4.dp),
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

data class StatData(val label: String, val value: String, val color: Color)

@Composable
fun StatCard(label: String, value: String, color: Color) {
    Card(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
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
