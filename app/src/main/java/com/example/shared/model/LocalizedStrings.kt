package com.example.shared.model

import androidx.compose.runtime.Immutable

/**
 * Pure Kotlin localized copy catalog (ZH / EN) so shared Compose Multiplatform UI
 * requires zero Android R.string references.
 */
@Immutable
data class LocalizedStrings(
  val appName: String,
  val navPractice: String,
  val navModes: String,
  val navInsights: String,
  val phaseReady: String,
  val phasePrepare: String,
  val phaseInhale: String,
  val phaseHoldIn: String,
  val phaseExhale: String,
  val phaseHoldOut: String,
  val phaseComplete: String,
  val btnStart: String,
  val btnPause: String,
  val btnResume: String,
  val btnReset: String,
  val btnStopHere: String,
  val btnTryAgain: String,
  val btnDone: String,
  val btnShare: String,
  val roundLabel: (Int, Int) -> String,
  val levelLabel: (Int) -> String,
  val resultTitle: String,
  val resultSubtitleFull: String,
  val resultSubtitlePartial: String,
  val resultPeakLevel: String,
  val resultTotalTime: String,
  val resultLongestInhale: String,
  val resultPromptHint: String,
  val percentileMessage: (Int, Int) -> String,
  val shareMessage: (String, Int, Int, Int) -> String,
  val modesHeader: String,
  val modesSubheader: String,
  val customBuilderTitle: String,
  val customLevelsLabel: String,
  val customInhaleLabel: String,
  val customHoldLabel: String,
  val customExhaleLabel: String,
  val customProgressiveLabel: String,
  val applyCustomButton: String,
  val insightsHeader: String,
  val insightsSubheader: String,
  val insightsBestLevel: String,
  val insightsTotalMinutes: String,
  val insightsTotalSessions: String,
  val insightsStreak: String,
  val insightsTrendTitle: String,
  val insightsHistoryTitle: String,
  val insightsEmptyTitle: String,
  val insightsEmptyBody: String,
  val insightsEmptyCta: String,
  val insightsClearRecord: String,
  val settingsTitle: String,
  val settingsThemeLabel: String,
  val settingsSoundLabel: String,
  val settingsHapticsLabel: String,
  val settingsHapticsDesc: String,
  val settingsChimeLabel: String,
  val settingsChimeDesc: String,
  val settingsKeepAwakeLabel: String,
  val settingsKeepAwakeDesc: String,
  val settingsLanguageLabel: String,
  val soundBowl: String,
  val soundOcean: String,
  val soundRain: String,
  val soundForest: String,
  val soundSilent: String,
  val btnShareCard: String,
  val newBestLabel: String,
  val cardHeadline: (Int) -> String,
  val cardFooter: String,
  val sharePastCardDesc: String,
  val paletteName: (VisualPalette) -> String,
  val kmpBadgeTitle: String,
  val kmpBadgeBody: String,
)

