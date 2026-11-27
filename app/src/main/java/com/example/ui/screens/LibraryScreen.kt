package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.DhikrCategory
import com.example.domain.WisdomTopic
import com.example.ui.YawmiUiState
import com.example.ui.screens.library.AdhkarTabContent
import com.example.ui.screens.library.QuranSunnahTabContent
import com.example.ui.screens.library.ScholarsTabContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: YawmiUiState,
    onSelectTab: (Int) -> Unit,
    onSelectDhikrCategory: (DhikrCategory) -> Unit,
    onSelectWisdomTopic: (WisdomTopic) -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetDhikr: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabTitles = listOf("الأذكار", "منهج العلماء", "القرآن والسنّة")

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PrimaryTabRow(
            selectedTabIndex = state.selectedLibraryTab.coerceIn(0, 2),
            modifier = Modifier.widthIn(max = 640.dp)
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = state.selectedLibraryTab == index,
                    onClick = { onSelectTab(index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("library_tab_$index")
                )
            }
        }

        when (state.selectedLibraryTab) {
            0 -> AdhkarTabContent(
                selectedCategory = state.selectedDhikrCategory,
                tapCounts = state.dhikrTapCounts,
                onSelectCategory = onSelectDhikrCategory,
                onIncrement = onIncrementDhikr,
                onReset = onResetDhikr
            )
            1 -> ScholarsTabContent()
            else -> QuranSunnahTabContent(
                selectedTopic = state.selectedWisdomTopic,
                onSelectTopic = onSelectWisdomTopic
            )
        }
    }
}
