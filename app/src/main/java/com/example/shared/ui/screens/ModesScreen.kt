package com.example.shared.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.BreathMode
import com.example.shared.model.BreathPresets
import com.example.shared.model.LocalizedStrings
import com.example.shared.model.VisualPalette

@Composable
fun ModesScreen(
  activeModeId: String,
  preferences: AppPreferences,
  strings: LocalizedStrings,
  onSelectMode: (BreathMode) -> Unit,
  onApplyCustom: (levels: Int, inhale: Float, hold: Float, exhale: Float, progressive: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = preferences.palette
  val lang = preferences.language

  var customLevels by remember(preferences.customLevels) { mutableIntStateOf(preferences.customLevels) }
  var customInhale by remember(preferences.customInhale) { mutableFloatStateOf(preferences.customInhale) }
  var customHold by remember(preferences.customHold) { mutableFloatStateOf(preferences.customHold) }
  var customExhale by remember(preferences.customExhale) { mutableFloatStateOf(preferences.customExhale) }
  var customProgressive by
    remember(preferences.customProgressive) { mutableStateOf(preferences.customProgressive) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)) {
          Text(
            text = strings.modesHeader,
            style = MaterialTheme.typography.headlineLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = strings.modesSubheader,
            style = MaterialTheme.typography.bodyLarge.copy(color = palette.textMutedOnCanvas),
          )
        }
      }

      items(BreathPresets.ALL, key = { it.id }) { mode ->
        ModeCard(
          mode = mode,
          isSelected = mode.id == activeModeId,
          palette = palette,
          lang = lang,
          onClick = { onSelectMode(mode) },
        )
      }

      item {
        CustomLadderCard(
          palette = palette,
          strings = strings,
          levels = customLevels,
          inhale = customInhale,
          hold = customHold,
          exhale = customExhale,
          progressive = customProgressive,
          onLevelsChange = { customLevels = it.coerceIn(2, 5) },
          onInhaleChange = { customInhale = it.coerceIn(2f, 12f) },
          onHoldChange = { customHold = it.coerceIn(0f, 10f) },
          onExhaleChange = { customExhale = it.coerceIn(2f, 14f) },
          onProgressiveChange = { customProgressive = it },
          onApply = {
            onApplyCustom(customLevels, customInhale, customHold, customExhale, customProgressive)
          },
        )
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ModeCard(
  mode: BreathMode,
  isSelected: Boolean,
  palette: VisualPalette,
  lang: AppLanguage,
  onClick: () -> Unit,
) {
  val borderColor = if (isSelected) palette.orbColor else Color.White.copy(alpha = 0.24f)
  val bgColor = if (isSelected) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.14f)

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = bgColor,
    border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, borderColor),
    modifier =
      Modifier.fillMaxWidth()
        .testTag("mode_card_${mode.id}")
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Mini segmented capsule preview echoing the signature tube
      MiniTubePreview(levelCount = mode.levelCount, palette = palette)

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = palette.orbColor.copy(alpha = 0.28f),
          ) {
            Text(
              text = mode.tag(lang),
              style =
                MaterialTheme.typography.labelSmall.copy(
                  color = palette.orbColor,
                  fontWeight = FontWeight.Bold,
                ),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Text(
            text = "${mode.totalDurationSeconds}s",
            style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.8f)),
          )
        }
        Text(
          text = mode.title(lang),
          style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
        )
        Text(
          text = mode.description(lang),
          style = MaterialTheme.typography.bodyMedium.copy(color = palette.textMutedOnCanvas),
          maxLines = 2,
        )
      }

      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(if (isSelected) palette.orbColor else Color.White.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = if (isSelected) Color(0xFF3E2A1E) else Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun MiniTubePreview(levelCount: Int, palette: VisualPalette) {
  val colors =
    List(levelCount.coerceIn(2, 5)) { idx ->
      palette.tierColors.getOrElse(idx) { palette.tierColors.last() }
    }.reversed()

  Column(
    modifier =
      Modifier.width(24.dp)
        .height(68.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(Color.White.copy(alpha = 0.25f))
        .padding(1.5.dp)
        .clip(RoundedCornerShape(11.dp)),
  ) {
    colors.forEach { c ->
      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(c, c.copy(alpha = 0.88f)))),
      )
    }
  }
}

@Composable
private fun CustomLadderCard(
  palette: VisualPalette,
  strings: LocalizedStrings,
  levels: Int,
  inhale: Float,
  hold: Float,
  exhale: Float,
  progressive: Boolean,
  onLevelsChange: (Int) -> Unit,
  onInhaleChange: (Float) -> Unit,
  onHoldChange: (Float) -> Unit,
  onExhaleChange: (Float) -> Unit,
  onProgressiveChange: (Boolean) -> Unit,
  onApply: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(26.dp),
    color = Color.White.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = null,
          tint = palette.orbColor,
        )
        Text(
          text = strings.customBuilderTitle,
          style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
        )
      }

      StepperRow(
        label = strings.customLevelsLabel,
        valueText = "$levels",
        onDecrement = { onLevelsChange(levels - 1) },
        onIncrement = { onLevelsChange(levels + 1) },
        tagPrefix = "custom_levels",
      )
      StepperRow(
        label = strings.customInhaleLabel,
        valueText = "${inhale.toInt()}s",
        onDecrement = { onInhaleChange(inhale - 1f) },
        onIncrement = { onInhaleChange(inhale + 1f) },
        tagPrefix = "custom_inhale",
      )
      StepperRow(
        label = strings.customHoldLabel,
        valueText = "${hold.toInt()}s",
        onDecrement = { onHoldChange(hold - 1f) },
        onIncrement = { onHoldChange(hold + 1f) },
        tagPrefix = "custom_hold",
      )
      StepperRow(
        label = strings.customExhaleLabel,
        valueText = "${exhale.toInt()}s",
        onDecrement = { onExhaleChange(exhale - 1f) },
        onIncrement = { onExhaleChange(exhale + 1f) },
        tagPrefix = "custom_exhale",
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.customProgressiveLabel,
          style = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
        )
        Switch(
          checked = progressive,
          onCheckedChange = onProgressiveChange,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color(0xFF3E2A1E),
              checkedTrackColor = palette.orbColor,
            ),
          modifier = Modifier.testTag("custom_progressive_switch"),
        )
      }

      Button(
        onClick = onApply,
        shape = RoundedCornerShape(50),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = palette.orbColor,
            contentColor = Color(0xFF3E2A1E),
          ),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_custom_mode_button"),
      ) {
        Text(
          text = strings.applyCustomButton,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
        )
      }
    }
  }
}

@Composable
private fun StepperRow(
  label: String,
  valueText: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  tagPrefix: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.92f)),
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      IconButton(
        onClick = onDecrement,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.White.copy(alpha = 0.18f),
            contentColor = Color.White,
          ),
        modifier = Modifier.testTag("${tagPrefix}_dec"),
      ) {
        Icon(Icons.Rounded.Remove, contentDescription = "-", modifier = Modifier.size(18.dp))
      }
      Text(
        text = valueText,
        style =
          MaterialTheme.typography.titleMedium.copy(
            color = Color.White,
            fontWeight = FontWeight.Bold,
          ),
        modifier = Modifier.widthIn(min = 34.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )
      IconButton(
        onClick = onIncrement,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.White.copy(alpha = 0.18f),
            contentColor = Color.White,
          ),
        modifier = Modifier.testTag("${tagPrefix}_inc"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "+", modifier = Modifier.size(18.dp))
      }
    }
  }
}