object StringsCatalog {
  val ZH =
    LocalizedStrings(
      appName = "息境",
      navPractice = "呼吸",
      navModes = "模式",
      navInsights = "记录",
      phaseReady = "准备开始",
      phasePrepare = "轻柔准备",
      phaseInhale = "吸气",
      phaseHoldIn = "屏息",
      phaseExhale = "呼气",
      phaseHoldOut = "放松",
      phaseComplete = "挑战完成",
      btnStart = "开始挑战",
      btnPause = "暂停",
      btnResume = "继续",
      btnReset = "重置",
      btnStopHere = "记录当前等级",
      btnTryAgain = "再挑战一次",
      btnDone = "收下成果",
      btnShare = "分享战绩",
      roundLabel = { current, total -> "第 $current / $total 轮" },
      levelLabel = { index ->
        when (index) {
          1 -> "一级"
          2 -> "二级"
          3 -> "三级"
          4 -> "四级"
          5 -> "五级"
          else -> "${index}级"
        }
      },
      resultTitle = "呼吸挑战战报",
      resultSubtitleFull = "你已抵达本轮巅峰，呼吸控制力惊人！",
      resultSubtitlePartial = "很棒的尝试，每次深息都在拓展肺活量。",
      resultPeakLevel = "达到等级",
      resultTotalTime = "本次时长",
      resultLongestInhale = "最长吸气",
      resultPromptHint = "留下你的等级记录，下次向更高阶发起挑战",
      percentileMessage = { reached, max ->
        when {
          reached >= max && max >= 5 -> "超越 99% 的挑战者 · 大师级控息"
          reached >= max -> "仅有 2% 的人能完整抵达这一级！"
          reached == max - 1 -> "非常出色，距离巅峰仅一步之遥"
          reached >= 2 -> "稳步进阶中，多练习几次即可突破"
          else -> "热身成功，放松双肩再来一轮吧"
        }
      },
      shareMessage = { modeTitle, reached, max, seconds ->
        "我在「息境」完成了「$modeTitle」，呼吸抵达第 $reached/$max 级，累计深息 ${seconds} 秒。你也来试试能否呼吸到第四级？"
      },
      modesHeader = "呼吸法库",
      modesSubheader = "选择一种节拍，或自由定制你的阶梯曲线",
      customBuilderTitle = "自定义阶梯",
      customLevelsLabel = "阶梯级数",
      customInhaleLabel = "起始吸气",
      customHoldLabel = "屏息停顿",
      customExhaleLabel = "起始呼气",
      customProgressiveLabel = "逐轮递增时长",
      applyCustomButton = "启用并开始",
      insightsHeader = "息境足迹",
      insightsSubheader = "每一口有意识的呼吸，都在重塑平静",
      insightsBestLevel = "最高等级",
      insightsTotalMinutes = "累计分钟",
      insightsTotalSessions = "挑战次数",
      insightsStreak = "连续天数",
      insightsTrendTitle = "近期等级走势",
      insightsHistoryTitle = "历史记录",
      insightsEmptyTitle = "还没有呼吸记录",
      insightsEmptyBody = "完成一次阶梯呼吸挑战，这里将记录你的最高等级与成长曲线。",
      insightsEmptyCta = "开启首次挑战",
      insightsClearRecord = "删除记录",
      settingsTitle = "体验设置",
      settingsThemeLabel = "光影主题",
      settingsSoundLabel = "环境音景（实时合成）",
      settingsHapticsLabel = "触觉律动",
      settingsHapticsDesc = "在吸气与呼气切换瞬间给予轻柔震动提示",
      settingsChimeLabel = "颂钵转场音",
      settingsChimeDesc = "进入新层级与相位切换时敲响泛音铃声",
      settingsKeepAwakeLabel = "练习时屏幕常亮",
      settingsKeepAwakeDesc = "避免挑战中途自动息屏打断节奏",
      settingsLanguageLabel = "界面语言",
      soundBowl = "空灵钵音",
      soundOcean = "海浪白噪",
      soundRain = "静夜细雨",
      soundForest = "竹林清风",
      soundSilent = "纯粹静音",
      btnShareCard = "分享战报图",
      newBestLabel = "新纪录!",
      cardHeadline = { level -> "我呼吸到了第 $level 级" },
      cardFooter = "息境 · 来测测你的肺活量",
      sharePastCardDesc = "生成并分享战报图片",
      paletteName = { palette ->
        when (palette) {
          VisualPalette.DAWN -> "晨曦"
          VisualPalette.OCEAN -> "深海"
          VisualPalette.BAMBOO -> "翠竹"
          VisualPalette.DUSK -> "暮光"
        }
      },
      kmpBadgeTitle = "多平台共享架构",
      kmpBadgeBody = "核心呼吸引擎、状态流与 Compose UI 与平台能力完全解耦，可无缝扩展至 iOS、桌面端与 Web。",
    )

