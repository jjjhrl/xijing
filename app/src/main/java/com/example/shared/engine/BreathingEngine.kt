package com.example.shared.engine

import com.example.shared.model.BreathMode
import com.example.shared.model.BreathPhase
import com.example.shared.model.BreathPresets
import com.example.shared.model.BreathRound
import com.example.shared.model.BreathSessionState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pure Kotlin breathing engine driven by coroutines.
 * Zero Android dependencies — runs identically on Android, iOS, Desktop, and Web.
 */
class BreathingEngine(
  private val scope: CoroutineScope,
  private val onPhaseTransition: (phase: BreathPhase, levelIndex: Int, levelCount: Int, isLevelUp: Boolean) -> Unit = { _, _, _, _ -> },
  private val onBreathTick: (phase: BreathPhase, orbProgress: Float, active: Boolean) -> Unit = { _, _, _ -> },
  private val onSessionFinished: (BreathSessionState) -> Unit = {},
) {
  private val _state = MutableStateFlow(BreathSessionState(mode = BreathPresets.LEVEL_4_CHALLENGE))
  val state: StateFlow<BreathSessionState> = _state.asStateFlow()

  private var loopJob: Job? = null
  private var previousPhase: BreathPhase = BreathPhase.IDLE
  private var lastReportedLevel: Int = 0

  fun selectMode(mode: BreathMode, autoStart: Boolean = false) {
    stopLoop()
    previousPhase = BreathPhase.IDLE
    lastReportedLevel = 0
    _state.value = BreathSessionState(mode = mode)
    onBreathTick(BreathPhase.IDLE, 0f, false)
    if (autoStart) start()
  }

  fun start() {
    val current = _state.value
    if (current.isRunning && !current.isPaused) return
    if (current.isRunning && current.isPaused) {
      resume()
      return
    }
    previousPhase = BreathPhase.PREPARE
    lastReportedLevel = 0
    _state.value =
      current.copy(
        phase = BreathPhase.PREPARE,
        currentRoundIndex = 0,
        isRunning = true,
        isPaused = false,
        orbProgress = 0f,
        phaseProgress = 0f,
        phaseRemainingSeconds = PREPARE_SECONDS,
        phaseElapsedSeconds = 0f,
        totalElapsedSeconds = 0f,
        highestReachedLevel = 0,
        longestInhaleSeconds = 0f,
        lastCompletedEarly = false,
        showResultDialog = false,
      )
    onPhaseTransition(BreathPhase.PREPARE, 1, current.mode.levelCount, false)
    startLoop()
  }

  fun togglePause() {
    val current = _state.value
    if (!current.isRunning) return
    val nextPaused = !current.isPaused
    _state.update { it.copy(isPaused = nextPaused) }
    onBreathTick(current.phase, current.orbProgress, !nextPaused)
  }

  fun resume() {
    if (!_state.value.isRunning) return
    _state.update { it.copy(isPaused = false) }
    val s = _state.value
    onBreathTick(s.phase, s.orbProgress, true)
  }

  fun stopAndLogCurrentLevel() {
    val current = _state.value
    if (!current.isRunning) return
    stopLoop()
    val reached =
      max(
        current.highestReachedLevel,
        current.activeDisplayLevel.coerceAtLeast(1),
      ).coerceAtMost(current.mode.levelCount)
    val completed =
      current.copy(
        phase = BreathPhase.COMPLETE,
        isRunning = false,
        isPaused = false,
        highestReachedLevel = reached,
        lastCompletedEarly = reached < current.mode.levelCount,
        showResultDialog = true,
      )
    _state.value = completed
    onBreathTick(BreathPhase.COMPLETE, completed.orbProgress, false)
    onSessionFinished(completed)
  }

  fun reset() {
    stopLoop()
    previousPhase = BreathPhase.IDLE
    lastReportedLevel = 0
    _state.update {
      BreathSessionState(mode = it.mode)
    }
    onBreathTick(BreathPhase.IDLE, 0f, false)
  }

  fun dismissResultDialog() {
    _state.update { it.copy(showResultDialog = false) }
  }

  private fun stopLoop() {
    loopJob?.cancel()
    loopJob = null
  }

  private fun startLoop() {
    stopLoop()
    loopJob =
      scope.launch {
        while (true) {
          delay(TICK_MS)
          val snapshot = _state.value
          if (!snapshot.isRunning) break
          if (snapshot.isPaused) continue
          advanceBy(TICK_MS / 1000f)
        }
      }
  }

  private fun advanceBy(dt: Float) {
    val s = _state.value
    val round = s.currentRound
    val newTotal = s.totalElapsedSeconds + if (s.phase == BreathPhase.PREPARE) 0f else dt
    val newElapsed = s.phaseElapsedSeconds + dt
    val phaseDuration = durationOf(s.phase, round)

    if (newElapsed >= phaseDuration) {
      val next = nextPhaseAfter(s.phase, s.currentRoundIndex, round, s.mode)
      if (next.phase == BreathPhase.COMPLETE) {
        val finished =
          s.copy(
            phase = BreathPhase.COMPLETE,
            isRunning = false,
            isPaused = false,
            orbProgress = 0f,
            phaseProgress = 1f,
            phaseRemainingSeconds = 0f,
            phaseElapsedSeconds = phaseDuration,
            totalElapsedSeconds = newTotal,
            highestReachedLevel = s.mode.levelCount,
            lastCompletedEarly = false,
            showResultDialog = true,
          )
        _state.value = finished
        onBreathTick(BreathPhase.COMPLETE, 0f, false)
        onSessionFinished(finished)
        stopLoop()
        return
      }

      val isLevelUp =
        next.roundIndex > s.currentRoundIndex &&
          s.mode.isProgressive &&
          next.phase == BreathPhase.INHALE
      val nextRound = s.mode.rounds[next.roundIndex]
      val nextDuration = durationOf(next.phase, nextRound)
      val nextOrb =
        when (next.phase) {
          BreathPhase.INHALE, BreathPhase.HOLD_OUT, BreathPhase.PREPARE -> 0f
          BreathPhase.HOLD_IN, BreathPhase.EXHALE ->
            nextRound.targetTier.toFloat() / s.mode.levelCount.toFloat()
          else -> 0f
        }
      val newHighest =
        if (s.phase == BreathPhase.INHALE) {
          max(s.highestReachedLevel, round.targetTier)
        } else {
          s.highestReachedLevel
        }
      val newLongest =
        if (s.phase == BreathPhase.INHALE) {
          max(s.longestInhaleSeconds, round.inhaleSeconds)
        } else {
          s.longestInhaleSeconds
        }

      _state.value =
        s.copy(
          phase = next.phase,
          currentRoundIndex = next.roundIndex,
          orbProgress = nextOrb,
          phaseProgress = 0f,
          phaseElapsedSeconds = 0f,
          phaseRemainingSeconds = nextDuration,
          totalElapsedSeconds = newTotal,
          highestReachedLevel = newHighest,
          longestInhaleSeconds = newLongest,
        )
      previousPhase = next.phase
      lastReportedLevel = nextRound.targetTier
      onPhaseTransition(next.phase, nextRound.levelIndex, s.mode.levelCount, isLevelUp)
      onBreathTick(next.phase, nextOrb, true)
    } else {
      val progress = (newElapsed / phaseDuration).coerceIn(0f, 1f)
      val eased = sineEaseInOut(progress)
      val targetFraction = round.targetTier.toFloat() / s.mode.levelCount.toFloat()
      val orb =
        when (s.phase) {
          BreathPhase.PREPARE -> 0f
          BreathPhase.INHALE -> eased * targetFraction
          BreathPhase.HOLD_IN -> targetFraction
          BreathPhase.EXHALE -> (1f - eased) * targetFraction
          BreathPhase.HOLD_OUT -> 0f
          else -> 0f
        }
      val currentTier =
        if (s.phase == BreathPhase.INHALE) {
          val liveTier = (orb * s.mode.levelCount + 0.08f).toInt().coerceIn(0, round.targetTier)
          max(s.highestReachedLevel, liveTier)
        } else {
          s.highestReachedLevel
        }
      val longestInhale =
        if (s.phase == BreathPhase.INHALE) {
          max(s.longestInhaleSeconds, newElapsed)
        } else {
          s.longestInhaleSeconds
        }

      _state.value =
        s.copy(
          orbProgress = orb,
          phaseProgress = progress,
          phaseElapsedSeconds = newElapsed,
          phaseRemainingSeconds = max(0f, phaseDuration - newElapsed),
          totalElapsedSeconds = newTotal,
          highestReachedLevel = currentTier,
          longestInhaleSeconds = longestInhale,
        )
      onBreathTick(s.phase, orb, true)
    }
  }

  private fun durationOf(phase: BreathPhase, round: BreathRound): Float =
    when (phase) {
      BreathPhase.PREPARE -> PREPARE_SECONDS
      BreathPhase.INHALE -> round.inhaleSeconds.coerceAtLeast(1f)
      BreathPhase.HOLD_IN -> round.holdInSeconds.coerceAtLeast(0.1f)
      BreathPhase.EXHALE -> round.exhaleSeconds.coerceAtLeast(1f)
      BreathPhase.HOLD_OUT -> round.holdOutSeconds.coerceAtLeast(0.1f)
      else -> 1f
    }

  private data class NextStep(val phase: BreathPhase, val roundIndex: Int)

  private fun nextPhaseAfter(
    phase: BreathPhase,
    roundIndex: Int,
    round: BreathRound,
    mode: BreathMode,
  ): NextStep =
    when (phase) {
      BreathPhase.PREPARE -> NextStep(BreathPhase.INHALE, 0)
      BreathPhase.INHALE ->
        if (round.holdInSeconds > 0.05f) NextStep(BreathPhase.HOLD_IN, roundIndex)
        else NextStep(BreathPhase.EXHALE, roundIndex)
      BreathPhase.HOLD_IN -> NextStep(BreathPhase.EXHALE, roundIndex)
      BreathPhase.EXHALE ->
        if (round.holdOutSeconds > 0.05f) NextStep(BreathPhase.HOLD_OUT, roundIndex)
        else nextRoundOrComplete(roundIndex, mode)
      BreathPhase.HOLD_OUT -> nextRoundOrComplete(roundIndex, mode)
      else -> NextStep(BreathPhase.COMPLETE, roundIndex)
    }

  private fun nextRoundOrComplete(roundIndex: Int, mode: BreathMode): NextStep {
    val nextIndex = roundIndex + 1
    return if (nextIndex < mode.rounds.size) {
      NextStep(BreathPhase.INHALE, nextIndex)
    } else {
      NextStep(BreathPhase.COMPLETE, roundIndex)
    }
  }

  private fun sineEaseInOut(t: Float): Float =
    (-(cos(PI * t) - 1.0) / 2.0).toFloat()

  companion object {
    private const val TICK_MS = 16L
    private const val PREPARE_SECONDS = 1.6f
  }
}
