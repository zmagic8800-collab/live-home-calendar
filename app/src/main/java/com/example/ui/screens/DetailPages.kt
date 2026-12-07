package com.example.ui.screens

import android.graphics.RectF
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.data.FestivalRepository
import com.example.data.HinduPanchangEngine
import com.example.graphics.FestivalArtworkRenderer
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.PanchangInfo
import com.example.model.WidgetConfig
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldHoliday
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.GlassBorder
import java.util.Calendar

@Composable
fun FullMonthCalendarPage(
  selectedDate: AppDate,
  config: WidgetConfig,
  onSelectDate: (AppDate) -> Unit,
  onPreviewOnWidget: (AppDate) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val lang = config.language
  val str = AppLocalization.strings(lang)
  var viewYear by rememberSaveable(selectedDate.year) { mutableIntStateOf(selectedDate.year) }
  var viewMonth by rememberSaveable(selectedDate.month) { mutableIntStateOf(selectedDate.month) }
  var focusedDate by remember(selectedDate) { mutableStateOf(selectedDate) }

  val monthDaysInfo = remember(viewYear, viewMonth) {
    val cal = Calendar.getInstance().apply {
      clear()
      set(Calendar.YEAR, viewYear)
      set(Calendar.MONTH, viewMonth - 1)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    val startDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    Triple(startDayOffset, maxDay, AppDate(viewYear, viewMonth, 1).monthShortTitle(lang))
  }
  val startOffset = monthDaysInfo.first
  val daysInMonth = monthDaysInfo.second
  val monthTitle = monthDaysInfo.third
  val today = AppDate.today()

  val focusedEvents = remember(focusedDate, lang) { FestivalRepository.getEventsForDate(focusedDate, lang) }
  val focusedPanchang = remember(focusedDate, lang) { HinduPanchangEngine.getPanchangForDate(focusedDate, lang) }
  val monthEvents = remember(viewYear, viewMonth, lang) {
    FestivalRepository.getAllEvents(lang).filter { it.date.year == viewYear && it.date.month == viewMonth }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    DetailHeaderBar(
      title = str.monthCalendarTitle,
      backLabel = str.backToWidgetBtn,
      onBack = onBack,
      trailingAction = {
        OutlinedButton(
          onClick = {
            val t = AppDate.today()
            viewYear = t.year
            viewMonth = t.month
            focusedDate = t
            onSelectDate(t)
          },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Icon(Icons.Rounded.Today, contentDescription = str.todayBtn, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(str.todayBtn, fontSize = 12.sp)
        }
      },
    )

    // Month & Year Controls
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x9606070A),
      border = BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = {
              if (viewMonth == 1) {
                viewMonth = 12
                viewYear -= 1
              } else {
                viewMonth -= 1
              }
            },
            modifier = Modifier.testTag("month_prev_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = str.prevBtn, tint = Color.White)
          }
          Text(
            text = "$monthTitle $viewYear",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = FestiveGold,
          )
          IconButton(
            onClick = {
              if (viewMonth == 12) {
                viewMonth = 1
                viewYear += 1
              } else {
                viewMonth += 1
              }
            },
            modifier = Modifier.testTag("month_next_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = str.nextBtn, tint = Color.White)
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(2025, 2026, 2027).forEach { yr ->
            FilterChip(
              selected = viewYear == yr,
              onClick = { viewYear = yr },
              label = { Text(yr.toString(), fontWeight = FontWeight.Bold) },
            )
          }
        }

        // Day-of-week header row
        val weekLabels = if (lang == AppLanguage.HINDI) {
          listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")
        } else {
          listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        }
        Row(modifier = Modifier.fillMaxWidth()) {
          weekLabels.forEachIndexed { idx, lbl ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
              Text(
                text = lbl,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (idx == 0) Color(0xFFFDA4AF) else ElectricCyan,
              )
            }
          }
        }

        // Calendar grid rows (6 weeks max)
        val totalCells = startOffset + daysInMonth
        val rows = (totalCells + 6) / 7
        for (row in 0 until rows) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (col in 0 until 7) {
              val cellIndex = row * 7 + col
              val dayNum = cellIndex - startOffset + 1
              if (dayNum in 1..daysInMonth) {
                val cellDate = AppDate(viewYear, viewMonth, dayNum)
                val dayEvents = monthEvents.filter { it.date.day == dayNum }
                val hasHinduFest = dayEvents.any { it.category == EventCategory.HINDU_FESTIVAL }
                val hasHoliday = dayEvents.any { it.category == EventCategory.INDIAN_HOLIDAY }
                val isMajorTithi = remember(cellDate) { HinduPanchangEngine.getPanchangForDate(cellDate, lang).isMajorTithi }
                val isSelected = cellDate == focusedDate
                val isToday = cellDate == today

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      when {
                        isSelected -> Brush.verticalGradient(listOf(ElectricCyan.copy(alpha = 0.42f), Color(0x88081B33)))
                        isToday -> Brush.verticalGradient(listOf(FestiveGold.copy(alpha = 0.25f), Color(0x6606070A)))
                        else -> Brush.verticalGradient(listOf(Color(0x55080B10), Color(0x55080B10)))
                      },
                    )
                    .border(
                      width = if (isSelected || isToday) 1.3.dp else 0.6.dp,
                      color = when {
                        isSelected -> ElectricCyan
                        isToday -> FestiveGold
                        else -> Color.White.copy(alpha = 0.12f)
                      },
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable {
                      focusedDate = cellDate
                      onSelectDate(cellDate)
                    },
                  contentAlignment = Alignment.Center,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = dayNum.toString(),
                      color = if (col == 0 && !isSelected) Color(0xFFFDA4AF) else Color.White,
                      fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                      fontSize = 13.5.sp,
                    )
                    if (hasHinduFest || hasHoliday || isMajorTithi) {
                      Spacer(Modifier.height(2.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (hasHinduFest) Box(Modifier.size(4.dp).clip(CircleShape).background(FestiveGold))
                        if (hasHoliday) Box(Modifier.size(4.dp).clip(CircleShape).background(EmeraldHoliday))
                        if (isMajorTithi) Box(Modifier.size(4.dp).clip(CircleShape).background(ElectricCyan))
                      }
                    }
                  }
                }
              } else {
                Spacer(modifier = Modifier.weight(1f).height(48.dp))
              }
            }
          }
        }
      }
    }

    // Selected Date Summary + Events for Month
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x9906070A),
      border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "${focusedDate.formattedFull(lang)} ${focusedDate.year}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Text(
          text = "${str.tithiPrefix}: ${focusedPanchang.fullTithiLabel}",
          style = MaterialTheme.typography.bodyMedium,
          color = ElectricCyan,
          fontWeight = FontWeight.SemiBold,
        )
        if (focusedEvents.isEmpty()) {
          Text(str.noEventsThisDay, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
          focusedEvents.forEach { ev ->
            val catCol = categoryAccent(ev.category)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(catCol.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${ev.title} • ${ev.tithiLabel}",
                color = catCol,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
              )
            }
          }
        }
        Button(
          onClick = { onPreviewOnWidget(focusedDate) },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF041020)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("month_preview_widget_btn"),
        ) {
          Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(str.previewOnWidgetBtn, fontWeight = FontWeight.Bold)
        }
      }
    }

    if (monthEvents.isNotEmpty()) {
      Text(
        text = "$monthTitle $viewYear — ${monthEvents.size}",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
      )
      monthEvents.forEach { ev ->
        EventDetailListCard(event = ev, lang = lang, onClick = {
          focusedDate = ev.date
          onSelectDate(ev.date)
        })
      }
    }
    Spacer(Modifier.height(12.dp))
  }
}

