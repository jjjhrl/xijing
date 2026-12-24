package com.example.shared.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.shared.model.VisualPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Living atmospheric gradient canvas that breathes gently with the active session
 * and transitions smoothly across visual palettes.
 */
@Composable
fun AtmosphericBackground(
  palette: VisualPalette,
  orbProgress: Float,
  isRunning: Boolean,
  modifier: Modifier = Modifier,
) {
  val top by animateColorAsState(palette.topColor, tween(700), label = "bgTop")
  val mid by animateColorAsState(palette.midColor, tween(700), label = "bgMid")
  val bottom by animateColorAsState(palette.bottomColor, tween(700), label = "bgBottom")
  val glow by animateColorAsState(palette.orbGlowColor, tween(700), label = "bgGlow")

  val driftTransition = rememberInfiniteTransition(label = "bgDrift")
  val driftPhase by
    driftTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2 * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
      label = "driftPhase",
    )
  val gentlePulse by
    driftTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(5200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "gentlePulse",
    )

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val intensity = if (isRunning) orbProgress else gentlePulse * 0.25f

    // Base rich sunrise/atmosphere gradient
    drawRect(
      brush =
        Brush.verticalGradient(
          colorStops =
            arrayOf(
              0.0f to top,
              (0.46f - intensity * 0.06f) to mid,
              1.0f to bottom,
            ),
        ),
    )

    // Drifting ambient radial sheen (top-left)
    val driftX1 = w * (0.28f + 0.14f * cos(driftPhase))
    val driftY1 = h * (0.22f + 0.06f * sin(driftPhase * 0.8f))
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color.White.copy(alpha = 0.16f + intensity * 0.08f),
              Color.Transparent,
            ),
          center = Offset(driftX1, driftY1),
          radius = w * 0.72f,
        ),
      radius = w * 0.72f,
      center = Offset(driftX1, driftY1),
    )

    // Breath-synced central warm aura behind the tube
    val centerY = h * (0.52f - intensity * 0.12f)
    val auraRadius = w * (0.45f + intensity * 0.30f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              glow.copy(alpha = 0.18f + intensity * 0.18f),
              glow.copy(alpha = 0.05f + intensity * 0.05f),
              Color.Transparent,
            ),
          center = Offset(w * 0.5f, centerY),
          radius = auraRadius,
        ),
      radius = auraRadius,
      center = Offset(w * 0.5f, centerY),
    )

    // Subtle concentric breath ripple rings when active
    if (isRunning) {
      for (i in 0..2) {
        val ringRadius = w * (0.22f + i * 0.12f + orbProgress * 0.14f)
        val ringAlpha = (0.14f - i * 0.035f) * (0.5f + orbProgress * 0.5f)
        drawCircle(
          color = Color.White.copy(alpha = ringAlpha.coerceAtLeast(0.02f)),
          radius = ringRadius,
          center = Offset(w * 0.5f, h * 0.49f),
          style = Stroke(width = 1.5f),
        )
      }
    }

    // Soft floating bokeh dust motes
    val moteSeeds =
      listOf(
        Triple(0.14f, 0.30f, 3.2f),
        Triple(0.84f, 0.24f, 4.4f),
        Triple(0.20f, 0.72f, 3.8f),
        Triple(0.82f, 0.66f, 3.0f),
        Triple(0.68f, 0.42f, 2.6f),
        Triple(0.32f, 0.56f, 2.4f),
        Triple(0.12f, 0.52f, 2.2f),
        Triple(0.88f, 0.46f, 2.8f),
      )
    moteSeeds.forEachIndexed { idx, (bx, by, radiusDp) ->
      val phase = driftPhase + idx * 0.9f
      val px = w * bx + sin(phase) * 18f
      val py = h * by + cos(phase * 0.7f) * 24f - intensity * 16f
      drawCircle(
        color = Color.White.copy(alpha = 0.18f + 0.10f * sin(phase * 1.5f)),
        radius = radiusDp * density,
        center = Offset(px, py),
      )
    }
  }
}
