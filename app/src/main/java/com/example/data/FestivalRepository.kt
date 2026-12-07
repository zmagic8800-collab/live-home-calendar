package com.example.data

import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.FestivalArtworkType
import com.example.model.FlashingItem
import com.example.model.TodayHighlights
import com.example.model.WidgetConfig

object FestivalRepository {

  private val ALL_EVENTS: List<CalendarEvent> by lazy {
    buildEvents2025To2027().sortedBy { it.date }
  }

  fun getAllEvents(language: AppLanguage = AppLanguage.ENGLISH): List<CalendarEvent> =
    ALL_EVENTS.map { localizeEvent(it, language) }

  fun hasFestivalOrMajorTithi(date: AppDate): Boolean {
    if (ALL_EVENTS.any { it.date == date }) return true
    return HinduPanchangEngine.getPanchangForDate(date).isMajorTithi
  }

  /**
   * Resolves the current/active Hindu festival, Jayanti, Divas, or holiday artwork & info for the given date.
   * Immediately advances past expired dates so midnight rollover always updates to the active/upcoming event.
   */
  fun getCurrentHeroFestival(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): CalendarEvent {
    val exact = ALL_EVENTS.firstOrNull { it.date == anchorDate }
    if (exact != null) return localizeEvent(exact, language)

    val upcoming = ALL_EVENTS.firstOrNull { it.date > anchorDate && it.category == EventCategory.HINDU_FESTIVAL }
      ?: ALL_EVENTS.firstOrNull { it.date > anchorDate }
      ?: ALL_EVENTS.last()
    return localizeEvent(upcoming, language)
  }

  fun getCurrentHinduFestival(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): CalendarEvent {
    val exact = ALL_EVENTS.firstOrNull { it.date == anchorDate && it.category == EventCategory.HINDU_FESTIVAL }
    if (exact != null) return localizeEvent(exact, language)
    val next = ALL_EVENTS.firstOrNull { it.date > anchorDate && it.category == EventCategory.HINDU_FESTIVAL }
      ?: ALL_EVENTS.last { it.category == EventCategory.HINDU_FESTIVAL }
    return localizeEvent(next, language)
  }

  fun getCurrentIndianHoliday(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): CalendarEvent {
    val exact = ALL_EVENTS.firstOrNull { it.date == anchorDate && it.category == EventCategory.INDIAN_HOLIDAY }
    if (exact != null) return localizeEvent(exact, language)
    val next = ALL_EVENTS.firstOrNull { it.date > anchorDate && it.category == EventCategory.INDIAN_HOLIDAY }
      ?: ALL_EVENTS.last { it.category == EventCategory.INDIAN_HOLIDAY }
    return localizeEvent(next, language)
  }

  private fun isJayantiEvent(ev: CalendarEvent): Boolean =
    ev.category == EventCategory.JAYANTI || ev.title.contains("Jayanti", ignoreCase = true)

  private fun isDivasEvent(ev: CalendarEvent): Boolean =
    ev.category == EventCategory.DIVAS ||
      ev.title.contains("Diwas", ignoreCase = true) ||
      ev.title.equals("Republic Day", ignoreCase = true) ||
      ev.title.equals("Independence Day", ignoreCase = true)

  fun getCurrentJayantis(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): List<CalendarEvent> {
    val exactToday = ALL_EVENTS.filter { it.date == anchorDate && isJayantiEvent(it) }
    if (exactToday.isNotEmpty()) return exactToday.map { localizeEvent(it, language) }
    val next = ALL_EVENTS.firstOrNull { it.date > anchorDate && isJayantiEvent(it) }
      ?: ALL_EVENTS.lastOrNull { isJayantiEvent(it) }
    return listOfNotNull(next?.let { localizeEvent(it, language) })
  }

  fun getCurrentDivasList(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): List<CalendarEvent> {
    val exactToday = ALL_EVENTS.filter { it.date == anchorDate && isDivasEvent(it) }
    if (exactToday.isNotEmpty()) return exactToday.map { localizeEvent(it, language) }
    val next = ALL_EVENTS.firstOrNull { it.date > anchorDate && isDivasEvent(it) }
      ?: ALL_EVENTS.lastOrNull { isDivasEvent(it) }
    return listOfNotNull(next?.let { localizeEvent(it, language) })
  }

  fun getTodayHighlights(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): TodayHighlights {
    val hero = getCurrentHeroFestival(anchorDate, language)
    val tithi = HinduPanchangEngine.getPanchangForDate(anchorDate, language)
    val nextHoliday = getCurrentIndianHoliday(anchorDate, language)
    val currentJayanti = getCurrentJayantis(anchorDate, language).firstOrNull()
    val currentDivas = getCurrentDivasList(anchorDate, language).firstOrNull()
    return TodayHighlights(
      currentFestival = hero,
      todayTithi = tithi,
      nextIndianHoliday = nextHoliday,
      currentJayanti = currentJayanti,
      currentDivas = currentDivas,
    )
  }

  fun getEventsForDate(
    date: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): List<CalendarEvent> =
    ALL_EVENTS.filter { it.date == date }.map { localizeEvent(it, language) }

