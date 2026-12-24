package com.example.shared.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Pure Kotlin + Compose Multiplatform compatible models.
 * Zero android.* imports so this package can move directly into commonMain.
 */
enum class BreathPhase {
  IDLE,
  PREPARE,
  INHALE,
  HOLD_IN,
  EXHALE,
  HOLD_OUT,
  COMPLETE,
}

enum class AppLanguage(val code: String, val label: String) {
  ZH("zh", "中文"),
  EN("en", "English"),
}

enum class SoundscapeType(val id: String) {
  SINGING_BOWL("bowl"),
  OCEAN_BREEZE("ocean"),
  GENTLE_RAIN("rain"),
  FOREST_WIND("forest"),
  SILENT("silent"),
}

enum class VisualPalette(
  val id: String,
  val topColor: Color,
  val midColor: Color,
  val bottomColor: Color,
  val orbColor: Color,
  val orbGlowColor: Color,
  val rimColor: Color,
  val tierColors: List<Color>,
  val textOnCanvas: Color,
  val textMutedOnCanvas: Color,
  val isDarkBackdrop: Boolean,
  val cardScrim: Color,
) {
  DAWN(
    id = "dawn",
    topColor = Color(0xFF61A895),
    midColor = Color(0xFFC59B82),
    bottomColor = Color(0xFFE58C64),
    orbColor = Color(0xFFFFF8DC),
    orbGlowColor = Color(0xFFFFE7A3),
    rimColor = Color(0xF5FFF9EE),
    tierColors =
      listOf(
        Color(0xFF7D4B2D), // 一级
        Color(0xFFC47542), // 二级
        Color(0xFFE49A6E), // 三级
        Color(0xFFF4B0C0), // 四级
        Color(0xFFFDE0E8), // 五级
      ),
    textOnCanvas = Color(0xFFFFFFFF),
    textMutedOnCanvas = Color(0xE0FFF8F0),
    isDarkBackdrop = false,
    cardScrim = Color(0x28FFFFFF),
  ),
  OCEAN(
    id = "ocean",
    topColor = Color(0xFF0D3540),
    midColor = Color(0xFF195869),
    bottomColor = Color(0xFF4298A8),
    orbColor = Color(0xFFEAFDFF),
    orbGlowColor = Color(0xFF9EEAF5),
    rimColor = Color(0xCCE0FAFF),
    tierColors =
      listOf(
        Color(0xFF0E4554),
        Color(0xFF1E6D82),
        Color(0xFF3996A8),
        Color(0xFF75C6D1),
        Color(0xFFC4EFF5),
      ),
    textOnCanvas = Color(0xFFF5FEFF),
    textMutedOnCanvas = Color(0xCCD4F1F5),
    isDarkBackdrop = true,
    cardScrim = Color(0x260A252D),
  ),
  BAMBOO(
    id = "bamboo",
    topColor = Color(0xFF2F5542),
    midColor = Color(0xFF66987B),
    bottomColor = Color(0xFFC6D4AA),
    orbColor = Color(0xFFFFFDE8),
    orbGlowColor = Color(0xFFEBFFA8),
    rimColor = Color(0xECFAFFF2),
    tierColors =
      listOf(
        Color(0xFF264736),
        Color(0xFF44755B),
        Color(0xFF6F9E82),
        Color(0xFFA7C9A5),
        Color(0xFFDCEBC8),
      ),
    textOnCanvas = Color(0xFFFFFFFF),
    textMutedOnCanvas = Color(0xE6F4FAEE),
    isDarkBackdrop = true,
    cardScrim = Color(0x261B3327),
  ),
  DUSK(
    id = "dusk",
    topColor = Color(0xFF34274A),
    midColor = Color(0xFF7A5376),
    bottomColor = Color(0xFFE39E7C),
    orbColor = Color(0xFFFFF2DD),
    orbGlowColor = Color(0xFFFFC9A8),
    rimColor = Color(0xE0FFEFE8),
    tierColors =
      listOf(
        Color(0xFF47315E),
        Color(0xFF7B4C7A),
        Color(0xFFB57285),
        Color(0xFFE3A294),
        Color(0xFFFCD8CC),
      ),
    textOnCanvas = Color(0xFFFFF8F5),
    textMutedOnCanvas = Color(0xDCFFE8DF),
    isDarkBackdrop = true,
    cardScrim = Color(0x29211730),
  ),
  ;

  companion object {
    fun fromId(id: String): VisualPalette = entries.find { it.id == id } ?: DAWN
  }
}

