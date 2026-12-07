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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.data.UiStrings
import com.example.graphics.FestivalArtworkRenderer
import com.example.graphics.Icon3DRenderer
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.FlashSpeed
import com.example.model.FontStylePreset
import com.example.model.Icon3DStyle
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import com.example.model.WidgetSizePreset
import com.example.model.WidgetThemeColor
import com.example.ui.MainUiState
import com.example.ui.components.Live3DCalendarWidget
import com.example.ui.components.WallpaperBackdropStage
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldHoliday
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardElevated
import kotlin.math.roundToInt

private enum class CustomizerSection(val icon: ImageVector) {
  LAYOUT(Icons.Rounded.Layers),
  GLASS(Icons.Rounded.Palette),
  TEXT_3D(Icons.Rounded.FormatColorText),
  ICON_FLASH(Icons.Rounded.AutoAwesome),
}

private val TEXT_SWATCH_COLORS = listOf(
  0xFFFFFFFF,
  0xFFFFD43B,
  0xFF67E8F9,
  0xFF38BDF8,
  0xFFFF4D6D,
  0xFF22C55E,
  0xFFFDA4AF,
  0xFFA7F3D0,
  0xFFE9D5FF,
  0xFFFF9F1C,
  0xFFCBD5E1,
  0xFF000000,
)