  fun getFullYearEvents(
    anchorDate: AppDate,
    language: AppLanguage = AppLanguage.ENGLISH,
  ): List<CalendarEvent> {
    val endDate = anchorDate.plusDays(365)
    return ALL_EVENTS
      .filter { it.date >= anchorDate && it.date <= endDate }
      .map { localizeEvent(it, language) }
  }

  /**
   * Returns the first exact event occurring ON [anchorDate] that matches [config] category toggles,
   * or null when today has no festival, holiday, jayanti, or divas. Never returns upcoming dates.
   */
  fun resolveExactCurrentEvent(
    anchorDate: AppDate,
    config: WidgetConfig,
  ): CalendarEvent? {
    val exact = ALL_EVENTS.firstOrNull { ev ->
      ev.date == anchorDate && isEventAllowedForConfig(ev, config)
    } ?: return null
    return localizeEvent(exact, config.language)
  }

  private fun isEventAllowedForConfig(ev: CalendarEvent, config: WidgetConfig): Boolean = when {
    ev.category == EventCategory.HINDU_FESTIVAL && config.showFestivals -> true
    ev.category == EventCategory.INDIAN_HOLIDAY && config.showHolidays -> true
    ev.category == EventCategory.TITHI && config.showTithi -> true
    (ev.category == EventCategory.JAYANTI || isJayantiEvent(ev)) && config.showJayanti -> true
    (ev.category == EventCategory.DIVAS || isDivasEvent(ev)) && config.showDivas -> true
    else -> false
  }

  /**
   * Builds items strictly for TODAY ([anchorDate]) in the Current Name & Date layout:
   * - If events occur today: all exact today Festivals, Holidays, Jayantis & Divas + Today's Tithi.
   * - If NO festival, holiday, jayanti, or divas occurs today: a single 100% stable NO SPECIAL DAY + Date item.
   * NEVER includes any upcoming (date > anchorDate) events.
   */
  fun getCurrentSummaryItems(
    anchorDate: AppDate,
    config: WidgetConfig,
  ): List<FlashingItem> {
    val lang = config.language
    val str = AppLocalization.strings(lang)
    val items = mutableListOf<FlashingItem>()
    val todayPanchang = HinduPanchangEngine.getPanchangForDate(anchorDate, lang)
    val todayTithiLine = "${str.tithiPrefix}: ${todayPanchang.fullTithiLabel}"

    fun CalendarEvent.toSummaryItem(): FlashingItem = FlashingItem(
      id = "cur_${id}_${date.year}_${date.month}_${date.day}",
      title = title,
      subtitle = "$greetingPrefix • $tithiLabel",
      dateBadge = date.formattedBadge(lang),
      tithiLine = todayTithiLine,
      category = category,
      artworkType = artworkType,
      date = date,
      isToday = true,
    )

    // 1. Every exact event occurring TODAY (all Festivals, Holidays, Jayantis, Divas on anchorDate ONLY)
    val todayExactEvents = ALL_EVENTS.filter { ev ->
      ev.date == anchorDate && isEventAllowedForConfig(ev, config)
    }
    if (todayExactEvents.isEmpty()) {
      val tithiArt = if (todayPanchang.tithiNumber == 15 || todayPanchang.tithiNumber == 30) {
        FestivalArtworkType.MOON_VRAT
      } else {
        FestivalArtworkType.LOTUS_VASANT
      }
      return listOf(
        FlashingItem(
          id = "cur_none_${anchorDate.year}_${anchorDate.month}_${anchorDate.day}",
          title = str.noSpecialDayTitle,
          subtitle = str.noSpecialDaySubtitle,
          dateBadge = anchorDate.formattedBadge(lang),
          tithiLine = todayTithiLine,
          category = EventCategory.HINDU_FESTIVAL,
          artworkType = tithiArt,
          date = anchorDate,
          isToday = true,
        ),
      )
    }

    todayExactEvents.forEach { raw ->
      items += localizeEvent(raw, lang).toSummaryItem()
    }

    // 2. Today's Live Panchang Tithi + Date (strictly anchorDate only)
    if (config.showTithi) {
      items += FlashingItem(
        id = "cur_tithi_${anchorDate.year}_${anchorDate.month}_${anchorDate.day}",
        title = todayPanchang.fullTithiLabel,
        subtitle = "${str.todayTithiHeading} • ${todayPanchang.paksha}",
        dateBadge = anchorDate.formattedBadge(lang),
        tithiLine = todayTithiLine,
        category = EventCategory.TITHI,
        artworkType = if (todayPanchang.tithiNumber == 15 || todayPanchang.tithiNumber == 30) {
          FestivalArtworkType.MOON_VRAT
        } else {
          FestivalArtworkType.LOTUS_VASANT
        },
        date = anchorDate,
        isToday = true,
      )
    }

    return items.distinctBy { "${it.title}_${it.dateBadge}" }
  }

  fun getArtworkCycleItems(anchorDate: AppDate, config: WidgetConfig): List<FlashingItem> {
    val combined = getFlashingItems(anchorDate, config.copy(showTithi = false))
      .filter { it.category != EventCategory.TITHI }
    if (combined.isNotEmpty()) return combined
    val hero = getCurrentHeroFestival(anchorDate, config.language)
    return listOf(
      FlashingItem(
        id = "art_hero_${hero.id}",
        title = hero.title,
        subtitle = hero.tithiLabel,
        dateBadge = hero.date.formattedBadge(config.language),
        tithiLine = hero.tithiLabel,
        category = hero.category,
        artworkType = hero.artworkType,
        date = hero.date,
        isToday = hero.date == anchorDate,
      ),
    )
  }

