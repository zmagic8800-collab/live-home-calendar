package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.FlashSpeed
import com.example.model.FontStylePreset
import com.example.model.Icon3DStyle
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import com.example.model.WidgetSizePreset
import com.example.model.WidgetThemeColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "utsav_3d_widget_prefs")

object WidgetConfigStore {
  private val KEY_LAYOUT = stringPreferencesKey("layout_design")
  private val KEY_THEME = stringPreferencesKey("theme_color")
  private val KEY_SIZE = stringPreferencesKey("size_preset")
  private val KEY_CUSTOM_WIDTH_FRAC = floatPreferencesKey("custom_layout_width_fraction")
  private val KEY_CUSTOM_HEIGHT_DP = floatPreferencesKey("custom_layout_height_dp")
  private val KEY_TRANSPARENCY = floatPreferencesKey("glass_transparency")
  private val KEY_BEVEL_GLOW = floatPreferencesKey("bevel_glow")
  private val KEY_CORNER_RADIUS = floatPreferencesKey("corner_radius")
  private val KEY_TEXT_3D_DEPTH = floatPreferencesKey("text_3d_depth")
  private val KEY_TEXT_SCALE = floatPreferencesKey("text_scale")
  private val KEY_PRIMARY_TEXT_COLOR = longPreferencesKey("primary_text_color")
  private val KEY_ACCENT_GOLD_COLOR = longPreferencesKey("accent_gold_color")
  private val KEY_CLOCK_TEXT_COLOR = longPreferencesKey("clock_text_color")
  private val KEY_CLOCK_DATE_COLOR = longPreferencesKey("clock_date_color")
  private val KEY_CLOCK_LAYOUT_SCALE = floatPreferencesKey("clock_layout_scale")
  private val KEY_CLOCK_TIME_SCALE = floatPreferencesKey("clock_time_scale")
  private val KEY_CLOCK_DATE_SCALE = floatPreferencesKey("clock_date_scale")
  private val KEY_WEEK_LETTER_SCALE = floatPreferencesKey("week_letter_scale")
  private val KEY_WEEK_NUMBER_SCALE = floatPreferencesKey("week_number_scale")
  private val KEY_WEEK_LETTER_COLOR = longPreferencesKey("week_letter_color")
  private val KEY_WEEK_NUMBER_COLOR = longPreferencesKey("week_number_color")
  private val KEY_CUR_FEST_NAME_SCALE = floatPreferencesKey("cur_fest_name_scale")
  private val KEY_CUR_FEST_DATE_SCALE = floatPreferencesKey("cur_fest_date_scale")
  private val KEY_CUR_FEST_NAME_COLOR = longPreferencesKey("cur_fest_name_color")
  private val KEY_CUR_FEST_DATE_COLOR = longPreferencesKey("cur_fest_date_color")
  private val KEY_UP_FEST_NAME_SCALE = floatPreferencesKey("up_fest_name_scale")
  private val KEY_UP_FEST_DATE_SCALE = floatPreferencesKey("up_fest_date_scale")
  private val KEY_UP_FEST_NAME_COLOR = longPreferencesKey("up_fest_name_color")
  private val KEY_UP_FEST_DATE_COLOR = longPreferencesKey("up_fest_date_color")
  private val KEY_FONT_STYLE = stringPreferencesKey("font_style")
  private val KEY_BOLD_TEXT = booleanPreferencesKey("bold_text_enabled")
  private val KEY_ICON_STYLE = stringPreferencesKey("icon_3d_style")
  private val KEY_ICON_SIZE = floatPreferencesKey("icon_size_dp")
  private val KEY_ART_SIZE = floatPreferencesKey("festival_art_size")
  private val KEY_TILT_3D = booleanPreferencesKey("tilt_3d")
  private val KEY_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
  private val KEY_FLASH_SPEED = stringPreferencesKey("flash_speed")
  private val KEY_SHOW_FESTIVALS = booleanPreferencesKey("show_festivals")
  private val KEY_SHOW_TITHI = booleanPreferencesKey("show_tithi")
  private val KEY_SHOW_HOLIDAYS = booleanPreferencesKey("show_holidays")
  private val KEY_SHOW_JAYANTI = booleanPreferencesKey("show_jayanti")
  private val KEY_SHOW_DIVAS = booleanPreferencesKey("show_divas")
  private val KEY_WALLPAPER_INDEX = intPreferencesKey("preview_wallpaper_index")
  private val KEY_DAY_OFFSET = intPreferencesKey("widget_day_offset")
  private val KEY_LANGUAGE = stringPreferencesKey("app_language")
  private val KEY_AUTO_LIVE_DATE = booleanPreferencesKey("auto_live_date")

  fun observeConfig(context: Context): Flow<WidgetConfig> =
    context.applicationContext.widgetDataStore.data.map { prefs -> fromPreferences(prefs) }

