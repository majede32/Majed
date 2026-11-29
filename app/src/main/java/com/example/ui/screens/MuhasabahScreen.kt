package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.YawmiUiState

@Composable
fun MuhasabahScreen(
    state: YawmiUiState,
    onSaveMuhasabah: (
        goodMoment: String,
        improveMoment: String,
        sincereWorkChecked: Boolean,
        noInjusticeChecked: Boolean,
        istighfarCount: Int
    ) -> Unit,
    onOpenSleepAdhkar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = state.todayProgress
    var goodMoment by remember { mutableStateOf("") }
    var improveMoment by remember { mutableStateOf("") }
    var sincereWork by remember { mutableStateOf(false) }
    var noInjustice by remember { mutableStateOf(false) }
    var istighfarCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(today?.dateIso, today?.updatedAtMillis) {
        if (today != null) {
            goodMoment = today.goodMomentText
            improveMoment = today.improveMomentText
            sincereWork = today.sincereWorkChecked
            noInjustice = today.noInjusticeChecked
            istighfarCount = today.istighfarCount
        }
    }

    val pastEntries = state.recentEntries.filter {
        it.goodMomentText.isNotBlank() || it.improveMomentText.isNotBlank() || it.istighfarCount > 0
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Serene Evening Header Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = MaterialTheme.shapes.large,
                tonalElevation = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_evening_serenity),
                        contentDescription = "خلفية سكون المساء",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0E1F2A).copy(alpha = 0.72f),
                                        Color(0xFF0B191E).copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.NightsStay,
                                contentDescription = "محاسبة المساء",
                                tint = Color(0xFFE5C170)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "محاسبة هادئة قبل النوم",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFAF6EE)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "5 إلى 10 دقائق للمراجعة بلطف وصدق، دون قسوة على النفس أو شعور بالفشل، ثم أذكار النوم.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6EDE1)
                        )
                    }
                }
            }
        }

        // Al-Hasan Al-Basri Sincerity Pause + Reflection Fields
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "وقفة الحسن البصري في تزكية النفس",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = sincereWork,
                            onCheckedChange = { sincereWork = it },
                            modifier = Modifier.testTag("sincere_work_checkbox")
                        )
                        Text(
                            text = "حاولت أن يكون عملي اليوم خالصًا وأمينًا",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = noInjustice,
                            onCheckedChange = { noInjustice = it },
                            modifier = Modifier.testTag("no_injustice_checkbox")
                        )
                        Text(
                            text = "حرصت ألا أظلم أحدًا بلساني أو معاملتي",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = goodMoment,
                        onValueChange = { goodMoment = it },
                        label = { Text("موقف أحسنت فيه اليوم") },
                        placeholder = { Text("مثال: أتقنت عملي، أو كظمت غيظي، أو أدخلت سرورًا على أهلي") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("good_moment_input")
                    )

                    OutlinedTextField(
                        value = improveMoment,
                        onValueChange = { improveMoment = it },
                        label = { Text("موقف أحتاج لإصلاحه برفق") },
                        placeholder = { Text("مثال: تشتّت في الصباح، أو احتجت لهدوء أكثر مع زميل") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("improve_moment_input")
                    )

                    // Gentle Istighfar Counter
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أستغفر الله العظيم وأتوب إليه",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "استغفار وعزم هادئ على بداية طيبة غدًا",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { istighfarCount += 1 },
                                modifier = Modifier.testTag("istighfar_counter_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FavoriteBorder,
                                    contentDescription = "أيقونة الاستغفار"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "استغفار ($istighfarCount)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenSleepAdhkar,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_sleep_adhkar_button")
                        ) {
                            Text("أذكار النوم")
                        }
                        Button(
                            onClick = {
                                onSaveMuhasabah(
                                    goodMoment,
                                    improveMoment,
                                    sincereWork,
                                    noInjustice,
                                    istighfarCount
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_muhasabah_button")
                        ) {
                            Text("حفظ المحاسبة")
                        }
                    }
                }
            }
        }

        // Past Days Log
        if (pastEntries.isNotEmpty()) {
            item {
                Text(
                    text = "سجل الأيام الهادئ",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                )
            }

            items(pastEntries, key = { it.dateIso }) { entry ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = entry.dateIso,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (entry.istighfarCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "استغفار: ${entry.istighfarCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (entry.goodMomentText.isNotBlank()) {
                            Text(
                                text = "إحسان: ${entry.goodMomentText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (entry.improveMomentText.isNotBlank()) {
                            Text(
                                text = "إصلاح برفق: ${entry.improveMomentText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
