package com.example.shared.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shared.model.BreathMode
import com.example.shared.model.BreathPhase
import com.example.shared.model.LocalizedStrings
import com.example.shared.model.VisualPalette
import kotlin.math.PI
import kotlin.math.sin

/**
 * Iconic vertical segmented capsule breathing tube with fluid glowing levels,
 * glass specular reflection, target marker, and luminous rising ivory orb.
 */
@Composable
fun BreathingTubeCanvas(
  mode: BreathMode,
  phase: BreathPhase,
  orbProgress: Float,
  targetTier: Int,
  isRunning: Boolean,
  palette: VisualPalette,
  strings: LocalizedStrings,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val infinite = rememberInfiniteTransition(label = "tubeGlow")
  val idleFloat by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "idleFloat",
    )
  val shimmerAngle by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2 * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(5400, easing = LinearEasing), RepeatMode.Restart),
      label = "shimmerAngle",
    )

  val levelCount = mode.levelCount.coerceIn(2, 5)
  val tierColors =
    List(levelCount) { idx ->
      palette.tierColors.getOrElse(idx) { palette.tierColors.last() }
    }

  Box(
    modifier = modifier.fillMaxHeight().widthIn(max = 360.dp).padding(vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val canvasW = size.width
      val canvasH = size.height

      // Keep elegant capsule proportions regardless of device aspect ratio
      val tubeHeight = (canvasH * 0.90f).coerceAtLeast(160f)
      val tubeWidth = (tubeHeight * 0.255f).coerceIn(58.dp.toPx(), minOf(98.dp.toPx(), canvasW * 0.36f))
      val tubeLeft = (canvasW - tubeWidth) / 2f
      val tubeTop = (canvasH - tubeHeight) / 2f
      val tubeBottom = tubeTop + tubeHeight
      val cornerRadius = tubeWidth / 2f
      val capsuleRect = Rect(tubeLeft, tubeTop, tubeLeft + tubeWidth, tubeBottom)
      val capsulePath =
        Path().apply {
          addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
              rect = capsuleRect,
              cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            ),
          )
        }

      // 1. Soft atmospheric backdrop shadow/glow behind capsule
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.14f),
        topLeft = Offset(tubeLeft - 2.dp.toPx(), tubeTop + 10.dp.toPx()),
        size = Size(tubeWidth + 4.dp.toPx(), tubeHeight + 2.dp.toPx()),
        cornerRadius = CornerRadius(cornerRadius + 2.dp.toPx(), cornerRadius + 2.dp.toPx()),
      )
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors =
              listOf(
                palette.orbGlowColor.copy(alpha = 0.22f + orbProgress * 0.18f),
                Color.White.copy(alpha = 0.08f),
              ),
          ),
        topLeft = Offset(tubeLeft - 6.dp.toPx(), tubeTop - 6.dp.toPx()),
        size = Size(tubeWidth + 12.dp.toPx(), tubeHeight + 12.dp.toPx()),
        cornerRadius = CornerRadius(cornerRadius + 6.dp.toPx(), cornerRadius + 6.dp.toPx()),
      )

      // 2. Segmented capsule interior clipped smoothly to the outer capsule shape
      val segHeight = tubeHeight / levelCount.toFloat()
      val effectiveProgress =
        if (isRunning) orbProgress else (idleFloat * 0.035f)
      val activeLevel = (effectiveProgress * levelCount + 0.08f).toInt().coerceIn(0, levelCount)

      clipPath(capsulePath) {
        // Draw each tier from bottom (index 0 = 一级) to top (levelCount - 1 = 四级/五级)
        for (idx in 0 until levelCount) {
          val segBottom = tubeBottom - idx * segHeight
          val segTop = segBottom - segHeight
          val baseColor = tierColors[idx]
          val isReached = isRunning && idx < activeLevel
          val litColor =
            if (isReached) lerp(baseColor, Color.White, 0.18f) else baseColor

          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    lerp(litColor, Color.White, 0.10f),
                    litColor,
                    lerp(litColor, Color.Black, 0.09f),
                  ),
                startY = segTop,
                endY = segBottom,
              ),
            topLeft = Offset(tubeLeft, segTop),
            size = Size(tubeWidth, segHeight + 2f),
          )
        }

        // Dynamic rising breath-energy mist fill from bottom up to current orb level
        val orbTravelPad = tubeWidth * 0.50f
        val usableTravel = (tubeHeight - orbTravelPad * 2f).coerceAtLeast(1f)
        val orbY = tubeBottom - orbTravelPad - (effectiveProgress.coerceIn(0f, 1f) * usableTravel)

        if (effectiveProgress > 0.01f) {
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    palette.orbGlowColor.copy(alpha = 0.42f),
                    palette.orbColor.copy(alpha = 0.14f),
                    Color.Transparent,
                  ),
                startY = orbY - 12.dp.toPx(),
                endY = tubeBottom,
              ),
            topLeft = Offset(tubeLeft, orbY),
            size = Size(tubeWidth, tubeBottom - orbY),
          )
        }

        // Crisp domed arc dividers between tiers — iconic visual nod to the video!
        for (idx in 1 until levelCount) {
          val dividerY = tubeBottom - idx * segHeight
          val arcLift = cornerRadius * 0.42f
          val arcPath =
            Path().apply {
              moveTo(tubeLeft - 1f, dividerY + arcLift * 0.35f)
              quadraticTo(
                tubeLeft + tubeWidth / 2f,
                dividerY - arcLift * 0.9f,
                tubeLeft + tubeWidth + 1f,
                dividerY + arcLift * 0.35f,
              )
            }
          drawPath(
            path = arcPath,
            color = palette.rimColor.copy(alpha = 0.78f),
            style = Stroke(width = 2.dp.toPx()),
          )
        }

        // Subtle glass specular reflection strip on left inner edge
        drawRect(
          brush =
            Brush.horizontalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.02f),
                  Color.White.copy(alpha = 0.24f),
                  Color.White.copy(alpha = 0.02f),
                ),
              startX = tubeLeft + tubeWidth * 0.10f,
              endX = tubeLeft + tubeWidth * 0.24f,
            ),
          topLeft = Offset(tubeLeft + tubeWidth * 0.10f, tubeTop),
          size = Size(tubeWidth * 0.14f, tubeHeight),
        )

        // Subtle wake trail behind moving orb
        if (isRunning && (phase == BreathPhase.INHALE || phase == BreathPhase.EXHALE)) {
          val trailHeight = tubeWidth * 0.95f
          val trailStart =
            if (phase == BreathPhase.INHALE) orbY else (orbY - trailHeight).coerceAtLeast(tubeTop)
          val colors =
            if (phase == BreathPhase.INHALE) {
              listOf(palette.orbColor.copy(alpha = 0.35f), Color.Transparent)
            } else {
              listOf(Color.Transparent, palette.orbColor.copy(alpha = 0.30f))
            }
          drawRect(
            brush = Brush.verticalGradient(colors = colors, startY = trailStart, endY = trailStart + trailHeight),
            topLeft = Offset(tubeLeft + tubeWidth * 0.15f, trailStart),
            size = Size(tubeWidth * 0.70f, trailHeight),
          )
        }

        // Dashed target-tier ceiling indicator line for the active round (aligned to orb peak)
        if (isRunning && targetTier in 1..levelCount && mode.isProgressive) {
          val targetFraction = targetTier.toFloat() / levelCount.toFloat()
          val targetY = tubeBottom - orbTravelPad - (targetFraction * usableTravel)
          drawLine(
            color = Color.White.copy(alpha = 0.76f),
            start = Offset(tubeLeft + 6.dp.toPx(), targetY),
            end = Offset(tubeLeft + tubeWidth - 6.dp.toPx(), targetY),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
          )
        }

        // 3. The glowing luminous pearl orb
        val orbPulse =
          when (phase) {
            BreathPhase.INHALE -> 1.0f + 0.05f * sin(shimmerAngle * 2f)
            BreathPhase.HOLD_IN -> 1.04f + 0.04f * sin(shimmerAngle * 3f)
            else -> 1.0f + 0.02f * idleFloat
          }
        val orbRadius = (tubeWidth * 0.39f) * orbPulse
        val orbCenter = Offset(tubeLeft + tubeWidth / 2f, orbY)

        // Outer soft luminous halo
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  palette.orbGlowColor.copy(alpha = 0.65f),
                  palette.orbGlowColor.copy(alpha = 0.18f),
                  Color.Transparent,
                ),
              center = orbCenter,
              radius = orbRadius * 1.9f,
            ),
          radius = orbRadius * 1.9f,
          center = orbCenter,
        )

        // Pearl sphere body with soft inner 3D shading
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color.White,
                  palette.orbColor,
                  lerp(palette.orbGlowColor, palette.tierColors.first(), 0.18f),
                ),
              center = Offset(orbCenter.x - orbRadius * 0.25f, orbCenter.y - orbRadius * 0.28f),
              radius = orbRadius * 1.35f,
            ),
          radius = orbRadius,
          center = orbCenter,
        )

        // Specular crescent sheen on top-left of pearl
        drawCircle(
          color = Color.White.copy(alpha = 0.72f),
          radius = orbRadius * 0.24f,
          center = Offset(orbCenter.x - orbRadius * 0.30f, orbCenter.y - orbRadius * 0.30f),
        )

        // Delicate outer ring around pearl for crisp contrast on bright top tiers
        drawCircle(
          color = Color.White.copy(alpha = 0.85f),
          radius = orbRadius,
          center = orbCenter,
          style = Stroke(width = 1.6.dp.toPx()),
        )
      }

      // 4. Outer capsule crisp glass border rim
      drawRoundRect(
        color = palette.rimColor,
        topLeft = Offset(tubeLeft, tubeTop),
        size = Size(tubeWidth, tubeHeight),
        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
        style = Stroke(width = 2.6.dp.toPx()),
      )

      // 5. Tier labels on the LEFT (一级 / 二级 / 三级 / 四级 / 五级)
      for (idx in 0 until levelCount) {
        val levelNum = idx + 1
        val segCenterY = tubeBottom - (idx + 0.5f) * segHeight
        val isActive = isRunning && levelNum == activeLevel
        val isTarget = isRunning && mode.isProgressive && levelNum == targetTier
        val label = strings.levelLabel(levelNum)
        val style =
          TextStyle(
            color =
              when {
                isActive -> Color.White
                isTarget -> palette.orbColor
                else -> Color.White.copy(alpha = 0.82f)
              },
            fontSize = if (isActive) 18.sp else 15.sp,
            fontWeight = if (isActive || isTarget) FontWeight.Bold else FontWeight.SemiBold,
          )
        val measured = textMeasurer.measure(label, style)
        val xPos = (tubeLeft - measured.size.width - 18.dp.toPx()).coerceAtLeast(4f)
        val yPos = segCenterY - measured.size.height / 2f

        // Active glow dot between label and tube
        if (isActive || isTarget) {
          drawCircle(
            color = if (isActive) palette.orbColor else Color.White.copy(alpha = 0.7f),
            radius = if (isActive) 4.dp.toPx() else 2.5.dp.toPx(),
            center = Offset(tubeLeft - 9.dp.toPx(), segCenterY),
          )
        }
        drawText(textLayoutResult = measured, topLeft = Offset(xPos, yPos))
      }

      // 6. Subtle duration markers on the RIGHT for progressive challenges (3.5s / 7s / 11s / 14s)
      if (mode.isProgressive) {
        for (idx in 0 until levelCount) {
          val round = mode.rounds.getOrNull(idx) ?: continue
          val segCenterY = tubeBottom - (idx + 0.5f) * segHeight
          val isCurrent = isRunning && (idx + 1) == targetTier
          val durText =
            if (round.inhaleSeconds % 1f == 0f) "${round.inhaleSeconds.toInt()}s"
            else "${round.inhaleSeconds}s"
          val style =
            TextStyle(
              color = if (isCurrent) palette.orbColor else Color.White.copy(alpha = 0.65f),
              fontSize = if (isCurrent) 14.sp else 12.sp,
              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            )
          val measured = textMeasurer.measure(durText, style)
          val xPos = tubeLeft + tubeWidth + 14.dp.toPx()
          if (xPos + measured.size.width < canvasW - 2f) {
            drawText(
              textLayoutResult = measured,
              topLeft = Offset(xPos, segCenterY - measured.size.height / 2f),
            )
          }
        }
      }
    }
  }
}