  suspend fun getSnapshot(context: Context): WidgetConfig =
    fromPreferences(context.applicationContext.widgetDataStore.data.first())

  suspend fun saveConfig(context: Context, config: WidgetConfig) {
    context.applicationContext.widgetDataStore.edit { prefs ->
      prefs[KEY_LAYOUT] = config.layoutDesign.name
      prefs[KEY_THEME] = config.themeColor.name
      prefs[KEY_SIZE] = config.sizePreset.name
      prefs[KEY_CUSTOM_WIDTH_FRAC] = config.customLayoutWidthFraction
      prefs[KEY_CUSTOM_HEIGHT_DP] = config.customLayoutHeightDp
      prefs[KEY_TRANSPARENCY] = config.glassTransparency
      prefs[KEY_BEVEL_GLOW] = config.bevelGlowIntensity
      prefs[KEY_CORNER_RADIUS] = config.cornerRadiusDp
      prefs[KEY_TEXT_3D_DEPTH] = config.text3DDepth
      prefs[KEY_TEXT_SCALE] = config.textScale
      prefs[KEY_PRIMARY_TEXT_COLOR] = config.primaryTextColorHex
      prefs[KEY_ACCENT_GOLD_COLOR] = config.accentGoldColorHex
      prefs[KEY_CLOCK_TEXT_COLOR] = config.clockTextColorHex
      prefs[KEY_CLOCK_DATE_COLOR] = config.clockDateColorHex
      prefs[KEY_CLOCK_LAYOUT_SCALE] = config.clockLayoutScale
      prefs[KEY_CLOCK_TIME_SCALE] = config.clockTimeScale
      prefs[KEY_CLOCK_DATE_SCALE] = config.clockDateScale
      prefs[KEY_WEEK_LETTER_SCALE] = config.weekLetterScale
      prefs[KEY_WEEK_NUMBER_SCALE] = config.weekNumberScale
      prefs[KEY_WEEK_LETTER_COLOR] = config.weekLetterColorHex
      prefs[KEY_WEEK_NUMBER_COLOR] = config.weekNumberColorHex
      prefs[KEY_CUR_FEST_NAME_SCALE] = config.currentFestNameScale
      prefs[KEY_CUR_FEST_DATE_SCALE] = config.currentFestDateScale
      prefs[KEY_CUR_FEST_NAME_COLOR] = config.currentFestNameColorHex
      prefs[KEY_CUR_FEST_DATE_COLOR] = config.currentFestDateColorHex
      prefs[KEY_UP_FEST_NAME_SCALE] = config.upcomingFestNameScale
      prefs[KEY_UP_FEST_DATE_SCALE] = config.upcomingFestDateScale
      prefs[KEY_UP_FEST_NAME_COLOR] = config.upcomingFestNameColorHex
      prefs[KEY_UP_FEST_DATE_COLOR] = config.upcomingFestDateColorHex
      prefs[KEY_FONT_STYLE] = config.fontStyle.name
      prefs[KEY_BOLD_TEXT] = config.boldTextEnabled
      prefs[KEY_ICON_STYLE] = config.icon3DStyle.name
      prefs[KEY_ICON_SIZE] = config.iconSizeDp
      prefs[KEY_ART_SIZE] = config.festivalArtSize
      prefs[KEY_TILT_3D] = config.tilt3DEnabled
      prefs[KEY_24H_CLOCK] = config.use24HourClock
      prefs[KEY_FLASH_SPEED] = config.flashSpeed.name
      prefs[KEY_SHOW_FESTIVALS] = config.showFestivals
      prefs[KEY_SHOW_TITHI] = config.showTithi
      prefs[KEY_SHOW_HOLIDAYS] = config.showHolidays
      prefs[KEY_SHOW_JAYANTI] = config.showJayanti
      prefs[KEY_SHOW_DIVAS] = config.showDivas
      prefs[KEY_WALLPAPER_INDEX] = config.previewWallpaperIndex
      prefs[KEY_DAY_OFFSET] = config.widgetDayOffset
      prefs[KEY_LANGUAGE] = config.language.name
      prefs[KEY_AUTO_LIVE_DATE] = config.autoLiveDate
    }
  }

  suspend fun shiftDayOffset(context: Context, delta: Int): WidgetConfig {
    var updated = WidgetConfig()
    context.applicationContext.widgetDataStore.edit { prefs ->
      val current = fromPreferences(prefs)
      val nextOffset = if (delta == 0) 0 else (current.widgetDayOffset + delta).coerceIn(-60, 120)
      prefs[KEY_DAY_OFFSET] = nextOffset
      updated = current.copy(widgetDayOffset = nextOffset)
    }
    return updated
  }

