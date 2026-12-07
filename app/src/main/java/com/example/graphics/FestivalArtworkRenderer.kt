package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.FestivalArtworkType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object FestivalArtworkRenderer {

  fun drawFestivalArt(
    canvas: Canvas,
    bounds: RectF,
    artworkType: FestivalArtworkType,
    glowIntensity: Float = 0.9f,
    animPhase: Float = 0f,
  ) {
    if (bounds.width() <= 4f || bounds.height() <= 4f) return
    val saveCount = canvas.save()
    canvas.clipRect(bounds)

    val cx = bounds.centerX()
    val cy = bounds.centerY()
    val unit = min(bounds.width(), bounds.height())

    draw3DArtStageBackdrop(canvas, bounds, unit, glowIntensity)

    when (artworkType) {
      FestivalArtworkType.DIYA_LOTUS -> drawDiyaLotus(canvas, bounds, cx, cy, unit, glowIntensity, animPhase)
      FestivalArtworkType.HOLI_GULAL -> drawHoliGulal(canvas, bounds, cx, cy, unit, glowIntensity, animPhase)
      FestivalArtworkType.SHIV_TRISHUL -> drawShivTrishul(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.FLUTE_PEACOCK -> drawFlutePeacock(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.KITE_SUN -> drawKiteSun(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.KALASH_NAVRATRI -> drawKalashNavratri(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.GANESHA_MODAK -> drawGaneshaModak(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.RAKHI_THREAD -> drawRakhiThread(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.BOW_DUSSEHRA -> drawBowDussehra(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.TRICOLOR_CHAKRA -> drawTricolorChakra(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.MOON_VRAT -> drawMoonVrat(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.TULSI_EKADASHI -> drawTulsiEkadashi(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.SUN_CHHATH -> drawSunChhath(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.LAMP_GURPURAB -> drawLampGurpurab(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.STAR_CHRISTMAS -> drawStarChristmas(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.LOTUS_VASANT -> drawLotusVasant(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.JAYANTI_GARLAND -> drawJayantiGarland(canvas, bounds, cx, cy, unit, glowIntensity)
      FestivalArtworkType.DIVAS_TORCH -> drawDivasTorch(canvas, bounds, cx, cy, unit, glowIntensity)
    }

    draw3DGlassCrystalOverlay(canvas, bounds, unit, glowIntensity)

    canvas.restoreToCount(saveCount)
  }

  private fun draw3DArtStageBackdrop(
    canvas: Canvas,
    bounds: RectF,
    unit: Float,
    glowIntensity: Float,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val pad = (unit * 0.045f).coerceIn(2f, 5f)
    val extrude = (unit * 0.045f).coerceIn(2f, 5f)
    val frame = RectF(bounds.left + pad, bounds.top + pad, bounds.right - pad, bounds.bottom - pad - extrude * 0.55f)
    val corner = (unit * 0.19f).coerceIn(9f, 20f)

    // 1. 3D ambient drop shadow beneath the glossy tile
    p.color = 0xAA010308.toInt()
    canvas.drawRoundRect(
      RectF(frame.left + 1f, frame.top + extrude * 0.9f, frame.right + 1f, frame.bottom + extrude),
      corner,
      corner,
      p,
    )

    // 2. Extruded 3D bottom bezel thickness
    p.shader = LinearGradient(
      frame.left, frame.bottom - 2f, frame.right, frame.bottom + extrude * 0.7f,
      intArrayOf(0xCC0D182C.toInt(), 0xEE1F2F4C.toInt(), 0xCC09101E.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(
      RectF(frame.left, frame.top + extrude * 0.45f, frame.right, frame.bottom + extrude * 0.65f),
      corner,
      corner,
      p,
    )
    p.shader = null

    // 3. 3D glossy obsidian/sapphire glass chamber body
    p.shader = LinearGradient(
      frame.left, frame.top, frame.right, frame.bottom,
      intArrayOf(0xB8111F38.toInt(), 0x99060B16.toInt(), 0xC803060D.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(frame, corner, corner, p)
    p.shader = null

    // 4. Center 3D volumetric radial studio glow behind the artwork
    p.shader = RadialGradient(
      frame.centerX(),
      frame.centerY() - frame.height() * 0.06f,
      unit * 0.52f,
      intArrayOf(
        withAlpha(0xFF38BDF8.toInt(), (72 * glowIntensity.coerceAtLeast(0.5f)).toInt().coerceIn(25, 110)),
        withAlpha(0xFFFFD43B.toInt(), (36 * glowIntensity.coerceAtLeast(0.5f)).toInt().coerceIn(12, 65)),
        0x00000000,
      ),
      floatArrayOf(0f, 0.52f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(frame, corner, corner, p)
    p.shader = null

    // 5. 3D pedestal shadow ellipse under centerpiece
    p.shader = RadialGradient(
      frame.centerX(),
      frame.bottom - frame.height() * 0.13f,
      unit * 0.44f,
      intArrayOf(0xCC000000.toInt(), 0x44000000, 0x00000000),
      floatArrayOf(0f, 0.55f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawOval(
      RectF(
        frame.centerX() - unit * 0.40f,
        frame.bottom - frame.height() * 0.24f,
        frame.centerX() + unit * 0.40f,
        frame.bottom - frame.height() * 0.05f,
      ),
      p,
    )
    p.shader = null

    // 6. Reflective 3D glass floor rim glow
    p.shader = LinearGradient(
      frame.left + unit * 0.12f, frame.bottom - frame.height() * 0.16f,
      frame.right - unit * 0.12f, frame.bottom - frame.height() * 0.10f,
      intArrayOf(0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawOval(
      RectF(
        frame.centerX() - unit * 0.34f,
        frame.bottom - frame.height() * 0.16f,
        frame.centerX() + unit * 0.34f,
        frame.bottom - frame.height() * 0.115f,
      ),
      p,
    )
    p.shader = null
  }

  private fun draw3DGlassCrystalOverlay(
    canvas: Canvas,
    bounds: RectF,
    unit: Float,
    glowIntensity: Float,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val pad = (unit * 0.045f).coerceIn(2f, 5f)
    val extrude = (unit * 0.045f).coerceIn(2f, 5f)
    val frame = RectF(bounds.left + pad, bounds.top + pad, bounds.right - pad, bounds.bottom - pad - extrude * 0.55f)
    val corner = (unit * 0.19f).coerceIn(9f, 20f)

    // 1. Curved 3D glossy dome reflection across upper glass face
    val save = canvas.save()
    canvas.clipPath(Path().apply { addRoundRect(frame, corner, corner, Path.Direction.CW) })
    val glossPath = Path().apply {
      moveTo(frame.left, frame.top)
      lineTo(frame.right, frame.top)
      lineTo(frame.right, frame.top + frame.height() * 0.30f)
      quadTo(
        frame.centerX(),
        frame.top + frame.height() * 0.52f,
        frame.left,
        frame.top + frame.height() * 0.38f,
      )
      close()
    }
    p.shader = LinearGradient(
      frame.left, frame.top, frame.left + frame.width() * 0.25f, frame.top + frame.height() * 0.48f,
      intArrayOf(0x70FFFFFF, 0x26FFFFFF, 0x04FFFFFF),
      floatArrayOf(0f, 0.55f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(glossPath, p)
    p.shader = null

    // 2. Crisp diagonal top-left specular gleam
    p.shader = LinearGradient(
      frame.left, frame.top, frame.left + frame.width() * 0.55f, frame.top + frame.height() * 0.42f,
      intArrayOf(0x52FFFFFF, 0x14FFFFFF, 0x00FFFFFF),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawOval(
      RectF(frame.left - frame.width() * 0.18f, frame.top - frame.height() * 0.22f, frame.left + frame.width() * 0.82f, frame.top + frame.height() * 0.46f),
      p,
    )
    p.shader = null

    // 3. Lower-right subtle crystal rim caustic reflection
    p.shader = RadialGradient(
      frame.right - frame.width() * 0.18f,
      frame.bottom - frame.height() * 0.16f,
      unit * 0.32f,
      intArrayOf(0x38FFFFFF, 0x00FFFFFF),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(frame.right - frame.width() * 0.18f, frame.bottom - frame.height() * 0.16f, unit * 0.32f, p)
    p.shader = null
    canvas.restoreToCount(save)

    // 4. Outer 3D beveled glass border + inner bright specular hairline
    p.style = Paint.Style.STROKE
    p.strokeWidth = (unit * 0.025f).coerceIn(1.4f, 2.8f)
    p.shader = LinearGradient(
      frame.left, frame.top, frame.right, frame.bottom,
      intArrayOf(
        withAlpha(0xFFFFFFFF.toInt(), (220 * glowIntensity.coerceAtLeast(0.55f)).toInt().coerceIn(110, 245)),
        0x44FFFFFF,
        withAlpha(0xFFFFD43B.toInt(), (165 * glowIntensity.coerceAtLeast(0.55f)).toInt().coerceIn(65, 210)),
      ),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(frame, corner, corner, p)
    p.shader = null

    p.strokeWidth = 1.0f
    p.color = 0x55FFFFFF
    val innerInset = 2.0f
    canvas.drawRoundRect(
      RectF(frame.left + innerInset, frame.top + innerInset, frame.right - innerInset, frame.bottom - innerInset),
      (corner - innerInset).coerceAtLeast(6f),
      (corner - innerInset).coerceAtLeast(6f),
      p,
    )
    p.style = Paint.Style.FILL
  }

  private fun drawAmbientBokeh(
    canvas: Canvas,
    bounds: RectF,
    primaryGlow: Int,
    secondaryGlow: Int,
    glowIntensity: Float,
  ) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val cx = bounds.centerX()
    val cy = bounds.centerY()
    val r = bounds.width().coerceAtLeast(bounds.height()) * 0.62f

    paint.shader = RadialGradient(
      cx,
      cy,
      r,
      intArrayOf(
        withAlpha(primaryGlow, (175 * glowIntensity).toInt().coerceIn(0, 255)),
        withAlpha(secondaryGlow, (85 * glowIntensity).toInt().coerceIn(0, 255)),
        0x00000000,
      ),
      floatArrayOf(0f, 0.52f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRect(bounds, paint)
    paint.shader = null

    val spots = floatArrayOf(
      0.16f, 0.22f, 0.08f,
      0.34f, 0.14f, 0.06f,
      0.72f, 0.19f, 0.09f,
      0.86f, 0.36f, 0.055f,
      0.58f, 0.28f, 0.05f,
      0.22f, 0.45f, 0.045f,
    )
    val unit = min(bounds.width(), bounds.height())
    for (i in spots.indices step 3) {
      val sx = bounds.left + bounds.width() * spots[i]
      val sy = bounds.top + bounds.height() * spots[i + 1]
      val sr = unit * spots[i + 2]
      paint.color = withAlpha(if (i % 2 == 0) primaryGlow else secondaryGlow, (72 * glowIntensity).toInt().coerceIn(20, 140))
      canvas.drawCircle(sx, sy, sr, paint)
    }
  }

  private fun drawDiyaLotus(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
    animPhase: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFFB703.toInt(), 0xFFFF5400.toInt(), glowIntensity * 0.85f)

    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val diyaCx = bounds.left + bounds.width() * 0.52f
    val diyaCy = bounds.top + bounds.height() * 0.67f
    val flameSway = sin(animPhase * 2f * PI.toFloat()) * unit * 0.015f

    // Deep subtle contrast shadow behind diya so foreground petals & flame stay razor-sharp
    p.shader = RadialGradient(
      diyaCx,
      diyaCy - unit * 0.04f,
      unit * 0.50f,
      intArrayOf(0xAA160802.toInt(), 0x44160802.toInt(), 0x00000000),
      floatArrayOf(0f, 0.55f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(diyaCx, diyaCy - unit * 0.04f, unit * 0.50f, p)
    p.shader = null

    // Crisp warm flame halo
    p.shader = RadialGradient(
      diyaCx,
      diyaCy - unit * 0.25f,
      unit * 0.42f,
      intArrayOf(0xE6FFF8D6.toInt(), 0x88FFB703.toInt(), 0x00FF5400),
      floatArrayOf(0f, 0.38f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(diyaCx, diyaCy - unit * 0.25f, unit * 0.42f, p)
    p.shader = null

    // Outer flame teardrop
    val flamePath = Path().apply {
      moveTo(diyaCx, diyaCy - unit * 0.05f)
      cubicTo(
        diyaCx - unit * 0.11f, diyaCy - unit * 0.16f,
        diyaCx - unit * 0.06f, diyaCy - unit * 0.34f,
        diyaCx + flameSway, diyaCy - unit * 0.52f,
      )
      cubicTo(
        diyaCx + unit * 0.07f, diyaCy - unit * 0.34f,
        diyaCx + unit * 0.11f, diyaCy - unit * 0.16f,
        diyaCx, diyaCy - unit * 0.05f,
      )
      close()
    }
    p.shader = LinearGradient(
      diyaCx, diyaCy - unit * 0.52f,
      diyaCx, diyaCy - unit * 0.05f,
      intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFEA70.toInt(), 0xFFFF6D00.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(flamePath, p)
    p.shader = null

    // Inner white-hot flame core
    val corePath = Path().apply {
      moveTo(diyaCx, diyaCy - unit * 0.07f)
      cubicTo(
        diyaCx - unit * 0.05f, diyaCy - unit * 0.15f,
        diyaCx - unit * 0.03f, diyaCy - unit * 0.26f,
        diyaCx + flameSway * 0.5f, diyaCy - unit * 0.38f,
      )
      cubicTo(
        diyaCx + unit * 0.03f, diyaCy - unit * 0.26f,
        diyaCx + unit * 0.05f, diyaCy - unit * 0.15f,
        diyaCx, diyaCy - unit * 0.07f,
      )
      close()
    }
    p.color = 0xFFFFFFFF.toInt()
    canvas.drawPath(corePath, p)

    // Brass / Terracotta ornate Diya bowl with crisp rim highlight
    val bowlW = unit * 0.58f
    val bowlH = unit * 0.26f
    val bowlPath = Path().apply {
      moveTo(diyaCx - bowlW * 0.5f, diyaCy - unit * 0.02f)
      cubicTo(
        diyaCx - bowlW * 0.45f, diyaCy + bowlH,
        diyaCx + bowlW * 0.45f, diyaCy + bowlH,
        diyaCx + bowlW * 0.5f, diyaCy - unit * 0.02f,
      )
      close()
    }
    p.shader = LinearGradient(
      diyaCx - bowlW * 0.5f, diyaCy,
      diyaCx + bowlW * 0.5f, diyaCy + bowlH,
      intArrayOf(0xFF7A1C05.toInt(), 0xFFE86A17.toInt(), 0xFFFFC300.toInt(), 0xFF5E1202.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(bowlPath, p)
    p.shader = null

    // Crisp gold bowl outline
    p.style = Paint.Style.STROKE
    p.strokeWidth = (unit * 0.015f).coerceAtLeast(1.5f)
    p.color = 0xCCFFD166.toInt()
    canvas.drawPath(bowlPath, p)
    p.style = Paint.Style.FILL

    // Glowing oil rim
    val rimRect = RectF(
      diyaCx - bowlW * 0.48f,
      diyaCy - unit * 0.08f,
      diyaCx + bowlW * 0.48f,
      diyaCy + unit * 0.05f,
    )
    p.shader = LinearGradient(
      rimRect.left, rimRect.top, rimRect.right, rimRect.bottom,
      intArrayOf(0xFFFFD166.toInt(), 0xFFFF9F1C.toInt(), 0xFFFFEA70.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawOval(rimRect, p)
    p.shader = null

    // Gold pedestal base
    p.color = 0xFFD97706.toInt()
    canvas.drawRoundRect(
      RectF(diyaCx - bowlW * 0.22f, diyaCy + bowlH * 0.72f, diyaCx + bowlW * 0.22f, diyaCy + bowlH * 0.96f),
      unit * 0.04f,
      unit * 0.04f,
      p,
    )

    // Pink Lotus on bottom-left (sharp petal definition)
    drawLotusFlower(
      canvas,
      bounds.left + bounds.width() * 0.21f,
      bounds.top + bounds.height() * 0.76f,
      unit * 0.23f,
      0xFFE11D74.toInt(),
      0xFFFFCCE5.toInt(),
    )

    // Golden Marigold flowers flanking the diya
    drawMarigoldFlower(canvas, bounds.left + bounds.width() * 0.14f, bounds.top + bounds.height() * 0.54f, unit * 0.135f, 0xFFFF6B00.toInt(), 0xFFFFD166.toInt())
    drawMarigoldFlower(canvas, bounds.left + bounds.width() * 0.34f, bounds.top + bounds.height() * 0.85f, unit * 0.125f, 0xFFFF9E00.toInt(), 0xFFFFEA70.toInt())
    drawMarigoldFlower(canvas, bounds.left + bounds.width() * 0.77f, bounds.top + bounds.height() * 0.80f, unit * 0.145f, 0xFFFF7B00.toInt(), 0xFFFFD60A.toInt())
  }

  private fun drawLotusFlower(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    size: Float,
    deepColor: Int,
    tipColor: Int,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val angles = floatArrayOf(-54f, -28f, 0f, 28f, 54f)
    for (idx in angles.indices) {
      val save = canvas.save()
      canvas.rotate(angles[idx], cx, cy + size * 0.2f)
      val path = Path().apply {
        moveTo(cx, cy + size * 0.25f)
        cubicTo(cx - size * 0.36f, cy - size * 0.1f, cx - size * 0.24f, cy - size * 0.72f, cx, cy - size * 0.95f)
        cubicTo(cx + size * 0.24f, cy - size * 0.72f, cx + size * 0.36f, cy - size * 0.1f, cx, cy + size * 0.25f)
        close()
      }
      p.shader = LinearGradient(cx, cy - size, cx, cy + size * 0.25f, tipColor, deepColor, Shader.TileMode.CLAMP)
      canvas.drawPath(path, p)
      canvas.restoreToCount(save)
    }
    p.shader = null
    p.color = 0xFFFFD60A.toInt()
    canvas.drawCircle(cx, cy - size * 0.12f, size * 0.14f, p)
  }

  private fun drawMarigoldFlower(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    outerColor: Int,
    innerColor: Int,
  ) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = outerColor
    val petals = 10
    for (i in 0 until petals) {
      val ang = (i * (360f / petals)) * PI.toFloat() / 180f
      val px = cx + cos(ang) * radius * 0.56f
      val py = cy + sin(ang) * radius * 0.56f
      canvas.drawCircle(px, py, radius * 0.42f, p)
    }
    p.color = innerColor
    for (i in 0 until 7) {
      val ang = (i * (360f / 7f) + 15f) * PI.toFloat() / 180f
      val px = cx + cos(ang) * radius * 0.28f
      val py = cy + sin(ang) * radius * 0.28f
      canvas.drawCircle(px, py, radius * 0.26f, p)
    }
    p.color = 0xFFFFF3B0.toInt()
    canvas.drawCircle(cx, cy, radius * 0.22f, p)
  }

  private fun drawHoliGulal(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
    animPhase: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF2E93.toInt(), 0xFF00E5FF.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val clouds = listOf(
      Triple(0.32f, 0.48f, 0xFFFF1E8E.toInt()),
      Triple(0.62f, 0.36f, 0xFFFFBE0B.toInt()),
      Triple(0.70f, 0.68f, 0xFF00E5FF.toInt()),
      Triple(0.45f, 0.72f, 0xFF8338EC.toInt()),
      Triple(0.24f, 0.74f, 0xFF06D6A0.toInt()),
    )
    clouds.forEachIndexed { idx, (fx, fy, col) ->
      val bx = bounds.left + bounds.width() * fx
      val by = bounds.top + bounds.height() * fy + sin(animPhase * 2f * PI.toFloat() + idx) * unit * 0.02f
      val br = unit * 0.28f
      p.shader = RadialGradient(
        bx, by, br,
        intArrayOf(withAlpha(col, 235), withAlpha(col, 110), 0x00000000),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
      canvas.drawCircle(bx, by, br, p)
    }
    p.shader = null
    // Powder sparkles
    for (i in 0..14) {
      val ang = i * 24f * PI.toFloat() / 180f
      val dist = unit * (0.14f + (i % 4) * 0.08f)
      p.color = if (i % 2 == 0) 0xFFFFE066.toInt() else 0xFFFFFFFF.toInt()
      canvas.drawCircle(cx + cos(ang) * dist, cy + sin(ang) * dist, unit * 0.018f, p)
    }
  }

  private fun drawShivTrishul(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFF38BDF8.toInt(), 0xFFA855F7.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Crescent moon
    p.color = 0xFFE0F2FE.toInt()
    canvas.drawCircle(cx + unit * 0.14f, cy - unit * 0.22f, unit * 0.13f, p)
    p.color = 0xFF091B3A.toInt()
    canvas.drawCircle(cx + unit * 0.19f, cy - unit * 0.25f, unit * 0.11f, p)

    // Golden 3D Trishul
    p.style = Paint.Style.STROKE
    p.strokeCap = Paint.Cap.ROUND
    p.strokeWidth = unit * 0.055f
    p.shader = LinearGradient(cx, cy - unit * 0.4f, cx, cy + unit * 0.42f, 0xFFFFF3B0.toInt(), 0xFFF59E0B.toInt(), Shader.TileMode.CLAMP)
    canvas.drawLine(cx, cy - unit * 0.38f, cx, cy + unit * 0.42f, p)
    val prong = Path().apply {
      moveTo(cx - unit * 0.20f, cy - unit * 0.28f)
      cubicTo(cx - unit * 0.22f, cy - unit * 0.02f, cx + unit * 0.22f, cy - unit * 0.02f, cx + unit * 0.20f, cy - unit * 0.28f)
    }
    canvas.drawPath(prong, p)
    p.shader = null
    p.style = Paint.Style.FILL
    // Damaru center
    p.color = 0xFFEF4444.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.10f, cy + unit * 0.06f, cx + unit * 0.10f, cy + unit * 0.16f), unit * 0.03f, unit * 0.03f, p)
  }

  private fun drawFlutePeacock(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFF10B981.toInt(), 0xFF3B82F6.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Peacock feather eye
    val fx = cx + unit * 0.10f
    val fy = cy - unit * 0.12f
    p.color = 0xFF059669.toInt()
    canvas.drawOval(RectF(fx - unit * 0.18f, fy - unit * 0.26f, fx + unit * 0.18f, fy + unit * 0.26f), p)
    p.color = 0xFF0284C7.toInt()
    canvas.drawOval(RectF(fx - unit * 0.12f, fy - unit * 0.17f, fx + unit * 0.12f, fy + unit * 0.17f), p)
    p.color = 0xFFFFD60A.toInt()
    canvas.drawCircle(fx, fy, unit * 0.075f, p)
    p.color = 0xFF1E1B4B.toInt()
    canvas.drawCircle(fx, fy + unit * 0.01f, unit * 0.045f, p)

    // Golden Bansuri flute
    val save = canvas.save()
    canvas.rotate(-22f, cx, cy + unit * 0.12f)
    p.shader = LinearGradient(cx - unit * 0.35f, cy, cx + unit * 0.35f, cy, 0xFFFFD166.toInt(), 0xFFD97706.toInt(), Shader.TileMode.CLAMP)
    canvas.drawRoundRect(RectF(cx - unit * 0.38f, cy + unit * 0.08f, cx + unit * 0.38f, cy + unit * 0.17f), unit * 0.04f, unit * 0.04f, p)
    p.shader = null
    p.color = 0xFF451A03.toInt()
    for (i in 0..4) {
      canvas.drawCircle(cx - unit * 0.06f + i * unit * 0.08f, cy + unit * 0.125f, unit * 0.016f, p)
    }
    canvas.restoreToCount(save)
  }

  private fun drawKiteSun(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFFB703.toInt(), 0xFF38BDF8.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = 0xFFFFD166.toInt()
    canvas.drawCircle(cx - unit * 0.18f, cy - unit * 0.14f, unit * 0.16f, p)
    // Diamond Kite
    val kcx = cx + unit * 0.15f
    val kcy = cy
    val kite = Path().apply {
      moveTo(kcx, kcy - unit * 0.24f)
      lineTo(kcx + unit * 0.20f, kcy)
      lineTo(kcx, kcy + unit * 0.24f)
      lineTo(kcx - unit * 0.20f, kcy)
      close()
    }
    p.shader = LinearGradient(kcx - unit * 0.2f, kcy - unit * 0.24f, kcx + unit * 0.2f, kcy + unit * 0.24f, 0xFFFF4D6D.toInt(), 0xFFFFBE0B.toInt(), Shader.TileMode.CLAMP)
    canvas.drawPath(kite, p)
    p.shader = null
  }

  private fun drawKalashNavratri(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF5400.toInt(), 0xFFFFD166.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Mango leaves
    p.color = 0xFF16A34A.toInt()
    for (ang in floatArrayOf(-38f, -18f, 0f, 18f, 38f)) {
      val save = canvas.save()
      canvas.rotate(ang, cx, cy - unit * 0.04f)
      canvas.drawOval(RectF(cx - unit * 0.05f, cy - unit * 0.30f, cx + unit * 0.05f, cy - unit * 0.04f), p)
      canvas.restoreToCount(save)
    }
    // Coconut
    p.color = 0xFF78350F.toInt()
    canvas.drawCircle(cx, cy - unit * 0.12f, unit * 0.11f, p)
    // Brass Kalash Pot
    p.shader = LinearGradient(cx - unit * 0.22f, cy, cx + unit * 0.22f, cy + unit * 0.3f, 0xFFFFEA70.toInt(), 0xFFD97706.toInt(), Shader.TileMode.CLAMP)
    canvas.drawOval(RectF(cx - unit * 0.21f, cy - unit * 0.04f, cx + unit * 0.21f, cy + unit * 0.34f), p)
    p.shader = null
    drawMarigoldFlower(canvas, cx - unit * 0.24f, cy + unit * 0.28f, unit * 0.11f, 0xFFFF6B00.toInt(), 0xFFFFD60A.toInt())
    drawMarigoldFlower(canvas, cx + unit * 0.24f, cy + unit * 0.28f, unit * 0.11f, 0xFFFF6B00.toInt(), 0xFFFFD60A.toInt())
  }

  private fun drawGaneshaModak(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF8500.toInt(), 0xFFFFD166.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Golden Modak dome
    val modak = Path().apply {
      moveTo(cx, cy - unit * 0.32f)
      cubicTo(cx + unit * 0.26f, cy - unit * 0.05f, cx + unit * 0.28f, cy + unit * 0.24f, cx, cy + unit * 0.26f)
      cubicTo(cx - unit * 0.28f, cy + unit * 0.24f, cx - unit * 0.26f, cy - unit * 0.05f, cx, cy - unit * 0.32f)
      close()
    }
    p.shader = LinearGradient(cx, cy - unit * 0.32f, cx, cy + unit * 0.26f, 0xFFFFF3B0.toInt(), 0xFFF59E0B.toInt(), Shader.TileMode.CLAMP)
    canvas.drawPath(modak, p)
    p.shader = null
    drawLotusFlower(canvas, cx - unit * 0.24f, cy + unit * 0.26f, unit * 0.14f, 0xFFE11D48.toInt(), 0xFFFDA4AF.toInt())
  }

  private fun drawRakhiThread(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFE11D48.toInt(), 0xFFFFBE0B.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.strokeWidth = unit * 0.05f
    p.color = 0xFFDC2626.toInt()
    canvas.drawLine(bounds.left, cy + unit * 0.05f, bounds.right, cy - unit * 0.05f, p)
    p.color = 0xFFFFD60A.toInt()
    canvas.drawCircle(cx, cy, unit * 0.22f, p)
    p.color = 0xFFE11D48.toInt()
    canvas.drawCircle(cx, cy, unit * 0.14f, p)
    p.color = 0xFFFFFFFF.toInt()
    canvas.drawCircle(cx, cy, unit * 0.06f, p)
  }

  private fun drawBowDussehra(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF7B00.toInt(), 0xFFFFD60A.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = unit * 0.05f
      strokeCap = Paint.Cap.ROUND
      color = 0xFFFFD166.toInt()
    }
    val bow = Path().apply {
      moveTo(cx - unit * 0.10f, cy - unit * 0.34f)
      cubicTo(cx + unit * 0.26f, cy - unit * 0.14f, cx + unit * 0.26f, cy + unit * 0.14f, cx - unit * 0.10f, cy + unit * 0.34f)
    }
    canvas.drawPath(bow, p)
    p.strokeWidth = unit * 0.025f
    p.color = 0xFFFFFFFF.toInt()
    canvas.drawLine(cx - unit * 0.24f, cy, cx + unit * 0.28f, cy, p)
  }

  private fun drawTricolorChakra(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF9933.toInt(), 0xFF138808.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val h = unit * 0.16f
    p.color = 0xCCFF9933.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.36f, cy - h * 1.6f, cx + unit * 0.36f, cy - h * 0.55f), 12f, 12f, p)
    p.color = 0xEEFFFFFF.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.36f, cy - h * 0.50f, cx + unit * 0.36f, cy + h * 0.50f), 12f, 12f, p)
    p.color = 0xCC138808.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.36f, cy + h * 0.55f, cx + unit * 0.36f, cy + h * 1.6f), 12f, 12f, p)
    // Ashoka Chakra
    p.style = Paint.Style.STROKE
    p.strokeWidth = unit * 0.025f
    p.color = 0xFF000080.toInt()
    val r = h * 0.42f
    canvas.drawCircle(cx, cy, r, p)
    for (i in 0 until 12) {
      val a = i * 30f * PI.toFloat() / 180f
      canvas.drawLine(cx, cy, cx + cos(a) * r, cy + sin(a) * r, p)
    }
  }

  private fun drawMoonVrat(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFF60A5FA.toInt(), 0xFFE0F2FE.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = RadialGradient(
      cx, cy - unit * 0.08f, unit * 0.32f,
      intArrayOf(0xFFFFFFFF.toInt(), 0xFFBAE6FD.toInt(), 0x00000000),
      floatArrayOf(0f, 0.55f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy - unit * 0.08f, unit * 0.32f, p)
    p.shader = null
    drawLotusFlower(canvas, cx, cy + unit * 0.28f, unit * 0.18f, 0xFFF472B6.toInt(), 0xFFFCE7F3.toInt())
  }

  private fun drawTulsiEkadashi(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFF10B981.toInt(), 0xFFFFD166.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = 0xFF22C55E.toInt()
    for (ang in floatArrayOf(-35f, 0f, 35f)) {
      val save = canvas.save()
      canvas.rotate(ang, cx, cy + unit * 0.1f)
      canvas.drawOval(RectF(cx - unit * 0.09f, cy - unit * 0.28f, cx + unit * 0.09f, cy + unit * 0.08f), p)
      canvas.restoreToCount(save)
    }
    p.color = 0xFFFFD166.toInt()
    canvas.drawOval(RectF(cx - unit * 0.18f, cy + unit * 0.14f, cx + unit * 0.18f, cy + unit * 0.32f), p)
  }

  private fun drawSunChhath(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF6B00.toInt(), 0xFFFFD60A.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = RadialGradient(cx, cy - unit * 0.06f, unit * 0.32f, intArrayOf(0xFFFFF8D6.toInt(), 0xFFFF8800.toInt(), 0x00FF5400), floatArrayOf(0f, 0.58f, 1f), Shader.TileMode.CLAMP)
    canvas.drawCircle(cx, cy - unit * 0.06f, unit * 0.32f, p)
    p.shader = null
    p.color = 0x8838BDF8.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.38f, cy + unit * 0.14f, cx + unit * 0.38f, cy + unit * 0.24f), 8f, 8f, p)
  }

  private fun drawLampGurpurab(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF9F1C.toInt(), 0xFF1D4ED8.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Radiant golden aura behind sacred shrine dome
    p.shader = RadialGradient(
      cx, cy - unit * 0.06f, unit * 0.42f,
      intArrayOf(0xE6FFF8D6.toInt(), 0x88F59E0B.toInt(), 0x001E3A8A),
      floatArrayOf(0f, 0.48f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy - unit * 0.06f, unit * 0.42f, p)
    p.shader = null

    // Golden Gurdwara-style lotus dome & spire
    p.shader = LinearGradient(
      cx - unit * 0.24f, cy - unit * 0.26f,
      cx + unit * 0.24f, cy + unit * 0.14f,
      intArrayOf(0xFFFFF3B0.toInt(), 0xFFFFC300.toInt(), 0xFFD97706.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    val domePath = Path().apply {
      moveTo(cx, cy - unit * 0.34f)
      cubicTo(cx + unit * 0.26f, cy - unit * 0.14f, cx + unit * 0.26f, cy + unit * 0.06f, cx + unit * 0.22f, cy + unit * 0.14f)
      lineTo(cx - unit * 0.22f, cy + unit * 0.14f)
      cubicTo(cx - unit * 0.26f, cy + unit * 0.06f, cx - unit * 0.26f, cy - unit * 0.14f, cx, cy - unit * 0.34f)
      close()
    }
    canvas.drawPath(domePath, p)
    p.shader = null

    // Marble arch base & water reflection
    p.color = 0xEEFFFFFF.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.30f, cy + unit * 0.13f, cx + unit * 0.30f, cy + unit * 0.25f), 6f, 6f, p)
    p.color = 0xAA38BDF8.toInt()
    canvas.drawRoundRect(RectF(cx - unit * 0.38f, cy + unit * 0.26f, cx + unit * 0.38f, cy + unit * 0.38f), 8f, 8f, p)
  }

  private fun drawStarChristmas(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFFD166.toInt(), 0xFF38BDF8.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = 0xFFFFE066.toInt()
    val star = Path().apply {
      moveTo(cx, cy - unit * 0.32f)
      lineTo(cx + unit * 0.09f, cy - unit * 0.08f)
      lineTo(cx + unit * 0.32f, cy)
      lineTo(cx + unit * 0.09f, cy + unit * 0.08f)
      lineTo(cx, cy + unit * 0.32f)
      lineTo(cx - unit * 0.09f, cy + unit * 0.08f)
      lineTo(cx - unit * 0.32f, cy)
      lineTo(cx - unit * 0.09f, cy - unit * 0.08f)
      close()
    }
    canvas.drawPath(star, p)
  }

  private fun drawLotusVasant(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFFD60A.toInt(), 0xFFFF9E00.toInt(), glowIntensity)
    drawLotusFlower(canvas, cx, cy + unit * 0.06f, unit * 0.32f, 0xFFF59E0B.toInt(), 0xFFFFF3B0.toInt())
  }

  private fun drawJayantiGarland(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF9F1C.toInt(), 0xFFFFD43B.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // Radiant golden 3D halo ring
    p.shader = RadialGradient(
      cx, cy - unit * 0.04f, unit * 0.38f,
      intArrayOf(0xE6FFF8DC.toInt(), 0x88F59E0B.toInt(), 0x00F59E0B),
      floatArrayOf(0f, 0.52f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy - unit * 0.04f, unit * 0.38f, p)
    p.shader = null

    // 3D golden medallion crest
    p.shader = LinearGradient(
      cx - unit * 0.22f, cy - unit * 0.28f,
      cx + unit * 0.22f, cy + unit * 0.14f,
      intArrayOf(0xFFFFF3B0.toInt(), 0xFFFFC300.toInt(), 0xFFD97706.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy - unit * 0.06f, unit * 0.21f, p)
    p.shader = null

    p.style = Paint.Style.STROKE
    p.strokeWidth = unit * 0.025f
    p.color = 0xFFFFFBEB.toInt()
    canvas.drawCircle(cx, cy - unit * 0.06f, unit * 0.16f, p)
    p.style = Paint.Style.FILL

    // Sacred garland flower beads looping below medallion
    val petalCount = 9
    for (i in 0 until petalCount) {
      val frac = i.toFloat() / (petalCount - 1)
      val ang = PI * 0.14 + frac * (PI * 0.72)
      val gx = cx + cos(ang).toFloat() * unit * 0.27f
      val gy = cy - unit * 0.02f + sin(ang).toFloat() * unit * 0.27f
      p.color = if (i % 2 == 0) 0xFFFF7B00.toInt() else 0xFFFFD60A.toInt()
      canvas.drawCircle(gx, gy, unit * 0.048f, p)
      p.color = 0x88FFF8D6.toInt()
      canvas.drawCircle(gx - unit * 0.012f, gy - unit * 0.012f, unit * 0.018f, p)
    }

    // Center lotus diya flame inside the medallion
    val flame = Path().apply {
      moveTo(cx, cy - unit * 0.18f)
      cubicTo(cx + unit * 0.08f, cy - unit * 0.07f, cx + unit * 0.07f, cy + unit * 0.03f, cx, cy + unit * 0.04f)
      cubicTo(cx - unit * 0.07f, cy + unit * 0.03f, cx - unit * 0.08f, cy - unit * 0.07f, cx, cy - unit * 0.18f)
      close()
    }
    p.shader = LinearGradient(
      cx, cy - unit * 0.18f, cx, cy + unit * 0.04f,
      intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFEA00.toInt(), 0xFFFF6D00.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(flame, p)
    p.shader = null
  }

  private fun drawDivasTorch(
    canvas: Canvas,
    bounds: RectF,
    cx: Float,
    cy: Float,
    unit: Float,
    glowIntensity: Float,
  ) {
    drawAmbientBokeh(canvas, bounds, 0xFFFF9933.toInt(), 0xFF38BDF8.toInt(), glowIntensity)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // Radiant tricolor sun burst behind torch
    p.shader = RadialGradient(
      cx, cy - unit * 0.14f, unit * 0.36f,
      intArrayOf(0xE6FFF3B0.toInt(), 0x88FF9933.toInt(), 0x00138808),
      floatArrayOf(0f, 0.50f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy - unit * 0.14f, unit * 0.36f, p)
    p.shader = null

    // Laurel wreath arcs left & right
    p.style = Paint.Style.STROKE
    p.strokeWidth = unit * 0.035f
    p.color = 0xFF22C55E.toInt()
    canvas.drawArc(
      RectF(cx - unit * 0.32f, cy - unit * 0.18f, cx + unit * 0.32f, cy + unit * 0.32f),
      125f, 95f, false, p,
    )
    p.color = 0xFFFF9933.toInt()
    canvas.drawArc(
      RectF(cx - unit * 0.32f, cy - unit * 0.18f, cx + unit * 0.32f, cy + unit * 0.32f),
      -40f, 95f, false, p,
    )
    p.style = Paint.Style.FILL

    // 3D golden torch handle
    p.shader = LinearGradient(
      cx - unit * 0.09f, cy - unit * 0.02f,
      cx + unit * 0.09f, cy + unit * 0.32f,
      intArrayOf(0xFFFFF3B0.toInt(), 0xFFF59E0B.toInt(), 0xFF92400E.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    val handle = Path().apply {
      moveTo(cx - unit * 0.10f, cy - unit * 0.04f)
      lineTo(cx + unit * 0.10f, cy - unit * 0.04f)
      lineTo(cx + unit * 0.045f, cy + unit * 0.30f)
      lineTo(cx - unit * 0.045f, cy + unit * 0.30f)
      close()
    }
    canvas.drawPath(handle, p)
    p.shader = null

    // Torch bowl rim
    p.color = 0xFFFFD43B.toInt()
    canvas.drawRoundRect(
      RectF(cx - unit * 0.13f, cy - unit * 0.08f, cx + unit * 0.13f, cy - unit * 0.01f),
      6f, 6f, p,
    )

    // Bright 3D flame at top of torch
    val torchFlame = Path().apply {
      moveTo(cx, cy - unit * 0.34f)
      cubicTo(cx + unit * 0.13f, cy - unit * 0.19f, cx + unit * 0.11f, cy - unit * 0.08f, cx, cy - unit * 0.07f)
      cubicTo(cx - unit * 0.11f, cy - unit * 0.08f, cx - unit * 0.13f, cy - unit * 0.19f, cx, cy - unit * 0.34f)
      close()
    }
    p.shader = LinearGradient(
      cx, cy - unit * 0.34f, cx, cy - unit * 0.07f,
      intArrayOf(0xFFFFFFFF.toInt(), 0xFFFFE066.toInt(), 0xFFFF6B00.toInt()),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(torchFlame, p)
    p.shader = null
  }

  private fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
