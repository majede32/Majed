package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.YawmiApplication
import com.example.data.AuthenticContentRepository
import com.example.data.local.DailyProgressEntity
import com.example.domain.AuthenticPause
import com.example.domain.DailyPrayerTimes
import com.example.domain.DayPhase
import com.example.domain.DhikrCategory
import com.example.domain.NextPrayerInfo
import com.example.domain.PrayerTimesCalculator
import com.example.domain.ProgramItem
import com.example.domain.UserSettings
import com.example.domain.WisdomTopic
import com.example.notifications.QuietReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class YawmiUiState(
    val gregorianDate: String = "",
    val hijriDate: String = "",
    val settings: UserSettings = UserSettings(),
    val prayerTimes: DailyPrayerTimes = PrayerTimesCalculator.calculateForCalendar(
        Calendar.getInstance(), 36.8065, 10.1815, "تونس العاصمة"
    ),
    val nextPrayer: NextPrayerInfo = NextPrayerInfo(
        com.example.domain.PrayerName.DHUHR, "12:20", 45, false
    ),
    val currentPhase: DayPhase = DayPhase.BEFORE_WORK,
    val isRestDayToday: Boolean = false,
    val completedIds: Set<String> = emptySet(),
    val coreItems: List<ProgramItem> = emptyList(),
    val coreCompletedCount: Int = 0,
    val dailyGoalText: String = "",
    val todayPause: AuthenticPause = AuthenticContentRepository.authenticPauses.first(),
    val activeDaysLast7: Int = 0,
    val recentEntries: List<DailyProgressEntity> = emptyList(),
    val todayProgress: DailyProgressEntity? = null,
    val selectedLibraryTab: Int = 0,
    val selectedDhikrCategory: DhikrCategory = DhikrCategory.MORNING,
    val selectedWisdomTopic: WisdomTopic = WisdomTopic.ALL,
    val dhikrTapCounts: Map<String, Int> = emptyMap(),
    val isAdhkarFocusMode: Boolean = false,
    val focusedDhikrId: String? = null,
    val feedbackMessage: String? = null
)

class YawmiViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as YawmiApplication
    private val repository = app.repository

    private val tickerFlow = kotlinx.coroutines.flow.flow {
        emit(System.currentTimeMillis())
        while (true) {
            delay(30_000L)
            emit(System.currentTimeMillis())
        }
    }
    private val pauseOffsetFlow = MutableStateFlow(0)
    private val libraryTabFlow = MutableStateFlow(0)
    private val dhikrCategoryFlow = MutableStateFlow(DhikrCategory.MORNING)
    private val wisdomTopicFlow = MutableStateFlow(WisdomTopic.ALL)
    private val dhikrTapCountsFlow = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val adhkarFocusModeFlow = MutableStateFlow(false)
    private val focusedDhikrIdFlow = MutableStateFlow<String?>(null)
    private val feedbackFlow = MutableStateFlow<String?>(null)

    private data class UiMeta(
        val tick: Long,
        val pauseOffset: Int,
        val libTab: Int,
        val dhikrCat: DhikrCategory,
        val wisdomTopic: WisdomTopic,
        val tapCounts: Map<String, Int>,
        val isFocusMode: Boolean,
        val focusedDhikrId: String?,
        val feedback: String?
    )

    private val uiMetaFlow = combine(
        tickerFlow,
        pauseOffsetFlow,
        libraryTabFlow,
        dhikrCategoryFlow,
        wisdomTopicFlow,
        dhikrTapCountsFlow,
        adhkarFocusModeFlow,
        focusedDhikrIdFlow,
        feedbackFlow
    ) { values ->
        UiMeta(
            tick = values[0] as Long,
            pauseOffset = values[1] as Int,
            libTab = values[2] as Int,
            dhikrCat = values[3] as DhikrCategory,
            wisdomTopic = values[4] as WisdomTopic,
            tapCounts = @Suppress("UNCHECKED_CAST") (values[5] as Map<String, Int>),
            isFocusMode = values[6] as Boolean,
            focusedDhikrId = values[7] as String?,
            feedback = values[8] as String?
        )
    }

    val uiState: StateFlow<YawmiUiState> = combine(
        repository.settingsFlow,
        repository.observeTodayProgress(),
        repository.observeRecentDays(),
        uiMetaFlow
    ) { settings, todayEntity, recentDays, meta ->
        val cal = Calendar.getInstance()
        val prayerTimes = repository.calculateTodayPrayers(settings)
        val currentMinuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val nextPrayer = PrayerTimesCalculator.getNextPrayer(prayerTimes, currentMinuteOfDay)

        val workStartMin = settings.workStartHour * 60 + settings.workStartMinute
        val workEndMin = settings.workEndHour * 60 + settings.workEndMinute
        val currentPhase = when {
            currentMinuteOfDay < workStartMin -> DayPhase.BEFORE_WORK
            currentMinuteOfDay <= workEndMin -> DayPhase.DURING_WORK
            currentMinuteOfDay < 21 * 60 -> DayPhase.AFTER_WORK
            else -> DayPhase.BEFORE_SLEEP
        }

        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val isRestDay = todayEntity?.isRestDayOverride ?: settings.restDays.contains(dayOfWeek)

        val completedIds = todayEntity?.completedSet() ?: emptySet()
        val coreItems = AuthenticContentRepository.programItems.filter { it.isCoreFive }
        val coreCompletedCount = coreItems.count { completedIds.contains(it.id) }

        val pauses = AuthenticContentRepository.authenticPauses
        val dayIndex = (cal.get(Calendar.DAY_OF_YEAR) - 1 + meta.pauseOffset).mod(pauses.size)
        val todayPause = pauses[dayIndex]

        val activeDays = recentDays.take(7).count {
            it.completedSet().isNotEmpty() || it.goodMomentText.isNotBlank() || it.istighfarCount > 0
        }

        YawmiUiState(
            gregorianDate = PrayerTimesCalculator.formatGregorianArabic(cal),
            hijriDate = PrayerTimesCalculator.formatHijriArabic(cal),
            settings = settings,
            prayerTimes = prayerTimes,
            nextPrayer = nextPrayer,
            currentPhase = currentPhase,
            isRestDayToday = isRestDay,
            completedIds = completedIds,
            coreItems = coreItems,
            coreCompletedCount = coreCompletedCount,
            dailyGoalText = todayEntity?.dailyGoalText ?: "",
            todayPause = todayPause,
            activeDaysLast7 = activeDays,
            recentEntries = recentDays,
            todayProgress = todayEntity,
            selectedLibraryTab = meta.libTab,
            selectedDhikrCategory = meta.dhikrCat,
            selectedWisdomTopic = meta.wisdomTopic,
            dhikrTapCounts = meta.tapCounts,
            isAdhkarFocusMode = meta.isFocusMode,
            focusedDhikrId = meta.focusedDhikrId,
            feedbackMessage = meta.feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = YawmiUiState()
    )

    fun toggleProgramItem(itemId: String) {
        viewModelScope.launch {
            repository.toggleProgramItem(itemId)
        }
    }

    fun saveDailyGoal(goalText: String) {
        viewModelScope.launch {
            repository.saveDailyGoal(goalText)
            feedbackFlow.value = "تم حفظ هدفك الواحد لليوم"
        }
    }

    fun toggleTodayRestDay(isRestDay: Boolean) {
        viewModelScope.launch {
            repository.setTodayRestDayOverride(isRestDay)
        }
    }

    fun cycleTodayPause() {
        pauseOffsetFlow.value += 1
    }

    fun setLibraryTab(tabIndex: Int) {
        libraryTabFlow.value = tabIndex
        if (tabIndex != 0 && adhkarFocusModeFlow.value) {
            adhkarFocusModeFlow.value = false
        }
    }

    fun selectDhikrCategory(category: DhikrCategory) {
        dhikrCategoryFlow.value = category
        focusedDhikrIdFlow.value = null
    }

    fun setAdhkarFocusMode(enabled: Boolean, dhikrId: String? = null) {
        adhkarFocusModeFlow.value = enabled
        focusedDhikrIdFlow.value = if (enabled) dhikrId ?: focusedDhikrIdFlow.value else null
    }

    fun selectWisdomTopic(topic: WisdomTopic) {
        wisdomTopicFlow.value = topic
    }

    fun incrementDhikr(dhikrId: String, target: Int) {
        val currentMap = dhikrTapCountsFlow.value.toMutableMap()
        val curr = currentMap[dhikrId] ?: 0
        if (curr < target) {
            currentMap[dhikrId] = curr + 1
            dhikrTapCountsFlow.value = currentMap
        }
    }

    fun resetDhikr(dhikrId: String) {
        val currentMap = dhikrTapCountsFlow.value.toMutableMap()
        currentMap[dhikrId] = 0
        dhikrTapCountsFlow.value = currentMap
    }

    fun saveMuhasabah(
        goodMoment: String,
        improveMoment: String,
        sincereWorkChecked: Boolean,
        noInjusticeChecked: Boolean,
        istighfarCount: Int
    ) {
        viewModelScope.launch {
            repository.saveMuhasabah(
                goodMoment = goodMoment,
                improveMoment = improveMoment,
                sincereWorkChecked = sincereWorkChecked,
                noInjusticeChecked = noInjusticeChecked,
                istighfarCount = istighfarCount
            )
            feedbackFlow.value = "تقبّل الله منك، طاب نومك وطمأنينتك"
        }
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            repository.selectCity(cityId)
            rescheduleFromCurrent()
            feedbackFlow.value = "تم تحديث المدينة وضبط أوقات الصلاة"
        }
    }

    fun setDeviceCoordinates(lat: Double, lon: Double, label: String) {
        viewModelScope.launch {
            repository.setDeviceCoordinates(lat, lon, label)
            rescheduleFromCurrent()
            feedbackFlow.value = "تم ضبط المواقيت حسب موقعك الحالي"
        }
    }

    fun updateWorkHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        viewModelScope.launch {
            repository.updateWorkHours(startHour, startMinute, endHour, endMinute)
            rescheduleFromCurrent()
        }
    }

    fun toggleRestDay(dayOfWeek: Int) {
        viewModelScope.launch {
            repository.toggleRestDay(dayOfWeek)
        }
    }

    fun updateNotificationSettings(
        notificationsEnabled: Boolean? = null,
        muteDuringWork: Boolean? = null,
        morningReminder: Boolean? = null,
        prayerReminder: Boolean? = null,
        eveningMuhasabah: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updateNotificationSettings(
                notificationsEnabled, muteDuringWork, morningReminder, prayerReminder, eveningMuhasabah
            )
            rescheduleFromCurrent()
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }

    private fun rescheduleFromCurrent() {
        val current = uiState.value
        QuietReminderScheduler.rescheduleReminders(
            context = app,
            settings = current.settings,
            prayerTimes = current.prayerTimes
        )
    }
}