@Composable
fun CurrentFestivalDetailsPage(
  selectedDate: AppDate,
  config: WidgetConfig,
  onStepDay: (Int) -> Unit,
  onResetToday: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val lang = config.language
  val str = AppLocalization.strings(lang)
  val panchang = remember(selectedDate, lang) { HinduPanchangEngine.getPanchangForDate(selectedDate, lang) }
  val todayEvents = remember(selectedDate, lang) { FestivalRepository.getEventsForDate(selectedDate, lang) }
  val leadEvent = todayEvents.firstOrNull()
  val fallbackArt = if (panchang.tithiNumber == 15 || panchang.tithiNumber == 30) {
    com.example.model.FestivalArtworkType.MOON_VRAT
  } else {
    com.example.model.FestivalArtworkType.LOTUS_VASANT
  }

  val todayFestivals = remember(todayEvents) { todayEvents.filter { it.category == EventCategory.HINDU_FESTIVAL } }
  val todayHolidays = remember(todayEvents) { todayEvents.filter { it.category == EventCategory.INDIAN_HOLIDAY } }
  val todayJayantis = remember(todayEvents) {
    todayEvents.filter { it.category == EventCategory.JAYANTI || it.title.contains("Jayanti", ignoreCase = true) }
  }
  val todayDivas = remember(todayEvents) {
    todayEvents.filter {
      it.category == EventCategory.DIVAS ||
        it.title.contains("Diwas", ignoreCase = true) ||
        it.title.equals("Republic Day", ignoreCase = true) ||
        it.title.equals("Independence Day", ignoreCase = true)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    DetailHeaderBar(
      title = str.currentDetailsTitle,
      backLabel = str.backToWidgetBtn,
      onBack = onBack,
      trailingAction = {
        OutlinedButton(
          onClick = onResetToday,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Icon(Icons.Rounded.Today, contentDescription = str.todayBtn, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(str.todayBtn, fontSize = 12.sp)
        }
      },
    )

    // Date Stepper Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(onClick = { onStepDay(-1) }) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = str.prevBtn, modifier = Modifier.size(18.dp))
        Text(str.prevBtn)
      }
      Text(
        text = "${selectedDate.formattedFull(lang)} ${selectedDate.year}",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = ElectricCyan,
      )
      OutlinedButton(onClick = { onStepDay(1) }) {
        Text(str.nextBtn)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = str.nextBtn, modifier = Modifier.size(18.dp))
      }
    }

    // 3D Glass Artwork Showcase Card (Today Only — never upcoming dates)
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = Color(0x9C06070A),
      border = BorderStroke(1.3.dp, if (leadEvent == null) Color(0xFF94A3B8).copy(alpha = 0.6f) else FestiveGold.copy(alpha = 0.65f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Canvas(
          modifier = Modifier
            .size(150.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF030814)),
        ) {
          drawIntoCanvas { canvas ->
            FestivalArtworkRenderer.drawFestivalArt(
              canvas = canvas.nativeCanvas,
              bounds = RectF(0f, 0f, size.width, size.height),
              artworkType = leadEvent?.artworkType ?: fallbackArt,
              glowIntensity = 1.0f,
              animPhase = 0f,
            )
          }
        }
        Text(
          text = if (leadEvent == null) str.normalDayBadge else leadEvent.greetingPrefix.uppercase(),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = ElectricCyan,
        )
        Text(
          text = leadEvent?.title ?: str.noSpecialDayTitle,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = if (leadEvent == null) Color(0xFFE2E8F0) else FestiveGold,
        )
        Text(
          text = if (leadEvent == null) {
            "${selectedDate.formattedFull(lang)} ${selectedDate.year} • ${str.noSpecialDaySubtitle}"
          } else {
            "${leadEvent.date.formattedFull(lang)} ${leadEvent.date.year} • ${leadEvent.tithiLabel}"
          },
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White,
        )
      }
    }

    if (todayEvents.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0x94060910),
        border = BorderStroke(1.dp, Color(0xFF94A3B8).copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "${str.normalDayBadge} • ${selectedDate.formattedFull(lang)} ${selectedDate.year}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8),
          )
          Text(
            text = str.noSpecialDayTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
          Text(
            text = str.noSpecialDaySubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // 1. Today's Exact Hindu Festival(s)
    todayFestivals.forEach { fest ->
      DetailCategoryCard(
        badge = "${str.currentFestivalHeading} • ${str.todayWord}",
        title = fest.title,
        dateText = "${fest.date.formattedFull(lang)} ${fest.date.year}",
        subtitle = fest.tithiLabel,
        description = fest.description,
        accent = FestiveGold,
        artworkType = fest.artworkType,
      )
    }

    // 2. Today's Exact Indian Holiday(s)
    todayHolidays.forEach { holiday ->
      DetailCategoryCard(
        badge = if (holiday.isGazettedHoliday) "${str.nextHolidayHeading} • GAZETTED • ${str.todayWord}" else "${str.nextHolidayHeading} • ${str.todayWord}",
        title = holiday.title,
        dateText = "${holiday.date.formattedFull(lang)} ${holiday.date.year}",
        subtitle = holiday.tithiLabel,
        description = holiday.description,
        accent = EmeraldHoliday,
        artworkType = holiday.artworkType,
      )
    }

    // 3. Today's Live Panchang Tithi Card
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x9606070A),
      border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.NightsStay, contentDescription = str.todayTithiHeading, tint = ElectricCyan)
          Spacer(Modifier.width(8.dp))
          Text(str.todayTithiHeading, style = MaterialTheme.typography.labelLarge, color = ElectricCyan, fontWeight = FontWeight.Bold)
        }
        Text(
          text = panchang.fullTithiLabel,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
        Text(
          text = "${panchang.hindiMaas} • ${panchang.paksha} (${selectedDate.formattedFull(lang)})",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
          progress = { panchang.lunarPhaseFraction.coerceIn(0f, 1f) },
          color = ElectricCyan,
          trackColor = Color.White.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
        )
      }
    }

    // 4. All Jayantis occurring TODAY
    todayJayantis.forEach { jayanti ->
      DetailCategoryCard(
        badge = "${str.currentJayantiHeading} • ${str.todayWord}",
        title = jayanti.title,
        dateText = "${jayanti.date.formattedFull(lang)} ${jayanti.date.year}",
        subtitle = jayanti.tithiLabel,
        description = jayanti.description,
        accent = Color(0xFFFF9F1C),
        artworkType = jayanti.artworkType,
      )
    }

    // 5. All Divas occurring TODAY
    todayDivas.forEach { divas ->
      DetailCategoryCard(
        badge = "${str.currentDivasHeading} • ${str.todayWord}",
        title = divas.title,
        dateText = "${divas.date.formattedFull(lang)} ${divas.date.year}",
        subtitle = divas.tithiLabel,
        description = divas.description,
        accent = Color(0xFFC084FC),
        artworkType = divas.artworkType,
      )
    }

    Spacer(Modifier.height(12.dp))
  }
}

