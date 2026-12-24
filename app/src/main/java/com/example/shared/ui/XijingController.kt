package com.example.shared.ui

import com.example.shared.engine.BreathingEngine
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.BreathMode
import com.example.shared.model.BreathPhase
import com.example.shared.model.BreathPresets
import com.example.shared.model.BreathSessionState
import com.example.shared.model.SessionRecord
import com.example.shared.model.ShareCardData
import com.example.shared.model.SoundscapeType
import com.example.shared.model.StringsCatalog
import com.example.shared.model.VisualPalette
import com.example.shared.platform.PlatformServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class XijingTab {
  PRACTICE,
  MODES,
  INSIGHTS,
}

/**
 * Pure Kotlin application controller coordinating the BreathingEngine,
 * platform services, preferences, and local session history.
 */
class XijingController(
  private val scope: CoroutineScope,
  private val services: PlatformServices,
) {
  private val _preferences = MutableStateFlow(services.preferencesStorage.load())
  val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

  private val _activeTab = MutableStateFlow(XijingTab.PRACTICE)
  val activeTab: StateFlow<XijingTab> = _activeTab.asStateFlow()

  private val _showSettings = MutableStateFlow(false)
  val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

  val sessions: StateFlow<List<SessionRecord>> =
    services.sessionRepository.sessions.stateIn(
      scope = scope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _lastSessionIsNewBest = MutableStateFlow(false)
  val lastSessionIsNewBest: StateFlow<Boolean> = _lastSessionIsNewBest.asStateFlow()

  val engine: BreathingEngine =
    BreathingEngine(
      scope = scope,
      onPhaseTransition = { phase, levelIndex, levelCount, isLevelUp ->
        if (phase != BreathPhase.IDLE && phase != BreathPhase.COMPLETE) {
          services.soundEngine.playPhaseChime(phase, levelIndex, levelCount)
          services.hapticEngine.onPhaseShift(phase, isLevelUp)
        }
      },
      onBreathTick = { phase, orbProgress, active ->
        services.soundEngine.updateBreathState(phase, orbProgress, active)
      },
      onSessionFinished = { finished ->
        val prevBest =
          sessions.value
            .filter { it.modeId == finished.mode.id }
            .maxOfOrNull { it.reachedLevel } ?: 0
        val reached =
          finished.highestReachedLevel.coerceAtLeast(1).coerceAtMost(finished.mode.levelCount)
        _lastSessionIsNewBest.value = reached > prevBest && finished.totalElapsedSeconds >= 1.5f
        services.soundEngine.stop()
        services.soundEngine.playCompletionChord()
        services.hapticEngine.onLevelComplete()
        services.screenAwakeController.setKeepScreenOn(false)
        persistSession(finished)
      },
    )

  val sessionState: StateFlow<BreathSessionState> = engine.state

  fun navigateTo(tab: XijingTab) {
    if (_activeTab.value != tab) {
      services.hapticEngine.onTapTick()
      _activeTab.value = tab
    }
  }

  fun openSettings() {
    services.hapticEngine.onTapTick()
    _showSettings.value = true
  }

  fun closeSettings() {
    _showSettings.value = false
  }

  fun startOrToggleSession() {
    val s = sessionState.value
    val p = _preferences.value
    services.hapticEngine.onTapTick()
    if (!s.isRunning) {
      services.soundEngine.startSession(p.soundscape, p.chimeEnabled)
      services.screenAwakeController.setKeepScreenOn(p.keepScreenOn)
      engine.start()
    } else {
      engine.togglePause()
      val pausedNow = sessionState.value.isPaused
      services.screenAwakeController.setKeepScreenOn(!pausedNow && p.keepScreenOn)
    }
  }

  fun stopAndLogLevel() {
    services.hapticEngine.onTapTick()
    engine.stopAndLogCurrentLevel()
  }

  fun resetSession() {
    services.hapticEngine.onTapTick()
    services.soundEngine.stop()
    services.screenAwakeController.setKeepScreenOn(false)
    engine.reset()
  }

  fun retrySession() {
    engine.dismissResultDialog()
    resetSession()
    startOrToggleSession()
  }

  fun dismissResult() {
    engine.dismissResultDialog()
  }

  fun selectMode(mode: BreathMode, navigateAndStart: Boolean = false) {
    services.hapticEngine.onTapTick()
    services.soundEngine.stop()
    services.screenAwakeController.setKeepScreenOn(false)
    engine.selectMode(mode, autoStart = false)
    if (navigateAndStart) {
      _activeTab.value = XijingTab.PRACTICE
      startOrToggleSession()
    } else {
      _activeTab.value = XijingTab.PRACTICE
    }
  }

  fun applyCustomMode(
    levels: Int,
    inhale: Float,
    hold: Float,
    exhale: Float,
    progressive: Boolean,
  ) {
    updatePreferences {
      it.copy(
        customLevels = levels.coerceIn(2, 5),
        customInhale = inhale.coerceIn(2f, 12f),
        customHold = hold.coerceIn(0f, 10f),
        customExhale = exhale.coerceIn(2f, 14f),
        customProgressive = progressive,
      )
    }
    val custom = BreathPresets.buildCustomMode(levels, inhale, hold, exhale, progressive)
    selectMode(custom, navigateAndStart = true)
  }

  fun setPalette(palette: VisualPalette) {
    services.hapticEngine.onTapTick()
    updatePreferences { it.copy(palette = palette) }
  }

  fun setSoundscape(soundscape: SoundscapeType) {
    services.hapticEngine.onTapTick()
    updatePreferences { it.copy(soundscape = soundscape) }
    services.soundEngine.updateSoundscape(soundscape, _preferences.value.chimeEnabled)
  }

  fun cycleSoundscape() {
    val next =
      when (_preferences.value.soundscape) {
        SoundscapeType.SINGING_BOWL -> SoundscapeType.OCEAN_BREEZE
        SoundscapeType.OCEAN_BREEZE -> SoundscapeType.GENTLE_RAIN
        SoundscapeType.GENTLE_RAIN -> SoundscapeType.FOREST_WIND
        SoundscapeType.FOREST_WIND -> SoundscapeType.SILENT
        SoundscapeType.SILENT -> SoundscapeType.SINGING_BOWL
      }
    setSoundscape(next)
  }

  fun setHapticsEnabled(enabled: Boolean) {
    updatePreferences { it.copy(hapticsEnabled = enabled) }
    if (enabled) services.hapticEngine.onTapTick()
  }

  fun setChimeEnabled(enabled: Boolean) {
    services.hapticEngine.onTapTick()
    updatePreferences { it.copy(chimeEnabled = enabled) }
    services.soundEngine.updateSoundscape(_preferences.value.soundscape, enabled)
  }

  fun setKeepScreenOn(enabled: Boolean) {
    services.hapticEngine.onTapTick()
    updatePreferences { it.copy(keepScreenOn = enabled) }
    if (sessionState.value.isRunning && !sessionState.value.isPaused) {
      services.screenAwakeController.setKeepScreenOn(enabled)
    }
  }

  fun setLanguage(language: AppLanguage) {
    services.hapticEngine.onTapTick()
    updatePreferences { it.copy(language = language) }
  }

  fun shareLastResult() {
    val s = sessionState.value
    val p = _preferences.value
    val strings = StringsCatalog.forLanguage(p.language)
    val reached = s.highestReachedLevel.coerceAtLeast(1).coerceAtMost(s.mode.levelCount)
    val card =
      buildShareCard(
        modeTitle = s.mode.title(p.language),
        reached = reached,
        maxLevel = s.mode.levelCount,
        totalSeconds = s.totalElapsedSeconds,
        longestInhaleSeconds = s.longestInhaleSeconds,
        timestampMillis = services.clockProvider.nowMillis(),
        isNewBest = _lastSessionIsNewBest.value,
        prefs = p,
        strings = strings,
      )
    services.shareHelper.shareScoreCard(card)
  }

  fun shareSessionCard(record: SessionRecord) {
    services.hapticEngine.onTapTick()
    val p = _preferences.value
    val strings = StringsCatalog.forLanguage(p.language)
    val bestForMode =
      sessions.value
        .filter { it.modeId == record.modeId }
        .maxOfOrNull { it.reachedLevel } ?: record.reachedLevel
    val card =
      buildShareCard(
        modeTitle = if (p.language == AppLanguage.ZH) record.modeTitleZh else record.modeTitleEn,
        reached = record.reachedLevel.coerceAtLeast(1).coerceAtMost(record.maxLevel),
        maxLevel = record.maxLevel,
        totalSeconds = record.totalSeconds,
        longestInhaleSeconds = record.longestInhaleSeconds,
        timestampMillis = record.timestampMillis,
        isNewBest = record.reachedLevel >= bestForMode && record.completedAll,
        prefs = p,
        strings = strings,
      )
    services.shareHelper.shareScoreCard(card)
  }

  private fun buildShareCard(
    modeTitle: String,
    reached: Int,
    maxLevel: Int,
    totalSeconds: Float,
    longestInhaleSeconds: Float,
    timestampMillis: Long,
    isNewBest: Boolean,
    prefs: AppPreferences,
    strings: com.example.shared.model.LocalizedStrings,
  ): ShareCardData {
    val allLabels = (1..maxLevel.coerceIn(2, 5)).map { strings.levelLabel(it) }
    val dateStr = formatDateUtc(timestampMillis)
    val fallback =
      strings.shareMessage(modeTitle, reached, maxLevel, totalSeconds.toInt())
    return ShareCardData(
      brandTitle = strings.appName,
      modeTitle = modeTitle,
      headlineText = strings.cardHeadline(reached),
      percentileText = strings.percentileMessage(reached, maxLevel),
      reachedLevel = reached,
      maxLevel = maxLevel,
      levelLabel = strings.levelLabel(reached),
      allLevelLabels = allLabels,
      totalSecondsText = "${totalSeconds.toInt()}s",
      longestInhaleText = "${longestInhaleSeconds.toInt()}s",
      peakLevelTitle = strings.resultPeakLevel,
      totalTimeTitle = strings.resultTotalTime,
      longestInhaleTitle = strings.resultLongestInhale,
      footerTagline = strings.cardFooter,
      dateText = dateStr,
      newBestBadge = if (isNewBest) strings.newBestLabel else null,
      palette = prefs.palette,
      shareSheetTitle = strings.btnShareCard,
      fallbackShareBody = fallback,
    )
  }

  /** Pure Kotlin civil date formatter (Howard Hinnant algorithm) — zero platform imports. */
  private fun formatDateUtc(epochMillis: Long): String {
    val days = (epochMillis / 86_400_000L) + 719_468L
    val era = (if (days >= 0) days else days - 146_096L) / 146_097L
    val doe = days - era * 146_097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146_096L) / 365L
    var year = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val day = doy - (153L * mp + 2L) / 5L + 1L
    val month = mp + if (mp < 10L) 3L else -9L
    if (month <= 2L) year += 1L
    val mStr = if (month < 10) "0$month" else "$month"
    val dStr = if (day < 10) "0$day" else "$day"
    return "$year.$mStr.$dStr"
  }

  fun deleteSession(id: Long) {
    services.hapticEngine.onTapTick()
    scope.launch { services.sessionRepository.deleteSession(id) }
  }

  private fun persistSession(finished: BreathSessionState) {
    if (finished.totalElapsedSeconds < 1.5f) return
    val reached = finished.highestReachedLevel.coerceAtLeast(1).coerceAtMost(finished.mode.levelCount)
    val record =
      SessionRecord(
        modeId = finished.mode.id,
        modeTitleZh = finished.mode.titleZh,
        modeTitleEn = finished.mode.titleEn,
        reachedLevel = reached,
        maxLevel = finished.mode.levelCount,
        totalSeconds = finished.totalElapsedSeconds,
        longestInhaleSeconds = finished.longestInhaleSeconds,
        completedAll = !finished.lastCompletedEarly && reached >= finished.mode.levelCount,
        timestampMillis = services.clockProvider.nowMillis(),
      )
    scope.launch { services.sessionRepository.recordSession(record) }
  }

  private fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
    _preferences.update { prev ->
      val updated = transform(prev)
      services.preferencesStorage.save(updated)
      updated
    }
  }
}
