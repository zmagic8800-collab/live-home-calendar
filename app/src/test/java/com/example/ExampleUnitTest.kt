package com.example

import com.example.data.FestivalRepository
import com.example.data.HinduPanchangEngine
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.WidgetConfig
import com.example.model.WidgetDeepLinkPage
import com.example.model.WidgetThemeColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun blackGlassAndClockCustomizationConfigDefaultsAreValid() {
    assertEquals("Black Glass", WidgetThemeColor.OBSIDIAN_BLACK.label)
    val cfg = WidgetConfig(
      themeColor = WidgetThemeColor.OBSIDIAN_BLACK,
      clockLayoutScale = 1.25f,
      clockTimeScale = 1.50f,
      clockDateScale = 1.35f,
      clockDateColorHex = 0xFF67E8F9,
    )
    assertEquals(WidgetThemeColor.OBSIDIAN_BLACK, cfg.themeColor)
    assertEquals(1.25f, cfg.clockLayoutScale, 0.001f)
    assertEquals(1.50f, cfg.clockTimeScale, 0.001f)
    assertEquals(1.35f, cfg.clockDateScale, 0.001f)
    assertEquals(4, WidgetDeepLinkPage.entries.size)
  }

  @Test
  fun fullYearEventsAndPanchangTithisCover365Days() {
    val anchor = AppDate(2026, 11, 24)
    val events = FestivalRepository.getFullYearEvents(anchor, AppLanguage.ENGLISH)
    assertTrue(events.isNotEmpty())
    assertTrue(events.all { it.date >= anchor && it.date <= anchor.plusDays(365) })

    val dayEvents = FestivalRepository.getEventsForDate(anchor, AppLanguage.ENGLISH)
    assertTrue(dayEvents.size >= 2)

    val yearTithis = HinduPanchangEngine.getUpcomingMajorTithis(anchor, daysAhead = 365, language = AppLanguage.ENGLISH)
    assertTrue(yearTithis.size >= 30)
  }

  @Test
  fun currentJayantiAndDivasShowArtworkAndPopulateCurrentAndUpcomingLayouts() {
    val jan12 = AppDate(2026, 1, 12)
    val jayantiHero = FestivalRepository.getCurrentHeroFestival(jan12, AppLanguage.ENGLISH)
    assertEquals(com.example.model.EventCategory.JAYANTI, jayantiHero.category)
    assertEquals(com.example.model.FestivalArtworkType.JAYANTI_GARLAND, jayantiHero.artworkType)
    assertTrue(jayantiHero.title.contains("Vivekananda"))

    val jan15 = AppDate(2026, 1, 15)
    val armyDivasHero = FestivalRepository.getCurrentHeroFestival(jan15, AppLanguage.ENGLISH)
    assertEquals(com.example.model.EventCategory.DIVAS, armyDivasHero.category)
    assertEquals(com.example.model.FestivalArtworkType.DIVAS_TORCH, armyDivasHero.artworkType)

    val nov28 = AppDate(2026, 11, 28)
    val divasHero = FestivalRepository.getCurrentHeroFestival(nov28, AppLanguage.ENGLISH)
    assertEquals(com.example.model.EventCategory.DIVAS, divasHero.category)
    assertEquals(com.example.model.FestivalArtworkType.JAYANTI_GARLAND, divasHero.artworkType)

    val cfg = WidgetConfig()
    val summaryNov28 = FestivalRepository.getCurrentSummaryItems(nov28, cfg)
    assertTrue("Current layout must NEVER show upcoming events!", summaryNov28.all { it.date == nov28 && it.isToday })
    assertTrue(summaryNov28.any { it.category == com.example.model.EventCategory.DIVAS && it.dateBadge == "28 Nov" })
    assertTrue(summaryNov28.any { it.category == com.example.model.EventCategory.TITHI && it.dateBadge == "28 Nov" })
    assertTrue("Date badge should not include TODAY prefix", summaryNov28.all { !it.dateBadge.contains("TODAY", ignoreCase = true) })

    val nov24 = AppDate(2026, 11, 24)
    val summaryNov24 = FestivalRepository.getCurrentSummaryItems(nov24, cfg)
    assertTrue("Current layout must NEVER show upcoming events!", summaryNov24.all { it.date == nov24 && it.isToday })
    assertTrue(summaryNov24.any { it.title == "Kartik Purnima" })
    assertTrue(summaryNov24.any { it.title == "Guru Nanak Jayanti" })

    val oct2 = AppDate(2026, 10, 2)
    val summaryOct2 = FestivalRepository.getCurrentSummaryItems(oct2, cfg)
    assertTrue(summaryOct2.all { it.date == oct2 && it.isToday })
    assertTrue(summaryOct2.any { it.title == "Gandhi Jayanti" })
    assertTrue(summaryOct2.any { it.title.contains("Lal Bahadur Shastri Jayanti") })

    val upcoming = FestivalRepository.getWidgetUpcomingSlides(nov28, cfg, maxSlides = 5)
    assertEquals(5, upcoming.size)
    assertTrue(upcoming.any { it.category == com.example.model.EventCategory.HINDU_FESTIVAL })
    assertTrue(upcoming.any { it.category == com.example.model.EventCategory.TITHI })
    assertTrue(upcoming.any { it.category == com.example.model.EventCategory.INDIAN_HOLIDAY })
    assertTrue(upcoming.any { it.category == com.example.model.EventCategory.JAYANTI })
    assertTrue(upcoming.any { it.category == com.example.model.EventCategory.DIVAS })
  }

  @Test
  fun nov24AndNov25HeroAndHolidayRegressionCheck() {
    val nov24 = AppDate(2026, 11, 24)
    val nov25 = AppDate(2026, 11, 25)
    assertEquals("Kartik Purnima", FestivalRepository.getCurrentHeroFestival(nov24).title)
    assertEquals("Guru Nanak Jayanti", FestivalRepository.getCurrentIndianHoliday(nov24).title)
    assertEquals("Utpanna Ekadashi", FestivalRepository.getCurrentHeroFestival(nov25).title)
    assertEquals("Christmas", FestivalRepository.getCurrentIndianHoliday(nov25).title)
  }

  @Test
  fun noEventDateDisplaysClearNoSpecialDayMessageAcrossLanguages() {
    val nov27 = AppDate(2026, 11, 27)
    val en = FestivalRepository.getCurrentSummaryItems(nov27, WidgetConfig(language = AppLanguage.ENGLISH))
    assertEquals(1, en.size)
    assertEquals("NO SPECIAL DAY", en.first().title)
    assertEquals("27 Nov", en.first().dateBadge)
    assertTrue(en.first().id.startsWith("cur_none_"))

    val hi = FestivalRepository.getCurrentSummaryItems(nov27, WidgetConfig(language = AppLanguage.HINDI))
    assertEquals(1, hi.size)
    assertEquals("NO SPECIAL DAY", hi.first().title)
    assertTrue(hi.first().dateBadge.contains("27"))

    val hg = FestivalRepository.getCurrentSummaryItems(nov27, WidgetConfig(language = AppLanguage.HINGLISH))
    assertEquals(1, hg.size)
    assertEquals("NO SPECIAL DAY", hg.first().title)
    assertEquals("27 Nov", hg.first().dateBadge)
  }
}
