package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AnatomyCatalog
import com.example.data.local.BodyBuddyDatabase
import com.example.data.local.BodyBuddyRepository
import com.example.ui.screens.ChallengeLabScreen
import com.example.ui.screens.ExplorerScreen
import com.example.ui.screens.StudyGuideScreen
import com.example.ui.theme.BodyBuddyTheme
import com.example.ui.viewmodel.BodyBuddyViewModel

enum class BodyBuddyTab(
  val title: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  EXPLORER("Explorer", Icons.Filled.AccessibilityNew, Icons.Outlined.AccessibilityNew),
  STUDY_GUIDE("Study Guide", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
  CHALLENGE_LAB("Lab", Icons.Filled.Science, Icons.Outlined.Science),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BodyBuddyTheme {
        BodyBuddyApp()
      }
    }
  }
}

@Composable
fun BodyBuddyApp() {
  val context = LocalContext.current
  val repository = remember {
    BodyBuddyRepository(BodyBuddyDatabase.getInstance(context).progressDao())
  }
  val viewModel: BodyBuddyViewModel = viewModel(
    factory = BodyBuddyViewModel.Factory(repository),
  )

  val explorerState by viewModel.explorerState.collectAsStateWithLifecycle()
  val studyGuideState by viewModel.studyGuideState.collectAsStateWithLifecycle()
  val challengeLabState by viewModel.challengeLabState.collectAsStateWithLifecycle()

  var activeTab by rememberSaveable { mutableStateOf(BodyBuddyTab.EXPLORER) }

  BackHandler(enabled = activeTab != BodyBuddyTab.EXPLORER) {
    activeTab = BodyBuddyTab.EXPLORER
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 680.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar {
            BodyBuddyTab.entries.forEach { tab ->
              val selected = tab == activeTab
              NavigationBarItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.title,
                  )
                },
                label = { Text(tab.title) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavigationRail) {
          NavigationRail {
            BodyBuddyTab.entries.forEach { tab ->
              val selected = tab == activeTab
              NavigationRailItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.title,
                  )
                },
                label = { Text(tab.title) },
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
              )
            }
          }
        }

        when (activeTab) {
          BodyBuddyTab.EXPLORER -> {
            ExplorerScreen(
              state = explorerState,
              onToggleLayer = viewModel::toggleLayer,
              onSetPreset = viewModel::setLayerPreset,
              onSelectOrgan = viewModel::selectOrgan,
              onOpenSystemInGuide = { systemId ->
                val system = AnatomyCatalog.systemById(systemId)
                viewModel.openSystemDetail(system)
                activeTab = BodyBuddyTab.STUDY_GUIDE
              },
              modifier = Modifier.fillMaxSize(),
            )
          }
          BodyBuddyTab.STUDY_GUIDE -> {
            StudyGuideScreen(
              state = studyGuideState,
              onSearchQueryChange = viewModel::updateSearchQuery,
              onSelectCategory = viewModel::selectCategoryFilter,
              onSelectMasteryFilter = viewModel::selectMasteryFilter,
              onOpenSystem = viewModel::openSystemDetail,
              onCloseSystem = viewModel::closeSystemDetail,
              onToggleCheckpoint = viewModel::toggleCheckpoint,
              onSetMastered = viewModel::setSystemMastered,
              onLaunchLab = { activeTab = BodyBuddyTab.CHALLENGE_LAB },
              modifier = Modifier.fillMaxSize(),
            )
          }
          BodyBuddyTab.CHALLENGE_LAB -> {
            ChallengeLabScreen(
              state = challengeLabState,
              onSelectDifficulty = viewModel::selectDifficulty,
              onSubmitClassification = viewModel::submitClassification,
              onNextQuestion = viewModel::advanceToNextQuestion,
              onRestartRound = viewModel::restartRound,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }
  }
}