@Immutable
data class BreathRound(
  val levelIndex: Int, // 1-based (1..levelCount)
  val targetTier: Int, // which tier top the orb reaches (1..levelCount)
  val inhaleSeconds: Float,
  val holdInSeconds: Float = 0f,
  val exhaleSeconds: Float,
  val holdOutSeconds: Float = 0f,
) {
  val totalSeconds: Float
    get() = inhaleSeconds + holdInSeconds + exhaleSeconds + holdOutSeconds
}

@Immutable
data class BreathMode(
  val id: String,
  val titleZh: String,
  val titleEn: String,
  val headlineZh: String,
  val headlineEn: String,
  val subtitleZh: String,
  val subtitleEn: String,
  val descriptionZh: String,
  val descriptionEn: String,
  val tagZh: String,
  val tagEn: String,
  val levelCount: Int,
  val isProgressive: Boolean,
  val rounds: List<BreathRound>,
  val isCustom: Boolean = false,
) {
  val totalDurationSeconds: Int
    get() = rounds.sumOf { it.totalSeconds.toDouble() }.toInt()

  fun title(lang: AppLanguage): String = if (lang == AppLanguage.ZH) titleZh else titleEn
  fun headline(lang: AppLanguage): String = if (lang == AppLanguage.ZH) headlineZh else headlineEn
  fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.ZH) subtitleZh else subtitleEn
  fun description(lang: AppLanguage): String =
    if (lang == AppLanguage.ZH) descriptionZh else descriptionEn
  fun tag(lang: AppLanguage): String = if (lang == AppLanguage.ZH) tagZh else tagEn
}

object BreathPresets {
  val LEVEL_4_CHALLENGE =
    BreathMode(
      id = "tier4_challenge",
      titleZh = "四级呼吸挑战",
      titleEn = "Level 4 Challenge",
      headlineZh = "你能否呼吸到第四级",
      headlineEn = "Can you reach Level 4?",
      subtitleZh = "仅有 2% 的人可以",
      subtitleEn = "Only 2% of people can",
      descriptionZh = "复刻经典阶梯式肺活量挑战：从一级到四级逐轮拉长吸气与呼气节奏。",
      descriptionEn =
        "The iconic progressive lung capacity test: inhale and exhale deeper from Level 1 up to Level 4.",
      tagZh = "热门挑战",
      tagEn = "Viral",
      levelCount = 4,
      isProgressive = true,
      rounds =
        listOf(
          BreathRound(levelIndex = 1, targetTier = 1, inhaleSeconds = 3.5f, exhaleSeconds = 3.5f),
          BreathRound(levelIndex = 2, targetTier = 2, inhaleSeconds = 7.0f, exhaleSeconds = 7.0f),
          BreathRound(levelIndex = 3, targetTier = 3, inhaleSeconds = 11.0f, exhaleSeconds = 11.0f),
          BreathRound(levelIndex = 4, targetTier = 4, inhaleSeconds = 14.0f, exhaleSeconds = 14.0f),
        ),
    )

  val LEVEL_5_MASTER =
    BreathMode(
      id = "tier5_master",
      titleZh = "五级宗师试炼",
      titleEn = "Level 5 Master",
      headlineZh = "向第五级巅峰呼吸进发",
      headlineEn = "Ascend to Level 5",
      subtitleZh = "专为深息进阶者设计",
      subtitleEn = "Built for deep-breath masters",
      descriptionZh = "五段渐进肺容训练，含短暂屏息停顿，唤醒横膈膜深层控制力。",
      descriptionEn =
        "Five progressive waves with gentle breath holds to unlock diaphragmatic control.",
      tagZh = "极限进阶",
      tagEn = "Master",
      levelCount = 5,
      isProgressive = true,
      rounds =
        listOf(
          BreathRound(1, 1, inhaleSeconds = 4f, holdInSeconds = 1f, exhaleSeconds = 4f),
          BreathRound(2, 2, inhaleSeconds = 7f, holdInSeconds = 1.5f, exhaleSeconds = 7f),
          BreathRound(3, 3, inhaleSeconds = 10f, holdInSeconds = 2f, exhaleSeconds = 10f),
          BreathRound(4, 4, inhaleSeconds = 13f, holdInSeconds = 2f, exhaleSeconds = 13f),
          BreathRound(5, 5, inhaleSeconds = 16f, holdInSeconds = 2f, exhaleSeconds = 16f),
        ),
    )