private sealed interface YearItem {
  val date: AppDate
  val category: EventCategory
  val title: String
  val subtitle: String

  data class EventEntry(val event: CalendarEvent) : YearItem {
    override val date: AppDate get() = event.date
    override val category: EventCategory get() = event.category
    override val title: String get() = event.title
    override val subtitle: String get() = event.tithiLabel
  }

  data class TithiEntry(val panchang: PanchangInfo) : YearItem {
    override val date: AppDate get() = panchang.date
    override val category: EventCategory get() = EventCategory.TITHI
    override val title: String get() = panchang.fullTithiLabel
    override val subtitle: String get() = "${panchang.hindiMaas} • ${panchang.paksha}"
  }
}

@Composable
fun FullYearUpcomingPage(
  anchorDate: AppDate,
  config: WidgetConfig,
  onPreviewDateOnWidget: (AppDate) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  val lang = config.language
  val str = AppLocalization.strings(lang)
  var query by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf<EventCategory?>(null) }

  val allYearItems = remember(anchorDate, lang) {
    val events = FestivalRepository.getFullYearEvents(anchorDate, lang).map { YearItem.EventEntry(it) }
    val tithis = HinduPanchangEngine.getUpcomingMajorTithis(anchorDate, daysAhead = 365, language = lang)
      .map { YearItem.TithiEntry(it) }
    (events + tithis).sortedBy { it.date }
  }

  val filteredItems = remember(allYearItems, query, selectedCategory) {
    val q = query.trim().lowercase()
    allYearItems.filter { item ->
      val catOk = selectedCategory == null || item.category == selectedCategory
      val qOk = q.isEmpty() || item.title.lowercase().contains(q) || item.subtitle.lowercase().contains(q)
      catOk && qOk
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      DetailHeaderBar(
        title = str.yearUpcomingTitle,
        backLabel = str.backToWidgetBtn,
        onBack = onBack,
      )
    }

    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text(str.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("year_upcoming_search"),
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = selectedCategory == null,
          onClick = { selectedCategory = null },
          label = { Text(str.filterAll) },
        )
        FilterChip(
          selected = selectedCategory == EventCategory.HINDU_FESTIVAL,
          onClick = { selectedCategory = EventCategory.HINDU_FESTIVAL },
          label = { Text(str.filterFestivals) },
        )
        FilterChip(
          selected = selectedCategory == EventCategory.INDIAN_HOLIDAY,
          onClick = { selectedCategory = EventCategory.INDIAN_HOLIDAY },
          label = { Text(str.filterHolidays) },
        )
        FilterChip(
          selected = selectedCategory == EventCategory.JAYANTI,
          onClick = { selectedCategory = EventCategory.JAYANTI },
          label = { Text(str.filterJayanti) },
        )
        FilterChip(
          selected = selectedCategory == EventCategory.DIVAS,
          onClick = { selectedCategory = EventCategory.DIVAS },
          label = { Text(str.filterDivas) },
        )
        FilterChip(
          selected = selectedCategory == EventCategory.TITHI,
          onClick = { selectedCategory = EventCategory.TITHI },
          label = { Text(str.filterTithi) },
        )
      }
    }

    items(filteredItems, key = { "${it.category.name}_${it.date.year}_${it.date.month}_${it.date.day}_${it.title}" }) { item ->
      val accent = categoryAccent(item.category)
      val daysAway = anchorDate.daysUntil(item.date)
      val daysLabel = when {
        daysAway == 0 -> str.todayWord
        daysAway == 1 -> str.tomorrowWord
        else -> "+${daysAway}d"
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0x9406070A),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onPreviewDateOnWidget(item.date) },
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (item is YearItem.EventEntry) {
            Canvas(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF030814)),
            ) {
              drawIntoCanvas { canvas ->
                FestivalArtworkRenderer.drawFestivalArt(
                  canvas = canvas.nativeCanvas,
                  bounds = RectF(0f, 0f, size.width, size.height),
                  artworkType = item.event.artworkType,
                  glowIntensity = 0.9f,
                  animPhase = 0f,
                )
              }
            }
          } else {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ElectricCyan.copy(alpha = 0.14f))
                .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
            }
          }

          Spacer(Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = AppLocalization.categoryBadge(item.category, lang),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
              )
              Text(
                text = "• $daysLabel",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.78f),
              )
            }
            Text(
              text = item.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${item.date.formattedFull(lang)} ${item.date.year} • ${item.subtitle}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DetailHeaderBar(
  title: String,
  backLabel: String,
  onBack: () -> Unit,
  trailingAction: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("detail_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = backLabel, tint = ElectricCyan)
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailingAction != null) {
      trailingAction()
    }
  }
}

