package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.FestivalRepository
import com.example.data.HinduPanchangEngine
import com.example.graphics.WidgetBitmapRenderer
import com.example.model.AppDate
import com.example.model.EventCategory
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import com.example.widget.Calendar3DWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalendarWidgetTest {

  @Test
  fun panchangEngineComputesValidTithiAndMajorTithis() {
    val date = AppDate(2026, 11, 23)
    val info = HinduPanchangEngine.getPanchangForDate(date)
    assertTrue(info.tithiNumber in 1..30)
    assertTrue(info.paksha == "Shukla" || info.paksha == "Krishna")
    assertTrue(info.fullTithiLabel.isNotBlank())

    val upcoming = HinduPanchangEngine.getUpcomingMajorTithis(date, daysAhead = 45)
    assertTrue(upcoming.isNotEmpty())
  }

  @Test
  fun flashingItemsIncludeFestivalsTithisAndHolidaysAndRespectFilters() {
    val anchor = AppDate(2026, 11, 23)
    val allEnabled = WidgetConfig(showFestivals = true, showTithi = true, showHolidays = true)
    val items = FestivalRepository.getFlashingItems(anchor, allEnabled)

    assertTrue(items.any { it.category == EventCategory.HINDU_FESTIVAL })
    assertTrue(items.any { it.category == EventCategory.TITHI })
    assertTrue(items.any { it.category == EventCategory.INDIAN_HOLIDAY })

    val onlyHolidays = WidgetConfig(showFestivals = false, showTithi = false, showHolidays = true)
    val holidayItems = FestivalRepository.getFlashingItems(anchor, onlyHolidays)
    assertTrue(holidayItems.isNotEmpty())
    assertFalse(holidayItems.any { it.category == EventCategory.HINDU_FESTIVAL })
    assertFalse(holidayItems.any { it.category == EventCategory.TITHI })
  }

  @Test
  fun widgetBitmapAndRemoteViewsRenderAcrossAllLayouts() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val anchor = AppDate(2026, 11, 23)

    val cellOptions = android.os.Bundle().apply {
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320)
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 148)
    }

    WidgetLayoutDesign.entries.forEach { layout ->
      val cfg = WidgetConfig(layoutDesign = layout, glassTransparency = 0.65f)
      val baseBmp = WidgetBitmapRenderer.renderWidgetGlassBase(context, cfg, anchor)
      assertEquals(Bitmap.Config.ARGB_8888, baseBmp.config)
      assertTrue(baseBmp.width in 420..760 && baseBmp.height in 136..420)

      val items = FestivalRepository.getFlashingItems(anchor, cfg)
      val slideBmp = WidgetBitmapRenderer.renderFlashSlideBitmap(context, items.first(), anchor, cfg)
      assertTrue(slideBmp.width in 220..460 && slideBmp.height in 100..300)

      val totalParcelBytes = baseBmp.allocationByteCount + (4 * slideBmp.allocationByteCount)
      assertTrue("Bitmap memory budget too high: $totalParcelBytes", totalParcelBytes < 2_400_000)

      val remoteViews = Calendar3DWidgetProvider.buildRemoteViews(context, cfg, appWidgetId = 1, explicitOptions = cellOptions)
      assertNotNull(remoteViews)
    }

    com.example.model.FontStylePreset.entries.forEach { fontPreset ->
      listOf(true, false).forEach { isBold ->
        val styledCfg = WidgetConfig(
          fontStyle = fontPreset,
          textScale = if (isBold) 2.00f else 0.75f,
          boldTextEnabled = isBold,
          primaryTextColorHex = 0xFF38BDF8,
          accentGoldColorHex = 0xFFFF4D6D,
          clockTextColorHex = 0xFF22C55E,
          flashSpeed = com.example.model.FlashSpeed.FAST,
        )
        val styledBase = WidgetBitmapRenderer.renderWidgetGlassBase(context, styledCfg, anchor)
        assertTrue(styledBase.width > 0 && styledBase.height > 0)
        val styledItem = FestivalRepository.getFlashingItems(anchor, styledCfg).first()
        val styledSlide = WidgetBitmapRenderer.renderFlashSlideBitmap(context, styledItem, anchor, styledCfg)
        assertTrue(styledSlide.width > 0 && styledSlide.height > 0)
        val styledViews = Calendar3DWidgetProvider.buildRemoteViews(context, styledCfg, appWidgetId = 2, explicitOptions = cellOptions)
        assertNotNull(styledViews)
      }
    }
  }

  @Test
  fun hindiLocalizationRendersTithiFestivalsHolidaysAndBitmaps() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val anchor = AppDate(2026, 11, 23)
    val hindiCfg = WidgetConfig(language = com.example.model.AppLanguage.HINDI)

    val panchangHi = HinduPanchangEngine.getPanchangForDate(anchor, com.example.model.AppLanguage.HINDI)
    assertTrue(panchangHi.fullTithiLabel.isNotBlank())

    val highlights = FestivalRepository.getTodayHighlights(anchor, com.example.model.AppLanguage.HINDI)
    assertTrue(highlights.currentFestival.title.isNotBlank())
    assertNotNull(highlights.nextIndianHoliday)

    val itemsHi = FestivalRepository.getFlashingItems(anchor, hindiCfg)
    assertTrue(itemsHi.all { it.tithiLine.isNotBlank() })

    val bmpHi = WidgetBitmapRenderer.renderWidgetGlassBase(context, hindiCfg, anchor)
    assertTrue(bmpHi.width > 0 && bmpHi.height > 0)
  }

  @Test
  fun granularCustomizationAndSelfLayoutSizeRenderCleanly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val anchor = AppDate(2026, 11, 23)
    val cellOptions = android.os.Bundle().apply {
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 340)
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160)
    }

    val customCfg = WidgetConfig(
      customLayoutWidthFraction = 0.78f,
      customLayoutHeightDp = 110f,
      weekLetterScale = 1.45f,
      weekNumberScale = 1.55f,
      weekLetterColorHex = 0xFF67E8F9,
      weekNumberColorHex = 0xFFFFD43B,
      currentFestNameScale = 1.65f,
      currentFestDateScale = 1.50f,
      currentFestNameColorHex = 0xFFFF9F1C,
      currentFestDateColorHex = 0xFF22C55E,
      upcomingFestNameScale = 1.80f,
      upcomingFestDateScale = 1.60f,
      upcomingFestNameColorHex = 0xFFFDA4AF,
      upcomingFestDateColorHex = 0xFF38BDF8,
    )

    val baseBmp = WidgetBitmapRenderer.renderWidgetGlassBase(context, customCfg, anchor)
    assertTrue(baseBmp.width > 0 && baseBmp.height > 0)
    val item = FestivalRepository.getFlashingItems(anchor, customCfg).first()
    val slideBmp = WidgetBitmapRenderer.renderFlashSlideBitmap(context, item, anchor, customCfg)
    assertTrue(slideBmp.width > 0 && slideBmp.height > 0)

    val views = Calendar3DWidgetProvider.buildRemoteViews(context, customCfg, appWidgetId = 9, explicitOptions = cellOptions)
    assertNotNull(views)
  }

  @Test
  fun currentFestivalNameDateAndArtworkAreStablePerDateAndAdvanceOnNewDate() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val nov24 = AppDate(2026, 11, 24)
    val nov25 = AppDate(2026, 11, 25)
    val heroNov24 = FestivalRepository.getCurrentHeroFestival(nov24)
    val heroNov25 = FestivalRepository.getCurrentHeroFestival(nov25)

    assertEquals("Kartik Purnima", heroNov24.title)
    assertEquals("24 Nov", heroNov24.date.formattedBadge(com.example.model.AppLanguage.ENGLISH))
    assertEquals(heroNov24.artworkType, FestivalRepository.getCurrentHeroFestival(nov24).artworkType)
    assertEquals("Utpanna Ekadashi", heroNov25.title)
    assertEquals("04 Dec", heroNov25.date.formattedBadge(com.example.model.AppLanguage.ENGLISH))

    val cfg = WidgetConfig()
    val baseNov24 = WidgetBitmapRenderer.renderWidgetGlassBase(context, cfg, nov24)
    assertTrue(baseNov24.width > 0 && baseNov24.height > 0)
    val item = FestivalRepository.getFlashingItems(nov24, cfg).first()
    val s0 = WidgetBitmapRenderer.renderFlashSlideBitmap(context, item, nov24, cfg, slideIndex = 0)
    val s1 = WidgetBitmapRenderer.renderFlashSlideBitmap(context, item, nov24, cfg, slideIndex = 1)
    assertTrue(s0.sameAs(s1))
  }

  @Test
  fun currentHinduFestivalAndHolidayAutoAdvanceAcrossDatesAndSlides() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val nov24 = AppDate(2026, 11, 24)
    val nov25 = AppDate(2026, 11, 25)

    val nov24Hindu = FestivalRepository.getCurrentHinduFestival(nov24)
    val nov24Holiday = FestivalRepository.getCurrentIndianHoliday(nov24)
    assertEquals("Kartik Purnima", nov24Hindu.title)
    assertEquals("Guru Nanak Jayanti", nov24Holiday.title)

    val nov25Hindu = FestivalRepository.getCurrentHinduFestival(nov25)
    val nov25Holiday = FestivalRepository.getCurrentIndianHoliday(nov25)
    assertTrue(nov25Hindu.date >= nov25)
    assertTrue(nov25Holiday.date >= nov25)
    assertEquals("Utpanna Ekadashi", nov25Hindu.title)
    assertEquals("Christmas", nov25Holiday.title)

    val cfg = WidgetConfig()
    val slideItem = FestivalRepository.getFlashingItems(nov24, cfg).first()
    val slide0 = WidgetBitmapRenderer.renderFlashSlideBitmap(context, slideItem, nov24, cfg, slideIndex = 0)
    val slide1 = WidgetBitmapRenderer.renderFlashSlideBitmap(context, slideItem, nov24, cfg, slideIndex = 1)
    assertTrue(slide0.width > 0 && slide1.width > 0)
  }

  @Test
  fun blackGlassClockToolsAndDeepLinkWidgetsWorkProperly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val anchor = AppDate(2026, 11, 24)
    val cellOptions = android.os.Bundle().apply {
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 340)
      putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160)
    }

    val blackClockCfg = WidgetConfig(
      themeColor = com.example.model.WidgetThemeColor.OBSIDIAN_BLACK,
      glassTransparency = 0.72f,
      clockLayoutScale = 1.30f,
      clockTimeScale = 1.50f,
      clockDateScale = 1.40f,
      clockTextColorHex = 0xFFFFD43B,
      clockDateColorHex = 0xFF67E8F9,
      use24HourClock = true,
    )

    assertEquals("Black Glass", com.example.model.WidgetThemeColor.OBSIDIAN_BLACK.label)
    val fullYear = FestivalRepository.getFullYearEvents(anchor)
    assertTrue("Expected full year events", fullYear.size >= 15)

    WidgetLayoutDesign.entries.forEach { design ->
      val cfg = blackClockCfg.copy(layoutDesign = design)
      val baseBmp = WidgetBitmapRenderer.renderWidgetGlassBase(context, cfg, anchor)
      assertTrue(baseBmp.width > 0 && baseBmp.height > 0)
      val item = FestivalRepository.getFlashingItems(anchor, cfg).first()
      val slideBmp = WidgetBitmapRenderer.renderFlashSlideBitmap(context, item, anchor, cfg)
      val totalParcelBytes = baseBmp.allocationByteCount + (4 * slideBmp.allocationByteCount)
      assertTrue("Bitmap parcel size exceeded limit: $totalParcelBytes", totalParcelBytes < 2_400_000)

      val rv = Calendar3DWidgetProvider.buildRemoteViews(context, cfg, appWidgetId = 42, explicitOptions = cellOptions)
      assertNotNull(rv)
    }
  }
}
