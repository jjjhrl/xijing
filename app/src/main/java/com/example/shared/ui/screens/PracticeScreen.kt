package com.example.shared.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.BreathPhase
import com.example.shared.model.BreathSessionState
import com.example.shared.model.LocalizedStrings
import com.example.shared.model.SoundscapeType
import com.example.shared.model.VisualPalette
import com.example.shared.ui.components.BreathingTubeCanvas
import kotlin.math.ceil

@Composable
fun PracticeScreen(
  session: BreathSessionState,
  preferences: AppPreferences,
  strings: LocalizedStrings,
  onStartOrToggle: () -> Unit,
  onStopAndLog: () -> Unit,
  onReset: () -> Unit,
  onCycleSoundscape: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenModes: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = preferences.palette
  val lang = preferences.language
  val isZenFocus = session.isRunning && !session.isPaused
  val topChromeAlpha by
    animateFloatAsState(
      targetValue = if (isZenFocus) 0f else 1f,
      animationSpec = tween(durationMillis = 520),
      label = "zenTopChromeAlpha",
    )
  val controlsAlpha by
    animateFloatAsState(
      targetValue = if (isZenFocus) 0.58f else 1f,
      animationSpec = tween(durationMillis = 520),
      label = "zenControlsAlpha",
    )

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
  ) {
    val isWide = maxWidth >= 680.dp

    if (isWide) {
      // Adaptive side-by-side canonical layout for tablets / foldables / landscape
      Row(
        modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          BreathingTubeCanvas(
            mode = session.mode,
            phase = session.phase,
            orbProgress = session.orbProgress,
            targetTier = session.currentRound.targetTier,
            isRunning = session.isRunning,
            palette = palette,
            strings = strings,
          )
        }
        Column(
          modifier = Modifier.weight(1f).widthIn(max = 460.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(modifier = Modifier.alpha(topChromeAlpha)) {
            TopUtilityBar(
              modeTitle = session.mode.title(lang),
              soundscape = preferences.soundscape,
              palette = palette,
              strings = strings,
              enabled = !isZenFocus,
              onOpenModes = onOpenModes,
              onCycleSoundscape = onCycleSoundscape,
              onOpenSettings = onOpenSettings,
            )
          }
          Spacer(Modifier.height(28.dp))
          HeadlineBlock(session = session, lang = lang, palette = palette, strings = strings)
          Spacer(Modifier.height(28.dp))
          PhaseStatusBadge(session = session, palette = palette, strings = strings)
          Spacer(Modifier.height(28.dp))
          Box(modifier = Modifier.alpha(controlsAlpha)) {
            SessionControls(
              session = session,
              palette = palette,
              strings = strings,
              onStartOrToggle = onStartOrToggle,
              onStopAndLog = onStopAndLog,
              onReset = onReset,
            )
          }
        }
      }
    } else {
      // Portrait hero layout faithfully echoing the serene vertical rhythm of the video
      Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(modifier = Modifier.alpha(topChromeAlpha)) {
          TopUtilityBar(
            modeTitle = session.mode.title(lang),
            soundscape = preferences.soundscape,
            palette = palette,
            strings = strings,
            enabled = !isZenFocus,
            onOpenModes = onOpenModes,
            onCycleSoundscape = onCycleSoundscape,
            onOpenSettings = onOpenSettings,
          )
        }
        Spacer(Modifier.height(14.dp))
        HeadlineBlock(session = session, lang = lang, palette = palette, strings = strings)
        Spacer(Modifier.height(10.dp))
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          BreathingTubeCanvas(
            mode = session.mode,
            phase = session.phase,
            orbProgress = session.orbProgress,
            targetTier = session.currentRound.targetTier,
            isRunning = session.isRunning,
            palette = palette,
            strings = strings,
          )
        }
        Spacer(Modifier.height(10.dp))
        PhaseStatusBadge(session = session, palette = palette, strings = strings)
        Spacer(Modifier.height(14.dp))
        Box(modifier = Modifier.alpha(controlsAlpha)) {
          SessionControls(
            session = session,
            palette = palette,
            strings = strings,
            onStartOrToggle = onStartOrToggle,
            onStopAndLog = onStopAndLog,
            onReset = onReset,
          )
        }
      }
    }
  }
}

