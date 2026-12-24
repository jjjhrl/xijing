package com.example.shared.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.LocalizedStrings
import com.example.shared.model.SessionRecord
import com.example.shared.model.VisualPalette
import kotlin.math.max

@Composable
fun InsightsScreen(
  sessions: List<SessionRecord>,
  preferences: AppPreferences,
  strings: LocalizedStrings,
  nowMillis: Long,
  emptyStateIllustration: @Composable (Modifier) -> Unit,
  onStartFirstChallenge: () -> Unit,
  onShareSession: (SessionRecord) -> Unit,
  onDeleteSession: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = preferences.palette
  val lang = preferences.language

  val stats =
    remember(sessions, nowMillis) {
      val bestLevel = sessions.maxOfOrNull { it.reachedLevel } ?: 0
      val totalMinutes = (sessions.sumOf { it.totalSeconds.toDouble() } / 60.0)
      val streak = computeStreakDays(sessions, nowMillis)
      Triple(bestLevel, totalMinutes, streak)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)) {
          Text(
            text = strings.insightsHeader,
            style = MaterialTheme.typography.headlineLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = strings.insightsSubheader,
            style = MaterialTheme.typography.bodyLarge.copy(color = palette.textMutedOnCanvas),
          )
        }
      }

      if (sessions.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              emptyStateIllustration(
                Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp)),
              )
              Text(
                text = strings.insightsEmptyTitle,
                style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
              )
              Text(
                text = strings.insightsEmptyBody,
                style = MaterialTheme.typography.bodyLarge.copy(color = palette.textMutedOnCanvas),
                textAlign = TextAlign.Center,
              )
              Button(
                onClick = onStartFirstChallenge,
                shape = RoundedCornerShape(50),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = palette.orbColor,
                    contentColor = Color(0xFF3E2A1E),
                  ),
                modifier = Modifier.height(50.dp).testTag("empty_start_challenge_button"),
              ) {
                Text(
                  text = strings.insightsEmptyCta,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
              }
            }
          }
        }
      } else {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              KpiCard(
                label = strings.insightsBestLevel,
                value = strings.levelLabel(stats.first),
                icon = Icons.Rounded.MilitaryTech,
                palette = palette,
                modifier = Modifier.weight(1f),
              )
              KpiCard(
                label = strings.insightsTotalSessions,
                value = "${sessions.size}",
                icon = Icons.Rounded.Spa,
                palette = palette,
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              val minsText =
                if (stats.second < 10.0) {
                  val tenths = (stats.second * 10).toInt() / 10.0
                  "$tenths"
                } else {
                  "${stats.second.toInt()}"
                }
              KpiCard(
                label = strings.insightsTotalMinutes,
                value = minsText,
                icon = Icons.Rounded.Schedule,
                palette = palette,
                modifier = Modifier.weight(1f),
              )
              KpiCard(
                label = strings.insightsStreak,
                value = "${stats.third}",
                icon = Icons.Rounded.LocalFireDepartment,
                palette = palette,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        item {
          LevelTrendCard(
            recent = sessions.take(10).reversed(),
            title = strings.insightsTrendTitle,
            palette = palette,
            strings = strings,
          )
        }

        item {
          Text(
            text = strings.insightsHistoryTitle,
            style =
              MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
              ),
            modifier = Modifier.padding(top = 6.dp),
          )
        }

        items(sessions, key = { it.id }) { record ->
          SessionRowCard(
            record = record,
            palette = palette,
            lang = lang,
            strings = strings,
            onShare = { onShareSession(record) },
            onDelete = { onDeleteSession(record.id) },
          )
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun KpiCard(
  label: String,
  value: String,
  icon: ImageVector,
  palette: VisualPalette,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color.White.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = palette.orbColor,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = value,
        style =
          MaterialTheme.typography.headlineMedium.copy(
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
          ),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(color = palette.textMutedOnCanvas),
      )
    }
  }
}

@Composable
private fun LevelTrendCard(
  recent: List<SessionRecord>,
  title: String,
  palette: VisualPalette,
  strings: LocalizedStrings,
) {
  val maxTier = max(4, recent.maxOfOrNull { it.maxLevel } ?: 4)
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = Color.White.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
      )
      Canvas(modifier = Modifier.fillMaxWidth().height(126.dp)) {
        val barCount = recent.size.coerceAtLeast(1)
        val slotW = size.width / barCount
        val barW = (slotW * 0.56f).coerceIn(12.dp.toPx(), 34.dp.toPx())
        val usableH = size.height - 8.dp.toPx()

        // Horizontal guide lines
        for (i in 1..maxTier) {
          val y = size.height - (i.toFloat() / maxTier) * usableH
          drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        recent.forEachIndexed { idx, rec ->
          val frac = (rec.reachedLevel.toFloat() / maxTier).coerceIn(0.12f, 1f)
          val h = usableH * frac
          val x = idx * slotW + (slotW - barW) / 2f
          val y = size.height - h
          val tierColor =
            palette.tierColors.getOrElse((rec.reachedLevel - 1).coerceAtLeast(0)) {
              palette.orbColor
            }
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(palette.orbColor, tierColor)),
            topLeft = Offset(x, y),
            size = Size(barW, h),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
          )
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = strings.levelLabel(1),
          style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.72f)),
        )
        Text(
          text = strings.levelLabel(maxTier),
          style = MaterialTheme.typography.labelSmall.copy(color = palette.orbColor),
        )
      }
    }
  }
}

@Composable
private fun SessionRowCard(
  record: SessionRecord,
  palette: VisualPalette,
  lang: AppLanguage,
  strings: LocalizedStrings,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val modeName = if (lang == AppLanguage.ZH) record.modeTitleZh else record.modeTitleEn
  val tierColor =
    palette.tierColors.getOrElse((record.reachedLevel - 1).coerceAtLeast(0)) {
      palette.tierColors.first()
    }
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color.White.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tierColor),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = strings.levelLabel(record.reachedLevel),
          style =
            MaterialTheme.typography.labelLarge.copy(
              color = Color.White,
              fontWeight = FontWeight.Bold,
            ),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = modeName,
          style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold),
        )
        Text(
          text = "${record.totalSeconds.toInt()}s · ${record.longestInhaleSeconds.toInt()}s max inhale",
          style = MaterialTheme.typography.bodyMedium.copy(color = palette.textMutedOnCanvas),
        )
      }
      IconButton(
        onClick = onShare,
        modifier = Modifier.testTag("share_session_${record.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Share,
          contentDescription = strings.sharePastCardDesc,
          tint = palette.orbColor,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_session_${record.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = strings.insightsClearRecord,
          tint = Color.White.copy(alpha = 0.72f),
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

private fun computeStreakDays(sessions: List<SessionRecord>, nowMillis: Long): Int {
  if (sessions.isEmpty()) return 0
  val dayMs = 86_400_000L
  val distinctDays = sessions.map { it.timestampMillis / dayMs }.toSet()
  val today = nowMillis / dayMs
  var cursor = if (distinctDays.contains(today)) today else today - 1
  var streak = 0
  while (distinctDays.contains(cursor)) {
    streak++
    cursor--
  }
  return streak
}