  val SLEEP_478 =
    BreathMode(
      id = "sleep_478",
      titleZh = "4-7-8 安眠呼吸",
      titleEn = "4-7-8 Rest",
      headlineZh = "放空思绪，沉入安宁",
      headlineEn = "Release & Drift Off",
      subtitleZh = "4 秒吸 · 7 秒屏 · 8 秒呼",
      subtitleEn = "4s In · 7s Hold · 8s Out",
      descriptionZh = "经典的副交感神经安抚法，4 轮循环帮助心率平缓、快速进入休息状态。",
      descriptionEn =
        "Calms the nervous system across 4 restorative cycles to prepare mind and body for rest.",
      tagZh = "助眠放松",
      tagEn = "Sleep",
      levelCount = 4,
      isProgressive = false,
      rounds =
        (1..4).map { round ->
          BreathRound(
            levelIndex = round,
            targetTier = 4,
            inhaleSeconds = 4f,
            holdInSeconds = 7f,
            exhaleSeconds = 8f,
          )
        },
    )

  val BOX_BREATH =
    BreathMode(
      id = "box_4444",
      titleZh = "方块专注呼吸",
      titleEn = "Box Focus",
      headlineZh = "四拍等长，稳住心流",
      headlineEn = "Steady Four-Count Flow",
      subtitleZh = "吸 4 · 屏 4 · 呼 4 · 停 4",
      subtitleEn = "4s In · 4s Hold · 4s Out · 4s Rest",
      descriptionZh = "等长呼吸节拍帮助快速清除杂念，适合工作前、演讲前或运动后恢复。",
      descriptionEn =
        "Balanced four-phase rhythm used to sharpen focus and dissolve tension quickly.",
      tagZh = "专注平衡",
      tagEn = "Focus",
      levelCount = 4,
      isProgressive = false,
      rounds =
        (1..4).map { round ->
          BreathRound(
            levelIndex = round,
            targetTier = 4,
            inhaleSeconds = 4f,
            holdInSeconds = 4f,
            exhaleSeconds = 4f,
            holdOutSeconds = 4f,
          )
        },
    )

  val COHERENT_RESONANCE =
    BreathMode(
      id = "coherent_55",
      titleZh = "心流共振呼吸",
      titleEn = "Coherent Flow",
      headlineZh = "与身体频率温柔同频",
      headlineEn = "Find Your Resonance",
      subtitleZh = "5.5 秒吸 · 5.5 秒呼",
      subtitleEn = "5.5s In · 5.5s Out",
      descriptionZh = "每分钟约 5.5 次的黄金呼吸频率，带来丝滑连贯的心肺共振体验。",
      descriptionEn =
        "Smooth 5.5-second waves for optimal heart-rate variability and calm clarity.",
      tagZh = "日常养护",
      tagEn = "Balance",
      levelCount = 4,
      isProgressive = false,
      rounds =
        (1..5).map { round ->
          BreathRound(
            levelIndex = round,
            targetTier = 4,
            inhaleSeconds = 5.5f,
            exhaleSeconds = 5.5f,
          )
        },
    )

  val ALL: List<BreathMode> =
    listOf(
      LEVEL_4_CHALLENGE,
      LEVEL_5_MASTER,
      SLEEP_478,
      BOX_BREATH,
      COHERENT_RESONANCE,
    )