  val EN =
    LocalizedStrings(
      appName = "Xijing Breath",
      navPractice = "Breathe",
      navModes = "Modes",
      navInsights = "Insights",
      phaseReady = "Ready",
      phasePrepare = "Settle In",
      phaseInhale = "Inhale",
      phaseHoldIn = "Hold",
      phaseExhale = "Exhale",
      phaseHoldOut = "Rest",
      phaseComplete = "Complete",
      btnStart = "Start Challenge",
      btnPause = "Pause",
      btnResume = "Resume",
      btnReset = "Reset",
      btnStopHere = "Log This Level",
      btnTryAgain = "Try Again",
      btnDone = "Done",
      btnShare = "Share",
      roundLabel = { current, total -> "Round $current / $total" },
      levelLabel = { index -> "Lv.$index" },
      resultTitle = "Breath Summary",
      resultSubtitleFull = "You reached the summit with remarkable breath control.",
      resultSubtitlePartial = "Great session — every deep breath expands your capacity.",
      resultPeakLevel = "Peak Level",
      resultTotalTime = "Total Time",
      resultLongestInhale = "Best Inhale",
      resultPromptHint = "Save your tier and return stronger next round",
      percentileMessage = { reached, max ->
        when {
          reached >= max && max >= 5 -> "Top 1% mastery · Extraordinary calm"
          reached >= max -> "Only 2% reach this summit cleanly!"
          reached == max - 1 -> "So close — one calm step from the top"
          reached >= 2 -> "Steady progress — try once more to break through"
          else -> "Warm-up complete — relax your shoulders and climb"
        }
      },
      shareMessage = { modeTitle, reached, max, seconds ->
        "I reached Level $reached/$max in $modeTitle on Xijing Breath (${seconds}s mindful breathing). Can you reach Level 4?"
      },
      modesHeader = "Breath Library",
      modesSubheader = "Pick a guided rhythm or sculpt your own ladder",
      customBuilderTitle = "Custom Ladder",
      customLevelsLabel = "Levels",
      customInhaleLabel = "Base Inhale",
      customHoldLabel = "Hold Time",
      customExhaleLabel = "Base Exhale",
      customProgressiveLabel = "Progressive Escalation",
      applyCustomButton = "Apply & Breathe",
      insightsHeader = "Your Journey",
      insightsSubheader = "Every conscious breath restores quiet balance",
      insightsBestLevel = "Best Level",
      insightsTotalMinutes = "Minutes",
      insightsTotalSessions = "Sessions",
      insightsStreak = "Day Streak",
      insightsTrendTitle = "Recent Level Trend",
      insightsHistoryTitle = "History",
      insightsEmptyTitle = "No Sessions Yet",
      insightsEmptyBody =
        "Complete your first breathing challenge to track peak levels and progress over time.",
      insightsEmptyCta = "Start First Challenge",
      insightsClearRecord = "Delete session",
      settingsTitle = "Preferences",
      settingsThemeLabel = "Atmosphere",
      settingsSoundLabel = "Synthesized Soundscape",
      settingsHapticsLabel = "Haptic Pacing",
      settingsHapticsDesc = "Subtle tactile pulse when switching inhale and exhale",
      settingsChimeLabel = "Singing Bowl Chimes",
      settingsChimeDesc = "Soft harmonic chime at each phase and level transition",
      settingsKeepAwakeLabel = "Keep Screen Awake",
      settingsKeepAwakeDesc = "Prevent display sleep during active breathing rounds",
      settingsLanguageLabel = "Language",
      soundBowl = "Bowl Drone",
      soundOcean = "Ocean Mist",
      soundRain = "Soft Rain",
      soundForest = "Forest Wind",
      soundSilent = "Silent",
      btnShareCard = "Share Card",
      newBestLabel = "NEW BEST",
      cardHeadline = { level -> "I reached Level $level" },
      cardFooter = "Xijing Breath · Test your lungs",
      sharePastCardDesc = "Share score card image",
      paletteName = { palette ->
        when (palette) {
          VisualPalette.DAWN -> "Dawn"
          VisualPalette.OCEAN -> "Abyss"
          VisualPalette.BAMBOO -> "Bamboo"
          VisualPalette.DUSK -> "Dusk"
        }
      },
      kmpBadgeTitle = "Multiplatform Ready",
      kmpBadgeBody =
        "Core breathing engine, state flows, and Compose UI are decoupled behind platform contracts for Android, iOS, Desktop, and Web.",
    )

  fun forLanguage(language: AppLanguage): LocalizedStrings =
    if (language == AppLanguage.ZH) ZH else EN
}
