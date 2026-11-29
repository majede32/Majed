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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuthenticContentRepository
import com.example.domain.DayPhase
import com.example.domain.LibraryDestination
import com.example.domain.PrayerTimesCalculator
import com.example.ui.YawmiUiState
import com.example.ui.components.ProgramChecklistRow

@Composable
fun ScheduleScreen(
    state: YawmiUiState,
    onToggleItem: (String) -> Unit,
    onToggleRestDay: (Boolean) -> Unit,
    onOpenLibraryDestination: (LibraryDestination) -> Unit,
    onOpenMuhasabah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val workStartFormatted = PrayerTimesCalculator.formatMinutes(
        state.settings.workStartHour * 60 + state.settings.workStartMinute
    )
    val workEndFormatted = PrayerTimesCalculator.formatMinutes(
        state.settings.workEndHour * 60 + state.settings.workEndMinute
    )
    val fajrFormatted = PrayerTimesCalculator.formatMinutes(state.prayerTimes.fajrMinutes)
    val dhuhrFormatted = PrayerTimesCalculator.formatMinutes(state.prayerTimes.dhuhrMinutes)
    val asrFormatted = PrayerTimesCalculator.formatMinutes(state.prayerTimes.asrMinutes)
    val maghribFormatted = PrayerTimesCalculator.formatMinutes(state.prayerTimes.maghribMinutes)
    val ishaFormatted = PrayerTimesCalculator.formatMinutes(state.prayerTimes.ishaMinutes)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                            text = "البرنامج اليومي المرن",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "الصلاة في وقتها مقدّمة على الجدول، ويتكيّف البرنامج مع عملك وراحتك.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilterChip(
                        selected = state.isRestDayToday,
                        onClick = { onToggleRestDay(!state.isRestDayToday) },
                        label = {
                            Text(if (state.isRestDayToday) "يوم راحة" else "يوم عمل")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.isRestDayToday) Icons.Outlined.Weekend else Icons.Outlined.WorkOutline,
                                contentDescription = if (state.isRestDayToday) "أيقونة يوم راحة" else "أيقونة يوم عمل"
                            )
                        },
                        modifier = Modifier.testTag("schedule_rest_day_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "مواقيت ${state.prayerTimes.locationLabel}: الفجر $fajrFormatted • الظهر $dhuhrFormatted • العصر $asrFormatted • المغرب $maghribFormatted • العشاء $ishaFormatted",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        DayPhase.entries.forEach { phase ->
            val phaseItems = AuthenticContentRepository.programItems.filter { it.phase == phase }
            val isCurrent = state.currentPhase == phase

            val phaseTitle = when {
                phase == DayPhase.DURING_WORK && state.isRestDayToday -> "وقت النهار والنشاط"
                else -> phase.arabicTitle
            }
            val phaseSubtitle = when {
                phase == DayPhase.DURING_WORK && state.isRestDayToday -> "البركة في الراحة والرفق بالأسرة"
                else -> phase.arabicSubtitle
            }
            val timeWindow = when (phase) {
                DayPhase.BEFORE_WORK -> "الفجر ($fajrFormatted) – $workStartFormatted"
                DayPhase.DURING_WORK -> "$workStartFormatted – $workEndFormatted"
                DayPhase.AFTER_WORK -> "$workEndFormatted – 21:00"
                DayPhase.BEFORE_SLEEP -> phase.defaultWindowLabel
            }

            item(key = phase.name) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = when (phase) {
                                        DayPhase.BEFORE_WORK -> Icons.Outlined.WbSunny
                                        DayPhase.DURING_WORK -> if (state.isRestDayToday) Icons.Outlined.Weekend else Icons.Outlined.WorkOutline
                                        DayPhase.AFTER_WORK -> Icons.Outlined.WbTwilight
                                        DayPhase.BEFORE_SLEEP -> Icons.Outlined.NightsStay
                                    },
                                    contentDescription = phaseTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.padding(start = 10.dp)) {
                                    Text(
                                        text = phaseTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = phaseSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Text(
                                    text = timeWindow,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        phaseItems.forEach { item ->
                            val title = if (state.isRestDayToday && item.restDayTitle != null) {
                                item.restDayTitle
                            } else {
                                item.title
                            }
                            val desc = if (state.isRestDayToday && item.restDayDescription != null) {
                                item.restDayDescription
                            } else {
                                item.description
                            }
                            val actionLabel = when {
                                item.id == "nightly_muhasabah" -> "افتح صفحة المحاسبة"
                                item.linkedDestination == LibraryDestination.MORNING_ADHKAR -> "افتح أذكار الصباح"
                                item.linkedDestination == LibraryDestination.WORK_ADHKAR -> "افتح أذكار العمل والاستراحة"
                                item.linkedDestination == LibraryDestination.EVENING_ADHKAR -> "افتح أذكار المساء"
                                item.linkedDestination == LibraryDestination.SLEEP_ADHKAR -> "افتح أذكار النوم"
                                item.linkedDestination == LibraryDestination.SCHOLARS -> "تزكية النفس والعلماء"
                                item.linkedDestination == LibraryDestination.QURAN_HADITH -> "آيات وأحاديث للتدبر"
                                else -> null
                            }

                            ProgramChecklistRow(
                                title = title,
                                subtitle = desc,
                                scholarNote = item.scholarNote,
                                isChecked = state.completedIds.contains(item.id),
                                onToggle = { onToggleItem(item.id) },
                                actionLabel = actionLabel,
                                onActionClick = {
                                    if (item.id == "nightly_muhasabah") {
                                        onOpenMuhasabah()
                                    } else {
                                        item.linkedDestination?.let(onOpenLibraryDestination)
                                    }
                                },
                                testTag = "schedule_item_${item.id}"
                            )
                        }

                        if (phase == DayPhase.BEFORE_SLEEP) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onOpenMuhasabah) {
                                    Text("كتابة محاسبة اليوم")
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