@Composable
private fun DetailCategoryCard(
  badge: String,
  title: String,
  dateText: String,
  subtitle: String,
  description: String,
  accent: Color,
  artworkType: com.example.model.FestivalArtworkType,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = Color(0x9606070A),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
      Canvas(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF030814)),
      ) {
        drawIntoCanvas { canvas ->
          FestivalArtworkRenderer.drawFestivalArt(
            canvas = canvas.nativeCanvas,
            bounds = RectF(0f, 0f, size.width, size.height),
            artworkType = artworkType,
            glowIntensity = 0.95f,
            animPhase = 0f,
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(badge.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text("$dateText • $subtitle", style = MaterialTheme.typography.bodySmall, color = accent.copy(alpha = 0.95f))
        if (description.isNotBlank()) {
          Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

private fun categoryAccent(category: EventCategory): Color = when (category) {
  EventCategory.HINDU_FESTIVAL -> FestiveGold
  EventCategory.INDIAN_HOLIDAY -> EmeraldHoliday
  EventCategory.TITHI -> ElectricCyan
  EventCategory.JAYANTI -> Color(0xFFFF9F1C)
  EventCategory.DIVAS -> Color(0xFFC084FC)
}

@Composable
private fun EventDetailListCard(
  event: CalendarEvent,
  lang: AppLanguage,
  onClick: () -> Unit,
) {
  val accent = categoryAccent(event.category)
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0x8C06070A),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onClick() },
  ) {
    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
      Canvas(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFF030814)),
      ) {
        drawIntoCanvas { canvas ->
          FestivalArtworkRenderer.drawFestivalArt(
            canvas = canvas.nativeCanvas,
            bounds = RectF(0f, 0f, size.width, size.height),
            artworkType = event.artworkType,
            glowIntensity = 0.85f,
            animPhase = 0f,
          )
        }
      }
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(event.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
        Text("${event.date.formattedFull(lang)} • ${event.tithiLabel}", color = accent, fontSize = 12.sp)
      }
    }
  }
}