@Composable
private fun TopUtilityBar(
  modeTitle: String,
  soundscape: SoundscapeType,
  palette: VisualPalette,
  strings: LocalizedStrings,
  enabled: Boolean,
  onOpenModes: () -> Unit,
  onCycleSoundscape: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = RoundedCornerShape(50),
      color = Color.White.copy(alpha = 0.20f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
      modifier =
        Modifier.testTag("mode_selector_pill")
          .clickable(enabled = enabled, onClick = onOpenModes),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Spa,
          contentDescription = null,
          tint = palette.orbColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = modeTitle,
          style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
          maxLines = 1,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      val soundIcon =
        when (soundscape) {
          SoundscapeType.SINGING_BOWL -> Icons.Outlined.GraphicEq
          SoundscapeType.OCEAN_BREEZE -> Icons.Outlined.Waves
          SoundscapeType.GENTLE_RAIN -> Icons.Rounded.WaterDrop
          SoundscapeType.FOREST_WIND -> Icons.Rounded.Park
          SoundscapeType.SILENT -> Icons.Outlined.VolumeOff
        }
      val soundDesc =
        when (soundscape) {
          SoundscapeType.SINGING_BOWL -> strings.soundBowl
          SoundscapeType.OCEAN_BREEZE -> strings.soundOcean
          SoundscapeType.GENTLE_RAIN -> strings.soundRain
          SoundscapeType.FOREST_WIND -> strings.soundForest
          SoundscapeType.SILENT -> strings.soundSilent
        }
      IconButton(
        onClick = onCycleSoundscape,
        enabled = enabled,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.White.copy(alpha = 0.16f),
            contentColor = Color.White,
          ),
        modifier = Modifier.testTag("soundscape_toggle_button"),
      ) {
        Icon(
          imageVector = soundIcon,
          contentDescription = soundDesc,
          modifier = Modifier.size(21.dp),
        )
      }
      IconButton(
        onClick = onOpenSettings,
        enabled = enabled,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.White.copy(alpha = 0.16f),
            contentColor = Color.White,
          ),
        modifier = Modifier.testTag("settings_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Tune,
          contentDescription = strings.settingsTitle,
          modifier = Modifier.size(21.dp),
        )
      }
    }
  }
}

