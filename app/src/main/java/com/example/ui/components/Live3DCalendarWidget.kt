package com.example.ui.components

import android.graphics.RectF
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.data.FestivalRepository
import com.example.graphics.FestivalArtworkRenderer
import com.example.graphics.Icon3DRenderer
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.FlashingItem
import com.example.model.FontStylePreset
import com.example.model.PanchangInfo
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import com.example.model.WidgetSizePreset
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PacificoFontFamily
import com.example.ui.theme.PlayfairFontFamily
import java.util.Date

@Composable
fun WallpaperBackdropStage(
  wallpaperIndex: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(24.dp))
      .drawBehind {
        when (wallpaperIndex % 5) {
          0 -> {
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(Color(0xCC020204), Color(0xB80A0C12), Color(0xCC020305)),
              ),
            )
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0x33FFFFFF), Color.Transparent), center = Offset(size.width * 0.20f, size.height * 0.25f), radius = size.width * 0.48f),
              radius = size.width * 0.48f,
              center = Offset(size.width * 0.20f, size.height * 0.25f),
            )
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0x2E00B4FF), Color.Transparent), center = Offset(size.width * 0.82f, size.height * 0.72f), radius = size.width * 0.48f),
              radius = size.width * 0.48f,
              center = Offset(size.width * 0.82f, size.height * 0.72f),
            )
          }
          1 -> {
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0077E6), Color(0xFF023E8A), Color(0xFF0B5D3B), Color(0xFF0055A4)),
              ),
            )
          }
          2 -> {
            drawRect(Brush.linearGradient(listOf(Color(0xFF05081F), Color(0xFF1E1B4B), Color(0xFF311042))))
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0x88A855F7), Color.Transparent)),
              radius = size.width * 0.5f,
              center = Offset(size.width * 0.75f, size.height * 0.2f),
            )
          }
          3 -> {
            drawRect(Brush.linearGradient(listOf(Color(0xFF4A1508), Color(0xFF9A3412), Color(0xFF1E1B4B))))
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0x99F59E0B), Color.Transparent)),
              radius = size.width * 0.45f,
              center = Offset(size.width * 0.28f, size.height * 0.75f),
            )
          }
          else -> {
            drawRect(Color(0xDD020305))
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0x30FFFFFF), Color.Transparent)),
              radius = size.width * 0.5f,
              center = Offset(size.width * 0.5f, size.height * 0.5f),
            )
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
fun Live3DCalendarWidget(
  config: WidgetConfig,
  selectedDate: AppDate,
  currentTimeMillis: Long,
  heroFestival: CalendarEvent,
  todayPanchang: PanchangInfo,
  flashingItems: List<FlashingItem>,
  activeFlashIndex: Int,
  onSelectDate: (AppDate) -> Unit,
  onStepDay: (Int) -> Unit,
  onCycleFlash: () -> Unit,
  onOpenMonthCalendar: () -> Unit = {},
  onOpenCurrentDetails: () -> Unit = {},
  onOpenYearUpcoming: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "widget3DAnim")
  val gentleTiltY by infiniteTransition.animateFloat(
    initialValue = -2.0f,
    targetValue = 2.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(4200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "tiltY",
  )

  var dragRotX by remember { mutableFloatStateOf(0f) }
  var dragRotY by remember { mutableFloatStateOf(0f) }

  val targetWidthFraction = config.customLayoutWidthFraction.coerceIn(0.68f, 1.00f)
  val targetHeight = config.customLayoutHeightDp.coerceIn(76f, 220f).dp

  val themePrimary = Color(config.themeColor.primaryHex)
  val themeGlow = Color(config.themeColor.glowHex)
  val themeBase = Color(config.themeColor.baseTintHex)
  val primaryTextColor = Color(config.primaryTextColorHex)
  val goldAccentColor = Color(config.accentGoldColorHex)
  val clockColor = Color(config.clockTextColorHex)
  val weekLetterColor = Color(config.weekLetterColorHex)
  val weekNumberColor = Color(config.weekNumberColorHex)
  val curFestNameColor = Color(config.currentFestNameColorHex)
  val curFestDateColor = Color(config.currentFestDateColorHex)
  val upFestNameColor = Color(config.upcomingFestNameColorHex)
  val upFestDateColor = Color(config.upcomingFestDateColorHex)

  val scale = config.textScale.coerceIn(0.75f, 2.00f)
  val titleScale = (0.85f + (scale - 0.85f) * 0.52f).coerceIn(0.75f, 1.50f)
  val dateScale = (0.85f + (scale - 0.85f) * 0.42f).coerceIn(0.75f, 1.38f)
  val weekLetterScale = config.weekLetterScale.coerceIn(0.65f, 1.80f)
  val weekNumberScale = config.weekNumberScale.coerceIn(0.65f, 1.80f)
  val curNameScale = (titleScale * config.currentFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.95f)
  val curDateScale = (dateScale * config.currentFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.90f)
  val upNameScale = (titleScale * config.upcomingFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.95f)
  val upDateScale = (dateScale * config.upcomingFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.90f)
  val boldWeight = if (config.boldTextEnabled) FontWeight.ExtraBold else FontWeight.Normal
  val titleWeight = if (config.boldTextEnabled) FontWeight.Black else FontWeight.SemiBold

  val displayFont: FontFamily = if (config.language == AppLanguage.HINDI) {
    NotoDevanagariFontFamily
  } else {
    when (config.fontStyle) {
      FontStylePreset.FESTIVE_SCRIPT -> PacificoFontFamily
      FontStylePreset.MODERN_TECH -> OutfitFontFamily
      FontStylePreset.ROYAL_CLASSIC -> PlayfairFontFamily
    }
  }
  val geoFont: FontFamily = if (config.language == AppLanguage.HINDI) {
    NotoDevanagariFontFamily
  } else {
    when (config.fontStyle) {
      FontStylePreset.FESTIVE_SCRIPT -> OutfitFontFamily
      FontStylePreset.MODERN_TECH -> OutfitFontFamily
      FontStylePreset.ROYAL_CLASSIC -> PlayfairFontFamily
    }
  }

  val glassFillAlpha = (1f - config.glassTransparency.coerceIn(0f, 0.94f)).coerceIn(0.06f, 0.92f)
  val cornerShape = RoundedCornerShape(config.cornerRadiusDp.dp)
  val str = AppLocalization.strings(config.language)

  val currentSummaryItems = remember(selectedDate, config) {
    FestivalRepository.getCurrentSummaryItems(selectedDate, config)
  }
  val activeCurrentItem = currentSummaryItems[activeFlashIndex % currentSummaryItems.size]
  val stableCurrentArtworkType = remember(selectedDate, config, currentSummaryItems) {
    FestivalRepository.resolveExactCurrentEvent(selectedDate, config)?.artworkType
      ?: currentSummaryItems.first().artworkType
  }

  val activeFlashItem = flashingItems.getOrElse(activeFlashIndex) {
    FlashingItem(
      id = "default",
      title = heroFestival.title,
      subtitle = heroFestival.tithiLabel,
      dateBadge = heroFestival.date.formattedBadge(config.language),
      tithiLine = "${str.tithiPrefix}: ${todayPanchang.fullTithiLabel}",
      category = heroFestival.category,
      artworkType = heroFestival.artworkType,
      date = heroFestival.date,
      isToday = true,
    )
  }

  val textShadow = Shadow(
    color = Color(0xCC010714),
    offset = Offset(1.5f + config.text3DDepth * 2.5f, 2f + config.text3DDepth * 3.5f),
    blurRadius = 3f + config.text3DDepth * 4f,
  )

  val isBento = config.layoutDesign == WidgetLayoutDesign.SPLIT_BENTO
  val isPanchang = config.layoutDesign == WidgetLayoutDesign.PANCHANG_PRO
  val bentoShape = RoundedCornerShape(11.dp)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth(targetWidthFraction)
      .height(targetHeight)
      .pointerInput(config.tilt3DEnabled) {
        if (config.tilt3DEnabled) {
          detectDragGestures(
            onDragEnd = {
              dragRotX = 0f
              dragRotY = 0f
            },
            onDragCancel = {
              dragRotX = 0f
              dragRotY = 0f
            },
          ) { change, dragAmount ->
            change.consume()
            dragRotY = (dragRotY + dragAmount.x * 0.08f).coerceIn(-12f, 12f)
            dragRotX = (dragRotX - dragAmount.y * 0.08f).coerceIn(-10f, 10f)
          }
        }
      }
      .graphicsLayer {
        if (config.tilt3DEnabled) {
          rotationY = gentleTiltY + dragRotY
          rotationX = 1.4f + dragRotX
          cameraDistance = 14f * density
        }
      }
      .drawBehind {
        val cornerPx = config.cornerRadiusDp.dp.toPx().coerceAtMost(size.minDimension * 0.45f)
        drawRoundRect(
          color = Color(0x66010814),
          topLeft = Offset(2f, 5.dp.toPx() * config.text3DDepth.coerceAtLeast(0.25f)),
          size = size,
          cornerRadius = CornerRadius(cornerPx, cornerPx),
        )
        if (config.bevelGlowIntensity > 0.05f) {
          drawRoundRect(
            color = themeGlow.copy(alpha = 0.28f * config.bevelGlowIntensity),
            size = size,
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = Stroke(width = 4.dp.toPx()),
          )
        }
      }
      .clip(cornerShape)
      .background(
        Brush.linearGradient(
          colors = listOf(
            themeBase.copy(alpha = glassFillAlpha),
            themePrimary.copy(alpha = glassFillAlpha * 0.45f),
            themeBase.copy(alpha = glassFillAlpha * 0.92f),
          ),
        ),
      )
      .drawBehind {
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.34f,
          ),
        )
        if (config.bevelGlowIntensity > 0.1f) {
          val flareAlpha = 0.55f * config.bevelGlowIntensity
          drawCircle(
            brush = Brush.radialGradient(listOf(themeGlow.copy(alpha = flareAlpha), Color.Transparent)),
            radius = size.width * 0.16f,
            center = Offset(size.width * 0.12f, 2f),
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(themeGlow.copy(alpha = flareAlpha), Color.Transparent)),
            radius = size.width * 0.14f,
            center = Offset(size.width * 0.82f, 2f),
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(themeGlow.copy(alpha = flareAlpha), Color.Transparent)),
            radius = size.width * 0.20f,
            center = Offset(size.width * 0.66f, size.height - 2f),
          )
        }
      }
      .border(
        width = 1.6.dp,
        brush = Brush.linearGradient(
          colors = listOf(
            Color.White.copy(alpha = 0.85f),
            themeGlow.copy(alpha = 0.9f),
            Color.White.copy(alpha = 0.45f),
            themeGlow.copy(alpha = 0.95f),
          ),
        ),
        shape = cornerShape,
      ),
  ) {
    if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) {
      CompactPillWidgetContent(
        config = config,
        selectedDate = selectedDate,
        currentTimeMillis = currentTimeMillis,
        heroFestival = heroFestival,
        activeCurrentItem = activeCurrentItem,
        isCurrentStable = currentSummaryItems.size <= 1,
        stableArtworkType = stableCurrentArtworkType,
        activeFlashItem = activeFlashItem,
        primaryTextColor = primaryTextColor,
        goldAccentColor = goldAccentColor,
        clockColor = clockColor,
        themePrimary = themePrimary,
        themeGlow = themeGlow,
        displayFont = displayFont,
        geoFont = geoFont,
        titleScale = titleScale,
        dateScale = dateScale,
        boldWeight = boldWeight,
        titleWeight = titleWeight,
        textShadow = textShadow,
        onCycleFlash = onCycleFlash,
        onOpenMonthCalendar = onOpenMonthCalendar,
        onOpenCurrentDetails = onOpenCurrentDetails,
        onOpenYearUpcoming = onOpenYearUpcoming,
      )
    } else {
      Column(modifier = Modifier.fillMaxSize().padding(if (isBento) 3.dp else 0.dp)) {
        val ribbonScale = (0.85f + (scale - 0.85f) * 0.24f).coerceIn(0.75f, 1.18f)
        // SLIM TOP WEEK STRIP (23% height, 22% in Bento)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .weight(if (isBento) 0.22f else 0.23f)
            .then(
              if (isBento) {
                Modifier
                  .padding(bottom = 2.dp)
                  .clip(bentoShape)
                  .background(Color(0x42040508))
                  .border(1.dp, themeGlow.copy(alpha = 0.55f), bentoShape)
              } else {
                Modifier
              },
            )
            .padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Canvas(
            modifier = Modifier
              .size((config.iconSizeDp * 0.78f).dp.coerceIn(18.dp, 30.dp))
              .testTag("widget_3d_icon"),
          ) {
            drawIntoCanvas { canvas ->
              Icon3DRenderer.draw3DIcon(
                canvas = canvas.nativeCanvas,
                rect = RectF(0f, 0f, size.width, size.height),
                style = config.icon3DStyle,
                primaryColor = themePrimary.toArgb(),
                accentColor = goldAccentColor.toArgb(),
                glowColor = themeGlow.toArgb(),
              )
            }
          }

          Spacer(Modifier.width(5.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onOpenMonthCalendar() }
              .padding(horizontal = 3.dp, vertical = 2.dp)
              .testTag("widget_month_year_btn"),
          ) {
            Text(
              text = "${selectedDate.monthShortUpper(config.language)} ",
              style = TextStyle(
                fontFamily = geoFont,
                fontWeight = boldWeight,
                fontSize = (11.2f * ribbonScale * weekLetterScale).coerceIn(8f, 18.5f).sp,
                color = weekLetterColor,
                shadow = textShadow,
              ),
              maxLines = 1,
            )
            Text(
              text = "${selectedDate.year}",
              style = TextStyle(
                fontFamily = geoFont,
                fontWeight = boldWeight,
                fontSize = (11.2f * ribbonScale * weekNumberScale).coerceIn(8f, 18.5f).sp,
                color = weekNumberColor,
                shadow = textShadow,
              ),
              maxLines = 1,
            )
          }

          Spacer(Modifier.width(5.dp))
          Box(
            modifier = Modifier
              .width(1.dp)
              .fillMaxHeight(0.52f)
              .background(Color.White.copy(alpha = 0.45f)),
          )
          Spacer(Modifier.width(3.dp))

          Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            for (offset in -2..4) {
              val date = selectedDate.plusDays(offset)
              val isSelected = offset == 0
              val hasDot = remember(date) { FestivalRepository.hasFestivalOrMajorTithi(date) }
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight(0.90f)
                  .padding(horizontal = 1.dp)
                  .then(
                    if (isSelected) {
                      Modifier
                        .drawBehind {
                          val rPx = 8.dp.toPx()
                          // 3D drop shadow & extruded bottom glass depth
                          drawRoundRect(
                            color = Color(0x9900040D),
                            topLeft = Offset(0.5f, 2.2.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(rPx, rPx),
                          )
                          drawRoundRect(
                            color = themeGlow.copy(alpha = 0.35f),
                            topLeft = Offset(-1f, -1f),
                            size = androidx.compose.ui.geometry.Size(size.width + 2f, size.height + 2f),
                            cornerRadius = CornerRadius(rPx + 1f, rPx + 1f),
                          )
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                          Brush.verticalGradient(
                            colors = listOf(
                              themeGlow.copy(alpha = 0.85f),
                              themePrimary.copy(alpha = 0.78f),
                              themeBase.copy(alpha = 0.92f),
                            ),
                          ),
                        )
                        .drawBehind {
                          // Curved upper 3D glass gloss highlight
                          drawRoundRect(
                            brush = Brush.verticalGradient(
                              colors = listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.04f)),
                              startY = 0f,
                              endY = size.height * 0.48f,
                            ),
                            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.48f),
                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                          )
                        }
                        .border(
                          width = 1.2.dp,
                          brush = Brush.linearGradient(
                            colors = listOf(
                              Color.White.copy(alpha = 0.95f),
                              themeGlow.copy(alpha = 0.9f),
                              Color.White.copy(alpha = 0.45f),
                            ),
                          ),
                          shape = RoundedCornerShape(8.dp),
                        )
                    } else {
                      Modifier.clip(RoundedCornerShape(7.dp))
                    },
                  )
                  .clickable { onSelectDate(date) },
                contentAlignment = Alignment.Center,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = date.dayOfWeekTwoLetter(config.language),
                    style = TextStyle(
                      fontFamily = geoFont,
                      fontWeight = boldWeight,
                      fontSize = ((if (config.language == AppLanguage.HINDI) 6.5f else 7.2f) * ribbonScale * weekLetterScale).coerceIn(5.5f, 13f).sp,
                      lineHeight = (8f * weekLetterScale).coerceIn(6.5f, 14f).sp,
                      color = weekLetterColor.copy(alpha = if (isSelected) 1f else 0.88f),
                      shadow = textShadow,
                    ),
                    maxLines = 1,
                  )
                  Text(
                    text = date.day.toString(),
                    style = TextStyle(
                      fontFamily = geoFont,
                      fontWeight = boldWeight,
                      fontSize = (10.5f * ribbonScale * weekNumberScale).coerceIn(7.5f, 17f).sp,
                      lineHeight = (11.5f * weekNumberScale).coerceIn(8.5f, 18f).sp,
                      color = weekNumberColor,
                      shadow = textShadow,
                    ),
                    maxLines = 1,
                  )
                  if (hasDot) {
                    Box(
                      modifier = Modifier
                        .size(if (isSelected) 3.dp else 2.2.dp)
                        .clip(CircleShape)
                        .background(goldAccentColor),
                    )
                  }
                }
              }
            }
          }

          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .clickable { onStepDay(1) }
              .testTag("widget_next_day_btn"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "»",
              style = TextStyle(
                fontFamily = geoFont,
                fontWeight = boldWeight,
                fontSize = 15.sp,
                color = primaryTextColor,
                shadow = textShadow,
              ),
            )
          }
        }

        // Horizontal Bevel Divider (gold accented for Panchang Pro)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(if (isPanchang) 1.6.dp else 1.3.dp)
            .background(
              Brush.horizontalGradient(
                if (isPanchang) {
                  listOf(
                    goldAccentColor.copy(alpha = 0.3f),
                    goldAccentColor,
                    themeGlow,
                    goldAccentColor,
                    goldAccentColor.copy(alpha = 0.3f),
                  )
                } else {
                  listOf(
                    Color.White.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.9f),
                    themeGlow,
                    Color.White.copy(alpha = 0.9f),
                    Color.White.copy(alpha = 0.25f),
                  )
                },
              ),
            ),
        )

        // EXPANDED BOTTOM PANEL (77% height): Art (27%) + BIG Flasher (52%) + Small Clock (21%)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .weight(if (isBento) 0.78f else 0.77f)
            .padding(top = if (isBento) 2.dp else 0.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Left: 100% Crystal-Clear Stable 3D Glossy Current Festival Artwork
          Box(
            modifier = Modifier
              .weight(0.27f * config.festivalArtSize.coerceIn(0.85f, 1.12f))
              .fillMaxHeight()
              .padding(2.dp)
              .clip(RoundedCornerShape(14.dp))
              .then(
                if (isBento) {
                  Modifier
                    .padding(end = 2.dp)
                    .background(Color(0x42040508))
                    .border(1.dp, themeGlow.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                } else {
                  Modifier
                },
              )
              .clickable { onOpenCurrentDetails() }
              .testTag("widget_current_art_btn"),
          ) {
            Canvas(modifier = Modifier.fillMaxSize().testTag("widget_festival_artwork")) {
              drawIntoCanvas { canvas ->
                FestivalArtworkRenderer.drawFestivalArt(
                  canvas = canvas.nativeCanvas,
                  bounds = RectF(0f, 0f, size.width, size.height),
                  artworkType = stableCurrentArtworkType,
                  glowIntensity = config.bevelGlowIntensity,
                  animPhase = 0f,
                )
              }
            }
          }

          // Center (52% width): LARGE Current Festival + Date & LARGE Upcoming Festival + Date
          Box(
            modifier = Modifier
              .weight(0.52f)
              .fillMaxHeight()
              .then(
                when {
                  isBento -> Modifier
                    .padding(horizontal = 2.dp)
                    .clip(bentoShape)
                    .background(Color(0x42040508))
                    .border(1.dp, themeGlow.copy(alpha = 0.55f), bentoShape)
                  isPanchang -> Modifier
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, goldAccentColor.copy(alpha = 0.62f), RoundedCornerShape(10.dp))
                  else -> Modifier
                },
              )
              .padding(horizontal = 4.dp, vertical = 3.dp)
              .testTag("widget_flashing_panel"),
            contentAlignment = Alignment.CenterStart,
          ) {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.SpaceEvenly,
            ) {
              // 1. Current Festival, Indian Holiday, Today's Tithi, Current Jayantis & Current Divas (Name + Date)
              val curBorderCol = if (activeCurrentItem.id.startsWith("cur_none_")) {
                Color(0xFF94A3B8)
              } else {
                when (activeCurrentItem.category) {
                  EventCategory.HINDU_FESTIVAL -> curFestDateColor
                  EventCategory.INDIAN_HOLIDAY -> Color(0xFF4ADE80)
                  EventCategory.TITHI -> themeGlow
                  EventCategory.JAYANTI -> Color(0xFFFF9F1C)
                  EventCategory.DIVAS -> Color(0xFFC084FC)
                }
              }
              val currentRowModifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0x8C030508))
                .border(0.9.dp, curBorderCol.copy(alpha = 0.82f), RoundedCornerShape(7.dp))
                .clickable { onOpenCurrentDetails() }
                .padding(horizontal = 5.dp, vertical = 2.5.dp)
                .testTag("widget_current_festival_row")
              val renderCurrentRow: @Composable (FlashingItem) -> Unit = { curItem ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = curItem.title,
                    style = TextStyle(
                      fontFamily = displayFont,
                      fontWeight = titleWeight,
                      fontSize = (10.8f * curNameScale).coerceIn(8.5f, 20f).sp,
                      color = curFestNameColor,
                      shadow = textShadow,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                  )
                  Text(
                    text = curItem.dateBadge.uppercase(),
                    style = TextStyle(
                      fontFamily = geoFont,
                      fontWeight = boldWeight,
                      fontSize = (10.6f * curDateScale).coerceIn(8f, 18.5f).sp,
                      color = curFestDateColor,
                      shadow = textShadow,
                    ),
                    maxLines = 1,
                  )
                }
              }
              if (currentSummaryItems.size <= 1) {
                Box(modifier = currentRowModifier) {
                  renderCurrentRow(activeCurrentItem)
                }
              } else {
                AnimatedContent(
                  targetState = activeCurrentItem,
                  transitionSpec = {
                    (fadeIn(tween(340)) + slideInVertically { it / 4 }) togetherWith
                      (fadeOut(tween(260)) + slideOutVertically { -it / 4 })
                  },
                  label = "currentSummaryFlash",
                  modifier = currentRowModifier,
                ) { curItem ->
                  renderCurrentRow(curItem)
                }
              }

              // 2. LARGE Upcoming / Flashing Festival, Tithi, Holiday, Jayanti & Divas (touch opens Full Year Upcoming)
              AnimatedContent(
                targetState = activeFlashItem,
                transitionSpec = {
                  (fadeIn(tween(380)) + slideInVertically { it / 3 }) togetherWith
                    (fadeOut(tween(300)) + slideOutVertically { -it / 3 })
                },
                label = "festivalFlash",
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onOpenYearUpcoming() }
                  .testTag("widget_upcoming_panel_btn"),
              ) { item ->
                val catAccent = when (item.category) {
                  EventCategory.HINDU_FESTIVAL -> upFestDateColor
                  EventCategory.TITHI -> themeGlow
                  EventCategory.INDIAN_HOLIDAY -> Color(0xFF4ADE80)
                  EventCategory.JAYANTI -> Color(0xFFFF9F1C)
                  EventCategory.DIVAS -> Color(0xFFC084FC)
                }
                Column(
                  modifier = Modifier.fillMaxWidth(),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(upFestDateColor.copy(alpha = 0.18f))
                        .border(1.dp, upFestDateColor.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = item.dateBadge.uppercase(),
                        style = TextStyle(
                          fontFamily = geoFont,
                          fontWeight = boldWeight,
                          fontSize = (12.0f * upDateScale).coerceIn(8.5f, 20.5f).sp,
                          color = upFestDateColor,
                          shadow = textShadow,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                      text = AppLocalization.categoryBadge(item.category, config.language),
                      style = TextStyle(
                        fontFamily = geoFont,
                        fontWeight = boldWeight,
                        fontSize = (7.6f * dateScale).coerceIn(6.5f, 11.5f).sp,
                        color = catAccent.copy(alpha = 0.92f),
                        shadow = textShadow,
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                  }

                  val baseTitleSp = if (item.title.length > 15 || config.language == AppLanguage.HINDI) 15.0f else 18.5f
                  Text(
                    text = item.title,
                    style = TextStyle(
                      fontFamily = displayFont,
                      fontWeight = titleWeight,
                      fontSize = (baseTitleSp * upNameScale).coerceIn(11f, 32f).sp,
                      color = upFestNameColor,
                      shadow = textShadow,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          if (!isBento) {
            Box(
              modifier = Modifier
                .width(1.3.dp)
                .fillMaxHeight(0.76f)
                .background(if (isPanchang) goldAccentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.75f)),
            )
          }

          LiveClockColumn(
            currentTimeMillis = currentTimeMillis,
            selectedDate = selectedDate,
            todayPanchang = todayPanchang,
            config = config,
            clockColor = clockColor,
            primaryTextColor = primaryTextColor,
            goldAccentColor = goldAccentColor,
            themeGlow = themeGlow,
            geoFont = geoFont,
            textShadow = textShadow,
            onOpenMonthCalendar = onOpenMonthCalendar,
            modifier = Modifier
              .weight(0.21f)
              .fillMaxHeight()
              .then(
                if (isBento) {
                  Modifier
                    .padding(start = 2.dp)
                    .clip(bentoShape)
                    .background(Color(0x38041226))
                    .border(1.dp, themeGlow.copy(alpha = 0.55f), bentoShape)
                } else {
                  Modifier
                },
              )
              .padding(horizontal = 3.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun CompactPillWidgetContent(
  config: WidgetConfig,
  selectedDate: AppDate,
  currentTimeMillis: Long,
  heroFestival: CalendarEvent,
  activeCurrentItem: FlashingItem,
  isCurrentStable: Boolean,
  stableArtworkType: com.example.model.FestivalArtworkType,
  activeFlashItem: FlashingItem,
  primaryTextColor: Color,
  goldAccentColor: Color,
  clockColor: Color,
  themePrimary: Color,
  themeGlow: Color,
  displayFont: FontFamily,
  geoFont: FontFamily,
  titleScale: Float,
  dateScale: Float,
  boldWeight: FontWeight,
  titleWeight: FontWeight,
  textShadow: Shadow,
  onCycleFlash: () -> Unit,
  onOpenMonthCalendar: () -> Unit,
  onOpenCurrentDetails: () -> Unit,
  onOpenYearUpcoming: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 22% Left Stable Artwork + 3D Icon
    Box(
      modifier = Modifier
        .weight(0.22f)
        .fillMaxHeight()
        .padding(2.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable { onOpenCurrentDetails() }
        .testTag("widget_current_art_btn"),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize().testTag("widget_festival_artwork")) {
        drawIntoCanvas { canvas ->
          FestivalArtworkRenderer.drawFestivalArt(
            canvas = canvas.nativeCanvas,
            bounds = RectF(0f, 0f, size.width, size.height),
            artworkType = stableArtworkType,
            glowIntensity = config.bevelGlowIntensity,
            animPhase = 0f,
          )
        }
      }
      Canvas(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(3.dp)
          .size((config.iconSizeDp * 0.68f).dp.coerceIn(18.dp, 30.dp))
          .testTag("widget_3d_icon"),
      ) {
        drawIntoCanvas { canvas ->
          Icon3DRenderer.draw3DIcon(
            canvas = canvas.nativeCanvas,
            rect = RectF(0f, 0f, size.width, size.height),
            style = config.icon3DStyle,
            primaryColor = themePrimary.toArgb(),
            accentColor = goldAccentColor.toArgb(),
            glowColor = themeGlow.toArgb(),
          )
        }
      }
    }

    // 57% Center Flasher (matches WidgetBitmapRenderer COMPACT_PILL 2-band design 1:1)
    Box(
      modifier = Modifier
        .weight(0.57f)
        .fillMaxHeight()
        .padding(horizontal = 4.dp, vertical = 4.dp)
        .testTag("widget_flashing_panel"),
      contentAlignment = Alignment.CenterStart,
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        val compactCurModifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0x8C030508))
          .border(
            0.8.dp,
            if (activeCurrentItem.id.startsWith("cur_none_")) Color(0xFF94A3B8).copy(alpha = 0.7f)
            else Color(config.currentFestDateColorHex).copy(alpha = 0.7f),
            RoundedCornerShape(6.dp),
          )
          .clickable { onOpenCurrentDetails() }
          .padding(horizontal = 5.dp, vertical = 2.dp)
          .testTag("widget_current_festival_row")
        val renderCompactCurRow: @Composable (FlashingItem) -> Unit = { curItem ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = curItem.title,
              style = TextStyle(
                fontFamily = displayFont,
                fontWeight = titleWeight,
                fontSize = (10.2f * titleScale * config.currentFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(8f, 18f).sp,
                color = Color(config.currentFestNameColorHex),
                shadow = textShadow,
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 6.dp),
            )
            Text(
              text = curItem.dateBadge.uppercase(),
              style = TextStyle(
                fontFamily = geoFont,
                fontWeight = boldWeight,
                fontSize = (9.8f * dateScale * config.currentFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(7.5f, 16.5f).sp,
                color = Color(config.currentFestDateColorHex),
                shadow = textShadow,
              ),
              maxLines = 1,
            )
          }
        }
        if (isCurrentStable) {
          Box(modifier = compactCurModifier) {
            renderCompactCurRow(activeCurrentItem)
          }
        } else {
          AnimatedContent(
            targetState = activeCurrentItem,
            transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(260)) },
            label = "compactCurrentFlash",
            modifier = compactCurModifier,
          ) { curItem ->
            renderCompactCurRow(curItem)
          }
        }

        AnimatedContent(
          targetState = activeFlashItem,
          transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(260)) },
          label = "compactFlash",
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable { onOpenYearUpcoming() }
            .testTag("widget_upcoming_panel_btn"),
        ) { item ->
          val upDateColor = Color(config.upcomingFestDateColorHex)
          val upNameColor = Color(config.upcomingFestNameColorHex)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(upDateColor.copy(alpha = 0.18f))
                .border(0.9.dp, upDateColor.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                .padding(horizontal = 4.dp, vertical = 1.5.dp),
            ) {
              Text(
                text = item.dateBadge.uppercase(),
                style = TextStyle(
                  fontFamily = geoFont,
                  fontWeight = boldWeight,
                  fontSize = (10.2f * dateScale * config.upcomingFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(8f, 16.5f).sp,
                  color = upDateColor,
                  shadow = textShadow,
                ),
                maxLines = 1,
              )
            }
            Spacer(Modifier.width(5.dp))
            Text(
              text = item.title,
              style = TextStyle(
                fontFamily = displayFont,
                fontWeight = titleWeight,
                fontSize = (14.5f * titleScale * config.upcomingFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(10.5f, 25f).sp,
                color = upNameColor,
                shadow = textShadow,
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    Box(
      modifier = Modifier
        .width(1.2.dp)
        .fillMaxHeight(0.68f)
        .background(Color.White.copy(alpha = 0.65f)),
    )

    LiveClockColumn(
      currentTimeMillis = currentTimeMillis,
      selectedDate = selectedDate,
      todayPanchang = null,
      config = config,
      clockColor = clockColor,
      primaryTextColor = primaryTextColor,
      goldAccentColor = goldAccentColor,
      themeGlow = themeGlow,
      geoFont = geoFont,
      textShadow = textShadow,
      onOpenMonthCalendar = onOpenMonthCalendar,
      modifier = Modifier
        .weight(0.21f)
        .fillMaxHeight()
        .padding(horizontal = 3.dp),
    )
  }
}

@Composable
private fun LiveClockColumn(
  currentTimeMillis: Long,
  selectedDate: AppDate,
  todayPanchang: PanchangInfo?,
  config: WidgetConfig,
  clockColor: Color,
  primaryTextColor: Color,
  goldAccentColor: Color,
  themeGlow: Color,
  geoFont: FontFamily,
  textShadow: Shadow,
  onOpenMonthCalendar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dateObj = remember(currentTimeMillis) { Date(currentTimeMillis) }
  val timeStr = remember(currentTimeMillis, config.use24HourClock) {
    val pattern = if (config.use24HourClock) "HH:mm" else "hh:mm"
    DateFormat.format(pattern, dateObj).toString()
  }
  val amPmStr = remember(currentTimeMillis, config.use24HourClock) {
    if (config.use24HourClock) "" else DateFormat.format("a", dateObj).toString().uppercase()
  }
  val scale = config.textScale.coerceIn(0.75f, 2.00f)
  val baseClockScale = (0.85f + (scale - 0.85f) * 0.20f).coerceIn(0.75f, 1.15f)
  val layoutScale = config.clockLayoutScale.coerceIn(0.75f, 1.40f)
  val timeScale = (baseClockScale * config.clockTimeScale.coerceIn(0.65f, 1.85f) * layoutScale).coerceIn(0.60f, 1.80f)
  val dateScale = (baseClockScale * config.clockDateScale.coerceIn(0.65f, 1.85f) * layoutScale).coerceIn(0.60f, 1.75f)
  val clockDateColor = Color(config.clockDateColorHex)
  val boldWeight = if (config.boldTextEnabled) FontWeight.ExtraBold else FontWeight.Medium
  val isPanchang = config.layoutDesign == WidgetLayoutDesign.PANCHANG_PRO && todayPanchang != null

  val outerPad = ((1.42f - layoutScale) * 4.5f).coerceIn(0f, 5f).dp
  Column(
    modifier = modifier
      .padding(vertical = outerPad, horizontal = outerPad * 0.6f)
      .clip(RoundedCornerShape(10.dp))
      .then(
        if (layoutScale > 1.04f) {
          Modifier
            .background(Color(0x28040A18))
            .border(0.8.dp, themeGlow.copy(alpha = 0.38f), RoundedCornerShape(10.dp))
        } else {
          Modifier
        },
      ),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top 60% Clock Row (matches XML weight 0.60 and WidgetBitmapRenderer dateLineY 0.60)
    Row(
      modifier = Modifier.weight(0.60f).fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = timeStr,
          style = TextStyle(
            fontFamily = geoFont,
            fontWeight = boldWeight,
            fontSize = ((if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) 14.2f else 15.8f) * timeScale).coerceIn(9f, 24f).sp,
            color = clockColor,
            fontFeatureSettings = "tnum",
            shadow = textShadow,
          ),
          maxLines = 1,
        )
        if (amPmStr.isNotEmpty()) {
          Spacer(Modifier.width(1.5.dp))
          Text(
            text = amPmStr,
            style = TextStyle(
              fontFamily = geoFont,
              fontWeight = boldWeight,
              fontSize = (7.6f * timeScale).coerceIn(5.5f, 12f).sp,
              color = clockColor.copy(alpha = 0.9f),
              shadow = textShadow,
            ),
            modifier = Modifier.padding(bottom = 2.dp),
            maxLines = 1,
          )
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth(0.84f)
        .height(1.dp)
        .background(if (isPanchang) goldAccentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.72f)),
    )

    // Bottom 40% Date Row (touch opens Full Month Calendar Page)
    Column(
      modifier = Modifier
        .weight(0.40f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .clickable { onOpenMonthCalendar() }
        .testTag("widget_clock_date_btn"),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = selectedDate.formattedFull(config.language),
        style = TextStyle(
          fontFamily = geoFont,
          fontWeight = boldWeight,
          fontSize = (8.6f * dateScale).coerceIn(6f, 15.5f).sp,
          color = clockDateColor,
          shadow = textShadow,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (isPanchang && todayPanchang != null) {
        Text(
          text = "${todayPanchang.hindiMaas} • ${todayPanchang.paksha}",
          style = TextStyle(
            fontFamily = geoFont,
            fontWeight = boldWeight,
            fontSize = (6.6f * dateScale).coerceIn(5f, 12f).sp,
            color = goldAccentColor,
            shadow = textShadow,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
