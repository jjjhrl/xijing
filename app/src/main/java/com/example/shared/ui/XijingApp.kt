package com.example.shared.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shared.model.StringsCatalog
import com.example.shared.ui.components.AtmosphericBackground
import com.example.shared.ui.components.CompletionResultDialog
import com.example.shared.ui.components.SettingsBottomSheet
import com.example.shared.ui.screens.InsightsScreen
import com.example.shared.ui.screens.ModesScreen
import com.example.shared.ui.screens.PracticeScreen

private data class NavDestination(
  val tab: XijingTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

/**
 * Root Compose Multiplatform application composable.
 * Adapts smoothly between NavigationBar (Compact) and NavigationRail (Medium/Expanded).
 */
@Composable
fun XijingApp(
  controller: XijingController,
  nowMillisProvider: () -> Long,
  emptyStateIllustration: @Composable (Modifier) -> Unit,
  modifier: Modifier = Modifier,
) {
  val session by controller.sessionState.collectAsStateWithLifecycle()
  val preferences by controller.preferences.collectAsStateWithLifecycle()
  val activeTab by controller.activeTab.collectAsStateWithLifecycle()
  val showSettings by controller.showSettings.collectAsStateWithLifecycle()
  val sessions by controller.sessions.collectAsStateWithLifecycle()
  val isNewBest by controller.lastSessionIsNewBest.collectAsStateWithLifecycle()
  val isZenFocus = activeTab == XijingTab.PRACTICE && session.isRunning && !session.isPaused

  val strings = StringsCatalog.forLanguage(preferences.language)
  val palette = preferences.palette

  val destinations =
    listOf(
      NavDestination(
        tab = XijingTab.PRACTICE,
        label = strings.navPractice,
        selectedIcon = Icons.Rounded.Spa,
        unselectedIcon = Icons.Outlined.Spa,
        tag = "nav_practice",
      ),
      NavDestination(
        tab = XijingTab.MODES,
        label = strings.navModes,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        tag = "nav_modes",
      ),
      NavDestination(
        tab = XijingTab.INSIGHTS,
        label = strings.navInsights,
        selectedIcon = Icons.Rounded.Insights,
        unselectedIcon = Icons.Outlined.Insights,
        tag = "nav_insights",
      ),
    )

  Box(modifier = modifier.fillMaxSize()) {
    // Full-bleed living atmospheric backdrop across edge-to-edge system bars
    AtmosphericBackground(
      palette = palette,
      orbProgress = session.orbProgress,
      isRunning = session.isRunning && activeTab == XijingTab.PRACTICE,
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 680.dp

      if (useRail) {
        Row(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
          AnimatedVisibility(
            visible = !isZenFocus,
            enter = fadeIn(tween(420)) + slideInHorizontally(tween(420)) { -it },
            exit = fadeOut(tween(420)) + slideOutHorizontally(tween(420)) { -it },
          ) {
            NavigationRail(
              containerColor = Color.Black.copy(alpha = 0.14f),
              contentColor = Color.White,
              modifier = Modifier.fillMaxHeight(),
            ) {
              destinations.forEach { dest ->
                val selected = dest.tab == activeTab
                NavigationRailItem(
                  selected = selected,
                  onClick = { controller.navigateTo(dest.tab) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label, style = MaterialTheme.typography.labelMedium) },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = Color(0xFF3E2A1E),
                      selectedTextColor = palette.orbColor,
                      indicatorColor = palette.orbColor,
                      unselectedIconColor = Color.White.copy(alpha = 0.78f),
                      unselectedTextColor = Color.White.copy(alpha = 0.78f),
                    ),
                  modifier = Modifier.testTag(dest.tag),
                )
              }
            }
          }
          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            ScreenHost(
              activeTab = activeTab,
              controller = controller,
              session = session,
              preferences = preferences,
              strings = strings,
              sessions = sessions,
              nowMillisProvider = nowMillisProvider,
              emptyStateIllustration = emptyStateIllustration,
            )
          }
        }
      } else {
        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          bottomBar = {
            AnimatedVisibility(
              visible = !isZenFocus,
              enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it },
              exit = fadeOut(tween(420)) + slideOutVertically(tween(420)) { it },
            ) {
              Surface(
                color = Color.Black.copy(alpha = 0.16f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
              ) {
                NavigationBar(
                  containerColor = Color.Transparent,
                  tonalElevation = 0.dp,
                  windowInsets = WindowInsets(0, 0, 0, 0),
                  modifier = Modifier.navigationBarsPadding(),
                ) {
                  destinations.forEach { dest ->
                    val selected = dest.tab == activeTab
                    NavigationBarItem(
                      selected = selected,
                      onClick = { controller.navigateTo(dest.tab) },
                      icon = {
                        Icon(
                          imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                          contentDescription = dest.label,
                        )
                      },
                      label = { Text(dest.label, style = MaterialTheme.typography.labelMedium) },
                      colors =
                        NavigationBarItemDefaults.colors(
                          selectedIconColor = Color(0xFF3E2A1E),
                          selectedTextColor = palette.orbColor,
                          indicatorColor = palette.orbColor,
                          unselectedIconColor = Color.White.copy(alpha = 0.78f),
                          unselectedTextColor = Color.White.copy(alpha = 0.78f),
                        ),
                      modifier = Modifier.testTag(dest.tag),
                    )
                  }
                }
              }
            }
          },
        ) { innerPadding ->
          Box(
            modifier =
              Modifier.fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
          ) {
            ScreenHost(
              activeTab = activeTab,
              controller = controller,
              session = session,
              preferences = preferences,
              strings = strings,
              sessions = sessions,
              nowMillisProvider = nowMillisProvider,
              emptyStateIllustration = emptyStateIllustration,
            )
          }
        }
      }
    }

    if (showSettings) {
      SettingsBottomSheet(
        preferences = preferences,
        strings = strings,
        onDismiss = controller::closeSettings,
        onPaletteChange = controller::setPalette,
        onSoundscapeChange = controller::setSoundscape,
        onHapticsChange = controller::setHapticsEnabled,
        onChimeChange = controller::setChimeEnabled,
        onKeepAwakeChange = controller::setKeepScreenOn,
        onLanguageChange = controller::setLanguage,
      )
    }

    if (session.showResultDialog) {
      CompletionResultDialog(
        session = session,
        isNewBest = isNewBest,
        palette = palette,
        strings = strings,
        onRetry = controller::retrySession,
        onShare = controller::shareLastResult,
        onDismiss = controller::dismissResult,
      )
    }
  }
}

