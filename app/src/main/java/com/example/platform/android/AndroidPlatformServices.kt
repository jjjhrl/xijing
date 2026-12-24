package com.example.platform.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.WindowManager
import com.example.shared.model.AppLanguage
import com.example.shared.model.AppPreferences
import com.example.shared.model.SoundscapeType
import com.example.shared.model.VisualPalette
import com.example.shared.platform.ClockProvider
import com.example.shared.platform.PreferencesStorage
import com.example.shared.platform.ScreenAwakeController
import com.example.shared.platform.ShareHelper

class AndroidPreferencesStorage(context: Context) : PreferencesStorage {
  private val prefs =
    context.applicationContext.getSharedPreferences("xijing_prefs", Context.MODE_PRIVATE)

  override fun load(): AppPreferences =
    AppPreferences(
      palette = VisualPalette.fromId(prefs.getString("palette", VisualPalette.DAWN.id) ?: "dawn"),
      soundscape =
        SoundscapeType.entries.find { it.id == prefs.getString("soundscape", "bowl") }
          ?: SoundscapeType.SINGING_BOWL,
      hapticsEnabled = prefs.getBoolean("haptics", true),
      chimeEnabled = prefs.getBoolean("chime", true),
      keepScreenOn = prefs.getBoolean("keep_awake", true),
      language =
        AppLanguage.entries.find { it.code == prefs.getString("lang", "zh") } ?: AppLanguage.ZH,
      customLevels = prefs.getInt("custom_levels", 4).coerceIn(2, 5),
      customInhale = prefs.getFloat("custom_inhale", 4f).coerceIn(2f, 12f),
      customHold = prefs.getFloat("custom_hold", 1f).coerceIn(0f, 10f),
      customExhale = prefs.getFloat("custom_exhale", 5f).coerceIn(2f, 14f),
      customProgressive = prefs.getBoolean("custom_progressive", true),
    )

  override fun save(preferences: AppPreferences) {
    prefs.edit()
      .putString("palette", preferences.palette.id)
      .putString("soundscape", preferences.soundscape.id)
      .putBoolean("haptics", preferences.hapticsEnabled)
      .putBoolean("chime", preferences.chimeEnabled)
      .putBoolean("keep_awake", preferences.keepScreenOn)
      .putString("lang", preferences.language.code)
      .putInt("custom_levels", preferences.customLevels)
      .putFloat("custom_inhale", preferences.customInhale)
      .putFloat("custom_hold", preferences.customHold)
      .putFloat("custom_exhale", preferences.customExhale)
      .putBoolean("custom_progressive", preferences.customProgressive)
      .apply()
  }
}

class AndroidScreenAwakeController(private val activity: Activity) : ScreenAwakeController {
  override fun setKeepScreenOn(keepOn: Boolean) {
    activity.runOnUiThread {
      if (keepOn) {
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      } else {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      }
    }
  }
}

class AndroidShareHelper(private val context: Context) : ShareHelper {
  override fun shareText(title: String, body: String) {
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val chooser =
      Intent.createChooser(sendIntent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    try {
      context.startActivity(chooser)
    } catch (_: Exception) {
    }
  }

  override fun shareScoreCard(card: com.example.shared.model.ShareCardData) {
    try {
      val file = AndroidScoreCardRenderer.renderToCacheFile(context, card)
      val uri =
        androidx.core.content.FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          file,
        )
      val shareIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "image/png"
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_TEXT, card.fallbackShareBody)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      val chooser =
        Intent.createChooser(shareIntent, card.shareSheetTitle).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      context.startActivity(chooser)
    } catch (_: Exception) {
      shareText(card.shareSheetTitle, card.fallbackShareBody)
    }
  }
}

class AndroidClockProvider : ClockProvider {
  override fun nowMillis(): Long = System.currentTimeMillis()
}