  private fun fromPreferences(prefs: Preferences): WidgetConfig =
    WidgetConfig(
      layoutDesign = enumOrDefault(prefs[KEY_LAYOUT], WidgetLayoutDesign.CLASSIC_GLASS),
      themeColor = enumOrDefault(prefs[KEY_THEME], WidgetThemeColor.SAPPHIRE_CYAN),
      sizePreset = enumOrDefault(prefs[KEY_SIZE], WidgetSizePreset.CLASSIC_4X2),
      customLayoutWidthFraction = prefs[KEY_CUSTOM_WIDTH_FRAC] ?: 1.00f,
      customLayoutHeightDp = prefs[KEY_CUSTOM_HEIGHT_DP] ?: 152f,
      glassTransparency = prefs[KEY_TRANSPARENCY] ?: 0.56f,
      bevelGlowIntensity = prefs[KEY_BEVEL_GLOW] ?: 0.88f,
      cornerRadiusDp = prefs[KEY_CORNER_RADIUS] ?: 28f,
      text3DDepth = prefs[KEY_TEXT_3D_DEPTH] ?: 0.78f,
      textScale = prefs[KEY_TEXT_SCALE] ?: 1.0f,
      primaryTextColorHex = prefs[KEY_PRIMARY_TEXT_COLOR] ?: 0xFFFFFFFF,
      accentGoldColorHex = prefs[KEY_ACCENT_GOLD_COLOR] ?: 0xFFFFD43B,
      clockTextColorHex = prefs[KEY_CLOCK_TEXT_COLOR] ?: 0xFFFFFFFF,
      clockDateColorHex = prefs[KEY_CLOCK_DATE_COLOR] ?: 0xFFFFFFFF,
      clockLayoutScale = prefs[KEY_CLOCK_LAYOUT_SCALE] ?: 1.0f,
      clockTimeScale = prefs[KEY_CLOCK_TIME_SCALE] ?: 1.0f,
      clockDateScale = prefs[KEY_CLOCK_DATE_SCALE] ?: 1.0f,
      weekLetterScale = prefs[KEY_WEEK_LETTER_SCALE] ?: 1.0f,
      weekNumberScale = prefs[KEY_WEEK_NUMBER_SCALE] ?: 1.0f,
      weekLetterColorHex = prefs[KEY_WEEK_LETTER_COLOR] ?: 0xFFFFFFFF,
      weekNumberColorHex = prefs[KEY_WEEK_NUMBER_COLOR] ?: 0xFFFFFFFF,
      currentFestNameScale = prefs[KEY_CUR_FEST_NAME_SCALE] ?: 1.0f,
      currentFestDateScale = prefs[KEY_CUR_FEST_DATE_SCALE] ?: 1.0f,
      currentFestNameColorHex = prefs[KEY_CUR_FEST_NAME_COLOR] ?: 0xFFFFFFFF,
      currentFestDateColorHex = prefs[KEY_CUR_FEST_DATE_COLOR] ?: 0xFFFFD43B,
      upcomingFestNameScale = prefs[KEY_UP_FEST_NAME_SCALE] ?: 1.0f,
      upcomingFestDateScale = prefs[KEY_UP_FEST_DATE_SCALE] ?: 1.0f,
      upcomingFestNameColorHex = prefs[KEY_UP_FEST_NAME_COLOR] ?: 0xFFFFD43B,
      upcomingFestDateColorHex = prefs[KEY_UP_FEST_DATE_COLOR] ?: 0xFFFFD43B,
      fontStyle = enumOrDefault(prefs[KEY_FONT_STYLE], FontStylePreset.FESTIVE_SCRIPT),
      boldTextEnabled = prefs[KEY_BOLD_TEXT] ?: true,
      icon3DStyle = enumOrDefault(prefs[KEY_ICON_STYLE], Icon3DStyle.GLASS_CALENDAR),
      iconSizeDp = prefs[KEY_ICON_SIZE] ?: 32f,
      festivalArtSize = prefs[KEY_ART_SIZE] ?: 1.0f,
      tilt3DEnabled = prefs[KEY_TILT_3D] ?: true,
      use24HourClock = prefs[KEY_24H_CLOCK] ?: false,
      flashSpeed = enumOrDefault(prefs[KEY_FLASH_SPEED], FlashSpeed.NORMAL),
      showFestivals = prefs[KEY_SHOW_FESTIVALS] ?: true,
      showTithi = prefs[KEY_SHOW_TITHI] ?: true,
      showHolidays = prefs[KEY_SHOW_HOLIDAYS] ?: true,
      showJayanti = prefs[KEY_SHOW_JAYANTI] ?: true,
      showDivas = prefs[KEY_SHOW_DIVAS] ?: true,
      previewWallpaperIndex = prefs[KEY_WALLPAPER_INDEX] ?: 0,
      widgetDayOffset = prefs[KEY_DAY_OFFSET] ?: 0,
      language = enumOrDefault(prefs[KEY_LANGUAGE], AppLanguage.ENGLISH),
      autoLiveDate = prefs[KEY_AUTO_LIVE_DATE] ?: true,
    )

  private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
    if (name == null) fallback else runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
}