@Composable
fun StudioScreen(
  uiState: MainUiState,
  isWideLayout: Boolean,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
  onSelectDate: (AppDate) -> Unit,
  onStepDay: (Int) -> Unit,
  onResetToday: () -> Unit,
  onCycleFlash: () -> Unit,
  onRequestPinWidget: () -> Unit,
  onApplyToHomeScreen: () -> Unit,
  onOpenMonthCalendar: () -> Unit = {},
  onOpenCurrentDetails: () -> Unit = {},
  onOpenYearUpcoming: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var activeSectionIndex by rememberSaveable { mutableIntStateOf(0) }
  val activeSection = CustomizerSection.entries[activeSectionIndex]
  val str = AppLocalization.strings(uiState.config.language)

  if (isWideLayout) {
    Row(
      modifier = modifier
        .fillMaxSize()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier = Modifier
          .weight(1.1f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState()),
      ) {
        PreviewStageCard(
          uiState = uiState,
          str = str,
          onUpdateConfig = onUpdateConfig,
          onSelectDate = onSelectDate,
          onStepDay = onStepDay,
          onResetToday = onResetToday,
          onCycleFlash = onCycleFlash,
          onRequestPinWidget = onRequestPinWidget,
          onOpenMonthCalendar = onOpenMonthCalendar,
          onOpenCurrentDetails = onOpenCurrentDetails,
          onOpenYearUpcoming = onOpenYearUpcoming,
        )
      }
      Column(
        modifier = Modifier
          .weight(0.95f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState()),
      ) {
        CustomizerControlsPanel(
          config = uiState.config,
          str = str,
          activeSection = activeSection,
          onSelectSection = { activeSectionIndex = it.ordinal },
          onUpdateConfig = onUpdateConfig,
          onApplyToHomeScreen = onApplyToHomeScreen,
        )
      }
    }
  } else {
    Column(
      modifier = modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PreviewStageCard(
        uiState = uiState,
        str = str,
        onUpdateConfig = onUpdateConfig,
        onSelectDate = onSelectDate,
        onStepDay = onStepDay,
        onResetToday = onResetToday,
        onCycleFlash = onCycleFlash,
        onRequestPinWidget = onRequestPinWidget,
        onOpenMonthCalendar = onOpenMonthCalendar,
        onOpenCurrentDetails = onOpenCurrentDetails,
        onOpenYearUpcoming = onOpenYearUpcoming,
      )

      CustomizerControlsPanel(
        config = uiState.config,
        str = str,
        activeSection = activeSection,
        onSelectSection = { activeSectionIndex = it.ordinal },
        onUpdateConfig = onUpdateConfig,
        onApplyToHomeScreen = onApplyToHomeScreen,
      )

      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun PreviewStageCard(
  uiState: MainUiState,
  str: UiStrings,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
  onSelectDate: (AppDate) -> Unit,
  onStepDay: (Int) -> Unit,
  onResetToday: () -> Unit,
  onCycleFlash: () -> Unit,
  onRequestPinWidget: () -> Unit,
  onOpenMonthCalendar: () -> Unit,
  onOpenCurrentDetails: () -> Unit,
  onOpenYearUpcoming: () -> Unit,
) {
  val lang = uiState.config.language
  val isLiveToday = uiState.selectedDate == AppDate.today()

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    WallpaperBackdropStage(
      wallpaperIndex = uiState.config.previewWallpaperIndex,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 1.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Live Auto-Date Status Indicator Pill
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0x99041024))
              .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (isLiveToday && uiState.config.autoLiveDate) EmeraldHoliday else FestiveGold),
            )
            Spacer(Modifier.width(5.dp))
            Text(
              text = if (isLiveToday && uiState.config.autoLiveDate) {
                "${str.liveAutoDateOn} • ${uiState.selectedDate.formattedBadge(lang)}"
              } else {
                "${str.browsingDateLabel} • ${uiState.selectedDate.formattedBadge(lang)}"
              },
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Live3DCalendarWidget(
          config = uiState.config,
          selectedDate = uiState.selectedDate,
          currentTimeMillis = uiState.currentTimeMillis,
          heroFestival = uiState.heroFestival,
          todayPanchang = uiState.todayPanchang,
          flashingItems = uiState.flashingItems,
          activeFlashIndex = uiState.activeFlashIndex,
          onSelectDate = onSelectDate,
          onStepDay = onStepDay,
          onCycleFlash = onCycleFlash,
          onOpenMonthCalendar = onOpenMonthCalendar,
          onOpenCurrentDetails = onOpenCurrentDetails,
          onOpenYearUpcoming = onOpenYearUpcoming,
        )
        Spacer(Modifier.height(5.dp))
        Text(
          text = str.tapHintsCaption,
          color = Color.White.copy(alpha = 0.72f),
          fontSize = 9.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    // Simultaneous Strip: Today Only (Exact Today Event / NO SPECIAL DAY + Live Tithi + Today Holiday/Maas)
    val todaySummary = androidx.compose.runtime.remember(uiState.selectedDate, uiState.config) {
      com.example.data.FestivalRepository.getCurrentSummaryItems(uiState.selectedDate, uiState.config)
    }
    val todayEventsForStrip = androidx.compose.runtime.remember(uiState.selectedDate, lang) {
      com.example.data.FestivalRepository.getEventsForDate(uiState.selectedDate, lang)
    }
    val leadTodayItem = todaySummary.first()
    val secondaryTodayEvent = todayEventsForStrip.drop(1).firstOrNull()
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      HighlightMiniCard(
        heading = str.currentFestivalHeading,
        title = leadTodayItem.title,
        dateText = "${uiState.selectedDate.formattedBadge(lang)} ${uiState.selectedDate.year}",
        accent = FestiveGold,
        artworkType = leadTodayItem.artworkType,
        modifier = Modifier.weight(1f),
      )
      HighlightMiniCard(
        heading = str.todayTithiHeading,
        title = uiState.highlights.todayTithi.fullTithiLabel,
        dateText = uiState.selectedDate.formattedFull(lang),
        accent = ElectricCyan,
        artworkType = null,
        modifier = Modifier.weight(1f),
      )
      HighlightMiniCard(
        heading = if (secondaryTodayEvent != null) {
          AppLocalization.categoryBadge(secondaryTodayEvent.category, lang)
        } else {
          str.nextHolidayHeading
        },
        title = secondaryTodayEvent?.title ?: str.noSpecialDayTitle,
        dateText = "${uiState.selectedDate.formattedBadge(lang)} ${uiState.selectedDate.year}",
        accent = EmeraldHoliday,
        artworkType = secondaryTodayEvent?.artworkType,
        modifier = Modifier.weight(1f),
      )
    }

    // Quick Stage Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = { onStepDay(-1) },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("studio_prev_day_button"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = str.prevBtn, modifier = Modifier.size(18.dp))
        Text(str.prevBtn, fontSize = 12.sp)
      }

      OutlinedButton(
        onClick = onResetToday,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("studio_today_button"),
      ) {
        Icon(Icons.Rounded.Today, contentDescription = str.todayBtn, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(str.todayBtn, fontSize = 12.sp)
      }

      OutlinedButton(
        onClick = { onStepDay(1) },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("studio_next_day_button"),
      ) {
        Text(str.nextBtn, fontSize = 12.sp)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = str.nextBtn, modifier = Modifier.size(18.dp))
      }

      OutlinedButton(
        onClick = {
          onUpdateConfig { cfg ->
            cfg.copy(previewWallpaperIndex = (cfg.previewWallpaperIndex + 1) % 5)
          }
        },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("studio_wallpaper_button"),
      ) {
        Icon(Icons.Rounded.Wallpaper, contentDescription = str.wallpaperBtn, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(str.wallpaperBtn, fontSize = 12.sp)
      }

      Button(
        onClick = onRequestPinWidget,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF041020)),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.testTag("studio_pin_widget_button"),
      ) {
        Icon(Icons.Rounded.Widgets, contentDescription = str.addToHomeBtn, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(str.addToHomeBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun HighlightMiniCard(
  heading: String,
  title: String,
  dateText: String,
  accent: Color,
  artworkType: com.example.model.FestivalArtworkType?,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color(0x8A050608),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (artworkType != null) {
        Canvas(
          modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF041024)),
        ) {
          drawIntoCanvas { canvas ->
            FestivalArtworkRenderer.drawFestivalArt(
              canvas = canvas.nativeCanvas,
              bounds = RectF(0f, 0f, size.width, size.height),
              artworkType = artworkType,
              glowIntensity = 0.9f,
            )
          }
        }
        Spacer(Modifier.width(6.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = heading,
          fontSize = 9.sp,
          color = accent,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = title,
          fontSize = 11.5.sp,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = dateText,
          fontSize = 9.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CustomizerControlsPanel(
  config: WidgetConfig,
  str: UiStrings,
  activeSection: CustomizerSection,
  onSelectSection: (CustomizerSection) -> Unit,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
  onApplyToHomeScreen: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CustomizerSection.entries.forEach { section ->
        val selected = section == activeSection
        val label = when (section) {
          CustomizerSection.LAYOUT -> str.sectionLayout
          CustomizerSection.GLASS -> str.sectionGlass
          CustomizerSection.TEXT_3D -> str.sectionText3D
          CustomizerSection.ICON_FLASH -> str.sectionIconFlash
        }
        FilterChip(
          selected = selected,
          onClick = { onSelectSection(section) },
          label = { Text(label, maxLines = 1) },
          leadingIcon = {
            Icon(section.icon, contentDescription = label, modifier = Modifier.size(17.dp))
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
            selectedLabelColor = ElectricCyan,
            selectedLeadingIconColor = ElectricCyan,
          ),
          modifier = Modifier.testTag("section_chip_${section.name.lowercase()}"),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x9606070A),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (activeSection) {
          CustomizerSection.LAYOUT -> LayoutControls(config, str, onUpdateConfig)
          CustomizerSection.GLASS -> GlassColorControls(config, str, onUpdateConfig)
          CustomizerSection.TEXT_3D -> Text3DControls(config, str, onUpdateConfig)
          CustomizerSection.ICON_FLASH -> IconAndFlashControls(config, str, onUpdateConfig)
        }

        Button(
          onClick = onApplyToHomeScreen,
          colors = ButtonDefaults.buttonColors(
            containerColor = FestiveGold,
            contentColor = Color(0xFF041020),
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("studio_apply_home_button"),
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = str.applyToHomeScreenBtn, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(str.applyToHomeScreenBtn, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun LayoutControls(
  config: WidgetConfig,
  str: UiStrings,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
) {
  SectionHeader(str.languageLabel)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AppLanguage.entries.forEach { lang ->
      FilterChip(
        selected = config.language == lang,
        onClick = { onUpdateConfig { it.copy(language = lang) } },
        label = { Text("${lang.nativeName} (${lang.shortLabel})") },
        modifier = Modifier.testTag("studio_lang_${lang.name.lowercase()}"),
      )
    }
  }

  ToggleRow(
    title = str.autoLiveDateToggle,
    subtitle = str.autoLiveDateDesc,
    checked = config.autoLiveDate,
    onCheckedChange = { enabled -> onUpdateConfig { it.copy(autoLiveDate = enabled) } },
  )

  SectionHeader(str.layoutHeading)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    WidgetLayoutDesign.entries.chunked(2).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowItems.forEach { design ->
          val selected = config.layoutDesign == design
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) ElectricCyan.copy(alpha = 0.16f) else Color(0x88040507),
            border = androidx.compose.foundation.BorderStroke(
              width = if (selected) 1.5.dp else 1.dp,
              color = if (selected) ElectricCyan else GlassBorder,
            ),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                onUpdateConfig { cfg ->
                  val presetHeight = when (design) {
                    WidgetLayoutDesign.COMPACT_PILL -> 92f
                    WidgetLayoutDesign.SPLIT_BENTO -> 174f
                    else -> when (cfg.sizePreset) {
                      WidgetSizePreset.COMPACT_4X1 -> 122f
                      WidgetSizePreset.CLASSIC_4X2 -> 152f
                      WidgetSizePreset.WIDE_5X2 -> 158f
                      WidgetSizePreset.GRAND_4X3 -> 186f
                    }
                  }
                  cfg.copy(layoutDesign = design, customLayoutHeightDp = presetHeight)
                }
              }
              .testTag("layout_${design.name.lowercase()}"),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = AppLocalization.layoutLabel(design, config.language),
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) ElectricCyan else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = design.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }

  SectionHeader(str.sizeHeading)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    WidgetSizePreset.entries.forEach { preset ->
      FilterChip(
        selected = config.sizePreset == preset,
        onClick = {
          val presetHeight = when (preset) {
            WidgetSizePreset.COMPACT_4X1 -> 122f
            WidgetSizePreset.CLASSIC_4X2 -> 152f
            WidgetSizePreset.WIDE_5X2 -> 158f
            WidgetSizePreset.GRAND_4X3 -> 186f
          }
          onUpdateConfig {
            it.copy(
              sizePreset = preset,
              customLayoutHeightDp = presetHeight,
              customLayoutWidthFraction = 1.00f,
            )
          }
        },
        label = { Text(preset.label) },
        modifier = Modifier.testTag("size_${preset.name.lowercase()}"),
      )
    }
  }

  ToolSectionCard(title = str.selfLayoutSizeHeading, accent = ElectricCyan) {
    LabeledSlider(
      title = str.layoutWidthLabel,
      valueLabel = "${(config.customLayoutWidthFraction * 100f).roundToInt()}%",
      value = config.customLayoutWidthFraction,
      range = 0.68f..1.00f,
      onValueChange = { w -> onUpdateConfig { it.copy(customLayoutWidthFraction = w) } },
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(0.75f to "75%", 0.85f to "85%", 0.95f to "95%", 1.00f to "100%").forEach { (wVal, wLabel) ->
        FilterChip(
          selected = kotlin.math.abs(config.customLayoutWidthFraction - wVal) < 0.03f,
          onClick = { onUpdateConfig { it.copy(customLayoutWidthFraction = wVal) } },
          label = { Text(wLabel) },
          modifier = Modifier.testTag("layout_width_chip_${wLabel.replace("%", "")}"),
        )
      }
    }

    LabeledSlider(
      title = str.layoutHeightLabel,
      valueLabel = "${config.customLayoutHeightDp.roundToInt()} dp",
      value = config.customLayoutHeightDp,
      range = 76f..220f,
      onValueChange = { h -> onUpdateConfig { it.copy(customLayoutHeightDp = h) } },
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(88f to "88dp", 122f to "122dp", 152f to "152dp", 186f to "186dp").forEach { (hVal, hLabel) ->
        FilterChip(
          selected = kotlin.math.abs(config.customLayoutHeightDp - hVal) < 4f,
          onClick = { onUpdateConfig { it.copy(customLayoutHeightDp = hVal) } },
          label = { Text(hLabel) },
          modifier = Modifier.testTag("layout_height_chip_${hLabel.replace("dp", "")}"),
        )
      }
    }
  }

  LabeledSlider(
    title = str.cornerRadiusLabel,
    valueLabel = "${config.cornerRadiusDp.roundToInt()} dp",
    value = config.cornerRadiusDp,
    range = 10f..40f,
    onValueChange = { r -> onUpdateConfig { it.copy(cornerRadiusDp = r) } },
  )

  ToggleRow(
    title = str.tilt3DLabel,
    subtitle = str.tilt3DDesc,
    checked = config.tilt3DEnabled,
    onCheckedChange = { enabled -> onUpdateConfig { it.copy(tilt3DEnabled = enabled) } },
  )
}

@Composable
private fun GlassColorControls(
  config: WidgetConfig,
  str: UiStrings,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
) {
  val transparencyPct = (config.glassTransparency * 100f).roundToInt()
  LabeledSlider(
    title = str.glassTransparencyLabel,
    valueLabel = "$transparencyPct%",
    value = config.glassTransparency,
    range = 0.08f..0.92f,
    onValueChange = { v -> onUpdateConfig { it.copy(glassTransparency = v) } },
  )

  val glowPct = (config.bevelGlowIntensity * 100f).roundToInt()
  LabeledSlider(
    title = str.bevelGlowLabel,
    valueLabel = "$glowPct%",
    value = config.bevelGlowIntensity,
    range = 0.05f..1.0f,
    onValueChange = { v -> onUpdateConfig { it.copy(bevelGlowIntensity = v) } },
  )

  SectionHeader(str.themeColorHeading)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    WidgetThemeColor.entries.forEach { theme ->
      val selected = config.themeColor == theme
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .clickable {
            onUpdateConfig {
              it.copy(
                themeColor = theme,
                accentGoldColorHex = theme.accentHex,
              )
            }
          }
          .padding(4.dp)
          .testTag("theme_${theme.name.lowercase()}"),
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color(theme.primaryHex))
            .border(
              width = if (selected) 3.dp else 1.4.dp,
              color = if (selected) Color.White else if (theme == WidgetThemeColor.OBSIDIAN_BLACK) Color(0xFF94A3B8) else Color.White.copy(alpha = 0.45f),
              shape = CircleShape,
            ),
          contentAlignment = Alignment.Center,
        ) {
          if (theme == WidgetThemeColor.OBSIDIAN_BLACK) {
            Box(
              modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
            )
          }
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = theme.label.split(" ").first(),
          fontSize = 11.sp,
          color = if (selected) FestiveGold else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun Text3DControls(
  config: WidgetConfig,
  str: UiStrings,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
) {
  LabeledSlider(
    title = str.textDepthLabel,
    valueLabel = "${(config.text3DDepth * 100f).roundToInt()}%",
    value = config.text3DDepth,
    range = 0f..1f,
    onValueChange = { v -> onUpdateConfig { it.copy(text3DDepth = v) } },
  )

  LabeledSlider(
    title = str.textScaleLabel,
    valueLabel = "${(config.textScale * 100f).roundToInt()}%",
    value = config.textScale,
    range = 0.75f..2.00f,
    onValueChange = { v -> onUpdateConfig { it.copy(textScale = v) } },
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    listOf(0.85f to "85%", 1.0f to "100%", 1.40f to "140%", 1.75f to "175%", 2.00f to "200%").forEach { (presetScale, label) ->
      val isClose = kotlin.math.abs(config.textScale - presetScale) < 0.04f
      FilterChip(
        selected = isClose,
        onClick = { onUpdateConfig { it.copy(textScale = presetScale) } },
        label = { Text(label) },
        modifier = Modifier.testTag("text_scale_chip_${label.replace("%", "")}"),
      )
    }
  }

  SectionHeader(str.fontStyleHeading)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FontStylePreset.entries.forEach { preset ->
      FilterChip(
        selected = config.fontStyle == preset,
        onClick = { onUpdateConfig { it.copy(fontStyle = preset) } },
        label = { Text(preset.label) },
      )
    }
  }

  ToggleRow(
    title = str.boldTextLabel,
    subtitle = str.boldTextDesc,
    checked = config.boldTextEnabled,
    onCheckedChange = { bold -> onUpdateConfig { it.copy(boldTextEnabled = bold) } },
  )

  ColorSwatchRow(
    title = str.calendarTextColor,
    selectedHex = config.primaryTextColorHex,
    onSelectHex = { hex -> onUpdateConfig { it.copy(primaryTextColorHex = hex) } },
  )

  ColorSwatchRow(
    title = str.goldAccentColor,
    selectedHex = config.accentGoldColorHex,
    onSelectHex = { hex -> onUpdateConfig { it.copy(accentGoldColorHex = hex) } },
  )

  ToolSectionCard(title = str.clockToolsHeading, accent = ElectricCyan) {
    LabeledSlider(
      title = str.clockLayoutSizeLabel,
      valueLabel = "${(config.clockLayoutScale * 100f).roundToInt()}%",
      value = config.clockLayoutScale,
      range = 0.75f..1.40f,
      onValueChange = { s -> onUpdateConfig { it.copy(clockLayoutScale = s) } },
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(0.85f to "85%", 1.00f to "100%", 1.20f to "120%", 1.40f to "140%").forEach { (cVal, cLabel) ->
        FilterChip(
          selected = kotlin.math.abs(config.clockLayoutScale - cVal) < 0.04f,
          onClick = { onUpdateConfig { it.copy(clockLayoutScale = cVal) } },
          label = { Text(cLabel) },
          modifier = Modifier.testTag("clock_layout_chip_${cLabel.replace("%", "")}"),
        )
      }
    }

    LabeledSlider(
      title = str.clockTimeSizeLabel,
      valueLabel = "${(config.clockTimeScale * 100f).roundToInt()}%",
      value = config.clockTimeScale,
      range = 0.65f..1.85f,
      onValueChange = { s -> onUpdateConfig { it.copy(clockTimeScale = s) } },
    )
    ColorSwatchRow(
      title = str.clockTimeColorLabel,
      selectedHex = config.clockTextColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(clockTextColorHex = hex) } },
    )

    LabeledSlider(
      title = str.clockDateSizeLabel,
      valueLabel = "${(config.clockDateScale * 100f).roundToInt()}%",
      value = config.clockDateScale,
      range = 0.65f..1.85f,
      onValueChange = { s -> onUpdateConfig { it.copy(clockDateScale = s) } },
    )
    ColorSwatchRow(
      title = str.clockDateColorLabel,
      selectedHex = config.clockDateColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(clockDateColorHex = hex) } },
    )

    ToggleRow(
      title = str.clock24hLabel,
      subtitle = str.clock24hDesc,
      checked = config.use24HourClock,
      onCheckedChange = { use24 -> onUpdateConfig { it.copy(use24HourClock = use24) } },
    )
  }

  ToolSectionCard(title = str.weekStripToolsHeading, accent = ElectricCyan) {
    LabeledSlider(
      title = str.weekLetterSizeLabel,
      valueLabel = "${(config.weekLetterScale * 100f).roundToInt()}%",
      value = config.weekLetterScale,
      range = 0.65f..1.80f,
      onValueChange = { s -> onUpdateConfig { it.copy(weekLetterScale = s) } },
    )
    ColorSwatchRow(
      title = str.weekLetterColorLabel,
      selectedHex = config.weekLetterColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(weekLetterColorHex = hex) } },
    )
    LabeledSlider(
      title = str.weekNumberSizeLabel,
      valueLabel = "${(config.weekNumberScale * 100f).roundToInt()}%",
      value = config.weekNumberScale,
      range = 0.65f..1.80f,
      onValueChange = { s -> onUpdateConfig { it.copy(weekNumberScale = s) } },
    )
    ColorSwatchRow(
      title = str.weekNumberColorLabel,
      selectedHex = config.weekNumberColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(weekNumberColorHex = hex) } },
    )
  }

  ToolSectionCard(title = str.currentFestToolsHeading, accent = FestiveGold) {
    LabeledSlider(
      title = str.currentFestNameSizeLabel,
      valueLabel = "${(config.currentFestNameScale * 100f).roundToInt()}%",
      value = config.currentFestNameScale,
      range = 0.65f..2.00f,
      onValueChange = { s -> onUpdateConfig { it.copy(currentFestNameScale = s) } },
    )
    ColorSwatchRow(
      title = str.currentFestNameColorLabel,
      selectedHex = config.currentFestNameColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(currentFestNameColorHex = hex) } },
    )
    LabeledSlider(
      title = str.currentFestDateSizeLabel,
      valueLabel = "${(config.currentFestDateScale * 100f).roundToInt()}%",
      value = config.currentFestDateScale,
      range = 0.65f..2.00f,
      onValueChange = { s -> onUpdateConfig { it.copy(currentFestDateScale = s) } },
    )
    ColorSwatchRow(
      title = str.currentFestDateColorLabel,
      selectedHex = config.currentFestDateColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(currentFestDateColorHex = hex) } },
    )
  }

  ToolSectionCard(title = str.upcomingFestToolsHeading, accent = EmeraldHoliday) {
    LabeledSlider(
      title = str.upcomingFestNameSizeLabel,
      valueLabel = "${(config.upcomingFestNameScale * 100f).roundToInt()}%",
      value = config.upcomingFestNameScale,
      range = 0.65f..2.00f,
      onValueChange = { s -> onUpdateConfig { it.copy(upcomingFestNameScale = s) } },
    )
    ColorSwatchRow(
      title = str.upcomingFestNameColorLabel,
      selectedHex = config.upcomingFestNameColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(upcomingFestNameColorHex = hex) } },
    )
    LabeledSlider(
      title = str.upcomingFestDateSizeLabel,
      valueLabel = "${(config.upcomingFestDateScale * 100f).roundToInt()}%",
      value = config.upcomingFestDateScale,
      range = 0.65f..2.00f,
      onValueChange = { s -> onUpdateConfig { it.copy(upcomingFestDateScale = s) } },
    )
    ColorSwatchRow(
      title = str.upcomingFestDateColorLabel,
      selectedHex = config.upcomingFestDateColorHex,
      onSelectHex = { hex -> onUpdateConfig { it.copy(upcomingFestDateColorHex = hex) } },
    )
  }
}