  /**
   * Returns a category-balanced subset for the Home Screen ViewFlipper so Hindu Festivals,
   * Tithis, Indian Holidays, Jayantis, and Divas are all visible on the widget.
   */
  fun getWidgetUpcomingSlides(
    anchorDate: AppDate,
    config: WidgetConfig,
    maxSlides: Int = 8,
  ): List<FlashingItem> {
    val all = getFlashingItems(anchorDate, config)
    if (all.size <= maxSlides) return all
    val selected = mutableListOf<FlashingItem>()
    // Guarantee at least 1 of each category present
    EventCategory.entries.forEach { cat ->
      all.firstOrNull { it.category == cat }?.let { candidate ->
        if (selected.size < maxSlides && selected.none { it.id == candidate.id }) {
          selected += candidate
        }
      }
    }
    // Fill remaining slots in chronological/interleaved order
    all.forEach { item ->
      if (selected.size < maxSlides && selected.none { it.id == item.id }) {
        selected += item
      }
    }
    return selected
  }

  /**
   * Builds the continuous flashing feed shown beside the festival image on the widget & app.
   * Interleaves Hindu Festivals, Panchang Tithis, Indian Holidays, Jayantis, and Divas — each with Name + Date.
   */
  fun getFlashingItems(anchorDate: AppDate, config: WidgetConfig): List<FlashingItem> {
    val lang = config.language
    val str = AppLocalization.strings(lang)
    val items = mutableListOf<FlashingItem>()
    val todayPanchang = HinduPanchangEngine.getPanchangForDate(anchorDate, lang)
    val todayTithiLine = "${str.tithiPrefix}: ${todayPanchang.fullTithiLabel} • ${anchorDate.formattedBadge(lang)}"

    val upcomingFestivals = if (config.showFestivals) {
      ALL_EVENTS.filter { it.date >= anchorDate && it.category == EventCategory.HINDU_FESTIVAL }.take(6)
    } else {
      emptyList()
    }

    val upcomingHolidays = if (config.showHolidays) {
      ALL_EVENTS.filter { it.date >= anchorDate && it.category == EventCategory.INDIAN_HOLIDAY }.take(5)
    } else {
      emptyList()
    }

    val upcomingJayantis = if (config.showJayanti) {
      ALL_EVENTS.filter { it.date >= anchorDate && it.category == EventCategory.JAYANTI }.take(5)
    } else {
      emptyList()
    }

    val upcomingDivas = if (config.showDivas) {
      ALL_EVENTS.filter { it.date >= anchorDate && it.category == EventCategory.DIVAS }.take(5)
    } else {
      emptyList()
    }

    val upcomingTithis = if (config.showTithi) {
      HinduPanchangEngine.getUpcomingMajorTithis(anchorDate, daysAhead = 45, language = lang).take(5)
    } else {
      emptyList()
    }

    // 1. All of today's exact events (Festivals, Holidays, Jayantis, Divas)
    val todayExactEvents = ALL_EVENTS.filter { it.date == anchorDate }
    todayExactEvents.forEach { todayExactRaw ->
      val allowTodayExact = when (todayExactRaw.category) {
        EventCategory.HINDU_FESTIVAL -> config.showFestivals
        EventCategory.INDIAN_HOLIDAY -> config.showHolidays
        EventCategory.TITHI -> config.showTithi
        EventCategory.JAYANTI -> config.showJayanti
        EventCategory.DIVAS -> config.showDivas
      }
      if (allowTodayExact) {
        val loc = localizeEvent(todayExactRaw, lang)
        items += FlashingItem(
          id = "today_${loc.id}",
          title = loc.title,
          subtitle = "${loc.greetingPrefix} • ${loc.tithiLabel}",
          dateBadge = anchorDate.formattedBadge(lang),
          tithiLine = todayTithiLine,
          category = loc.category,
          artworkType = loc.artworkType,
          date = anchorDate,
          isToday = true,
        )
      }
    }

    // 2. Today's live Panchang Tithi
    if (config.showTithi) {
      items += FlashingItem(
        id = "tithi_today_${anchorDate.year}_${anchorDate.month}_${anchorDate.day}",
        title = todayPanchang.fullTithiLabel,
        subtitle = "${str.livePanchangPrefix} • ${todayPanchang.paksha}",
        dateBadge = anchorDate.formattedBadge(lang),
        tithiLine = "${str.currentFestivalHeading}: ${getCurrentHeroFestival(anchorDate, lang).title}",
        category = EventCategory.TITHI,
        artworkType = if (todayPanchang.tithiNumber == 15) FestivalArtworkType.MOON_VRAT else FestivalArtworkType.TULSI_EKADASHI,
        date = anchorDate,
        isToday = true,
      )
    }

    fun CalendarEvent.toUpcomingFlash(prefixKey: String): FlashingItem {
      val loc = localizeEvent(this, lang)
      val daysAway = anchorDate.daysUntil(loc.date)
      val dateText = if (daysAway == 1) str.tomorrowWord else loc.date.formattedBadge(lang)
      return FlashingItem(
        id = "${prefixKey}_${loc.id}",
        title = loc.title,
        subtitle = "${loc.tithiLabel} • ${loc.date.dayOfWeekThreeLetter(lang)}",
        dateBadge = "$dateText • ${loc.date.year}",
        tithiLine = todayTithiLine,
        category = loc.category,
        artworkType = loc.artworkType,
        date = loc.date,
        isToday = false,
      )
    }

    // 3. Interleave upcoming Hindu festivals, Tithis, Indian holidays, Jayantis, and Divas
    val maxRounds = maxOf(
      upcomingFestivals.size,
      upcomingHolidays.size,
      upcomingJayantis.size,
      upcomingDivas.size,
      upcomingTithis.size,
    )
    for (i in 0 until maxRounds) {
      upcomingFestivals.getOrNull(i)?.let { raw ->
        if (raw.date != anchorDate) items += raw.toUpcomingFlash("fest")
      }
      upcomingTithis.getOrNull(i)?.let { panchang ->
        if (panchang.date != anchorDate) {
          items += FlashingItem(
            id = "tithi_${panchang.date.year}_${panchang.date.month}_${panchang.date.day}",
            title = panchang.fullTithiLabel,
            subtitle = "${AppLocalization.categoryBadge(EventCategory.TITHI, lang)} • ${panchang.paksha}",
            dateBadge = "${panchang.date.formattedBadge(lang)} • ${panchang.date.year}",
            tithiLine = "${str.todayTithiHeading}: ${todayPanchang.fullTithiLabel}",
            category = EventCategory.TITHI,
            artworkType = when (panchang.tithiNumber) {
              15, 4, 19 -> FestivalArtworkType.MOON_VRAT
              11, 26 -> FestivalArtworkType.TULSI_EKADASHI
              else -> FestivalArtworkType.DIYA_LOTUS
            },
            date = panchang.date,
            isToday = false,
          )
        }
      }
      upcomingHolidays.getOrNull(i)?.let { raw ->
        if (raw.date != anchorDate) items += raw.toUpcomingFlash("hol")
      }
      upcomingJayantis.getOrNull(i)?.let { raw ->
        if (raw.date != anchorDate) items += raw.toUpcomingFlash("jay")
      }
      upcomingDivas.getOrNull(i)?.let { raw ->
        if (raw.date != anchorDate) items += raw.toUpcomingFlash("div")
      }
    }

    if (items.isEmpty()) {
      items += FlashingItem(
        id = "fallback_tithi",
        title = todayPanchang.fullTithiLabel,
        subtitle = str.livePanchangPrefix,
        dateBadge = anchorDate.formattedBadge(lang),
        tithiLine = todayTithiLine,
        category = EventCategory.TITHI,
        artworkType = FestivalArtworkType.DIYA_LOTUS,
        date = anchorDate,
        isToday = true,
      )
    }

    return items.distinctBy { "${it.title}_${it.dateBadge}" }
  }

