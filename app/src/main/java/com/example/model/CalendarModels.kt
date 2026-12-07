package com.example.model

import java.util.Calendar
import java.util.Locale

enum class AppLanguage(val code: String, val shortLabel: String, val nativeName: String) {
  ENGLISH("en", "EN", "English"),
  HINDI("hi", "हिं", "हिन्दी"),
  HINGLISH("hi_latn", "HI-EN", "Hinglish"),
}

data class AppDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int,   // 1..31
) : Comparable<AppDate> {

  fun toCalendar(): Calendar =
    Calendar.getInstance().apply {
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

  fun plusDays(days: Int): AppDate {
    val cal = toCalendar()
    cal.add(Calendar.DAY_OF_MONTH, days)
    return fromCalendar(cal)
  }

  fun dayOfWeekIndex(): Int = toCalendar().get(Calendar.DAY_OF_WEEK)

  fun dayOfWeekTwoLetter(language: AppLanguage = AppLanguage.ENGLISH): String =
    if (language == AppLanguage.HINDI) {
      when (dayOfWeekIndex()) {
        Calendar.SUNDAY -> "रवि"
        Calendar.MONDAY -> "सोम"
        Calendar.TUESDAY -> "मंगल"
        Calendar.WEDNESDAY -> "बुध"
        Calendar.THURSDAY -> "गुरु"
        Calendar.FRIDAY -> "शुक्र"
        Calendar.SATURDAY -> "शनि"
        else -> "सोम"
      }
    } else {
      when (dayOfWeekIndex()) {
        Calendar.SUNDAY -> "SU"
        Calendar.MONDAY -> "MO"
        Calendar.TUESDAY -> "TU"
        Calendar.WEDNESDAY -> "WE"
        Calendar.THURSDAY -> "TH"
        Calendar.FRIDAY -> "FR"
        Calendar.SATURDAY -> "SA"
        else -> "MO"
      }
    }

  fun dayOfWeekThreeLetter(language: AppLanguage = AppLanguage.ENGLISH): String =
    if (language == AppLanguage.HINDI) {
      dayOfWeekTwoLetter(AppLanguage.HINDI)
    } else {
      when (dayOfWeekIndex()) {
        Calendar.SUNDAY -> "Sun"
        Calendar.MONDAY -> "Mon"
        Calendar.TUESDAY -> "Tue"
        Calendar.WEDNESDAY -> "Wed"
        Calendar.THURSDAY -> "Thu"
        Calendar.FRIDAY -> "Fri"
        Calendar.SATURDAY -> "Sat"
        else -> "Mon"
      }
    }

  fun monthShortUpper(language: AppLanguage = AppLanguage.ENGLISH): String =
    if (language == AppLanguage.HINDI) {
      MONTH_HINDI[month.coerceIn(1, 12) - 1]
    } else {
      MONTH_UPPER[month.coerceIn(1, 12) - 1]
    }

  fun monthShortTitle(language: AppLanguage = AppLanguage.ENGLISH): String =
    if (language == AppLanguage.HINDI) {
      MONTH_HINDI[month.coerceIn(1, 12) - 1]
    } else {
      MONTH_TITLE[month.coerceIn(1, 12) - 1]
    }

  fun formattedBadge(language: AppLanguage = AppLanguage.ENGLISH): String =
    String.format(Locale.US, "%02d %s", day, monthShortTitle(language))

  fun formattedFull(language: AppLanguage = AppLanguage.ENGLISH): String =
    String.format(Locale.US, "%02d %s • %s", day, monthShortTitle(language), dayOfWeekThreeLetter(language))

  fun toEpochDays(): Long = toCalendar().timeInMillis / 86_400_000L

  fun daysUntil(other: AppDate): Int = (other.toEpochDays() - this.toEpochDays()).toInt()

  override fun compareTo(other: AppDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  companion object {
    private val MONTH_UPPER = arrayOf(
      "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
      "JUL", "AUG", "SEP", "OCT", "NOV", "DEC",
    )
    private val MONTH_TITLE = arrayOf(
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )
    private val MONTH_HINDI = arrayOf(
      "जन", "फर", "मार्च", "अप्रैल", "मई", "जून",
      "जुल", "अग", "सित", "अक्टू", "नव", "दिस",
    )

    fun today(): AppDate = fromCalendar(Calendar.getInstance())

    fun fromCalendar(cal: Calendar): AppDate =
      AppDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
  }
}

enum class EventCategory(val badgeText: String) {
  HINDU_FESTIVAL("HINDU FESTIVAL"),
  TITHI("PANCHANG TITHI"),
  INDIAN_HOLIDAY("INDIAN HOLIDAY"),
  JAYANTI("JAYANTI"),
  DIVAS("DIVAS"),
}

enum class FestivalArtworkType {
  DIYA_LOTUS,
  HOLI_GULAL,
  SHIV_TRISHUL,
  FLUTE_PEACOCK,
  KITE_SUN,
  KALASH_NAVRATRI,
  GANESHA_MODAK,
  RAKHI_THREAD,
  BOW_DUSSEHRA,
  TRICOLOR_CHAKRA,
  MOON_VRAT,
  TULSI_EKADASHI,
  SUN_CHHATH,
  LAMP_GURPURAB,
  STAR_CHRISTMAS,
  LOTUS_VASANT,
  JAYANTI_GARLAND,
  DIVAS_TORCH,
}

data class CalendarEvent(
  val id: String,
  val date: AppDate,
  val title: String,
  val greetingPrefix: String,
  val tithiLabel: String,
  val category: EventCategory,
  val artworkType: FestivalArtworkType,
  val isGazettedHoliday: Boolean = false,
  val description: String = "",
)

data class PanchangInfo(
  val date: AppDate,
  val tithiNumber: Int,
  val paksha: String,
  val tithiName: String,
  val hindiMaas: String,
  val fullTithiLabel: String,
  val isMajorTithi: Boolean,
  val lunarPhaseFraction: Float,
)

data class FlashingItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val dateBadge: String,
  val tithiLine: String,
  val category: EventCategory,
  val artworkType: FestivalArtworkType,
  val date: AppDate,
  val isToday: Boolean,
)

data class TodayHighlights(
  val currentFestival: CalendarEvent,
  val todayTithi: PanchangInfo,
  val nextIndianHoliday: CalendarEvent?,
  val currentJayanti: CalendarEvent? = null,
  val currentDivas: CalendarEvent? = null,
)

enum class WidgetLayoutDesign(val label: String, val subtitle: String) {
  CLASSIC_GLASS("3D Glass Classic", "Reference ribbon + festival & clock"),
  SPLIT_BENTO("3D Split Bento", "Stacked glass panels + tall artwork"),
  COMPACT_PILL("3D Slim Pill", "Minimal translucent bar + ticker"),
  PANCHANG_PRO("Panchang Pro 3D", "Tithi highlight + dual flash & clock"),
}

enum class WidgetThemeColor(
  val label: String,
  val primaryHex: Long,
  val accentHex: Long,
  val glowHex: Long,
  val baseTintHex: Long,
) {
  SAPPHIRE_CYAN("Sapphire Cyan", 0xFF009EFF, 0xFFFFD43B, 0xFF38D4FF, 0xFF061B38),
  ROYAL_GOLD("Royal Gold", 0xFFF59E0B, 0xFFFFF3C4, 0xFFFFCA3A, 0xFF281605),
  EMERALD_JADE("Emerald Jade", 0xFF10B981, 0xFFFDE047, 0xFF34F5B5, 0xFF05291E),
  AMETHYST_VIOLET("Amethyst Glow", 0xFF9333EA, 0xFFFDE047, 0xFFC084FC, 0xFF1E0B36),
  CRIMSON_UTSAV("Crimson Utsav", 0xFFE11D48, 0xFFFFD166, 0xFFFF6B8B, 0xFF2D0714),
  CRYSTAL_FROST("Crystal Frost", 0xFF60A5FA, 0xFFFBBF24, 0xFFE0F2FE, 0xFF0F172A),
  OBSIDIAN_BLACK("Black Glass", 0xFF111827, 0xFFFFD43B, 0xFFCBD5E1, 0xFF020305),
}

enum class WidgetDeepLinkPage {
  NONE,
  MONTH_CALENDAR,
  CURRENT_DETAILS,
  YEAR_UPCOMING,
}

enum class Icon3DStyle(val label: String) {
  GLASS_CALENDAR("3D Calendar"),
  GOLDEN_DIYA("3D Diya"),
  LOTUS_CHAKRA("3D Lotus"),
  SACRED_KALASH("3D Kalash"),
  CRYSTAL_SUN("3D Sun"),
}

enum class FontStylePreset(val label: String) {
  FESTIVE_SCRIPT("Festive Script"),
  MODERN_TECH("Modern 3D"),
  ROYAL_CLASSIC("Royal Serif"),
}

enum class FlashSpeed(val label: String, val millis: Long) {
  FAST("Fast 2.5s", 2500L),
  NORMAL("Normal 4s", 4000L),
  CALM("Calm 6s", 6000L),
}

enum class WidgetSizePreset(val label: String, val cols: Int, val rows: Int) {
  COMPACT_4X1("4×1 Strip", 4, 1),
  CLASSIC_4X2("4×2 Standard", 4, 2),
  WIDE_5X2("5×2 Wide", 5, 2),
  GRAND_4X3("4×3 Grand", 4, 3),
}

data class WidgetConfig(
  val layoutDesign: WidgetLayoutDesign = WidgetLayoutDesign.CLASSIC_GLASS,
  val themeColor: WidgetThemeColor = WidgetThemeColor.SAPPHIRE_CYAN,
  val sizePreset: WidgetSizePreset = WidgetSizePreset.CLASSIC_4X2,
  val customLayoutWidthFraction: Float = 1.00f,
  val customLayoutHeightDp: Float = 152f,
  val glassTransparency: Float = 0.56f,
  val bevelGlowIntensity: Float = 0.88f,
  val cornerRadiusDp: Float = 28f,
  val text3DDepth: Float = 0.78f,
  val textScale: Float = 1.0f,
  val primaryTextColorHex: Long = 0xFFFFFFFF,
  val accentGoldColorHex: Long = 0xFFFFD43B,
  val clockTextColorHex: Long = 0xFFFFFFFF,
  val clockDateColorHex: Long = 0xFFFFFFFF,
  val clockLayoutScale: Float = 1.0f,
  val clockTimeScale: Float = 1.0f,
  val clockDateScale: Float = 1.0f,
  val weekLetterScale: Float = 1.0f,
  val weekNumberScale: Float = 1.0f,
  val weekLetterColorHex: Long = 0xFFFFFFFF,
  val weekNumberColorHex: Long = 0xFFFFFFFF,
  val currentFestNameScale: Float = 1.0f,
  val currentFestDateScale: Float = 1.0f,
  val currentFestNameColorHex: Long = 0xFFFFFFFF,
  val currentFestDateColorHex: Long = 0xFFFFD43B,
  val upcomingFestNameScale: Float = 1.0f,
  val upcomingFestDateScale: Float = 1.0f,
  val upcomingFestNameColorHex: Long = 0xFFFFD43B,
  val upcomingFestDateColorHex: Long = 0xFFFFD43B,
  val fontStyle: FontStylePreset = FontStylePreset.FESTIVE_SCRIPT,
  val boldTextEnabled: Boolean = true,
  val icon3DStyle: Icon3DStyle = Icon3DStyle.GLASS_CALENDAR,
  val iconSizeDp: Float = 32f,
  val festivalArtSize: Float = 1.0f,
  val tilt3DEnabled: Boolean = true,
  val use24HourClock: Boolean = false,
  val flashSpeed: FlashSpeed = FlashSpeed.NORMAL,
  val showFestivals: Boolean = true,
  val showTithi: Boolean = true,
  val showHolidays: Boolean = true,
  val showJayanti: Boolean = true,
  val showDivas: Boolean = true,
  val previewWallpaperIndex: Int = 0,
  val widgetDayOffset: Int = 0,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val autoLiveDate: Boolean = true,
)