@Composable
private fun HeadlineBlock(
  session: BreathSessionState,
  lang: AppLanguage,
  palette: VisualPalette,
  strings: LocalizedStrings,
) {
  val subtitleText =
    if (session.isRunning) {
      val roundText = strings.roundLabel(session.currentRoundIndex + 1, session.totalRounds)
      val tierText = strings.levelLabel(session.currentRound.targetTier)
      if (session.mode.isProgressive) "$roundText · $tierText" else roundText
    } else if (session.phase == BreathPhase.COMPLETE) {
      strings.resultPromptHint
    } else {
      session.mode.subtitle(lang)
    }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = session.mode.headline(lang),
      style =
        MaterialTheme.typography.headlineLarge.copy(
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 29.sp,
          shadow =
            Shadow(
              color = Color.Black.copy(alpha = 0.24f),
              offset = Offset(0f, 3f),
              blurRadius = 10f,
            ),
        ),
      textAlign = TextAlign.Center,
    )
    AnimatedContent(
      targetState = subtitleText,
      transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
      label = "subtitleAnim",
    ) { text ->
      Text(
        text = text,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            color = palette.textMutedOnCanvas,
            fontWeight = FontWeight.Medium,
          ),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun PhaseStatusBadge(
  session: BreathSessionState,
  palette: VisualPalette,
  strings: LocalizedStrings,
) {
  val label =
    when (session.phase) {
      BreathPhase.IDLE -> strings.phaseReady
      BreathPhase.PREPARE -> strings.phasePrepare
      BreathPhase.INHALE -> strings.phaseInhale
      BreathPhase.HOLD_IN -> strings.phaseHoldIn
      BreathPhase.EXHALE -> strings.phaseExhale
      BreathPhase.HOLD_OUT -> strings.phaseHoldOut
      BreathPhase.COMPLETE -> strings.phaseComplete
    }

  val icon =
    when (session.phase) {
      BreathPhase.INHALE -> Icons.Rounded.Air
      BreathPhase.HOLD_IN -> Icons.Rounded.Timer
      BreathPhase.EXHALE -> Icons.Outlined.Waves
      BreathPhase.HOLD_OUT -> Icons.Rounded.SelfImprovement
      BreathPhase.COMPLETE -> Icons.Rounded.CheckCircle
      else -> Icons.Rounded.Spa
    }

  val pulseScale by
    animateFloatAsState(
      targetValue =
        when {
          !session.isRunning || session.isPaused -> 1f
          session.phase == BreathPhase.INHALE -> 1.07f
          session.phase == BreathPhase.HOLD_IN -> 1.04f
          else -> 0.98f
        },
      animationSpec = spring(stiffness = Spring.StiffnessLow),
      label = "phaseScale",
    )

  Surface(
    shape = RoundedCornerShape(50),
    color = Color.White.copy(alpha = if (session.isRunning) 0.24f else 0.16f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
    modifier = Modifier.scale(pulseScale),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = palette.orbColor,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = label,
        style =
          MaterialTheme.typography.titleLarge.copy(
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
          ),
      )
      if (session.isRunning) {
        val secs = ceil(session.phaseRemainingSeconds).toInt().coerceAtLeast(1)
        Text(
          text = "${secs}s",
          style =
            MaterialTheme.typography.titleMedium.copy(
              color = palette.orbColor,
              fontWeight = FontWeight.Bold,
            ),
        )
      }
    }
  }
}

@Composable
private fun SessionControls(
  session: BreathSessionState,
  palette: VisualPalette,
  strings: LocalizedStrings,
  onStartOrToggle: () -> Unit,
  onStopAndLog: () -> Unit,
  onReset: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AnimatedVisibility(
      visible = session.isRunning,
      enter = fadeIn() + scaleIn(),
      exit = fadeOut(),
    ) {
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.20f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
      ) {
        IconButton(
          onClick = onReset,
          modifier = Modifier.testTag("reset_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = strings.btnReset,
            tint = Color.White,
          )
        }
      }
    }

    val buttonText =
      when {
        !session.isRunning -> strings.btnStart
        session.isPaused -> strings.btnResume
        else -> strings.btnPause
      }
    val buttonIcon =
      when {
        !session.isRunning || session.isPaused -> Icons.Rounded.PlayArrow
        else -> Icons.Rounded.Pause
      }

    Button(
      onClick = onStartOrToggle,
      shape = RoundedCornerShape(50),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = palette.orbColor,
          contentColor = Color(0xFF3E2A1E),
        ),
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
      contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp),
      modifier = Modifier.height(54.dp).testTag("primary_play_button"),
    ) {
      Icon(
        imageVector = buttonIcon,
        contentDescription = null,
        modifier = Modifier.size(22.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = buttonText,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
      )
    }

    AnimatedVisibility(
      visible = session.isRunning && session.totalElapsedSeconds >= 2f,
      enter = fadeIn() + scaleIn(),
      exit = fadeOut(),
    ) {
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, palette.orbColor.copy(alpha = 0.65f)),
      ) {
        IconButton(
          onClick = onStopAndLog,
          modifier = Modifier.testTag("log_level_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Flag,
            contentDescription = strings.btnStopHere,
            tint = palette.orbColor,
          )
        }
      }
    }
  }
}
