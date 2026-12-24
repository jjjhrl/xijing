package com.example.platform.android

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import com.example.shared.model.ShareCardData
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a crisp 1080x1440 (3:4) social-ready score card PNG directly into cacheDir/shared_cards
 * with zero storage permissions required.
 */
object AndroidScoreCardRenderer {
  private const val WIDTH = 1080
  private const val HEIGHT = 1440

  fun renderToCacheFile(context: Context, card: ShareCardData): File {
    val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawPoster(canvas, card)

    val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
    // Keep only recent generated posters to stay tidy
    dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(4)?.forEach { it.delete() }

    val outFile = File(dir, "xijing_score_${System.currentTimeMillis()}.png")
    FileOutputStream(outFile).use { stream ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
    }
    bitmap.recycle()
    return outFile
  }

  private fun drawPoster(canvas: Canvas, card: ShareCardData) {
    val palette = card.palette
    val top = palette.topColor.toArgb()
    val mid = palette.midColor.toArgb()
    val bottom = palette.bottomColor.toArgb()
    val orbColor = palette.orbColor.toArgb()
    val orbGlow = palette.orbGlowColor.toArgb()
    val rimColor = palette.rimColor.toArgb()

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 1. Atmospheric gradient background
    paint.shader =
      LinearGradient(
        0f,
        0f,
        0f,
        HEIGHT.toFloat(),
        intArrayOf(top, mid, bottom),
        floatArrayOf(0f, 0.48f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
    paint.shader = null

    // 2. Soft concentric halos centered around the capsule tube
    val centerX = WIDTH / 2f
    val tubeCenterY = 670f
    paint.shader =
      RadialGradient(
        centerX,
        tubeCenterY,
        480f,
        intArrayOf(withAlpha(orbGlow, 90), withAlpha(orbGlow, 24), Color.TRANSPARENT),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(centerX, tubeCenterY, 480f, paint)
    paint.shader = null

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2.5f
    paint.color = withAlpha(Color.WHITE, 38)
    canvas.drawCircle(centerX, tubeCenterY, 270f, paint)
    canvas.drawCircle(centerX, tubeCenterY, 370f, paint)
    paint.style = Paint.Style.FILL

    // 3. Soft ambient outer frame
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3f
    paint.color = withAlpha(Color.WHITE, 55)
    canvas.drawRoundRect(RectF(42f, 42f, WIDTH - 42f, HEIGHT - 42f), 56f, 56f, paint)
    paint.style = Paint.Style.FILL

    // 4. Brand pill & optional NEW BEST ribbon
    paint.textAlign = Paint.Align.CENTER
    paint.textSize = 32f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = withAlpha(Color.WHITE, 235)
    canvas.drawText("${card.brandTitle}  ·  ${card.modeTitle}", centerX, 134f, paint)

    if (card.newBestBadge != null) {
      val badgeRect = RectF(centerX - 108f, 162f, centerX + 108f, 214f)
      paint.color = orbColor
      canvas.drawRoundRect(badgeRect, 26f, 26f, paint)
      paint.color = Color.parseColor("#3E2A1E")
      paint.textSize = 26f
      canvas.drawText(card.newBestBadge, centerX, 198f, paint)
    }

    // 5. Big bold headline & percentile badge
    val headlineY = if (card.newBestBadge != null) 292f else 264f
    paint.color = Color.WHITE
    paint.textSize = 68f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.setShadowLayer(18f, 0f, 5f, withAlpha(Color.BLACK, 60))
    canvas.drawText(card.headlineText, centerX, headlineY, paint)
    paint.clearShadowLayer()

    // Percentile pill
    paint.textSize = 31f
    val pillW = (paint.measureText(card.percentileText) + 74f).coerceAtLeast(360f)
    val pillTop = headlineY + 34f
    val pillRect = RectF(centerX - pillW / 2f, pillTop, centerX + pillW / 2f, pillTop + 66f)
    paint.color = withAlpha(Color.WHITE, 58)
    canvas.drawRoundRect(pillRect, 33f, 33f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.color = withAlpha(Color.WHITE, 110)
    canvas.drawRoundRect(pillRect, 33f, 33f, paint)
    paint.style = Paint.Style.FILL
    paint.color = orbColor
    canvas.drawText(card.percentileText, centerX, pillTop + 44f, paint)

    // 6. Signature segmented capsule breathing tube showing the reached tier!
    val levelCount = card.maxLevel.coerceIn(2, 5)
    val reached = card.reachedLevel.coerceIn(1, levelCount)
    val tubeW = 158f
    val tubeH = 492f
    val tubeLeft = centerX - tubeW / 2f
    val tubeTop = 468f
    val tubeBottom = tubeTop + tubeH
    val corner = tubeW / 2f
    val tubeRect = RectF(tubeLeft, tubeTop, tubeLeft + tubeW, tubeBottom)

    // Soft drop shadow
    paint.color = withAlpha(Color.BLACK, 42)
    canvas.drawRoundRect(
      RectF(tubeLeft - 4f, tubeTop + 16f, tubeLeft + tubeW + 4f, tubeBottom + 16f),
      corner + 4f,
      corner + 4f,
      paint,
    )

    val clipPath = Path().apply { addRoundRect(tubeRect, corner, corner, Path.Direction.CW) }
    val save = canvas.save()
    canvas.clipPath(clipPath)

    val segH = tubeH / levelCount.toFloat()
    for (idx in 0 until levelCount) {
      val segBottom = tubeBottom - idx * segH
      val segTop = segBottom - segH
      val tierColor = palette.tierColors.getOrElse(idx) { palette.tierColors.last() }.toArgb()
      val isFilled = (idx + 1) <= reached
      paint.color = if (isFilled) tierColor else withAlpha(tierColor, 95)
      canvas.drawRect(tubeLeft, segTop, tubeLeft + tubeW, segBottom + 2f, paint)

      if (idx > 0) {
        val arcPath =
          Path().apply {
            moveTo(tubeLeft, segBottom + 12f)
            quadTo(centerX, segBottom - 26f, tubeLeft + tubeW, segBottom + 12f)
          }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.color = withAlpha(rimColor, 200)
        canvas.drawPath(arcPath, paint)
        paint.style = Paint.Style.FILL
      }
    }

    // Specular reflection stripe
    paint.shader =
      LinearGradient(
        tubeLeft + 16f,
        0f,
        tubeLeft + 44f,
        0f,
        intArrayOf(Color.TRANSPARENT, withAlpha(Color.WHITE, 62), Color.TRANSPARENT),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawRect(tubeLeft + 16f, tubeTop, tubeLeft + 44f, tubeBottom, paint)
    paint.shader = null

    // Glowing pearl positioned at the exact reached tier!
    val travelPad = tubeW * 0.50f
    val usable = tubeH - travelPad * 2f
    val frac = reached.toFloat() / levelCount.toFloat()
    val orbY = tubeBottom - travelPad - frac * usable
    val orbR = tubeW * 0.36f

    paint.shader =
      RadialGradient(
        centerX,
        orbY,
        orbR * 1.9f,
        intArrayOf(withAlpha(orbGlow, 175), Color.TRANSPARENT),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(centerX, orbY, orbR * 1.9f, paint)

    paint.shader =
      RadialGradient(
        centerX - orbR * 0.25f,
        orbY - orbR * 0.25f,
        orbR * 1.35f,
        intArrayOf(Color.WHITE, orbColor, orbGlow),
        null,
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(centerX, orbY, orbR, paint)
    paint.shader = null

    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3.5f
    paint.color = withAlpha(Color.WHITE, 230)
    canvas.drawCircle(centerX, orbY, orbR, paint)
    paint.style = Paint.Style.FILL

    canvas.restoreToCount(save)

    // Outer glass rim
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 5.5f
    paint.color = rimColor
    canvas.drawRoundRect(tubeRect, corner, corner, paint)
    paint.style = Paint.Style.FILL

    // Level labels along left side
    paint.textAlign = Paint.Align.RIGHT
    for (idx in 0 until levelCount) {
      val cy = tubeBottom - (idx + 0.5f) * segH
      val isPeak = (idx + 1) == reached
      paint.textSize = if (isPeak) 38f else 28f
      paint.typeface = Typeface.create(Typeface.DEFAULT, if (isPeak) Typeface.BOLD else Typeface.NORMAL)
      paint.color = if (isPeak) orbColor else withAlpha(Color.WHITE, 195)
      val lbl = card.allLevelLabels.getOrElse(idx) { "Lv.${idx + 1}" }
      canvas.drawText(lbl, tubeLeft - 32f, cy + 12f, paint)
      if (isPeak) {
        paint.color = orbColor
        canvas.drawCircle(tubeLeft - 16f, cy, 7f, paint)
      }
    }

    // 7. Glassmorphic Metrics Row at bottom
    val cardTop = 1042f
    val cardBottom = 1236f
    val metricsRect = RectF(92f, cardTop, WIDTH - 92f, cardBottom)
    paint.color = withAlpha(Color.WHITE, 46)
    canvas.drawRoundRect(metricsRect, 38f, 38f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.color = withAlpha(Color.WHITE, 96)
    canvas.drawRoundRect(metricsRect, 38f, 38f, paint)
    paint.style = Paint.Style.FILL

    val colW = (WIDTH - 184f) / 3f
    val cols =
      listOf(
        card.peakLevelTitle to card.levelLabel,
        card.totalTimeTitle to card.totalSecondsText,
        card.longestInhaleTitle to card.longestInhaleText,
      )
    paint.textAlign = Paint.Align.CENTER
    cols.forEachIndexed { idx, (label, value) ->
      val cx = 92f + colW * (idx + 0.5f)
      paint.color = Color.WHITE
      paint.textSize = 54f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText(value, cx, cardTop + 104f, paint)

      paint.color = withAlpha(Color.WHITE, 210)
      paint.textSize = 26f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      canvas.drawText(label, cx, cardTop + 154f, paint)
    }

    // 8. Footer tagline & date stamp
    paint.textAlign = Paint.Align.CENTER
    paint.color = Color.WHITE
    paint.textSize = 32f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    canvas.drawText(card.footerTagline, centerX, 1318f, paint)

    paint.color = withAlpha(Color.WHITE, 175)
    paint.textSize = 24f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    canvas.drawText(card.dateText, centerX, 1362f, paint)
  }

  private fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
