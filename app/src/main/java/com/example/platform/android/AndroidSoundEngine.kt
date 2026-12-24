package com.example.platform.android

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.shared.model.BreathPhase
import com.example.shared.model.SoundscapeType
import com.example.shared.platform.SoundEngine
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time PCM audio synthesizer for ambient soundscapes and singing-bowl phase chimes.
 * Runs completely offline with zero network calls or external audio assets.
 */
class AndroidSoundEngine : SoundEngine {
  private val sampleRate = 22050
  private var audioTrack: AudioTrack? = null
  private var renderThread: Thread? = null

  @Volatile private var running = false
  @Volatile private var activeBreath = false
  @Volatile private var targetOrb = 0f
  @Volatile private var soundscape = SoundscapeType.SINGING_BOWL
  @Volatile private var chimeEnabled = true
  @Volatile private var currentPhase = BreathPhase.IDLE

  private data class ChimeVoice(
    val freq: Double,
    var elapsedSamples: Long = 0L,
    val totalSamples: Long,
    val gain: Double,
  )

  private val chimeLock = Any()
  private val activeChimes = mutableListOf<ChimeVoice>()

  override fun startSession(soundscape: SoundscapeType, chimeEnabled: Boolean) {
    this.soundscape = soundscape
    this.chimeEnabled = chimeEnabled
    this.activeBreath = true
    ensureStarted()
  }

  override fun updateBreathState(phase: BreathPhase, orbProgress: Float, active: Boolean) {
    this.currentPhase = phase
    this.targetOrb = orbProgress.coerceIn(0f, 1f)
    this.activeBreath = active
    if (active && (soundscape != SoundscapeType.SILENT || chimeEnabled)) {
      ensureStarted()
    }
  }

  override fun updateSoundscape(soundscape: SoundscapeType, chimeEnabled: Boolean) {
    this.soundscape = soundscape
    this.chimeEnabled = chimeEnabled
  }

