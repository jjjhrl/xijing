package com.example.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.BreathSessionState
import com.example.shared.model.LocalizedStrings
import com.example.shared.model.SoundscapeType
import com.example.shared.model.VisualPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  preferences: AppPreferences,
  strings: LocalizedStrings,
  onDismiss: () -> Unit,
  onPaletteChange: (VisualPalette) -> Unit,
  onSoundscapeChange: (SoundscapeType) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onChimeChange: (Boolean) -> Unit,
  onKeepAwakeChange: (Boolean) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color(0xFFFAF5EE),
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 22.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.settingsTitle,
          style = MaterialTheme.typography.headlineMedium.copy(color = Color(0xFF1B2422), fontWeight = FontWeight.Bold),
        )
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_button")) {
          Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF5A6562))
        }
      }

      // Atmosphere palette selector
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.settingsThemeLabel,
          style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFF1B2422)),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          VisualPalette.entries.forEach { pal ->
            val selected = pal == preferences.palette
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
              modifier =
                Modifier.clip(RoundedCornerShape(16.dp))
                  .clickable { onPaletteChange(pal) }
                  .padding(horizontal = 6.dp, vertical = 6.dp)
                  .testTag("palette_${pal.id}"),
            ) {
              Box(
                modifier =
                  Modifier.size(54.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(pal.topColor, pal.midColor, pal.bottomColor)))
                    .border(
                      width = if (selected) 3.dp else 1.dp,
                      color = if (selected) Color(0xFF1B2422) else Color.Black.copy(alpha = 0.12f),
                      shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
              }
              Text(
                text = strings.paletteName(pal),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Color(0xFF1B2422) else Color(0xFF5A6562),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  ),
              )
            }
          }
        }
      }

      // Soundscape selector (5 offline synthesized soundscapes)
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.settingsSoundLabel,
          style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFF1B2422)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SoundChip(
              label = strings.soundBowl,
              icon = Icons.Outlined.GraphicEq,
              selected = preferences.soundscape == SoundscapeType.SINGING_BOWL,
              onClick = { onSoundscapeChange(SoundscapeType.SINGING_BOWL) },
              modifier = Modifier.weight(1f).testTag("sound_bowl_chip"),
            )
            SoundChip(
              label = strings.soundOcean,
              icon = Icons.Outlined.Waves,
              selected = preferences.soundscape == SoundscapeType.OCEAN_BREEZE,
              onClick = { onSoundscapeChange(SoundscapeType.OCEAN_BREEZE) },
              modifier = Modifier.weight(1f).testTag("sound_ocean_chip"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SoundChip(
              label = strings.soundRain,
              icon = Icons.Rounded.WaterDrop,
              selected = preferences.soundscape == SoundscapeType.GENTLE_RAIN,
              onClick = { onSoundscapeChange(SoundscapeType.GENTLE_RAIN) },
              modifier = Modifier.weight(1f).testTag("sound_rain_chip"),
            )
            SoundChip(
              label = strings.soundForest,
              icon = Icons.Rounded.Park,
              selected = preferences.soundscape == SoundscapeType.FOREST_WIND,
              onClick = { onSoundscapeChange(SoundscapeType.FOREST_WIND) },
              modifier = Modifier.weight(1f).testTag("sound_forest_chip"),
            )
            SoundChip(
              label = strings.soundSilent,
              icon = Icons.Outlined.VolumeOff,
              selected = preferences.soundscape == SoundscapeType.SILENT,
              onClick = { onSoundscapeChange(SoundscapeType.SILENT) },
              modifier = Modifier.weight(1f).testTag("sound_silent_chip"),
            )
          }
        }
      }

      HorizontalDivider(color = Color(0xFFE6DDD2))

      // Toggles
      SettingToggleRow(
        title = strings.settingsChimeLabel,
        description = strings.settingsChimeDesc,
        checked = preferences.chimeEnabled,
        onCheckedChange = onChimeChange,
        tag = "toggle_chime",
      )
      SettingToggleRow(
        title = strings.settingsHapticsLabel,
        description = strings.settingsHapticsDesc,
        checked = preferences.hapticsEnabled,
        onCheckedChange = onHapticsChange,
        tag = "toggle_haptics",
      )
      SettingToggleRow(
        title = strings.settingsKeepAwakeLabel,
        description = strings.settingsKeepAwakeDesc,
        checked = preferences.keepScreenOn,
        onCheckedChange = onKeepAwakeChange,
        tag = "toggle_keep_awake",
      )

      // Language selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.settingsLanguageLabel,
          style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFF1B2422)),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AppLanguage.entries.forEach { lang ->
            val selected = lang == preferences.language
            Surface(
              shape = RoundedCornerShape(50),
              color = if (selected) Color(0xFF3E7B6D) else Color(0xFFEFE7DC),
              modifier =
                Modifier.clickable { onLanguageChange(lang) }
                  .testTag("lang_${lang.code}"),
            ) {
              Text(
                text = lang.label,
                style =
                  MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) Color.White else Color(0xFF1B2422),
                  ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
          }
        }
      }

      // Multiplatform architecture note
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF3E7B6D).copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color(0xFF3E7B6D).copy(alpha = 0.20f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Devices,
            contentDescription = null,
            tint = Color(0xFF3E7B6D),
            modifier = Modifier.padding(top = 2.dp).size(22.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = strings.kmpBadgeTitle,
              style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFF1B2422), fontWeight = FontWeight.Bold),
            )
            Text(
              text = strings.kmpBadgeBody,
              style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF475451)),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SoundChip(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (selected) Color(0xFF3E7B6D) else Color(0xFFEFE7DC),
    modifier = modifier.height(48.dp).clickable(onClick = onClick),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else Color(0xFF3E7B6D),
        modifier = Modifier.size(16.dp),
      )
      Spacer(Modifier.width(5.dp))
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelMedium.copy(
            color = if (selected) Color.White else Color(0xFF1B2422),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          ),
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SettingToggleRow(
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFF1B2422)),
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF5A6562)),
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag),
    )
  }
}

