package com.example.ui.screens

import android.graphics.RectF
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.graphics.FestivalArtworkRenderer
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.PanchangInfo
import com.example.ui.MainUiState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldHoliday
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardElevated

@Composable
fun FestivalsScreen(
  uiState: MainUiState,
  onSearchChange: (String) -> Unit,
  onCategoryFilterChange: (EventCategory?) -> Unit,
  onPreviewDateOnWidget: (AppDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lang = uiState.config.language
  val str = AppLocalization.strings(lang)
  val today = AppDate.today()
  val query = uiState.searchQuery.trim().lowercase()

  val filteredEvents = remember(uiState.allEvents, query, uiState.categoryFilter, today, lang) {
    uiState.allEvents.filter { ev ->
      val matchesUpcomingOrQuery = query.isNotEmpty() || ev.date >= today.plusDays(-7)
      val matchesCategory = uiState.categoryFilter == null || ev.category == uiState.categoryFilter
      val matchesText = query.isEmpty() ||
        ev.title.lowercase().contains(query) ||
        ev.tithiLabel.lowercase().contains(query) ||
        ev.date.formattedBadge(lang).lowercase().contains(query)
      matchesUpcomingOrQuery && matchesCategory && matchesText
    }
  }

  val showTithiList = uiState.categoryFilter == null || uiState.categoryFilter == EventCategory.TITHI
  val filteredTithis = remember(uiState.upcomingTithis, query, showTithiList, lang) {
    if (!showTithiList) emptyList()
    else uiState.upcomingTithis.filter { t ->
      query.isEmpty() || t.fullTithiLabel.lowercase().contains(query) || t.date.formattedBadge(lang).lowercase().contains(query)
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      val todayEvents = remember(uiState.selectedDate, lang) {
        com.example.data.FestivalRepository.getEventsForDate(uiState.selectedDate, lang)
      }
      TodayPanchangHeroCard(
        selectedDate = uiState.selectedDate,
        panchang = uiState.todayPanchang,
        todayEvents = todayEvents,
        language = lang,
      )
    }

    item {
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text(str.searchPlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = str.searchPlaceholder) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("festival_search_input"),
      )
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.categoryFilter == null,
          onClick = { onCategoryFilterChange(null) },
          label = { Text(str.filterAll) },
        )
        FilterChip(
          selected = uiState.categoryFilter == EventCategory.HINDU_FESTIVAL,
          onClick = { onCategoryFilterChange(EventCategory.HINDU_FESTIVAL) },
          label = { Text(str.filterFestivals) },
        )
        FilterChip(
          selected = uiState.categoryFilter == EventCategory.TITHI,
          onClick = { onCategoryFilterChange(EventCategory.TITHI) },
          label = { Text(str.filterTithi) },
        )
        FilterChip(
          selected = uiState.categoryFilter == EventCategory.INDIAN_HOLIDAY,
          onClick = { onCategoryFilterChange(EventCategory.INDIAN_HOLIDAY) },
          label = { Text(str.filterHolidays) },
        )
        FilterChip(
          selected = uiState.categoryFilter == EventCategory.JAYANTI,
          onClick = { onCategoryFilterChange(EventCategory.JAYANTI) },
          label = { Text(str.filterJayanti) },
        )
        FilterChip(
          selected = uiState.categoryFilter == EventCategory.DIVAS,
          onClick = { onCategoryFilterChange(EventCategory.DIVAS) },
          label = { Text(str.filterDivas) },
        )
      }
    }

    if (filteredEvents.isNotEmpty() && uiState.categoryFilter != EventCategory.TITHI) {
      item {
        Text(
          text = str.upcomingEventsHeading,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
      }

      items(filteredEvents, key = { it.id }) { event ->
        FestivalEventCard(
          event = event,
          language = lang,
          isSelected = event.date == uiState.selectedDate,
          onPreviewClick = { onPreviewDateOnWidget(event.date) },
        )
      }
    }

    if (filteredTithis.isNotEmpty()) {
      item {
        Spacer(Modifier.height(4.dp))
        Text(
          text = str.upcomingTithisHeading,
          style = MaterialTheme.typography.titleMedium,
          color = ElectricCyan,
        )
      }

      items(filteredTithis, key = { "${it.date.year}_${it.date.month}_${it.date.day}" }) { panchang ->
        TithiCard(
          panchang = panchang,
          language = lang,
          onPreviewClick = { onPreviewDateOnWidget(panchang.date) },
        )
      }
    }
  }
}

