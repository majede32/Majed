package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthenticContentRepository
import com.example.ui.YawmiViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = YawmiApplication::class)
class YawmiViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: YawmiViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val app = ApplicationProvider.getApplicationContext<YawmiApplication>()
        app.deleteDatabase("yawmi_maa_allah.db")
        viewModel = YawmiViewModel(app)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun dhikrIncrementAndResetTrackCountsWithinTarget() = runBlocking {
        withTimeout(10_000L) {
            viewModel.incrementDhikr("m_hasbi_allah", target = 2)
            viewModel.incrementDhikr("m_hasbi_allah", target = 2)
            viewModel.incrementDhikr("m_hasbi_allah", target = 2)

            val incremented = viewModel.uiState.first {
                it.dhikrTapCounts["m_hasbi_allah"] == 2
            }
            assertEquals(2, incremented.dhikrTapCounts["m_hasbi_allah"])

            viewModel.resetDhikr("m_hasbi_allah")
            val reset = viewModel.uiState.first {
                it.dhikrTapCounts["m_hasbi_allah"] == 0
            }
            assertEquals(0, reset.dhikrTapCounts["m_hasbi_allah"])
        }
    }

    @Test
    fun cycleTodayPauseRotatesThroughAuthenticPauses() = runBlocking {
        withTimeout(10_000L) {
            val initial = viewModel.uiState.first { it.todayPause.id.isNotBlank() }
            val firstId = initial.todayPause.id

            viewModel.cycleTodayPause()

            val rotated = viewModel.uiState.first { it.todayPause.id != firstId }
            assertNotEquals(firstId, rotated.todayPause.id)
            assertTrue(AuthenticContentRepository.authenticPauses.any { it.id == rotated.todayPause.id })
        }
    }

    @Test
    fun togglingCoreItemAndSavingMuhasabahUpdatesUiState() = runBlocking {
        withTimeout(10_000L) {
            viewModel.toggleProgramItem("morning_adhkar")
            viewModel.saveMuhasabah(
                goodMoment = "أديت الصلاة في وقتها",
                improveMoment = "تقليل التشتت",
                sincereWorkChecked = true,
                noInjusticeChecked = true,
                istighfarCount = 7
            )

            val updated = viewModel.uiState.first {
                it.completedIds.contains("morning_adhkar") &&
                    it.completedIds.contains("nightly_muhasabah") &&
                    it.todayProgress?.istighfarCount == 7
            }
            assertEquals(2, updated.coreCompletedCount)
            assertEquals(7, updated.todayProgress?.istighfarCount)
        }
    }

    @Test
    fun adhkarFocusModeTogglesAndClearsOnTabSwitch() = runBlocking {
        withTimeout(10_000L) {
            viewModel.setAdhkarFocusMode(true, "m_hasbi_allah")
            val focused = viewModel.uiState.first {
                it.isAdhkarFocusMode && it.focusedDhikrId == "m_hasbi_allah"
            }
            assertTrue(focused.isAdhkarFocusMode)
            assertEquals("m_hasbi_allah", focused.focusedDhikrId)

            viewModel.setLibraryTab(1)
            val exitedOnTabSwitch = viewModel.uiState.first {
                it.selectedLibraryTab == 1 && !it.isAdhkarFocusMode
            }
            assertEquals(false, exitedOnTabSwitch.isAdhkarFocusMode)
        }
    }
}