  fun buildCustomMode(
    levelCount: Int,
    baseInhale: Float,
    holdIn: Float,
    baseExhale: Float,
    progressive: Boolean,
  ): BreathMode {
    val safeLevels = levelCount.coerceIn(2, 5)
    val rounds =
      (1..safeLevels).map { index ->
        val factor = if (progressive) 1f + (index - 1) * 0.7f else 1f
        BreathRound(
          levelIndex = index,
          targetTier = if (progressive) index else safeLevels,
          inhaleSeconds = ((baseInhale * factor) * 2).toInt() / 2f,
          holdInSeconds = holdIn,
          exhaleSeconds = ((baseExhale * factor) * 2).toInt() / 2f,
        )
      }
    return BreathMode(
      id = "custom_mode",
      titleZh = "自定义节奏",
      titleEn = "Custom Rhythm",
      headlineZh = "你的专属呼吸曲线",
      headlineEn = "Your Custom Breath Curve",
      subtitleZh =
        if (progressive) "$safeLevels 级渐进 · 起始 ${baseInhale.toInt()}s"
        else "$safeLevels 轮 · ${baseInhale.toInt()}-${holdIn.toInt()}-${baseExhale.toInt()}",
      subtitleEn =
        if (progressive) "$safeLevels Progressive · Start ${baseInhale.toInt()}s"
        else "$safeLevels Cycles · ${baseInhale.toInt()}-${holdIn.toInt()}-${baseExhale.toInt()}",
      descriptionZh = "按你的肺活量与当日状态自由定制的专属训练。",
      descriptionEn = "Tailored pacing crafted to match your lung capacity today.",
      tagZh = "自定义",
      tagEn = "Custom",
      levelCount = safeLevels,
      isProgressive = progressive,
      rounds = rounds,
      isCustom = true,
    )
  }
}

@Immutable
data class BreathSessionState(
  val mode: BreathMode = BreathPresets.LEVEL_4_CHALLENGE,
  val phase: BreathPhase = BreathPhase.IDLE,
  val currentRoundIndex: Int = 0, // 0-based
  val isRunning: Boolean = false,
  val isPaused: Boolean = false,
  /**
   * Normalized vertical orb position inside the capsule tube: 0f = bottom floor, 1f = top cap.
   */
  val orbProgress: Float = 0f,
  val phaseProgress: Float = 0f,
  val phaseRemainingSeconds: Float = 0f,
  val phaseElapsedSeconds: Float = 0f,
  val totalElapsedSeconds: Float = 0f,
  val highestReachedLevel: Int = 0,
  val longestInhaleSeconds: Float = 0f,
  val lastCompletedEarly: Boolean = false,
  val isNewBest: Boolean = false,
  val showResultDialog: Boolean = false,
) {
  val currentRound: BreathRound
    get() = mode.rounds.getOrElse(currentRoundIndex) { mode.rounds.last() }

  val totalRounds: Int
    get() = mode.rounds.size

  val activeDisplayLevel: Int
    get() =
      when {
        phase == BreathPhase.IDLE || phase == BreathPhase.PREPARE -> 0
        else -> {
          val raw = (orbProgress * mode.levelCount + 0.12f).toInt()
          raw.coerceIn(1, mode.levelCount)
        }
      }
}

@Immutable
data class SessionRecord(
  val id: Long = 0L,
  val modeId: String,
  val modeTitleZh: String,
  val modeTitleEn: String,
  val reachedLevel: Int,
  val maxLevel: Int,
  val totalSeconds: Float,
  val longestInhaleSeconds: Float,
  val completedAll: Boolean,
  val timestampMillis: Long,
)

@Immutable
data class AppPreferences(
  val palette: VisualPalette = VisualPalette.DAWN,
  val soundscape: SoundscapeType = SoundscapeType.SINGING_BOWL,
  val hapticsEnabled: Boolean = true,
  val chimeEnabled: Boolean = true,
  val keepScreenOn: Boolean = true,
  val language: AppLanguage = AppLanguage.ZH,
  val customLevels: Int = 4,
  val customInhale: Float = 4f,
  val customHold: Float = 1f,
  val customExhale: Float = 5f,
  val customProgressive: Boolean = true,
)

@Immutable
data class ShareCardData(
  val brandTitle: String,
  val modeTitle: String,
  val headlineText: String,
  val percentileText: String,
  val reachedLevel: Int,
  val maxLevel: Int,
  val levelLabel: String,
  val allLevelLabels: List<String>,
  val totalSecondsText: String,
  val longestInhaleText: String,
  val peakLevelTitle: String,
  val totalTimeTitle: String,
  val longestInhaleTitle: String,
  val footerTagline: String,
  val dateText: String,
  val newBestBadge: String?,
  val palette: VisualPalette,
  val shareSheetTitle: String,
  val fallbackShareBody: String,
)