@Composable
private fun IconAndFlashControls(
  config: WidgetConfig,
  str: UiStrings,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
) {
  SectionHeader(str.iconStyleHeading)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon3DStyle.entries.forEach { iconStyle ->
      val selected = config.icon3DStyle == iconStyle
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ElectricCyan.copy(alpha = 0.18f) else Color(0x88040507),
        border = androidx.compose.foundation.BorderStroke(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) ElectricCyan else GlassBorder,
        ),
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .clickable { onUpdateConfig { it.copy(icon3DStyle = iconStyle) } }
          .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Canvas(modifier = Modifier.size(34.dp)) {
            drawIntoCanvas { canvas ->
              Icon3DRenderer.draw3DIcon(
                canvas = canvas.nativeCanvas,
                rect = RectF(0f, 0f, size.width, size.height),
                style = iconStyle,
                primaryColor = Color(config.themeColor.primaryHex).toArgb(),
                accentColor = Color(config.accentGoldColorHex).toArgb(),
                glowColor = Color(config.themeColor.glowHex).toArgb(),
              )
            }
          }
          Spacer(Modifier.height(4.dp))
          Text(
            text = AppLocalization.iconLabel(iconStyle, config.language),
            fontSize = 11.sp,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  LabeledSlider(
    title = str.iconSizeLabel,
    valueLabel = "${config.iconSizeDp.roundToInt()} dp",
    value = config.iconSizeDp,
    range = 22f..42f,
    onValueChange = { sz -> onUpdateConfig { it.copy(iconSizeDp = sz) } },
  )

  LabeledSlider(
    title = str.festivalArtSizeLabel,
    valueLabel = "${(config.festivalArtSize * 100f).roundToInt()}%",
    value = config.festivalArtSize,
    range = 0.80f..1.20f,
    onValueChange = { sz -> onUpdateConfig { it.copy(festivalArtSize = sz) } },
  )

  SectionHeader(str.flashSpeedHeading)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FlashSpeed.entries.forEach { speed ->
      FilterChip(
        selected = config.flashSpeed == speed,
        onClick = { onUpdateConfig { it.copy(flashSpeed = speed) } },
        label = { Text(speed.label) },
      )
    }
  }

  SectionHeader(str.flashFeedHeading)
  ToggleRow(
    title = str.toggleFestivals,
    subtitle = "Diwali, Holi, Shivratri, Navratri, Janmashtami...",
    checked = config.showFestivals,
    onCheckedChange = { show -> onUpdateConfig { it.copy(showFestivals = show) } },
  )
  ToggleRow(
    title = str.toggleTithi,
    subtitle = "Shukla/Krishna Tithi, Ekadashi, Purnima, Amavasya",
    checked = config.showTithi,
    onCheckedChange = { show -> onUpdateConfig { it.copy(showTithi = show) } },
  )
  ToggleRow(
    title = str.toggleHolidays,
    subtitle = "Republic Day, Independence Day, Gandhi Jayanti, Gazetted",
    checked = config.showHolidays,
    onCheckedChange = { show -> onUpdateConfig { it.copy(showHolidays = show) } },
  )
  ToggleRow(
    title = str.toggleJayanti,
    subtitle = "Vivekananda, Bose, Shivaji, Hanuman, Tagore, Patel...",
    checked = config.showJayanti,
    onCheckedChange = { show -> onUpdateConfig { it.copy(showJayanti = show) } },
  )
  ToggleRow(
    title = str.toggleDivas,
    subtitle = "Yoga Diwas, Science Day, Teachers' Day, Samvidhan Diwas...",
    checked = config.showDivas,
    onCheckedChange = { show -> onUpdateConfig { it.copy(showDivas = show) } },
  )
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
    color = Color.White,
  )
}

@Composable
private fun ToolSectionCard(
  title: String,
  accent: Color,
  content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0x88040507),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
      content()
    }
  }
}

@Composable
private fun LabeledSlider(
  title: String,
  valueLabel: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White)
      Text(valueLabel, style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
    }
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(
        thumbColor = FestiveGold,
        activeTrackColor = ElectricCyan,
      ),
    )
  }
}

@Composable
private fun ColorSwatchRow(
  title: String,
  selectedHex: Long,
  onSelectHex: (Long) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White)
    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      TEXT_SWATCH_COLORS.forEach { hex ->
        val selected = selectedHex == hex
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(hex))
            .border(
              width = if (selected) 2.5.dp else 1.dp,
              color = if (selected) ElectricCyan else Color.White.copy(alpha = 0.35f),
              shape = CircleShape,
            )
            .clickable { onSelectHex(hex) },
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