@Composable
fun CompletionResultDialog(
  session: BreathSessionState,
  isNewBest: Boolean,
  palette: VisualPalette,
  strings: LocalizedStrings,
  onRetry: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  val maxLevel = session.mode.levelCount.coerceIn(2, 5)
  val reached = session.highestReachedLevel.coerceAtLeast(1).coerceAtMost(maxLevel)
  val fullClear = !session.lastCompletedEarly && reached >= maxLevel

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(30.dp),
      color = Color(0xFFFAF5EE),
      tonalElevation = 8.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Live mini-poster preview matching the 1080x1440 exported PNG card
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(
                Brush.verticalGradient(
                  listOf(palette.topColor, palette.midColor, palette.bottomColor),
                ),
              )
              .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
              .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (isNewBest) {
              Surface(
                shape = RoundedCornerShape(50),
                color = palette.orbColor,
              ) {
                Text(
                  text = strings.newBestLabel,
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      color = Color(0xFF3E2A1E),
                      fontWeight = FontWeight.ExtraBold,
                    ),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
              }
            }

            Text(
              text = strings.cardHeadline(reached),
              style =
                MaterialTheme.typography.headlineMedium.copy(
                  color = Color.White,
                  fontWeight = FontWeight.ExtraBold,
                ),
              textAlign = TextAlign.Center,
            )

            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
            ) {
              Text(
                text = strings.percentileMessage(reached, maxLevel),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    color = palette.orbColor,
                    fontWeight = FontWeight.Bold,
                  ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                textAlign = TextAlign.Center,
              )
            }

            // Mini filled capsule preview highlighting reached peak tier
            Spacer(Modifier.height(2.dp))
            ScoreCardMiniTube(
              reached = reached,
              maxLevel = maxLevel,
              palette = palette,
            )
            Spacer(Modifier.height(2.dp))

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(Color.White.copy(alpha = 0.18f))
                  .padding(vertical = 10.dp, horizontal = 6.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              PosterStatColumn(label = strings.resultPeakLevel, value = strings.levelLabel(reached))
              PosterStatColumn(label = strings.resultTotalTime, value = "${session.totalElapsedSeconds.toInt()}s")
              PosterStatColumn(
                label = strings.resultLongestInhale,
                value = "${session.longestInhaleSeconds.toInt()}s",
              )
            }
          }
        }

        Text(
          text = if (fullClear) strings.resultSubtitleFull else strings.resultSubtitlePartial,
          style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF5A6562)),
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 6.dp),
        )

        Button(
          onClick = onShare,
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E7B6D)),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("result_share_button"),
        ) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(19.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = strings.btnShareCard,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onRetry,
            shape = RoundedCornerShape(50),
            modifier = Modifier.weight(1f).height(48.dp).testTag("result_retry_button"),
          ) {
            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(5.dp))
            Text(strings.btnTryAgain, maxLines = 1)
          }
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(50),
            modifier = Modifier.weight(1f).height(48.dp).testTag("result_done_button"),
          ) {
            Text(strings.btnDone, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun ScoreCardMiniTube(
  reached: Int,
  maxLevel: Int,
  palette: VisualPalette,
) {
  Box(
    modifier =
      Modifier.width(46.dp)
        .height(126.dp)
        .clip(RoundedCornerShape(23.dp))
        .border(2.dp, palette.rimColor, RoundedCornerShape(23.dp)),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Column(modifier = Modifier.fillMaxWidth().height(126.dp)) {
      for (idx in maxLevel - 1 downTo 0) {
        val tierColor = palette.tierColors.getOrElse(idx) { palette.tierColors.last() }
        val isFilled = (idx + 1) <= reached
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .background(if (isFilled) tierColor else tierColor.copy(alpha = 0.36f)),
        )
      }
    }
    // Glowing pearl anchored at peak reached tier
    val frac = reached.toFloat() / maxLevel.toFloat()
    val usableDp = 126f - 46f
    val bottomOffset = (12f + frac * usableDp * 0.85f).dp
    Box(
      modifier =
        Modifier.padding(bottom = bottomOffset)
          .size(28.dp)
          .clip(CircleShape)
          .background(palette.orbColor)
          .border(1.5.dp, Color.White, CircleShape),
    )
  }
}

@Composable
private fun PosterStatColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.ExtraBold),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.84f)),
      maxLines = 1,
    )
  }
}
