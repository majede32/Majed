package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.LibraryDestination
import com.example.ui.YawmiUiState
import com.example.ui.components.GentleContinuityCard
import com.example.ui.components.NextPrayerHeroCard
import com.example.ui.components.ProgramChecklistRow
import com.example.ui.components.TodayPauseCard

@Composable
fun HomeScreen(
    state: YawmiUiState,
    onToggleItem: (String) -> Unit,
    onSaveDailyGoal: (String) -> Unit,
    onToggleRestDay: (Boolean) -> Unit,
    onCyclePause: () -> Unit,
    onOpenFullSchedule: () -> Unit,
    onOpenLibraryDestination: (LibraryDestination) -> Unit,
    onOpenMuhasabah: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGoalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "السلام عليك، يوم مبارك",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ابدأ يومك بنية صالحة، واجعل عملك عبادة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilterChip(
                        selected = state.isRestDayToday,
                        onClick = { onToggleRestDay(!state.isRestDayToday) },
                        label = {
                            Text(
                                text = if (state.isRestDayToday) "يوم راحة" else "يوم عمل",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.isRestDayToday) Icons.Outlined.Weekend else Icons.Outlined.WbSunny,
                                contentDescription = if (state.isRestDayToday) "أيقونة يوم راحة" else "أيقونة يوم عمل"
                            )
                        },
                        modifier = Modifier.testTag("home_rest_day_chip")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${state.gregorianDate}  •  ${state.hijriDate}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            NextPrayerHeroCard(
                prayerTimes = state.prayerTimes,
                nextPrayer = state.nextPrayer,
                onLocationClick = onOpenSettings,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        // Today's Core 5 Program
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "برنامج اليوم",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "المرحلة الحالية: ${state.currentPhase.arabicTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${state.coreCompletedCount} من ${state.coreItems.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    state.coreItems.forEach { item ->
                        val title = if (state.isRestDayToday && item.restDayTitle != null) {
                            item.restDayTitle
                        } else {
                            item.coreTitle ?: item.title
                        }
                        val isChecked = state.completedIds.contains(item.id)
                        ProgramChecklistRow(
                            title = title,
                            isChecked = isChecked,
                            onToggle = { onToggleItem(item.id) },
                            actionLabel = when (item.linkedDestination) {
                                LibraryDestination.MORNING_ADHKAR -> "افتح أذكار الصباح"
                                LibraryDestination.QURAN_HADITH -> "آيات للتدبر"
                                else -> null
                            },
                            onActionClick = item.linkedDestination?.let { dest ->
                                { onOpenLibraryDestination(dest) }
                            },
                            testTag = "core_item_${item.id}"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onOpenFullSchedule,
                            modifier = Modifier.testTag("view_full_schedule_button")
                        ) {
                            Text("عرض البرنامج الكامل بأوقات اليوم")
                        }
                    }
                }
            }
        }

        // Single Daily Goal Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = "هدف اليوم",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "هدف اليوم الواحد",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.dailyGoalText.ifBlank {
                                "حدّد هدفًا واحدًا نافعًا لتركّز عليه اليوم بإتقان وهدوء"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.dailyGoalText.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    IconButton(
                        onClick = { showGoalDialog = true },
                        modifier = Modifier.testTag("edit_daily_goal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "تعديل هدف اليوم"
                        )
                    }
                }
            }
        }

        // Today's Pause
        item {
            TodayPauseCard(
                pause = state.todayPause,
                onCyclePause = onCyclePause,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        // Gentle Continuity
        item {
            GentleContinuityCard(
                activeDaysLast7 = state.activeDaysLast7,
                onOpenMuhasabah = onOpenMuhasabah,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showGoalDialog) {
        var goalInput by remember(state.dailyGoalText) { mutableStateOf(state.dailyGoalText) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("هدف اليوم الواحد") },
            text = {
                Column {
                    Text(
                        text = "اختر أولوية واحدة واضحة ترفع عنك التشتت وتُتقنها اليوم.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        label = { Text("مثال: إنهاء تقرير العمل بأمانة") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_goal_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveDailyGoal(goalInput)
                        showGoalDialog = false
                    },
                    modifier = Modifier.testTag("save_daily_goal_button")
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
