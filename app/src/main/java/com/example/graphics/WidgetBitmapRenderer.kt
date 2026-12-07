package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AppLocalization
import com.example.data.FestivalRepository
import com.example.data.HinduPanchangEngine
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.EventCategory
import com.example.model.FlashingItem
import com.example.model.FontStylePreset
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import kotlin.math.min

object WidgetBitmapRenderer {

  private fun getDisplayTypeface(context: Context, fontStyle: FontStylePreset, language: AppLanguage): Typeface {
    if (language == AppLanguage.HINDI) {
      return runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) }.getOrNull()
        ?: Typeface.DEFAULT_BOLD
    }
    return runCatching {
      when (fontStyle) {
        FontStylePreset.FESTIVE_SCRIPT -> ResourcesCompat.getFont(context, R.font.pacifico)
        FontStylePreset.MODERN_TECH -> ResourcesCompat.getFont(context, R.font.outfit)
        FontStylePreset.ROYAL_CLASSIC -> ResourcesCompat.getFont(context, R.font.playfair_display)
      }
    }.getOrNull() ?: Typeface.DEFAULT_BOLD
  }

  private fun getGeometricTypeface(context: Context, fontStyle: FontStylePreset, language: AppLanguage): Typeface {
    if (language == AppLanguage.HINDI) {
      return runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) }.getOrNull()
        ?: Typeface.DEFAULT_BOLD
    }
    return runCatching {
      when (fontStyle) {
        FontStylePreset.FESTIVE_SCRIPT -> ResourcesCompat.getFont(context, R.font.outfit)
        FontStylePreset.MODERN_TECH -> ResourcesCompat.getFont(context, R.font.outfit)
        FontStylePreset.ROYAL_CLASSIC -> ResourcesCompat.getFont(context, R.font.playfair_display)
      }
    }.getOrNull() ?: Typeface.DEFAULT_BOLD
  }

  fun renderWidgetGlassBase(
    context: Context,
    config: WidgetConfig,
    anchorDate: AppDate,
    widthPx: Int = 600,
    heightPx: Int = (config.customLayoutHeightDp.coerceIn(76f, 220f) * 1.67f).toInt(),
  ): Bitmap {
    val safeW = widthPx.coerceIn(280, 1200)
    val safeH = heightPx.coerceIn(88, 680)
    val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val pad = (safeH * 0.025f).coerceIn(4f, 14f)
    val cardRect = RectF(pad, pad, safeW - pad, safeH - pad)
    val maxR = min(cardRect.width(), cardRect.height()) * 0.44f
    val dpToPx = safeH / config.customLayoutHeightDp.coerceIn(76f, 220f)
    val cornerR = (config.cornerRadiusDp * dpToPx).coerceIn(12f, maxR)

    draw3DGlassContainer(canvas, cardRect, cornerR, config)

    when (config.layoutDesign) {
      WidgetLayoutDesign.COMPACT_PILL -> drawCompactBaseContent(context, canvas, cardRect, cornerR, config, anchorDate)
      WidgetLayoutDesign.SPLIT_BENTO -> drawStandardBase(context, canvas, cardRect, cornerR, config, anchorDate, splitRatio = 0.22f)
      WidgetLayoutDesign.PANCHANG_PRO -> drawStandardBase(context, canvas, cardRect, cornerR, config, anchorDate, splitRatio = 0.23f)
      WidgetLayoutDesign.CLASSIC_GLASS -> drawStandardBase(context, canvas, cardRect, cornerR, config, anchorDate, splitRatio = 0.23f)
    }

    return bitmap
  }

  fun renderArtworkSlideBitmap(
    artworkType: com.example.model.FestivalArtworkType,
    config: WidgetConfig,
    widthPx: Int = 144,
    heightPx: Int = 176,
  ): Bitmap {
    val safeW = widthPx.coerceIn(100, 240)
    val safeH = heightPx.coerceIn(84, 240)
    val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val rect = RectF(0f, 0f, safeW.toFloat(), safeH.toFloat())
    val clipPath = Path().apply {
      when (config.layoutDesign) {
        WidgetLayoutDesign.COMPACT_PILL -> {
          val r = (safeH * 0.18f).coerceIn(10f, 22f)
          addRoundRect(rect, r, r, Path.Direction.CW)
        }
        WidgetLayoutDesign.SPLIT_BENTO -> {
          addRoundRect(rect, 11f, 11f, Path.Direction.CW)
        }
        else -> {
          val bottomLeftR = (safeH * 0.16f).coerceIn(10f, 24f)
          addRoundRect(
            rect,
            floatArrayOf(4f, 4f, 4f, 4f, 4f, 4f, bottomLeftR, bottomLeftR),
            Path.Direction.CW,
          )
        }
      }
    }
    val save = canvas.save()
    canvas.clipPath(clipPath)
    FestivalArtworkRenderer.drawFestivalArt(
      canvas = canvas,
      bounds = rect,
      artworkType = artworkType,
      glowIntensity = config.bevelGlowIntensity,
      animPhase = 0f,
    )
    canvas.restoreToCount(save)
    return bmp
  }

  private fun draw3DGlassContainer(
    canvas: Canvas,
    rect: RectF,
    cornerR: Float,
    config: WidgetConfig,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val primary = config.themeColor.primaryHex.toInt()
    val glow = config.themeColor.glowHex.toInt()
    val baseTint = config.themeColor.baseTintHex.toInt()
    val glassAlpha = ((1f - config.glassTransparency.coerceIn(0f, 0.94f)) * 225f).toInt().coerceIn(16, 232)

    val uiScale = (rect.width() / 592f).coerceIn(0.65f, 1.95f)
    val shadowOffset = (rect.height() * 0.022f * config.text3DDepth.coerceAtLeast(0.25f)).coerceIn(2f, 12f)
    p.color = Color.argb((95 * config.text3DDepth).toInt().coerceIn(20, 125), 0, 6, 18)
    canvas.drawRoundRect(
      RectF(rect.left + 1.5f * uiScale, rect.top + shadowOffset, rect.right + 1.5f * uiScale, rect.bottom + shadowOffset),
      cornerR,
      cornerR,
      p,
    )

    if (config.bevelGlowIntensity > 0.05f) {
      p.style = Paint.Style.STROKE
      p.strokeWidth = (rect.height() * 0.022f).coerceIn(3f, 10f)
      p.color = withAlpha(glow, (72 * config.bevelGlowIntensity).toInt().coerceIn(10, 125))
      canvas.drawRoundRect(rect, cornerR, cornerR, p)
      p.style = Paint.Style.FILL
    }

    val save = canvas.save()
    val clipPath = Path().apply { addRoundRect(rect, cornerR, cornerR, Path.Direction.CW) }
    canvas.clipPath(clipPath)

    p.shader = LinearGradient(
      rect.left, rect.top, rect.right, rect.bottom,
      intArrayOf(
        withAlpha(baseTint, glassAlpha),
        withAlpha(primary, (glassAlpha * 0.44f).toInt().coerceIn(10, 145)),
        withAlpha(baseTint, (glassAlpha * 0.94f).toInt().coerceIn(14, 230)),
      ),
      floatArrayOf(0f, 0.48f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRect(rect, p)
    p.shader = null

    p.shader = LinearGradient(
      rect.left, rect.top, rect.left, rect.top + rect.height() * 0.32f,
      intArrayOf(0x38FFFFFF, 0x0CFFFFFF, 0x00FFFFFF),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRect(rect.left, rect.top, rect.right, rect.top + rect.height() * 0.32f, p)
    p.shader = null

    if (config.bevelGlowIntensity > 0.1f) {
      val flareAlpha = (145 * config.bevelGlowIntensity).toInt().coerceIn(20, 185)
      drawFlare(canvas, rect.left + rect.width() * 0.12f, rect.top + 3f * uiScale, rect.width() * 0.16f, glow, flareAlpha)
      drawFlare(canvas, rect.left + rect.width() * 0.82f, rect.top + 3f * uiScale, rect.width() * 0.14f, glow, flareAlpha)
      drawFlare(canvas, rect.left + rect.width() * 0.66f, rect.bottom - 3f * uiScale, rect.width() * 0.20f, glow, flareAlpha)
    }

    canvas.restoreToCount(save)

    p.style = Paint.Style.STROKE
    p.strokeWidth = 2.6f * uiScale
    p.shader = LinearGradient(
      rect.left, rect.top, rect.right, rect.bottom,
      intArrayOf(0xE8FFFFFF.toInt(), withAlpha(glow, 225), 0x88FFFFFF.toInt(), withAlpha(glow, 235)),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(rect, cornerR, cornerR, p)
    p.shader = null

    p.strokeWidth = 1.1f * uiScale
    p.color = 0x55FFFFFF
    val inset = 2.5f * uiScale
    canvas.drawRoundRect(
      RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset),
      (cornerR - inset).coerceAtLeast(8f),
      (cornerR - inset).coerceAtLeast(8f),
      p,
    )
    p.style = Paint.Style.FILL
  }

  private fun drawStandardBase(
    context: Context,
    canvas: Canvas,
    cardRect: RectF,
    cornerR: Float,
    config: WidgetConfig,
    anchorDate: AppDate,
    splitRatio: Float,
  ) {
    val isBento = config.layoutDesign == WidgetLayoutDesign.SPLIT_BENTO
    val isPanchang = config.layoutDesign == WidgetLayoutDesign.PANCHANG_PRO
    val glowCol = config.themeColor.glowHex.toInt()
    val goldCol = config.accentGoldColorHex.toInt()

    val splitY = cardRect.top + cardRect.height() * splitRatio
    val topRect = RectF(cardRect.left, cardRect.top, cardRect.right, splitY)
    val bottomRect = RectF(cardRect.left, splitY, cardRect.right, cardRect.bottom)
    val clockSepX = cardRect.left + cardRect.width() * 0.79f
    val artRightMax = cardRect.left + cardRect.width() * 0.27f

    val uiScale = (cardRect.width() / 592f).coerceIn(0.65f, 1.95f)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    if (isBento) {
      val gap = (cardRect.height() * 0.018f).coerceIn(3f, 10f)
      val subR = (cardRect.height() * 0.055f).coerceIn(9f, 24f)
      drawBentoSubPanel(
        canvas,
        RectF(topRect.left + gap, topRect.top + gap, topRect.right - gap, topRect.bottom - gap * 0.6f),
        subR,
        glowCol,
      )
      drawBentoSubPanel(
        canvas,
        RectF(bottomRect.left + gap, bottomRect.top + gap * 0.6f, artRightMax - gap * 0.5f, bottomRect.bottom - gap),
        subR,
        glowCol,
      )
      drawBentoSubPanel(
        canvas,
        RectF(artRightMax + gap * 0.5f, bottomRect.top + gap * 0.6f, clockSepX - gap * 0.5f, bottomRect.bottom - gap),
        subR,
        glowCol,
      )
      drawBentoSubPanel(
        canvas,
        RectF(clockSepX + gap * 0.5f, bottomRect.top + gap * 0.6f, cardRect.right - gap, bottomRect.bottom - gap),
        subR,
        glowCol,
      )
    }

    drawSlimWeekHeaderRibbon(context, canvas, topRect, config, anchorDate)

    // Horizontal Bevel Divider (gold accented in Panchang Pro)
    p.shader = LinearGradient(
      cardRect.left, splitY, cardRect.right, splitY,
      if (isPanchang) {
        intArrayOf(0x44FFD43B, withAlpha(goldCol, 245), withAlpha(glowCol, 245), withAlpha(goldCol, 245), 0x44FFD43B)
      } else {
        intArrayOf(0x33FFFFFF, 0xEEFFFFFF.toInt(), withAlpha(glowCol, 245), 0xEEFFFFFF.toInt(), 0x33FFFFFF)
      },
      null,
      Shader.TileMode.CLAMP,
    )
    p.strokeWidth = (if (isPanchang) 2.5f else 2.0f) * uiScale
    canvas.drawLine(cardRect.left + 4f * uiScale, splitY, cardRect.right - 4f * uiScale, splitY, p)
    p.shader = null

    if (config.bevelGlowIntensity > 0.1f) {
      drawFlare(canvas, cardRect.left + cardRect.width() * 0.25f, splitY, cardRect.width() * 0.16f, 0xFFFFFFFF.toInt(), 95)
      drawFlare(canvas, cardRect.left + cardRect.width() * 0.72f, splitY, cardRect.width() * 0.14f, glowCol, 110)
    }

    // Bottom Left: Crystal-Clear Unobstructed Stable Current Festival / Jayanti / Divas / Holiday Artwork (Today Only)
    val currentItems = FestivalRepository.getCurrentSummaryItems(anchorDate, config)
    val leadCurrentItem = currentItems.first()
    val artPad = if (isBento) (cardRect.height() * 0.025f).coerceIn(4f, 7f) else 2.5f
    val save = canvas.save()
    val clipPath = Path().apply {
      if (isBento) {
        addRoundRect(
          RectF(bottomRect.left + artPad, bottomRect.top + artPad * 0.6f, artRightMax - artPad * 0.5f, bottomRect.bottom - artPad),
          12f, 12f, Path.Direction.CW,
        )
      } else {
        addRoundRect(cardRect, cornerR, cornerR, Path.Direction.CW)
      }
    }
    canvas.clipPath(clipPath)

    val artWidth = bottomRect.width() * 0.27f * config.festivalArtSize.coerceIn(0.82f, 1.12f)
    val artBounds = RectF(
      bottomRect.left + artPad,
      bottomRect.top + artPad,
      (bottomRect.left + artWidth).coerceAtMost(bottomRect.left + bottomRect.width() * 0.285f),
      bottomRect.bottom - artPad,
    )
    FestivalArtworkRenderer.drawFestivalArt(
      canvas = canvas,
      bounds = artBounds,
      artworkType = leadCurrentItem.artworkType,
      glowIntensity = config.bevelGlowIntensity,
      animPhase = 0f,
    )
    canvas.restoreToCount(save)

    if (isPanchang) {
      val panchangBox = RectF(
        artRightMax + 4f,
        bottomRect.top + 4f,
        clockSepX - 4f,
        bottomRect.bottom - 4f,
      )
      p.style = Paint.Style.STROKE
      p.strokeWidth = 1.6f
      p.color = withAlpha(goldCol, 155)
      canvas.drawRoundRect(panchangBox, 12f, 12f, p)
      p.style = Paint.Style.FILL
    }

    // Center Top (0%..38% of bottomRect): Glass backing pill for current_flipper (Current Festival/Holiday/Tithi/Jayanti/Divas)
    val curRect = RectF(
      artRightMax + 6f * uiScale,
      bottomRect.top + bottomRect.height() * 0.045f,
      clockSepX - 6f * uiScale,
      bottomRect.top + bottomRect.height() * 0.37f,
    )
    drawStableCurrentFestivalCard(canvas, curRect, leadCurrentItem, config)

    // Vertical Separator between Center Flasher and Clock Zone
    if (!isBento) {
      p.color = if (isPanchang) withAlpha(goldCol, 225) else 0xCCFFFFFF.toInt()
      p.strokeWidth = 1.8f * uiScale
      canvas.drawLine(clockSepX, bottomRect.top + bottomRect.height() * 0.12f, clockSepX, bottomRect.bottom - bottomRect.height() * 0.12f, p)
    }

    val clockLayoutScale = config.clockLayoutScale.coerceIn(0.75f, 1.40f)
    if (clockLayoutScale > 1.04f && !isBento) {
      val cPad = ((1.42f - clockLayoutScale) * 6f * uiScale).coerceIn(2f, 14f)
      val clockFrame = RectF(clockSepX + cPad, bottomRect.top + cPad, cardRect.right - cPad, bottomRect.bottom - cPad)
      p.color = 0x28040A18
      canvas.drawRoundRect(clockFrame, 12f * uiScale, 12f * uiScale, p)
      p.style = Paint.Style.STROKE
      p.strokeWidth = 1.1f * uiScale
      p.color = withAlpha(glowCol, 95)
      canvas.drawRoundRect(clockFrame, 12f * uiScale, 12f * uiScale, p)
      p.style = Paint.Style.FILL
    }

    // Thin horizontal line inside right clock compartment at 60% height (matches XML 0.60 / 0.40 split!)
    val dateLineY = bottomRect.top + bottomRect.height() * 0.60f
    p.color = if (isPanchang) withAlpha(goldCol, 210) else 0xAAFFFFFF.toInt()
    p.strokeWidth = 1.5f * uiScale
    val divPad = (cardRect.right - clockSepX) * 0.10f
    canvas.drawLine(clockSepX + divPad, dateLineY, cardRect.right - divPad, dateLineY, p)

    val geoTypeface = getGeometricTypeface(context, config.fontStyle, config.language)
    val scale = config.textScale.coerceIn(0.75f, 2.00f)
    val baseDateScale = (0.85f + (scale - 0.85f) * 0.25f).coerceIn(0.75f, 1.22f)
    val clockDateScale = (baseDateScale * config.clockDateScale.coerceIn(0.65f, 1.85f) * clockLayoutScale).coerceIn(0.60f, 1.75f)
    val tfStyle = if (config.boldTextEnabled) Typeface.BOLD else Typeface.NORMAL
    val baseDatePx = (bottomRect.height() * 0.088f).coerceIn(11f, 34f)
    val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (baseDatePx * clockDateScale).coerceIn(9f, 48f)
      textAlign = Paint.Align.CENTER
    }
    val dateAvailW = (cardRect.right - clockSepX) - 10f * uiScale
    val dateText = TextUtils.ellipsize(
      anchorDate.formattedFull(config.language),
      datePaint,
      dateAvailW,
      TextUtils.TruncateAt.END,
    ).toString()
    val dateBaselineY = if (isPanchang) {
      dateLineY + (bottomRect.bottom - dateLineY) * 0.44f
    } else {
      dateLineY + (bottomRect.bottom - dateLineY) * 0.58f
    }
    draw3DText(
      canvas = canvas,
      text = dateText,
      x = (clockSepX + cardRect.right) / 2f,
      y = dateBaselineY,
      paint = datePaint,
      fillColor = config.clockDateColorHex.toInt(),
      depthFraction = config.text3DDepth,
    )

    if (isPanchang) {
      val todayPanchang = HinduPanchangEngine.getPanchangForDate(anchorDate, config.language)
      val maasText = "${todayPanchang.hindiMaas} • ${todayPanchang.paksha}"
      val maasPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = Typeface.create(geoTypeface, tfStyle)
        isFakeBoldText = config.boldTextEnabled
        textSize = (baseDatePx * 0.72f * config.clockDateScale.coerceIn(0.70f, 1.40f)).coerceIn(8.5f, 34f)
        textAlign = Paint.Align.CENTER
      }
      val clippedMaas = TextUtils.ellipsize(maasText, maasPaint, dateAvailW, TextUtils.TruncateAt.END).toString()
      draw3DText(
        canvas = canvas,
        text = clippedMaas,
        x = (clockSepX + cardRect.right) / 2f,
        y = bottomRect.bottom - (bottomRect.height() * 0.045f),
        paint = maasPaint,
        fillColor = goldCol,
        depthFraction = config.text3DDepth * 0.7f,
      )
    }
  }

  private fun drawBentoSubPanel(canvas: Canvas, rect: RectF, cornerR: Float, glowCol: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = 0x42040508
    canvas.drawRoundRect(rect, cornerR, cornerR, p)
    p.style = Paint.Style.STROKE
    p.strokeWidth = 1.4f
    p.color = withAlpha(glowCol, 135)
    canvas.drawRoundRect(rect, cornerR, cornerR, p)
    p.style = Paint.Style.FILL
  }

  private fun drawCompactBaseContent(
    context: Context,
    canvas: Canvas,
    cardRect: RectF,
    cornerR: Float,
    config: WidgetConfig,
    anchorDate: AppDate,
  ) {
    val save = canvas.save()
    canvas.clipPath(Path().apply { addRoundRect(cardRect, cornerR, cornerR, Path.Direction.CW) })
    val leadCurrentItem = FestivalRepository.getCurrentSummaryItems(anchorDate, config).first()
    val artW = cardRect.width() * 0.22f * config.festivalArtSize.coerceIn(0.85f, 1.08f)
    val artBounds = RectF(cardRect.left + 2f, cardRect.top + 2f, cardRect.left + artW, cardRect.bottom - 2f)
    FestivalArtworkRenderer.drawFestivalArt(canvas, artBounds, leadCurrentItem.artworkType, config.bevelGlowIntensity, animPhase = 0f)
    canvas.restoreToCount(save)

    val iconSize = (cardRect.height() * (config.iconSizeDp / 96f)).coerceIn(20f, cardRect.height() * 0.42f)
    Icon3DRenderer.draw3DIcon(
      canvas = canvas,
      rect = RectF(cardRect.left + 8f, cardRect.top + 8f, cardRect.left + 8f + iconSize, cardRect.top + 8f + iconSize),
      style = config.icon3DStyle,
      primaryColor = config.themeColor.primaryHex.toInt(),
      accentColor = config.accentGoldColorHex.toInt(),
      glowColor = config.themeColor.glowHex.toInt(),
    )

    val uiScale = (cardRect.width() / 592f).coerceIn(0.65f, 1.95f)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0xBBFFFFFF.toInt()
      strokeWidth = 1.6f * uiScale
    }
    val clockSepX = cardRect.left + cardRect.width() * 0.79f
    val compactCenterLeft = cardRect.left + cardRect.width() * 0.22f
    val compactCurRect = RectF(
      compactCenterLeft + 6f * uiScale,
      cardRect.top + cardRect.height() * 0.06f,
      clockSepX - 6f * uiScale,
      cardRect.top + cardRect.height() * 0.43f,
    )
    drawStableCurrentFestivalCard(canvas, compactCurRect, leadCurrentItem, config)
    canvas.drawLine(clockSepX, cardRect.top + cardRect.height() * 0.14f, clockSepX, cardRect.bottom - cardRect.height() * 0.14f, p)

    val dateLineY = cardRect.top + cardRect.height() * 0.60f
    p.color = 0x99FFFFFF.toInt()
    p.strokeWidth = 1.3f * uiScale
    val divPad = (cardRect.right - clockSepX) * 0.10f
    canvas.drawLine(clockSepX + divPad, dateLineY, cardRect.right - divPad, dateLineY, p)

    val geoTypeface = getGeometricTypeface(context, config.fontStyle, config.language)
    val tfStyle = if (config.boldTextEnabled) Typeface.BOLD else Typeface.NORMAL
    val scale = config.textScale.coerceIn(0.75f, 2.00f)
    val clockLayoutScale = config.clockLayoutScale.coerceIn(0.75f, 1.40f)
    val baseDateScale = (0.85f + (scale - 0.85f) * 0.25f).coerceIn(0.75f, 1.20f)
    val clockDateScale = (baseDateScale * config.clockDateScale.coerceIn(0.65f, 1.85f) * clockLayoutScale).coerceIn(0.60f, 1.70f)
    val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = ((cardRect.height() * 0.115f).coerceIn(10f, 32f) * clockDateScale).coerceIn(8.5f, 44f)
      textAlign = Paint.Align.CENTER
    }
    val clippedDate = TextUtils.ellipsize(
      anchorDate.formattedFull(config.language),
      datePaint,
      (cardRect.right - clockSepX) - 10f * uiScale,
      TextUtils.TruncateAt.END,
    ).toString()
    draw3DText(
      canvas = canvas,
      text = clippedDate,
      x = (clockSepX + cardRect.right) / 2f,
      y = dateLineY + (cardRect.bottom - dateLineY) * 0.58f,
      paint = datePaint,
      fillColor = config.clockDateColorHex.toInt(),
      depthFraction = config.text3DDepth,
    )
  }

  private fun drawSlimWeekHeaderRibbon(
    context: Context,
    canvas: Canvas,
    topRect: RectF,
    config: WidgetConfig,
    anchorDate: AppDate,
  ) {
    val geoTypeface = getGeometricTypeface(context, config.fontStyle, config.language)
    val primaryCol = config.primaryTextColorHex.toInt()
    val goldCol = config.accentGoldColorHex.toInt()
    val pillCol = config.themeColor.primaryHex.toInt()
    val glowCol = config.themeColor.glowHex.toInt()
    val tfStyle = if (config.boldTextEnabled) Typeface.BOLD else Typeface.NORMAL

    val ribbonH = topRect.height()
    val uiScale = (topRect.width() / 592f).coerceIn(0.65f, 1.95f)
    val iconSz = (ribbonH * (config.iconSizeDp / 40f)).coerceIn(ribbonH * 0.48f, ribbonH * 0.78f)
    val iconLeft = topRect.left + topRect.width() * 0.018f
    val iconTop = topRect.centerY() - iconSz / 2f
    Icon3DRenderer.draw3DIcon(
      canvas = canvas,
      rect = RectF(iconLeft, iconTop, iconLeft + iconSz, iconTop + iconSz),
      style = config.icon3DStyle,
      primaryColor = pillCol,
      accentColor = goldCol,
      glowColor = glowCol,
    )

    val weekLetterCol = config.weekLetterColorHex.toInt()
    val weekNumberCol = config.weekNumberColorHex.toInt()
    val weekLetterScale = config.weekLetterScale.coerceIn(0.65f, 1.80f)
    val weekNumberScale = config.weekNumberScale.coerceIn(0.65f, 1.80f)

    val ribbonScale = config.textScale.coerceIn(0.75f, 2.00f).let { 0.85f + (it - 0.85f) * 0.24f }.coerceIn(0.75f, 1.18f)
    val monthStr = "${anchorDate.monthShortUpper(config.language)} "
    val yearStr = "${anchorDate.year}"
    val monthBasePx = (ribbonH * (if (config.language == AppLanguage.HINDI) 0.30f else 0.34f)).coerceIn(11f, 38f)
    val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (monthBasePx * ribbonScale * weekLetterScale).coerceIn(9.5f, ribbonH * 0.62f)
    }
    val yearPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (monthBasePx * ribbonScale * weekNumberScale).coerceIn(9.5f, ribbonH * 0.62f)
    }
    val monthX = iconLeft + iconSz + 6f * uiScale
    val monthY = topRect.centerY() + maxOf(monthPaint.textSize, yearPaint.textSize) * 0.34f
    draw3DText(canvas, monthStr, monthX, monthY, monthPaint, weekLetterCol, config.text3DDepth)
    val monthW = monthPaint.measureText(monthStr)
    draw3DText(canvas, yearStr, monthX + monthW, monthY, yearPaint, weekNumberCol, config.text3DDepth)

    val stripStartX = topRect.left + topRect.width() * 0.305f
    val stripEndX = topRect.right - topRect.width() * 0.052f
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = 0x88FFFFFF.toInt()
      strokeWidth = 1.3f * uiScale
    }
    canvas.drawLine(stripStartX - 4f * uiScale, topRect.top + ribbonH * 0.18f, stripStartX - 4f * uiScale, topRect.bottom - ribbonH * 0.18f, p)

    val dayCount = 7
    val colW = (stripEndX - stripStartX) / dayCount
    val dowBasePx = (ribbonH * (if (config.language == AppLanguage.HINDI) 0.19f else 0.22f)).coerceIn(7.5f, 22f)
    val numBasePx = (ribbonH * 0.32f).coerceIn(11f, 34f)

    val dowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (dowBasePx * ribbonScale * weekLetterScale).coerceIn(6.5f, ribbonH * 0.34f)
      textAlign = Paint.Align.CENTER
    }
    val numPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (numBasePx * ribbonScale * weekNumberScale).coerceIn(9.5f, ribbonH * 0.50f)
      textAlign = Paint.Align.CENTER
    }

    for (i in 0 until dayCount) {
      val date = anchorDate.plusDays(i - 2)
      val cellLeft = stripStartX + i * colW
      val cellCx = cellLeft + colW / 2f
      val isActive = (i == 2)
      val hasEvent = FestivalRepository.hasFestivalOrMajorTithi(date)

      if (isActive) {
        val cellPadX = 2.5f * uiScale
        val cellPadY = 3.0f * uiScale
        val pillRect = RectF(cellLeft + cellPadX, topRect.top + cellPadY, cellLeft + colW - cellPadX, topRect.bottom - cellPadY)
        val pillR = (ribbonH * 0.16f).coerceIn(8f, 18f)
        val baseTintCol = config.themeColor.baseTintHex.toInt()
        // 1. 3D drop shadow & soft outer aura
        p.color = 0x99000510.toInt()
        canvas.drawRoundRect(
          RectF(pillRect.left + 0.5f * uiScale, pillRect.top + 2.5f * uiScale, pillRect.right + 0.5f * uiScale, pillRect.bottom + 2.5f * uiScale),
          pillR, pillR, p,
        )
        p.color = withAlpha(glowCol, 115)
        canvas.drawRoundRect(
          RectF(pillRect.left - 1.5f * uiScale, pillRect.top - 1.5f * uiScale, pillRect.right + 1.5f * uiScale, pillRect.bottom + 1.5f * uiScale),
          pillR + 1.5f * uiScale, pillR + 1.5f * uiScale, p,
        )
        // 2. Translucent 3D glass body gradient
        p.shader = LinearGradient(
          pillRect.left, pillRect.top, pillRect.left, pillRect.bottom,
          intArrayOf(
            withAlpha(glowCol, 220),
            withAlpha(pillCol, 200),
            withAlpha(baseTintCol, 235),
          ),
          floatArrayOf(0f, 0.50f, 1f),
          Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(pillRect, pillR, pillR, p)
        p.shader = null
        // 3. Curved glossy glass highlight across upper half
        val glossRect = RectF(pillRect.left + 1.5f * uiScale, pillRect.top + 1.2f * uiScale, pillRect.right - 1.5f * uiScale, pillRect.top + pillRect.height() * 0.48f)
        p.shader = LinearGradient(
          glossRect.left, glossRect.top, glossRect.left, glossRect.bottom,
          intArrayOf(0x88FFFFFF.toInt(), 0x10FFFFFF),
          null,
          Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(glossRect, (pillR * 0.78f).coerceAtLeast(6f), (pillR * 0.78f).coerceAtLeast(6f), p)
        p.shader = null
        // 4. Crisp 3D beveled glass border
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.6f * uiScale
        p.shader = LinearGradient(
          pillRect.left, pillRect.top, pillRect.right, pillRect.bottom,
          intArrayOf(0xF2FFFFFF.toInt(), withAlpha(glowCol, 235), 0x88FFFFFF.toInt()),
          null,
          Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(pillRect, pillR, pillR, p)
        p.shader = null
        p.style = Paint.Style.FILL
      } else if (i > 0 && i != 3) {
        p.color = 0x44FFFFFF
        p.strokeWidth = 1.0f * uiScale
        canvas.drawLine(cellLeft, topRect.top + ribbonH * 0.22f, cellLeft, topRect.bottom - ribbonH * 0.22f, p)
      }

      draw3DText(
        canvas,
        date.dayOfWeekTwoLetter(config.language),
        cellCx,
        topRect.centerY() - ribbonH * 0.08f,
        dowPaint,
        if (isActive) weekLetterCol else withAlpha(weekLetterCol, 224),
        config.text3DDepth * 0.7f,
      )
      draw3DText(
        canvas,
        date.day.toString(),
        cellCx,
        topRect.centerY() + ribbonH * 0.25f,
        numPaint,
        weekNumberCol,
        config.text3DDepth,
      )

      if (hasEvent) {
        p.color = goldCol
        val dotR = if (isActive) (ribbonH * 0.052f).coerceIn(2.6f, 5.2f) else (ribbonH * 0.038f).coerceIn(1.8f, 3.8f)
        canvas.drawCircle(cellCx, topRect.bottom - ribbonH * 0.13f, dotR, p)
      }
    }

    val chevPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      textSize = (ribbonH * 0.38f).coerceIn(14f, 38f)
      textAlign = Paint.Align.CENTER
    }
    draw3DText(canvas, "»", topRect.right - topRect.width() * 0.025f, topRect.centerY() + chevPaint.textSize * 0.30f, chevPaint, primaryCol, config.text3DDepth)
  }

  private fun categoryAccentColor(
    category: EventCategory,
    defaultAccent: Int,
    glowColor: Int,
  ): Int = when (category) {
    EventCategory.HINDU_FESTIVAL -> defaultAccent
    EventCategory.TITHI -> glowColor
    EventCategory.INDIAN_HOLIDAY -> 0xFF4ADE80.toInt()
    EventCategory.JAYANTI -> 0xFFFF9F1C.toInt()
    EventCategory.DIVAS -> 0xFFC084FC.toInt()
  }

  private fun drawStableCurrentFestivalCard(
    canvas: Canvas,
    curRect: RectF,
    item: FlashingItem,
    config: WidgetConfig,
  ) {
    val curDateCol = config.currentFestDateColorHex.toInt()
    val glowCol = config.themeColor.glowHex.toInt()
    val curBorderCol = if (item.id.startsWith("cur_none_")) {
      0xFF94A3B8.toInt()
    } else {
      categoryAccentColor(item.category, curDateCol, glowCol)
    }

    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val curCorner = (curRect.height() * 0.22f).coerceIn(8f, 22f)
    p.color = 0x8C030508.toInt()
    canvas.drawRoundRect(curRect, curCorner, curCorner, p)
    p.style = Paint.Style.STROKE
    p.strokeWidth = (curRect.height() * 0.028f).coerceIn(1.2f, 2.8f)
    p.color = withAlpha(curBorderCol, 185)
    canvas.drawRoundRect(curRect, curCorner, curCorner, p)
    p.style = Paint.Style.FILL
  }

  /**
   * Renders one slide for the top Current display, showing Name and Date cleanly.
   */
  fun renderCurrentSlideBitmap(
    context: Context,
    item: FlashingItem,
    config: WidgetConfig,
    widthPx: Int = 280,
    heightPx: Int = 48,
  ): Bitmap {
    val safeW = widthPx.coerceIn(140, 680)
    val safeH = heightPx.coerceIn(28, 160)
    val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val scriptTypeface = getDisplayTypeface(context, config.fontStyle, config.language)
    val geoTypeface = getGeometricTypeface(context, config.fontStyle, config.language)
    val scale = config.textScale.coerceIn(0.75f, 2.00f)
    val titleScale = (0.85f + (scale - 0.85f) * 0.52f).coerceIn(0.75f, 1.50f)
    val dateScale = (0.85f + (scale - 0.85f) * 0.42f).coerceIn(0.75f, 1.38f)
    val tfStyle = if (config.boldTextEnabled) Typeface.BOLD else Typeface.NORMAL
    val curNameScale = (titleScale * config.currentFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.95f)
    val curDateScale = (dateScale * config.currentFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.90f)
    val curNameCol = config.currentFestNameColorHex.toInt()
    val curDateCol = config.currentFestDateColorHex.toInt()

    val hF = safeH.toFloat()
    val wF = safeW.toFloat()
    val edgePad = (wF * 0.028f).coerceIn(7f, 16f)

    val curDateStr = item.dateBadge.uppercase()
    val curDateSize = (hF * 0.34f * curDateScale).coerceIn(9.5f, hF * 0.62f)
    val curDatePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = curDateSize
    }
    val maxDateW = wF * 0.34f
    val clippedDate = TextUtils.ellipsize(curDateStr, curDatePaint, maxDateW, TextUtils.TruncateAt.END).toString()
    val curDateW = curDatePaint.measureText(clippedDate)
    val curDateX = wF - curDateW - edgePad
    draw3DText(canvas, clippedDate, curDateX, hF * 0.50f + curDateSize * 0.34f, curDatePaint, curDateCol, config.text3DDepth * 0.85f)

    val curNameSize = (hF * 0.38f * curNameScale).coerceIn(10f, hF * 0.68f)
    val curTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(scriptTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = curNameSize
    }
    val maxCurNameW = (curDateX - edgePad * 2f).coerceAtLeast(60f)
    val clippedCur = TextUtils.ellipsize(item.title, curTitlePaint, maxCurNameW, TextUtils.TruncateAt.END).toString()
    draw3DText(canvas, clippedCur, edgePad, hF * 0.50f + curNameSize * 0.32f, curTitlePaint, curNameCol, config.text3DDepth * 0.85f)

    return bmp
  }

  /**
   * Renders one slide for the Upcoming (`festival_flipper`) ViewFlipper.
   */
  fun renderFlashSlideBitmap(
    context: Context,
    item: FlashingItem,
    anchorDate: AppDate,
    config: WidgetConfig,
    widthPx: Int = 312,
    heightPx: Int = if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) 108 else 140,
    @Suppress("UNUSED_PARAMETER") slideIndex: Int = 0,
  ): Bitmap {
    val safeW = widthPx.coerceIn(150, 680)
    val safeH = heightPx.coerceIn(56, 380)
    val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val scriptTypeface = getDisplayTypeface(context, config.fontStyle, config.language)
    val geoTypeface = getGeometricTypeface(context, config.fontStyle, config.language)
    val scale = config.textScale.coerceIn(0.75f, 2.00f)
    val titleScale = (0.85f + (scale - 0.85f) * 0.52f).coerceIn(0.75f, 1.50f)
    val dateScale = (0.85f + (scale - 0.85f) * 0.42f).coerceIn(0.75f, 1.38f)
    val tfStyle = if (config.boldTextEnabled) Typeface.BOLD else Typeface.NORMAL
    val upNameScale = (titleScale * config.upcomingFestNameScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.95f)
    val upDateScale = (dateScale * config.upcomingFestDateScale.coerceIn(0.65f, 2.00f)).coerceIn(0.60f, 1.90f)

    val upNameCol = config.upcomingFestNameColorHex.toInt()
    val upDateCol = config.upcomingFestDateColorHex.toInt()
    val glowCol = config.themeColor.glowHex.toInt()
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val hF = safeH.toFloat()
    val wF = safeW.toFloat()

    if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) {
      drawCompactSlideContent(
        canvas = canvas,
        wF = wF,
        hF = hF,
        item = item,
        config = config,
        scriptTypeface = scriptTypeface,
        geoTypeface = geoTypeface,
        tfStyle = tfStyle,
        upNameScale = upNameScale,
        upDateScale = upDateScale,
        upNameCol = upNameCol,
        upDateCol = upDateCol,
      )
      return bmp
    }

    // 1. UPCOMING DATE BADGE + CATEGORY (6% .. 42% height of lower flipper zone)
    val badgeAccent = categoryAccentColor(item.category, upDateCol, glowCol)
    val upRowTop = hF * 0.06f
    val upRowBottom = hF * 0.42f
    val upRowH = upRowBottom - upRowTop

    val upDateStr = item.dateBadge.uppercase()
    val upDateSize = (upRowH * 0.52f * upDateScale).coerceIn(10f, upRowH * 0.80f)
    val upDatePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = upDateSize
    }
    val upBoxW = (upDatePaint.measureText(upDateStr) + wF * 0.06f).coerceAtMost(wF * 0.72f)
    val upDateBox = RectF(wF * 0.014f, upRowTop, wF * 0.014f + upBoxW, upRowBottom)
    val boxRadius = (upRowH * 0.22f).coerceIn(7f, 18f)
    p.color = withAlpha(upDateCol, 48)
    canvas.drawRoundRect(upDateBox, boxRadius, boxRadius, p)
    p.style = Paint.Style.STROKE
    p.strokeWidth = (upRowH * 0.036f).coerceIn(1.2f, 2.8f)
    p.color = withAlpha(upDateCol, 220)
    canvas.drawRoundRect(upDateBox, boxRadius, boxRadius, p)
    p.style = Paint.Style.FILL

    val clippedUpDate = TextUtils.ellipsize(upDateStr, upDatePaint, upDateBox.width() - wF * 0.036f, TextUtils.TruncateAt.END).toString()
    draw3DText(canvas, clippedUpDate, upDateBox.left + wF * 0.025f, upDateBox.centerY() + upDateSize * 0.34f, upDatePaint, upDateCol, config.text3DDepth * 0.8f)

    val catTp = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = (upRowH * 0.36f * dateScale).coerceIn(9f, upRowH * 0.52f)
      color = withAlpha(badgeAccent, 232)
    }
    val catAvailW = (wF - upDateBox.right - wF * 0.03f).coerceAtLeast(30f)
    val clippedCat = TextUtils.ellipsize(AppLocalization.categoryBadge(item.category, config.language), catTp, catAvailW, TextUtils.TruncateAt.END).toString()
    canvas.drawText(clippedCat, upDateBox.right + wF * 0.022f, upDateBox.centerY() + catTp.textSize * 0.35f, catTp)

    // 2. HUGE Upcoming Festival / Holiday Name (46% .. 96% height of lower flipper zone)
    val titleTop = hF * 0.46f
    val titleBottom = hF * 0.96f
    val titleBandH = titleBottom - titleTop
    val baseTitleFactor = if (item.title.length > 15 || config.language == AppLanguage.HINDI) 0.48f else 0.58f
    val targetTitleSize = (titleBandH * baseTitleFactor * upNameScale).coerceIn(14f, titleBandH * 0.88f)
    val titleTp = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(scriptTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = targetTitleSize
    }
    val clippedTitle = TextUtils.ellipsize(item.title, titleTp, wF - wF * 0.04f, TextUtils.TruncateAt.END).toString()
    val titleBaseline = (titleTop + titleBottom) / 2f + targetTitleSize * 0.33f
    draw3DText(canvas, clippedTitle, wF * 0.018f, titleBaseline, titleTp, upNameCol, config.text3DDepth)

    return bmp
  }

  private fun drawCompactSlideContent(
    canvas: Canvas,
    wF: Float,
    hF: Float,
    item: FlashingItem,
    config: WidgetConfig,
    scriptTypeface: Typeface,
    geoTypeface: Typeface,
    tfStyle: Int,
    upNameScale: Float,
    upDateScale: Float,
    upNameCol: Int,
    upDateCol: Int,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val upDateSize = (hF * 0.34f * upDateScale).coerceIn(9.5f, hF * 0.58f)
    val upDatePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(geoTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = upDateSize
    }
    val upDateStr = item.dateBadge.uppercase()
    val upBoxW = (upDatePaint.measureText(upDateStr) + wF * 0.055f).coerceAtMost(wF * 0.42f)
    val upDateBox = RectF(wF * 0.012f, hF * 0.14f, wF * 0.012f + upBoxW, hF * 0.86f)
    val boxRadius = (hF * 0.16f).coerceIn(7f, 16f)
    p.color = withAlpha(upDateCol, 50)
    canvas.drawRoundRect(upDateBox, boxRadius, boxRadius, p)
    p.style = Paint.Style.STROKE
    p.strokeWidth = (hF * 0.022f).coerceIn(1.2f, 2.4f)
    p.color = withAlpha(upDateCol, 220)
    canvas.drawRoundRect(upDateBox, boxRadius, boxRadius, p)
    p.style = Paint.Style.FILL
    draw3DText(
      canvas,
      TextUtils.ellipsize(upDateStr, upDatePaint, upDateBox.width() - wF * 0.025f, TextUtils.TruncateAt.END).toString(),
      upDateBox.left + wF * 0.02f,
      upDateBox.centerY() + upDateSize * 0.34f,
      upDatePaint,
      upDateCol,
      config.text3DDepth * 0.75f,
    )

    val upTitleSize = (hF * 0.44f * upNameScale).coerceIn(11f, hF * 0.76f)
    val upTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
      typeface = Typeface.create(scriptTypeface, tfStyle)
      isFakeBoldText = config.boldTextEnabled
      textSize = upTitleSize
    }
    val clippedUpTitle = TextUtils.ellipsize(
      item.title,
      upTitlePaint,
      (wF - upDateBox.right - wF * 0.045f).coerceAtLeast(52f),
      TextUtils.TruncateAt.END,
    ).toString()
    draw3DText(canvas, clippedUpTitle, upDateBox.right + wF * 0.025f, hF * 0.5f + upTitleSize * 0.32f, upTitlePaint, upNameCol, config.text3DDepth)
  }

  private fun draw3DText(
    canvas: Canvas,
    text: String,
    x: Float,
    y: Float,
    paint: Paint,
    fillColor: Int,
    depthFraction: Float,
  ) {
    val layers = (depthFraction * 4f).toInt().coerceIn(0, 4)
    if (layers > 0) {
      val depthUnit = (paint.textSize / 20f).coerceIn(0.70f, 1.85f)
      paint.color = 0xAA020918.toInt()
      for (step in layers downTo 1) {
        canvas.drawText(text, x + step * 0.9f * depthUnit, y + step * 1.1f * depthUnit, paint)
      }
    }
    paint.color = fillColor
    canvas.drawText(text, x, y, paint)
  }

  private fun drawFlare(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = RadialGradient(
      cx, cy, radius,
      intArrayOf(withAlpha(color, alpha), 0x00000000),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy, radius, p)
  }

  private fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