  override fun playPhaseChime(phase: BreathPhase, levelIndex: Int, levelCount: Int) {
    if (!chimeEnabled) return
    ensureStarted()
    // Warm pentatonic frequencies rising gently with level progress (C4, D4, E4, G4, A4, C5)
    val scale = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)
    val idx = (levelIndex - 1).coerceIn(0, scale.lastIndex)
    val freq =
      when (phase) {
        BreathPhase.INHALE -> scale[idx]
        BreathPhase.HOLD_IN -> scale[(idx + 1).coerceAtMost(scale.lastIndex)]
        BreathPhase.EXHALE -> scale[idx] * 0.5
        BreathPhase.HOLD_OUT -> scale[0] * 0.5
        BreathPhase.PREPARE -> 220.0
        else -> return
      }
    val durationSec = if (phase == BreathPhase.PREPARE) 1.4 else 2.2
    val gain = if (phase == BreathPhase.INHALE) 0.16 else 0.11
    synchronized(chimeLock) {
      activeChimes.add(
        ChimeVoice(
          freq = freq,
          totalSamples = (durationSec * sampleRate).toLong(),
          gain = gain,
        ),
      )
    }
  }

  override fun playCompletionChord() {
    if (!chimeEnabled) return
    ensureStarted()
    val notes = doubleArrayOf(261.63, 329.63, 392.00, 523.25)
    synchronized(chimeLock) {
      notes.forEachIndexed { i, freq ->
        activeChimes.add(
          ChimeVoice(
            freq = freq,
            elapsedSamples = -(i * sampleRate * 0.14).toLong(),
            totalSamples = (3.4 * sampleRate).toLong(),
            gain = 0.09,
          ),
        )
      }
    }
  }

  override fun stop() {
    activeBreath = false
  }

  override fun release() {
    running = false
    activeBreath = false
    try {
      renderThread?.join(250)
    } catch (_: InterruptedException) {
    }
    renderThread = null
    try {
      audioTrack?.stop()
      audioTrack?.release()
    } catch (_: Exception) {
    }
    audioTrack = null
  }

  private fun ensureStarted() {
    if (running) return
    synchronized(this) {
      if (running) return
      val minBuf =
        AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
        )
      if (minBuf <= 0) return

      val track =
        try {
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuf, 4096))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        } catch (_: Exception) {
          return
        }

      audioTrack = track
      running = true
      try {
        track.play()
      } catch (_: Exception) {
        running = false
        track.release()
        audioTrack = null
        return
      }

      renderThread =
        thread(name = "XijingAudioSynth", isDaemon = true) {
          val chunk = ShortArray(512)
          var phase1 = 0.0
          var phase2 = 0.0
          var phase3 = 0.0
          var phase4 = 0.0
          var smoothOrb = 0f
          var smoothEnv = 0f
          var filterState = 0.0
          var filterState2 = 0.0
          var windState = 0.0
          var rainDropEnv = 0.0
          var rainDropPhase = 0.0
          var rainDropFreq = 1200.0
          var breezeLfo = 0.0
          val twoPiOverSr = 2.0 * PI / sampleRate
          val rng = Random(42)

          while (running) {
            val active = activeBreath
            val mode = soundscape
            val targetEnv = if (active && mode != SoundscapeType.SILENT) 1f else 0f

            for (i in chunk.indices) {
              smoothOrb += (targetOrb - smoothOrb) * 0.0012f
              smoothEnv += (targetEnv - smoothEnv) * 0.0008f

              var sample = 0.0

              if (smoothEnv > 0.002f) {
                when (mode) {
                  SoundscapeType.SINGING_BOWL -> {
                    // Harmonic warm drone rising smoothly in brightness during inhale
                    val root = 130.81 // C3
                    phase1 += root * twoPiOverSr
                    phase2 += (root * 1.5) * twoPiOverSr // G3
                    phase3 += (root * 2.0) * twoPiOverSr // C4
                    phase4 += (root * 2.52) * twoPiOverSr // E4-ish shimmer
                    if (phase1 > 2 * PI) phase1 -= 2 * PI
                    if (phase2 > 2 * PI) phase2 -= 2 * PI
                    if (phase3 > 2 * PI) phase3 -= 2 * PI
                    if (phase4 > 2 * PI) phase4 -= 2 * PI

                    val pad =
                      sin(phase1) * 0.36 +
                        sin(phase2) * (0.20 + smoothOrb * 0.14) +
                        sin(phase3) * (0.12 + smoothOrb * 0.18) +
                        sin(phase4) * (smoothOrb * 0.16)
                    val breathGain = 0.07 + smoothOrb * 0.10
                    sample += pad * breathGain * smoothEnv
                  }

                  SoundscapeType.OCEAN_BREEZE -> {
                    // Soft double-pole low-pass filtered noise cresting with the breath
                    val white = rng.nextDouble(-1.0, 1.0)
                    val cutoff = 0.03 + smoothOrb * 0.09
                    filterState += (white - filterState) * cutoff
                    filterState2 += (filterState - filterState2) * (cutoff * 0.85)
                    val gain = 0.18 + smoothOrb * 0.24
                    sample += filterState2 * gain * smoothEnv
                  }

                  SoundscapeType.GENTLE_RAIN -> {
                    // Warm steady soft rain bed with occasional delicate droplet plinks
                    val white = rng.nextDouble(-1.0, 1.0)
                    filterState += (white - filterState) * 0.24
                    val bed = white * 0.18 - filterState * 0.12
                    filterState2 += (bed - filterState2) * (0.18 + smoothOrb * 0.10)

                    // Occasional gentle high droplet glint
                    if (rainDropEnv < 0.002 && rng.nextInt(3800) == 0) {
                      rainDropEnv = 0.14 + rng.nextDouble() * 0.10
                      rainDropFreq = 950.0 + rng.nextDouble() * 1450.0
                      rainDropPhase = 0.0
                    }
                    var dropSample = 0.0
                    if (rainDropEnv > 0.001) {
                      rainDropPhase += rainDropFreq * twoPiOverSr
                      dropSample = sin(rainDropPhase) * rainDropEnv
                      rainDropEnv *= 0.9962
                    }

                    val gain = 0.19 + smoothOrb * 0.10
                    sample += (filterState2 * gain + dropSample * 0.25) * smoothEnv
                  }

                  SoundscapeType.FOREST_WIND -> {
                    // Airy rustling bamboo/pine wind swelling smoothly with breath & slow breeze LFO
                    breezeLfo += 0.11 * twoPiOverSr
                    if (breezeLfo > 2 * PI) breezeLfo -= 2 * PI
                    val lfoVal = 0.5 + 0.5 * sin(breezeLfo)

                    val white = rng.nextDouble(-1.0, 1.0)
                    val lowCut = 0.025 + lfoVal * 0.055 + smoothOrb * 0.065
                    filterState += (white - filterState) * lowCut
                    windState += (filterState - windState) * (lowCut * 1.15)
                    val bandRustle = filterState - windState * 0.68

                    // Gentle airy harmonic undertone
                    phase1 += (196.0 + smoothOrb * 12.0 + lfoVal * 4.0) * twoPiOverSr
                    if (phase1 > 2 * PI) phase1 -= 2 * PI
                    val whisperTone = sin(phase1) * 0.018 * (0.4 + smoothOrb * 0.6)

                    val gain = 0.22 + smoothOrb * 0.20 + lfoVal * 0.10
                    sample += (bandRustle * gain + whisperTone) * smoothEnv
                  }

                  SoundscapeType.SILENT -> Unit
                }
              }

              // Add singing bowl chimes
              synchronized(chimeLock) {
                var idx = 0
                while (idx < activeChimes.size) {
                  val v = activeChimes[idx]
                  if (v.elapsedSamples >= 0L) {
                    val tSec = v.elapsedSamples.toDouble() / sampleRate
                    val attack = (tSec / 0.018).coerceIn(0.0, 1.0)
                    val decay = exp(-tSec * 2.2)
                    val fundamental = sin(2.0 * PI * v.freq * tSec)
                    // Subtle harmonic beating typical of Tibetan bowls
                    val overtone = sin(2.0 * PI * (v.freq * 2.71) * tSec) * 0.26 * exp(-tSec * 4.5)
                    val shimmer = sin(2.0 * PI * (v.freq * 1.004) * tSec) * 0.35
                    sample += (fundamental * 0.65 + shimmer + overtone) * attack * decay * v.gain
                  }
                  v.elapsedSamples++
                  if (v.elapsedSamples >= v.totalSamples) {
                    activeChimes.removeAt(idx)
                  } else {
                    idx++
                  }
                }
              }

              val clamped = sample.coerceIn(-0.92, 0.92)
              chunk[i] = (clamped * 32767.0).toInt().toShort()
            }

            try {
              val written = track.write(chunk, 0, chunk.size)
              if (written < 0) break
            } catch (_: Exception) {
              break
            }
          }
        }
    }
  }
}