@Composable
private fun ScreenHost(
  activeTab: XijingTab,
  controller: XijingController,
  session: com.example.shared.model.BreathSessionState,
  preferences: com.example.shared.model.AppPreferences,
  strings: com.example.shared.model.LocalizedStrings,
  sessions: List<com.example.shared.model.SessionRecord>,
  nowMillisProvider: () -> Long,
  emptyStateIllustration: @Composable (Modifier) -> Unit,
) {
  Crossfade(
    targetState = activeTab,
    animationSpec = tween(260),
    label = "tabCrossfade",
  ) { tab ->
    when (tab) {
      XijingTab.PRACTICE ->
        PracticeScreen(
          session = session,
          preferences = preferences,
          strings = strings,
          onStartOrToggle = controller::startOrToggleSession,
          onStopAndLog = controller::stopAndLogLevel,
          onReset = controller::resetSession,
          onCycleSoundscape = controller::cycleSoundscape,
          onOpenSettings = controller::openSettings,
          onOpenModes = { controller.navigateTo(XijingTab.MODES) },
        )

      XijingTab.MODES ->
        ModesScreen(
          activeModeId = session.mode.id,
          preferences = preferences,
          strings = strings,
          onSelectMode = { mode -> controller.selectMode(mode, navigateAndStart = false) },
          onApplyCustom = controller::applyCustomMode,
        )

      XijingTab.INSIGHTS ->
        InsightsScreen(
          sessions = sessions,
          preferences = preferences,
          strings = strings,
          nowMillis = nowMillisProvider(),
          emptyStateIllustration = emptyStateIllustration,
          onStartFirstChallenge = { controller.navigateTo(XijingTab.PRACTICE) },
          onShareSession = controller::shareSessionCard,
          onDeleteSession = controller::deleteSession,
        )
    }
  }
}
