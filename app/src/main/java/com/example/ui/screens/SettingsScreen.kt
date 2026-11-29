package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.PrayerTimesCalculator
import com.example.ui.YawmiUiState
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    state: YawmiUiState,
    onSelectCity: (String) -> Unit,
    onSetDeviceCoordinates: (Double, Double, String) -> Unit,
    onUpdateWorkHours: (Int, Int, Int, Int) -> Unit,
    onToggleRestDay: (Int) -> Unit,
    onUpdateNotifications: (
        notificationsEnabled: Boolean?,
        muteDuringWork: Boolean?,
        morningReminder: Boolean?,
        prayerReminder: Boolean?,
        eveningMuhasabah: Boolean?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var locationNotice by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onUpdateNotifications(granted, null, null, null, null)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val coords = readCoarseLocation(context)
            if (coords != null) {
                onSetDeviceCoordinates(coords.first, coords.second, "موقعي الحالي (GPS)")
                locationNotice = "تم ضبط المواقيت حسب إحداثيات جهازك بنجاح."
            } else {
                locationNotice = "تعذر الحصول على آخر موقع معروف من الجهاز؛ يمكنك اختيار مدينتك في تونس من القائمة."
            }
        } else {
            locationNotice = "تم الإبقاء على اختيار المدينة يدويًا دون الحاجة لصلاحية الموقع."
        }
    }

    val settings = state.settings

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick jump index bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .widthIn(max = 640.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = listState.firstVisibleItemIndex <= 2,
                    onClick = { coroutineScope.launch { listState.animateScrollToItem(1) } },
                    label = { Text("١. الموقع والصلاة") },
                    leadingIcon = {
                        Icon(Icons.Outlined.LocationOn, contentDescription = "قسم الموقع", modifier = Modifier.size(16.dp))
                    }
                )
                FilterChip(
                    selected = listState.firstVisibleItemIndex in 3..4,
                    onClick = { coroutineScope.launch { listState.animateScrollToItem(3) } },
                    label = { Text("٢. الدوام والراحة") },
                    leadingIcon = {
                        Icon(Icons.Outlined.WorkOutline, contentDescription = "قسم الدوام", modifier = Modifier.size(16.dp))
                    }
                )
                FilterChip(
                    selected = listState.firstVisibleItemIndex >= 5,
                    onClick = { coroutineScope.launch { listState.animateScrollToItem(5) } },
                    label = { Text("٣. التنبيهات الهادئة") },
                    leadingIcon = {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = "قسم التنبيهات", modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        // Section 1: Location & Tunisia Prayer Times
        stickyHeader {
            SettingsStickyHeader(
                icon = Icons.Outlined.LocationOn,
                title = "١. الموقع ومواقيت الصلاة في تونس"
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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
                    Text(
                        text = "المدينة الحالية: ${state.prayerTimes.locationLabel} (حساب محلي دون إنترنت)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_city_picker_button")
                        ) {
                            Text("اختيار الولاية / المدينة")
                        }

                        OutlinedButton(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    val coords = readCoarseLocation(context)
                                    if (coords != null) {
                                        onSetDeviceCoordinates(coords.first, coords.second, "موقعي الحالي (GPS)")
                                        locationNotice = "تم تحديث المواقيت حسب موقعك الحالي."
                                    } else {
                                        locationNotice = "لم يتم العثور على موقع مخزّن في الجهاز؛ اختر مدينتك من القائمة."
                                    }
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detect_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = "تحديد الموقع الجغرافي"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تحديد موقعي")
                        }
                    }

                    if (!locationNotice.isNullOrBlank()) {
                        Text(
                            text = locationNotice!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Section 2: Work Hours & Rest Days
        stickyHeader {
            SettingsStickyHeader(
                icon = Icons.Outlined.WorkOutline,
                title = "٢. مواعيد العمل وأيام الراحة"
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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
                    HourStepperRow(
                        label = "بداية العمل",
                        hour = settings.workStartHour,
                        minute = settings.workStartMinute,
                        onDecrease = {
                            val nextH = (settings.workStartHour - 1).coerceIn(5, 13)
                            onUpdateWorkHours(nextH, settings.workStartMinute, settings.workEndHour, settings.workEndMinute)
                        },
                        onIncrease = {
                            val nextH = (settings.workStartHour + 1).coerceIn(5, 13)
                            onUpdateWorkHours(nextH, settings.workStartMinute, settings.workEndHour, settings.workEndMinute)
                        }
                    )

                    HourStepperRow(
                        label = "نهاية العمل",
                        hour = settings.workEndHour,
                        minute = settings.workEndMinute,
                        onDecrease = {
                            val nextH = (settings.workEndHour - 1).coerceIn(13, 21)
                            onUpdateWorkHours(settings.workStartHour, settings.workStartMinute, nextH, settings.workEndMinute)
                        },
                        onIncrease = {
                            val nextH = (settings.workEndHour + 1).coerceIn(13, 21)
                            onUpdateWorkHours(settings.workStartHour, settings.workStartMinute, nextH, settings.workEndMinute)
                        }
                    )

                    Text(
                        text = "أيام الراحة الأسبوعية:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val weekDays = listOf(
                        Calendar.MONDAY to "الإثنين",
                        Calendar.TUESDAY to "الثلاثاء",
                        Calendar.WEDNESDAY to "الأربعاء",
                        Calendar.THURSDAY to "الخميس",
                        Calendar.FRIDAY to "الجمعة",
                        Calendar.SATURDAY to "السبت",
                        Calendar.SUNDAY to "الأحد"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekDays.forEach { (dayInt, dayLabel) ->
                            FilterChip(
                                selected = settings.restDays.contains(dayInt),
                                onClick = { onToggleRestDay(dayInt) },
                                label = { Text(dayLabel) },
                                modifier = Modifier.testTag("rest_day_chip_$dayInt")
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Quiet Notifications
        stickyHeader {
            SettingsStickyHeader(
                icon = Icons.Outlined.NotificationsActive,
                title = "٣. التنبيهات الهادئة"
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 640.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingSwitchRow(
                        title = "تفعيل التنبيهات الهادئة",
                        subtitle = "إشعارات صامتة ولطيفة دون إزعاج",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onUpdateNotifications(true, null, null, null, null)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onUpdateNotifications(wantEnable, null, null, null, null)
                            }
                        },
                        testTag = "notifications_master_switch"
                    )

                    SettingSwitchRow(
                        title = "إيقاف التذكيرات الأخرى أثناء العمل",
                        subtitle = "كتم تنبيهات الصباح والمساء إن صادفت ساعات العمل (ولا يكتم الصلاة)",
                        checked = settings.muteDuringWork,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = { onUpdateNotifications(null, it, null, null, null) },
                        testTag = "mute_during_work_switch"
                    )

                    SettingSwitchRow(
                        title = "تذكير الصباح والنية (6:45)",
                        subtitle = "أذكار الصباح واستحضار النية قبل العمل",
                        checked = settings.morningReminderEnabled,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = { onUpdateNotifications(null, null, it, null, null) },
                        testTag = "morning_reminder_switch"
                    )

                    SettingSwitchRow(
                        title = "تنبيه الظهر والعصر",
                        subtitle = "يتجدد يوميًا تلقائيًا حسب توقيت مدينتك حتى أثناء ساعات الدوام",
                        checked = settings.prayerReminderEnabled,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = { onUpdateNotifications(null, null, null, it, null) },
                        testTag = "prayer_reminder_switch"
                    )

                    SettingSwitchRow(
                        title = "تذكير المحاسبة المسائية (21:15)",
                        subtitle = "خمس دقائق للمحاسبة وأذكار النوم",
                        checked = settings.eveningMuhasabahEnabled,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = { onUpdateNotifications(null, null, null, null, it) },
                        testTag = "evening_reminder_switch"
                    )
                }
            }
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text("اختر ولايتك في تونس") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(PrayerTimesCalculator.tunisiaCities, key = { it.id }) { city ->
                        val selected = !settings.useDeviceLocation && settings.cityId == city.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city.id)
                                    showCityPicker = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectCity(city.id)
                                    showCityPicker = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = city.arabicName,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun SettingsStickyHeader(
    icon: ImageVector,
    title: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HourStepperRow(
    label: String,
    hour: Int,
    minute: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease) {
                Icon(Icons.Outlined.Remove, contentDescription = "إنقاص ساعة")
            }
            Text(
                text = PrayerTimesCalculator.formatMinutes(hour * 60 + minute),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(onClick = onIncrease) {
                Icon(Icons.Outlined.Add, contentDescription = "زيادة ساعة")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (enabled) 1f else 0.5f
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

private fun readCoarseLocation(context: Context): Pair<Double, Double>? {
    val hasPerm = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasPerm) return null

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    for (provider in providers) {
        @Suppress("MissingPermission")
        val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        if (loc != null) {
            return loc.latitude to loc.longitude
        }
    }
    return null
}