@Composable
private fun TodayPanchangHeroCard(
  selectedDate: AppDate,
  panchang: PanchangInfo,
  todayEvents: List<CalendarEvent>,
  language: AppLanguage,
) {
  val str = AppLocalization.strings(language)
  val leadEvent = todayEvents.firstOrNull()
  val artType = leadEvent?.artworkType ?: if (panchang.tithiNumber == 15 || panchang.tithiNumber == 30) {
    com.example.model.FestivalArtworkType.MOON_VRAT
  } else {
    com.example.model.FestivalArtworkType.LOTUS_VASANT
  }
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color(0x9906070A),
    border = androidx.compose.foundation.BorderStroke(1.2.dp, GlassBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .background(
          Brush.horizontalGradient(
            listOf(Color(0xA608090D), Color(0x8A030406)),
          ),
        )
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(76.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xB3030406)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawIntoCanvas { canvas ->
            FestivalArtworkRenderer.drawFestivalArt(
              canvas = canvas.nativeCanvas,
              bounds = RectF(0f, 0f, size.width, size.height),
              artworkType = artType,
              glowIntensity = 0.9f,
            )
          }
        }
      }

      Spacer(Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = "${str.livePanchangPrefix} • ${selectedDate.formattedFull(language)}",
          style = MaterialTheme.typography.labelSmall,
          color = ElectricCyan,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = panchang.fullTithiLabel,
          style = MaterialTheme.typography.titleLarge,
          color = FestiveGold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (todayEvents.isEmpty()) {
          Text(
            text = "${str.noSpecialDayTitle} (${selectedDate.formattedBadge(language)})",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        } else {
          todayEvents.forEach { ev ->
            val evColor = when (ev.category) {
              EventCategory.HINDU_FESTIVAL -> Color.White
              EventCategory.INDIAN_HOLIDAY -> EmeraldHoliday
              EventCategory.JAYANTI -> Color(0xFFFF9F1C)
              EventCategory.DIVAS -> Color(0xFFC084FC)
              EventCategory.TITHI -> ElectricCyan
            }
            Text(
              text = "${AppLocalization.categoryBadge(ev.category, language)}: ${ev.title} (${ev.date.formattedBadge(language)})",
              style = MaterialTheme.typography.labelSmall,
              color = evColor,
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
private fun FestivalEventCard(
  event: CalendarEvent,
  language: AppLanguage,
  isSelected: Boolean,
  onPreviewClick: () -> Unit,
) {
  val accentColor = when (event.category) {
    EventCategory.HINDU_FESTIVAL -> FestiveGold
    EventCategory.TITHI -> ElectricCyan
    EventCategory.INDIAN_HOLIDAY -> EmeraldHoliday
    EventCategory.JAYANTI -> Color(0xFFFF9F1C)
    EventCategory.DIVAS -> Color(0xFFC084FC)
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isSelected) ElectricCyan.copy(alpha = 0.14f) else Color(0x8C06070A),
    border = androidx.compose.foundation.BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) ElectricCyan else GlassBorder,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable { onPreviewClick() },
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(58.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xB3030406)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawIntoCanvas { canvas ->
            FestivalArtworkRenderer.drawFestivalArt(
              canvas = canvas.nativeCanvas,
              bounds = RectF(0f, 0f, size.width, size.height),
              artworkType = event.artworkType,
              glowIntensity = 0.85f,
            )
          }
        }
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(accentColor.copy(alpha = 0.16f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(
              text = AppLocalization.categoryBadge(event.category, language),
              color = accentColor,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "${event.date.formattedBadge(language)} ${event.date.year}",
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Text(
          text = event.title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = event.tithiLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Icon(
        imageVector = Icons.Rounded.Visibility,
        contentDescription = "Preview on 3D Widget",
        tint = ElectricCyan,
        modifier = Modifier.padding(start = 8.dp),
      )
    }
  }
}

@Composable
private fun TithiCard(
  panchang: PanchangInfo,
  language: AppLanguage,
  onPreviewClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0x8506070A),
    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onPreviewClick() },
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(ElectricCyan.copy(alpha = 0.14f))
          .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.NightlightRound,
          contentDescription = "Tithi",
          tint = ElectricCyan,
        )
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = panchang.fullTithiLabel,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
        Text(
          text = "${panchang.date.formattedFull(language)} • ${panchang.paksha}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Icon(
        imageVector = Icons.Rounded.CalendarMonth,
        contentDescription = "Preview Tithi Date",
        tint = FestiveGold,
      )
    }
  }
}
