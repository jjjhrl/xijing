package com.example.shared.platform

import com.example.shared.model.AppPreferences
import com.example.shared.model.BreathPhase
import com.example.shared.model.SessionRecord
import com.example.shared.model.ShareCardData
import com.example.shared.model.SoundscapeType
import kotlinx.coroutines.flow.Flow

/**
 * Platform abstraction contracts mirroring KMP expect/actual boundaries.
 * Implementations live in platform packages (e.g., com.example.platform.android).
 */
interface SoundEngine {
  fun startSession(soundscape: SoundscapeType, chimeEnabled: Boolean)
  fun updateBreathState(phase: BreathPhase, orbProgress: Float, active: Boolean)
  fun playPhaseChime(phase: BreathPhase, levelIndex: Int, levelCount: Int)
  fun playCompletionChord()
  fun updateSoundscape(soundscape: SoundscapeType, chimeEnabled: Boolean)
  fun stop()
  fun release()
}

interface HapticEngine {
  fun onPhaseShift(phase: BreathPhase, levelUp: Boolean)
  fun onLevelComplete()
  fun onTapTick()
}

interface SessionRepository {
  val sessions: Flow<List<SessionRecord>>
  suspend fun recordSession(record: SessionRecord)
  suspend fun deleteSession(id: Long)
}

interface PreferencesStorage {
  fun load(): AppPreferences
  fun save(preferences: AppPreferences)
}

interface ScreenAwakeController {
  fun setKeepScreenOn(keepOn: Boolean)
}

interface ShareHelper {
  fun shareText(title: String, body: String)
  fun shareScoreCard(card: ShareCardData)
}

interface ClockProvider {
  fun nowMillis(): Long
}

data class PlatformServices(
  val soundEngine: SoundEngine,
  val hapticEngine: HapticEngine,
  val sessionRepository: SessionRepository,
  val preferencesStorage: PreferencesStorage,
  val screenAwakeController: ScreenAwakeController,
  val shareHelper: ShareHelper,
  val clockProvider: ClockProvider,
)
