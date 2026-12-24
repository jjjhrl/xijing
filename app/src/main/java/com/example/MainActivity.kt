package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.example.platform.android.AndroidClockProvider
import com.example.platform.android.AndroidHapticEngine
import com.example.platform.android.AndroidPreferencesStorage
import com.example.platform.android.AndroidScreenAwakeController
import com.example.platform.android.AndroidShareHelper
import com.example.platform.android.AndroidSoundEngine
import com.example.platform.android.RoomSessionRepository
import com.example.platform.android.XijingDatabase
import com.example.shared.platform.PlatformServices
import com.example.shared.platform.ScreenAwakeController
import com.example.shared.ui.XijingApp
import com.example.shared.ui.XijingController
import com.example.shared.ui.XijingTab
import com.example.ui.theme.XijingTheme
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Android ViewModel host preserving the pure Kotlin XijingController across configuration changes.
 */
class XijingAndroidViewModel(
  private val appContext: android.content.Context,
  private val awakeBridge: ScreenAwakeBridge,
) : ViewModel() {
  private val hapticsFlag = AtomicBoolean(true)
  private val soundEngine = AndroidSoundEngine()
  private val prefsStorage = AndroidPreferencesStorage(appContext)
  private val database = XijingDatabase.getInstance(appContext)

  val controller: XijingController =
    XijingController(
      scope = viewModelScope,
      services =
        PlatformServices(
          soundEngine = soundEngine,
          hapticEngine = AndroidHapticEngine(appContext) { hapticsFlag.get() },
          sessionRepository = RoomSessionRepository(database.sessionDao()),
          preferencesStorage = prefsStorage,
          screenAwakeController = awakeBridge,
          shareHelper = AndroidShareHelper(appContext),
          clockProvider = AndroidClockProvider(),
        ),
    )

  init {
    hapticsFlag.set(controller.preferences.value.hapticsEnabled)
  }

  fun syncHapticsFlag(enabled: Boolean) {
    hapticsFlag.set(enabled)
  }

  override fun onCleared() {
    soundEngine.release()
    super.onCleared()
  }
}

class ScreenAwakeBridge : ScreenAwakeController {
  @Volatile var delegate: ScreenAwakeController? = null

  override fun setKeepScreenOn(keepOn: Boolean) {
    delegate?.setKeepScreenOn(keepOn)
  }
}

class MainActivity : ComponentActivity() {
  private val awakeBridge = ScreenAwakeBridge()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    awakeBridge.delegate = AndroidScreenAwakeController(this)

    // Light icons over the rich teal/ocean/bamboo/dusk atmospheric gradients
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    val viewModel =
      ViewModelProvider(
        this,
        object : ViewModelProvider.Factory {
          @Suppress("UNCHECKED_CAST")
          override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return XijingAndroidViewModel(applicationContext, awakeBridge) as T
          }
        },
      )[XijingAndroidViewModel::class.java]

    setContent {
      val prefs by viewModel.controller.preferences.collectAsStateWithLifecycle()
      val activeTab by viewModel.controller.activeTab.collectAsStateWithLifecycle()

      LaunchedEffect(prefs.hapticsEnabled) {
        viewModel.syncHapticsFlag(prefs.hapticsEnabled)
      }

      // Return from secondary tabs to Practice tab on system Back
      BackHandler(enabled = activeTab != XijingTab.PRACTICE) {
        viewModel.controller.navigateTo(XijingTab.PRACTICE)
      }

      XijingTheme(darkTheme = prefs.palette.isDarkBackdrop) {
        XijingApp(
          controller = viewModel.controller,
          nowMillisProvider = { System.currentTimeMillis() },
          emptyStateIllustration = { imgModifier ->
            val previewPainter =
              if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_insights_empty_1798094151785)
              } else {
                null
              }
            AsyncImage(
              model = R.drawable.img_insights_empty_1798094151785,
              contentDescription = "Mindful breathing waves",
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = imgModifier,
            )
          },
        )
      }
    }
  }

  override fun onDestroy() {
    awakeBridge.delegate = null
    super.onDestroy()
  }
}
