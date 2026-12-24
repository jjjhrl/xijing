package com.example

import com.example.shared.engine.BreathingEngine
import com.example.shared.model.BreathPhase
import com.example.shared.model.BreathPresets
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BreathingEngineTest {

  @Test
  fun customModeBuilderCreatesProgressiveRounds() {
    val custom =
      BreathPresets.buildCustomMode(
        levelCount = 3,
        baseInhale = 4f,
        holdIn = 1f,
        baseExhale = 4f,
        progressive = true,
      )
    assertEquals(3, custom.levelCount)
    assertEquals(3, custom.rounds.size)
    assertTrue(custom.rounds[2].inhaleSeconds > custom.rounds[0].inhaleSeconds)
    assertEquals(1, custom.rounds[0].targetTier)
    assertEquals(3, custom.rounds[2].targetTier)
  }

  @Test
  fun engineStartsTransitionsToInhaleAndCanPauseAndLogEarly() = runTest {
    val engine = BreathingEngine(scope = backgroundScope)
    assertEquals(BreathPhase.IDLE, engine.state.value.phase)

    engine.start()
    assertTrue(engine.state.value.isRunning)
    assertEquals(BreathPhase.PREPARE, engine.state.value.phase)

    // Advance past the 1.6s prepare phase
    advanceTimeBy(1800)
    assertEquals(BreathPhase.INHALE, engine.state.value.phase)
    assertTrue(engine.state.value.orbProgress > 0f)

    // Pause freezes progress
    engine.togglePause()
    val pausedOrb = engine.state.value.orbProgress
    assertTrue(engine.state.value.isPaused)
    advanceTimeBy(500)
    assertEquals(pausedOrb, engine.state.value.orbProgress, 0.0001f)

    // Stop early logs current tier and shows summary dialog
    engine.stopAndLogCurrentLevel()
    assertFalse(engine.state.value.isRunning)
    assertEquals(BreathPhase.COMPLETE, engine.state.value.phase)
    assertTrue(engine.state.value.showResultDialog)
    assertTrue(engine.state.value.highestReachedLevel >= 1)
  }
}
