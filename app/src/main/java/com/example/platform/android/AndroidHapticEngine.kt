package com.example.platform.android

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.shared.model.BreathPhase
import com.example.shared.platform.HapticEngine

class AndroidHapticEngine(
  context: Context,
  private val isEnabled: () -> Boolean,
) : HapticEngine {
  private val vibrator: Vibrator? =
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
    } catch (_: Exception) {
      null
    }

  override fun onPhaseShift(phase: BreathPhase, levelUp: Boolean) {
    if (!isEnabled()) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val effect =
          when {
            levelUp ->
              VibrationEffect.createWaveform(
                longArrayOf(0, 35, 90, 55),
                intArrayOf(0, 110, 0, 175),
                -1,
              )
            phase == BreathPhase.INHALE -> VibrationEffect.createOneShot(45, 115)
            phase == BreathPhase.EXHALE -> VibrationEffect.createOneShot(35, 75)
            else -> VibrationEffect.createOneShot(22, 60)
          }
        v.vibrate(effect)
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(if (levelUp) 80L else 30L)
      }
    } catch (_: Exception) {
    }
  }

  override fun onLevelComplete() {
    if (!isEnabled()) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        v.vibrate(
          VibrationEffect.createWaveform(
            longArrayOf(0, 45, 80, 45, 90, 80),
            intArrayOf(0, 90, 0, 130, 0, 190),
            -1,
          ),
        )
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(120L)
      }
    } catch (_: Exception) {
    }
  }

  override fun onTapTick() {
    if (!isEnabled()) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        v.vibrate(VibrationEffect.createOneShot(18, 60))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(18L)
      }
    } catch (_: Exception) {
    }
  }
}