  private fun localizeEvent(event: CalendarEvent, lang: AppLanguage): CalendarEvent {
    if (lang == AppLanguage.ENGLISH) return event
    return event.copy(
      title = AppLocalization.translateEventTitle(event.title, lang),
      greetingPrefix = AppLocalization.translateGreeting(event.greetingPrefix, lang),
      tithiLabel = AppLocalization.translateTithiLabel(event.tithiLabel, lang),
    )
  }

  private fun event(
    id: String,
    y: Int,
    m: Int,
    d: Int,
    title: String,
    greeting: String,
    tithi: String,
    category: EventCategory,
    artwork: FestivalArtworkType,
    gazetted: Boolean = false,
    desc: String = "",
  ) = CalendarEvent(
    id = id,
    date = AppDate(y, m, d),
    title = title,
    greetingPrefix = greeting,
    tithiLabel = tithi,
    category = category,
    artworkType = artwork,
    isGazettedHoliday = gazetted,
    description = desc,
  )

  private fun buildEvents2025To2027(): List<CalendarEvent> = listOf(
    // 2025
    event("2025_diwali", 2025, 10, 20, "Diwali", "Happy", "Kartik Amavasya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, true, "Festival of Lights & Lakshmi Puja"),
    event("2025_chhath", 2025, 10, 27, "Chhath Puja", "Shubh", "Kartik Shukla Shashthi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.SUN_CHHATH, false, "Surya Shashthi Vrat"),
    event("2025_patel", 2025, 10, 31, "Sardar Patel Jayanti", "Tribute", "Rashtriya Ekta Diwas", EventCategory.JAYANTI, FestivalArtworkType.TRICOLOR_CHAKRA, false, "National Unity Day"),
    event("2025_gurpurab", 2025, 11, 5, "Guru Nanak Jayanti", "Happy", "Kartik Purnima", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.LAMP_GURPURAB, true, "Kartik Purnima & Prakash Utsav"),
    event("2025_baldiwas", 2025, 11, 14, "Children's Day / Bal Diwas", "Happy", "National Day", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2025_birsamunda", 2025, 11, 15, "Birsa Munda Jayanti", "Tribute", "Janjatiya Gaurav Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2025_lakshmibai", 2025, 11, 19, "Rani Lakshmibai Jayanti", "Tribute", "Veerangana Jayanti", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2025_samvidhan", 2025, 11, 26, "Samvidhan Diwas", "Tribute", "Constitution Day of India", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2025_navy", 2025, 12, 4, "Indian Navy Day", "Salute", "National Defence Divas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2025_vijay", 2025, 12, 16, "Vijay Diwas", "Salute", "Indian Armed Forces", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2025_ramanujan", 2025, 12, 22, "Ramanujan Jayanti", "Tribute", "National Mathematics Day", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2025_kisan", 2025, 12, 23, "Kisan Diwas", "Tribute", "National Farmers' Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2025_xmas", 2025, 12, 25, "Christmas", "Merry", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, true),

    // 2026
    event("2026_newyear", 2026, 1, 1, "New Year's Day", "Happy", "Pausha Shukla Trayodashi", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, false),
    event("2026_vivekananda", 2026, 1, 12, "Swami Vivekananda Jayanti", "Tribute", "National Youth Day / Yuva Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false, "Birth Anniversary of Swami Vivekananda"),
    event("2026_makar", 2026, 1, 14, "Makar Sankranti", "Happy", "Pausha Krishna Ekadashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KITE_SUN, false, "Uttarayan & Pongal Harvest Festival"),
    event("2026_army", 2026, 1, 15, "Indian Army Day", "Salute", "National Defence Divas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_vasant", 2026, 1, 23, "Vasant Panchami", "Shubh", "Magha Shukla Panchami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.LOTUS_VASANT, false, "Saraswati Puja & Spring Arrival"),
    event("2026_bose", 2026, 1, 23, "Subhas Chandra Bose Jayanti", "Tribute", "Parakram Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false, "Netaji Birth Anniversary"),
    event("2026_voters", 2026, 1, 25, "National Voters' Day", "Salute", "Matdata Diwas", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2026_rep", 2026, 1, 26, "Republic Day", "Happy", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true, "Constitution Day of India"),
    event("2026_shaheed", 2026, 1, 30, "Shaheed Diwas", "Tribute", "Martyrs' Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_ravidas", 2026, 2, 1, "Guru Ravidas Jayanti", "Shubh", "Magha Purnima", EventCategory.JAYANTI, FestivalArtworkType.LAMP_GURPURAB, false),
    event("2026_dayanand", 2026, 2, 12, "Maharishi Dayanand Jayanti", "Tribute", "Phalguna Krishna Dashami", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_shivratri", 2026, 2, 15, "Maha Shivratri", "Har Har Mahadev", "Phalguna Krishna Chaturdashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.SHIV_TRISHUL, true, "Great Night of Lord Shiva"),
    event("2026_shivaji", 2026, 2, 19, "Shivaji Maharaj Jayanti", "Jai Bhavani", "Chhatrapati Shivaji Jayanti", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_science", 2026, 2, 28, "National Science Day", "Salute", "Vigyan Diwas • C.V. Raman", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_holika", 2026, 3, 3, "Holika Dahan", "Shubh", "Phalguna Purnima", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, false),
    event("2026_holi", 2026, 3, 4, "Holi", "Happy", "Chaitra Krishna Pratipada", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.HOLI_GULAL, true, "Festival of Colors"),
    event("2026_women", 2026, 3, 8, "International Women's Day", "Salute", "Mahila Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2026_gudi", 2026, 3, 19, "Gudi Padwa / Ugadi", "Shubh", "Chaitra Shukla Pratipada", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false, "Hindu New Year • Chaitra Navratri Begins"),
    event("2026_bhagatsingh", 2026, 3, 23, "Bhagat Singh Shaheed Diwas", "Tribute", "Martyrdom Anniversary", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2026_ramnavami", 2026, 3, 27, "Ram Navami", "Jai Shri Ram", "Chaitra Shukla Navami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.BOW_DUSSEHRA, true, "Birth Anniversary of Lord Rama"),
    event("2026_mahavir", 2026, 3, 31, "Mahavir Jayanti", "Shubh", "Chaitra Shukla Trayodashi", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.LOTUS_VASANT, true),
    event("2026_hanuman", 2026, 4, 2, "Hanuman Jayanti", "Jai Bajrangbali", "Chaitra Purnima", EventCategory.JAYANTI, FestivalArtworkType.SUN_CHHATH, false, "Birth Anniversary of Lord Hanuman"),
    event("2026_goodfri", 2026, 4, 3, "Good Friday", "Blessed", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, true),
    event("2026_phule_jayanti", 2026, 4, 11, "Jyotirao Phule Jayanti", "Tribute", "Samata Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_ambedkar", 2026, 4, 14, "Ambedkar Jayanti", "Tribute", "Vaishakha Krishna Dwadashi", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2026_akshaya", 2026, 4, 19, "Akshaya Tritiya", "Shubh", "Vaishakha Shukla Tritiya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false),
    event("2026_parshuram", 2026, 4, 19, "Parshuram Jayanti", "Shubh", "Vaishakha Shukla Tritiya", EventCategory.JAYANTI, FestivalArtworkType.BOW_DUSSEHRA, false),
    event("2026_earth", 2026, 4, 22, "World Earth Day", "Salute", "Prithvi Diwas", EventCategory.DIVAS, FestivalArtworkType.TULSI_EKADASHI, false),
    event("2026_buddha", 2026, 5, 1, "Buddha Purnima", "Shubh", "Vaishakha Purnima", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.MOON_VRAT, true),
    event("2026_labour", 2026, 5, 1, "Labour Day", "Salute", "Shramik Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_tagore", 2026, 5, 7, "Rabindranath Tagore Jayanti", "Tribute", "Pochishe Boishakh", EventCategory.JAYANTI, FestivalArtworkType.LOTUS_VASANT, false),
    event("2026_pratap", 2026, 5, 19, "Maharana Pratap Jayanti", "Jai Mewar", "Jyeshtha Shukla Tritiya", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_env", 2026, 6, 5, "World Environment Day", "Salute", "Paryavaran Diwas", EventCategory.DIVAS, FestivalArtworkType.TULSI_EKADASHI, false),
    event("2026_yoga", 2026, 6, 21, "International Yoga Day", "Shubh", "Yog Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2026_nirjala", 2026, 6, 25, "Nirjala Ekadashi", "Shubh", "Jyeshtha Shukla Ekadashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.TULSI_EKADASHI, false),
    event("2026_kabir", 2026, 6, 29, "Kabir Das Jayanti", "Shubh", "Jyeshtha Purnima", EventCategory.JAYANTI, FestivalArtworkType.LAMP_GURPURAB, false),
    event("2026_doctors", 2026, 7, 1, "National Doctors' Day", "Salute", "Chikitsak Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_rathyatra", 2026, 7, 16, "Jagannath Rath Yatra", "Jai Jagannath", "Ashadha Shukla Dwitiya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false),
    event("2026_kargil", 2026, 7, 26, "Kargil Vijay Diwas", "Salute", "Bravehearts Tribute Day", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2026_gurupurnima", 2026, 7, 29, "Guru Purnima", "Shubh", "Ashadha Purnima", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.MOON_VRAT, false),
    event("2026_indep", 2026, 8, 15, "Independence Day", "Happy", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true, "79th Independence Day of India"),
    event("2026_nagpanchami", 2026, 8, 17, "Nag Panchami", "Shubh", "Shravana Shukla Panchami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.SHIV_TRISHUL, false),
    event("2026_tulsidas", 2026, 8, 19, "Tulsidas Jayanti", "Shubh", "Shravana Shukla Saptami", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_rakhi", 2026, 8, 28, "Raksha Bandhan", "Happy", "Shravana Purnima", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.RAKHI_THREAD, false, "Bond of Sibling Love & Protection"),
    event("2026_sports", 2026, 8, 29, "National Sports Day", "Salute", "Khel Diwas • Dhyan Chand", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_janmashtami", 2026, 9, 4, "Krishna Janmashtami", "Happy", "Bhadrapada Krishna Ashtami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.FLUTE_PEACOCK, true, "Birth of Lord Sri Krishna"),
    event("2026_teachers", 2026, 9, 5, "Teachers' Day", "Tribute", "Shikshak Diwas • Radhakrishnan", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2026_ganesh", 2026, 9, 14, "Ganesh Chaturthi", "Ganpati Bappa", "Bhadrapada Shukla Chaturthi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.GANESHA_MODAK, false, "Vinayaka Chaturthi Celebration"),
    event("2026_hindi", 2026, 9, 14, "Hindi Diwas", "Shubh", "Rajbhasha Hindi Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_engineers", 2026, 9, 15, "Engineers' Day", "Salute", "Abhiyanta Diwas • Visvesvaraya", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_anant", 2026, 9, 25, "Anant Chaturdashi", "Shubh", "Bhadrapada Shukla Chaturdashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.GANESHA_MODAK, false),
    event("2026_gandhi", 2026, 10, 2, "Gandhi Jayanti", "Tribute", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2026_shastri", 2026, 10, 2, "Lal Bahadur Shastri Jayanti", "Tribute", "Jai Jawan Jai Kisan", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_airforce", 2026, 10, 8, "Indian Air Force Day", "Salute", "Vayu Sena Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_navratri", 2026, 10, 11, "Sharad Navratri", "Shubh", "Ashwin Shukla Pratipada", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false, "Nine Sacred Nights of Maa Durga"),
    event("2026_kalam", 2026, 10, 15, "APJ Abdul Kalam Jayanti", "Tribute", "World Students' Day", EventCategory.JAYANTI, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_ashtami", 2026, 10, 19, "Durga Ashtami", "Jai Mata Di", "Ashwin Shukla Ashtami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false),
    event("2026_dussehra", 2026, 10, 20, "Dussehra", "Happy", "Ashwin Shukla Dashami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.BOW_DUSSEHRA, true, "Vijayadashami Victory of Dharma"),
    event("2026_valmiki", 2026, 10, 26, "Valmiki Jayanti", "Shubh", "Ashwin Purnima", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_karwa", 2026, 10, 29, "Karwa Chauth", "Shubh", "Kartik Krishna Chaturthi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.MOON_VRAT, false),
    event("2026_patel", 2026, 10, 31, "Sardar Patel Jayanti", "Tribute", "Rashtriya Ekta Diwas", EventCategory.JAYANTI, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2026_dhanteras", 2026, 11, 6, "Dhanteras", "Shubh", "Kartik Krishna Trayodashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false),
    event("2026_diwali", 2026, 11, 8, "Diwali", "Happy", "Kartik Amavasya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, true, "Deepavali & Lakshmi Ganesh Puja"),
    event("2026_bhaidooj", 2026, 11, 11, "Bhai Dooj", "Happy", "Kartik Shukla Dwitiya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, false),
    event("2026_baldiwas", 2026, 11, 14, "Children's Day / Bal Diwas", "Happy", "Bal Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2026_chhath", 2026, 11, 15, "Chhath Puja", "Shubh", "Kartik Shukla Shashthi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.SUN_CHHATH, false, "Sandhya Arghya to Lord Surya"),
    event("2026_birsamunda", 2026, 11, 15, "Birsa Munda Jayanti", "Tribute", "Janjatiya Gaurav Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_lakshmibai", 2026, 11, 19, "Rani Lakshmibai Jayanti", "Tribute", "Jhansi Ki Rani Jayanti", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_ekadashi", 2026, 11, 20, "Dev Uthani Ekadashi", "Shubh", "Kartik Shukla Ekadashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.TULSI_EKADASHI, false, "Prabodhini Ekadashi & Tulsi Vivah"),
    event("2026_tulsivivah", 2026, 11, 21, "Diwali Devotsav", "Happy", "Kartik Shukla Dwadashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, false, "Tulsi Vivah & Deepotsav"),
    event("2026_vaikuntha", 2026, 11, 23, "Vaikuntha Chaturdashi", "Shubh", "Kartik Shukla Chaturdashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, false, "Sacred Hari-Hara Milan & Deep Daan"),
    event("2026_devdeepawali", 2026, 11, 24, "Kartik Purnima", "Happy", "Kartik Purnima • Dev Deepawali", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, false, "Dev Deepawali & Ganga Snan"),
    event("2026_gurunanak", 2026, 11, 24, "Guru Nanak Jayanti", "Happy", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.LAMP_GURPURAB, true),
    event("2026_samvidhan", 2026, 11, 26, "Samvidhan Diwas", "Tribute", "Constitution Day of India", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false, "Adoption of Constitution of India"),
    event("2026_phule_smriti", 2026, 11, 28, "Jyotirao Phule Smriti Diwas", "Tribute", "Social Reformer Tribute", EventCategory.DIVAS, FestivalArtworkType.JAYANTI_GARLAND, false, "Mahatma Jyotirao Phule Punyatithi"),
    event("2026_utpanna", 2026, 12, 4, "Utpanna Ekadashi", "Shubh", "Margashirsha Krishna Ekadashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.TULSI_EKADASHI, false),
    event("2026_navy", 2026, 12, 4, "Indian Navy Day", "Salute", "Nausena Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_flagday", 2026, 12, 7, "Armed Forces Flag Day", "Salute", "Sashastra Sena Jhanda Diwas", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2026_vivah", 2026, 12, 14, "Vivah Panchami", "Shubh", "Margashirsha Shukla Panchami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.BOW_DUSSEHRA, false),
    event("2026_vijay", 2026, 12, 16, "Vijay Diwas", "Salute", "Historic Victory Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_geeta", 2026, 12, 20, "Geeta Jayanti", "Shubh", "Margashirsha Shukla Ekadashi", EventCategory.JAYANTI, FestivalArtworkType.FLUTE_PEACOCK, false, "Mokshada Ekadashi & Bhagavad Gita Day"),
    event("2026_ramanujan", 2026, 12, 22, "Ramanujan Jayanti", "Tribute", "National Mathematics Day", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2026_dattatreya", 2026, 12, 23, "Dattatreya Jayanti", "Shubh", "Margashirsha Purnima", EventCategory.JAYANTI, FestivalArtworkType.MOON_VRAT, false),
    event("2026_kisan", 2026, 12, 23, "Kisan Diwas", "Tribute", "Chaudhary Charan Singh Jayanti", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2026_xmas", 2026, 12, 25, "Christmas", "Merry", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, true),
    event("2026_sushasan", 2026, 12, 25, "Good Governance Day", "Tribute", "Atal Bihari Vajpayee Jayanti", EventCategory.DIVAS, FestivalArtworkType.JAYANTI_GARLAND, false),

    // 2027
    event("2027_newyear", 2027, 1, 1, "New Year's Day", "Happy", "Pausha Krishna Dashami", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, false),
    event("2027_vivekananda", 2027, 1, 12, "Swami Vivekananda Jayanti", "Tribute", "National Youth Day", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_makar", 2027, 1, 14, "Makar Sankranti", "Happy", "Pausha Shukla Saptami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KITE_SUN, false, "Pongal & Uttarayan"),
    event("2027_army", 2027, 1, 15, "Indian Army Day", "Salute", "Thal Sena Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_bose", 2027, 1, 23, "Subhas Chandra Bose Jayanti", "Tribute", "Parakram Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_rep", 2027, 1, 26, "Republic Day", "Happy", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2027_shaheed", 2027, 1, 30, "Shaheed Diwas", "Tribute", "Martyrs' Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_vasant", 2027, 2, 11, "Vasant Panchami", "Shubh", "Magha Shukla Panchami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_shivaji", 2027, 2, 19, "Shivaji Maharaj Jayanti", "Jai Bhavani", "Maratha Pride Day", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_science", 2027, 2, 28, "National Science Day", "Salute", "Vigyan Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_shivratri", 2027, 3, 6, "Maha Shivratri", "Har Har Mahadev", "Phalguna Krishna Chaturdashi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.SHIV_TRISHUL, true),
    event("2027_women", 2027, 3, 8, "International Women's Day", "Salute", "Mahila Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_holi", 2027, 3, 22, "Holi", "Happy", "Chaitra Krishna Pratipada", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.HOLI_GULAL, true),
    event("2027_bhagatsingh", 2027, 3, 23, "Bhagat Singh Shaheed Diwas", "Tribute", "Shaheed Diwas", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2027_gudi", 2027, 4, 7, "Gudi Padwa / Ugadi", "Shubh", "Chaitra Shukla Pratipada", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.KALASH_NAVRATRI, false),
    event("2027_ambedkar", 2027, 4, 14, "Ambedkar Jayanti", "Tribute", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2027_ramnavami", 2027, 4, 15, "Ram Navami", "Jai Shri Ram", "Chaitra Shukla Navami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.BOW_DUSSEHRA, true),
    event("2027_hanuman", 2027, 4, 21, "Hanuman Jayanti", "Jai Bajrangbali", "Chaitra Purnima", EventCategory.JAYANTI, FestivalArtworkType.SUN_CHHATH, false),
    event("2027_earth", 2027, 4, 22, "World Earth Day", "Salute", "Prithvi Diwas", EventCategory.DIVAS, FestivalArtworkType.TULSI_EKADASHI, false),
    event("2027_tagore", 2027, 5, 7, "Rabindranath Tagore Jayanti", "Tribute", "Gurudev Jayanti", EventCategory.JAYANTI, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_yoga", 2027, 6, 21, "International Yoga Day", "Shubh", "Yog Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_kargil", 2027, 7, 26, "Kargil Vijay Diwas", "Salute", "Victory Day", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2027_indep", 2027, 8, 15, "Independence Day", "Happy", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2027_rakhi", 2027, 8, 17, "Raksha Bandhan", "Happy", "Shravana Purnima", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.RAKHI_THREAD, false),
    event("2027_janmashtami", 2027, 8, 25, "Krishna Janmashtami", "Happy", "Bhadrapada Krishna Ashtami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.FLUTE_PEACOCK, true),
    event("2027_sports", 2027, 8, 29, "National Sports Day", "Salute", "Khel Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_ganesh", 2027, 9, 4, "Ganesh Chaturthi", "Ganpati Bappa", "Bhadrapada Shukla Chaturthi", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.GANESHA_MODAK, false),
    event("2027_teachers", 2027, 9, 5, "Teachers' Day", "Tribute", "Shikshak Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_hindi", 2027, 9, 14, "Hindi Diwas", "Shubh", "Rajbhasha Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_gandhi", 2027, 10, 2, "Gandhi Jayanti", "Tribute", "National Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.TRICOLOR_CHAKRA, true),
    event("2027_shastri", 2027, 10, 2, "Lal Bahadur Shastri Jayanti", "Tribute", "Jai Jawan Jai Kisan", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_dussehra", 2027, 10, 9, "Dussehra", "Happy", "Ashwin Shukla Dashami", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.BOW_DUSSEHRA, true),
    event("2027_kalam", 2027, 10, 15, "APJ Abdul Kalam Jayanti", "Tribute", "World Students' Day", EventCategory.JAYANTI, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_diwali", 2027, 10, 29, "Diwali", "Happy", "Kartik Amavasya", EventCategory.HINDU_FESTIVAL, FestivalArtworkType.DIYA_LOTUS, true),
    event("2027_patel", 2027, 10, 31, "Sardar Patel Jayanti", "Tribute", "Rashtriya Ekta Diwas", EventCategory.JAYANTI, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2027_gurunanak", 2027, 11, 14, "Guru Nanak Jayanti", "Happy", "Kartik Purnima", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.LAMP_GURPURAB, true),
    event("2027_baldiwas", 2027, 11, 14, "Children's Day / Bal Diwas", "Happy", "Bal Diwas", EventCategory.DIVAS, FestivalArtworkType.LOTUS_VASANT, false),
    event("2027_birsamunda", 2027, 11, 15, "Birsa Munda Jayanti", "Tribute", "Janjatiya Gaurav Diwas", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_samvidhan", 2027, 11, 26, "Samvidhan Diwas", "Tribute", "Constitution Day of India", EventCategory.DIVAS, FestivalArtworkType.TRICOLOR_CHAKRA, false),
    event("2027_navy", 2027, 12, 4, "Indian Navy Day", "Salute", "Nausena Diwas", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_vijay", 2027, 12, 16, "Vijay Diwas", "Salute", "Victory Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_ramanujan", 2027, 12, 22, "Ramanujan Jayanti", "Tribute", "National Mathematics Day", EventCategory.JAYANTI, FestivalArtworkType.JAYANTI_GARLAND, false),
    event("2027_kisan", 2027, 12, 23, "Kisan Diwas", "Tribute", "National Farmers' Day", EventCategory.DIVAS, FestivalArtworkType.DIVAS_TORCH, false),
    event("2027_xmas", 2027, 12, 25, "Christmas", "Merry", "Indian Gazetted Holiday", EventCategory.INDIAN_HOLIDAY, FestivalArtworkType.STAR_CHRISTMAS, true),
  )
}
