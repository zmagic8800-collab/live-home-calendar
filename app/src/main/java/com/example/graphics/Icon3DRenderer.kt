package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.model.Icon3DStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Icon3DRenderer {

  fun draw3DIcon(
    canvas: Canvas,
    rect: RectF,
    style: Icon3DStyle,
    primaryColor: Int,
    accentColor: Int,
    glowColor: Int,
  ) {
    val size = rect.width().coerceAtMost(rect.height())
    if (size <= 4f) return
    val cx = rect.centerX()
    val cy = rect.centerY()
    val radius = size * 0.28f

    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // 1. Deep 3D ambient drop shadow + floor aura
    p.color = 0x9901040C.toInt()
    canvas.drawRoundRect(
      RectF(rect.left + size * 0.04f, rect.top + size * 0.10f, rect.right + size * 0.06f, rect.bottom + size * 0.12f),
      radius,
      radius,
      p,
    )
    p.color = withAlpha(glowColor, 95)
    canvas.drawRoundRect(
      RectF(rect.left - 2f, rect.top - 1f, rect.right + 2f, rect.bottom + 3f),
      radius,
      radius,
      p,
    )

    // 2. Physical 3D beveled extrusion base (bottom/right rim thickness)
    p.shader = LinearGradient(
      rect.left, rect.top, rect.right, rect.bottom,
      intArrayOf(darken(primaryColor, 0.42f), darken(primaryColor, 0.22f)),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(
      RectF(rect.left, rect.top + size * 0.07f, rect.right, rect.bottom + size * 0.07f),
      radius,
      radius,
      p,
    )
    p.shader = null

    // 3. Main 3D glass face with multi-stop volumetric shading
    p.shader = LinearGradient(
      rect.left, rect.top, rect.right, rect.bottom,
      intArrayOf(
        withAlpha(brighten(glowColor, 0.22f), 220),
        withAlpha(primaryColor, 200),
        withAlpha(darken(primaryColor, 0.45f), 225),
      ),
      floatArrayOf(0f, 0.48f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(rect, radius, radius, p)
    p.shader = null

    // 4. Glossy top-half curved glass specular reflection
    val saveGloss = canvas.save()
    canvas.clipPath(Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) })
    p.shader = LinearGradient(
      rect.left, rect.top, rect.left, rect.top + rect.height() * 0.50f,
      intArrayOf(0x66FFFFFF, 0x18FFFFFF, 0x00FFFFFF),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawOval(
      RectF(rect.left - size * 0.12f, rect.top - size * 0.18f, rect.right + size * 0.12f, rect.top + rect.height() * 0.56f),
      p,
    )
    p.shader = null
    canvas.restoreToCount(saveGloss)

    // 5. Crisp 3D crystal bevel rim
    p.style = Paint.Style.STROKE
    p.strokeWidth = (size * 0.07f).coerceAtLeast(1.6f)
    p.shader = LinearGradient(
      rect.left, rect.top, rect.right, rect.bottom,
      intArrayOf(0xF5FFFFFF.toInt(), withAlpha(glowColor, 215), 0x55FFFFFF, withAlpha(accentColor, 180)),
      null,
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(rect, radius, radius, p)
    p.shader = null
    p.style = Paint.Style.FILL

    // 6. Sculpted 3D inner symbol with shadow & highlight
    when (style) {
      Icon3DStyle.GLASS_CALENDAR -> drawCalendarGlyph(canvas, cx, cy, size, accentColor)
      Icon3DStyle.GOLDEN_DIYA -> drawMiniDiya(canvas, cx, cy, size, accentColor)
      Icon3DStyle.LOTUS_CHAKRA -> drawMiniLotus(canvas, cx, cy, size, accentColor)
      Icon3DStyle.SACRED_KALASH -> drawMiniKalash(canvas, cx, cy, size, accentColor)
      Icon3DStyle.CRYSTAL_SUN -> drawMiniSun(canvas, cx, cy, size, accentColor)
    }
  }

  private fun drawCalendarGlyph(canvas: Canvas, cx: Float, cy: Float, size: Float, accent: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val w = size * 0.54f
    val h = size * 0.48f
    val left = cx - w / 2f
    val top = cy - h / 2f + size * 0.04f
    val r = size * 0.09f

    // 3D depth shadow
    p.style = Paint.Style.FILL
    p.color = 0x88000000.toInt()
    canvas.drawRoundRect(RectF(left + size * 0.03f, top + size * 0.06f, left + w + size * 0.03f, top + h + size * 0.06f), r, r, p)

    // 3D calendar card body
    p.shader = LinearGradient(left, top, left + w, top + h, 0xFFF8FAFC.toInt(), 0xFFCBD5E1.toInt(), Shader.TileMode.CLAMP)
    canvas.drawRoundRect(RectF(left, top, left + w, top + h), r, r, p)
    p.shader = null

    // Red/Gold 3D top header bar
    val save = canvas.save()
    canvas.clipPath(Path().apply { addRoundRect(RectF(left, top, left + w, top + h), r, r, Path.Direction.CW) })
    p.shader = LinearGradient(left, top, left + w, top + h * 0.34f, accent, darken(accent, 0.72f), Shader.TileMode.CLAMP)
    canvas.drawRect(left, top, left + w, top + h * 0.34f, p)
    p.shader = null
    canvas.restoreToCount(save)

    // Metallic 3D rings
    p.style = Paint.Style.STROKE
    p.strokeCap = Paint.Cap.ROUND
    p.strokeWidth = (size * 0.065f).coerceAtLeast(1.4f)
    p.color = 0xFFFFFFFF.toInt()
    canvas.drawLine(cx - w * 0.24f, top - h * 0.14f, cx - w * 0.24f, top + h * 0.10f, p)
    canvas.drawLine(cx + w * 0.24f, top - h * 0.14f, cx + w * 0.24f, top + h * 0.10f, p)

    // 3D raised calendar date dots
    p.style = Paint.Style.FILL
    for (row in 0 until 2) {
      for (col in 0 until 3) {
        val dx = left + w * (0.25f + col * 0.25f)
        val dy = top + h * (0.55f + row * 0.23f)
        p.color = 0x55000000
        canvas.drawCircle(dx + 0.8f, dy + 1.0f, size * 0.042f, p)
        p.color = if (row == 1 && col == 1) accent else 0xFF1E293B.toInt()
        canvas.drawCircle(dx, dy, size * 0.040f, p)
      }
    }
  }

  private fun drawMiniDiya(canvas: Canvas, cx: Float, cy: Float, size: Float, accent: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val flame = Path().apply {
      moveTo(cx, cy + size * 0.02f)
      cubicTo(cx - size * 0.13f, cy - size * 0.10f, cx - size * 0.07f, cy - size * 0.26f, cx, cy - size * 0.34f)
      cubicTo(cx + size * 0.07f, cy - size * 0.26f, cx + size * 0.13f, cy - size * 0.10f, cx, cy + size * 0.02f)
      close()
    }
    p.shader = LinearGradient(cx, cy - size * 0.34f, cx, cy + size * 0.02f, 0xFFFFFFFF.toInt(), 0xFFFF9F1C.toInt(), Shader.TileMode.CLAMP)
    canvas.drawPath(flame, p)
    p.shader = null
    val bowl = Path().apply {
      moveTo(cx - size * 0.26f, cy + size * 0.06f)
      cubicTo(cx - size * 0.20f, cy + size * 0.29f, cx + size * 0.20f, cy + size * 0.29f, cx + size * 0.26f, cy + size * 0.06f)
      close()
    }
    p.shader = LinearGradient(cx - size * 0.26f, cy + size * 0.06f, cx + size * 0.26f, cy + size * 0.28f, accent, darken(accent, 0.55f), Shader.TileMode.CLAMP)
    canvas.drawPath(bowl, p)
    p.shader = null
  }

  private fun drawMiniLotus(canvas: Canvas, cx: Float, cy: Float, size: Float, accent: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    for (ang in floatArrayOf(-38f, 0f, 38f)) {
      val save = canvas.save()
      canvas.rotate(ang, cx, cy + size * 0.18f)
      p.shader = LinearGradient(cx, cy - size * 0.24f, cx, cy + size * 0.16f, 0xFFFFFFFF.toInt(), accent, Shader.TileMode.CLAMP)
      canvas.drawOval(RectF(cx - size * 0.11f, cy - size * 0.25f, cx + size * 0.11f, cy + size * 0.17f), p)
      canvas.restoreToCount(save)
    }
    p.shader = null
  }

  private fun drawMiniKalash(canvas: Canvas, cx: Float, cy: Float, size: Float, accent: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(cx, cy - size * 0.26f, cx, cy, 0xFF4ADE80.toInt(), 0xFF15803D.toInt(), Shader.TileMode.CLAMP)
    canvas.drawCircle(cx, cy - size * 0.14f, size * 0.12f, p)
    p.shader = LinearGradient(cx - size * 0.19f, cy - size * 0.06f, cx + size * 0.19f, cy + size * 0.24f, 0xFFFFF3B0.toInt(), darken(accent, 0.65f), Shader.TileMode.CLAMP)
    canvas.drawOval(RectF(cx - size * 0.19f, cy - size * 0.06f, cx + size * 0.19f, cy + size * 0.24f), p)
    p.shader = null
  }

  private fun drawMiniSun(canvas: Canvas, cx: Float, cy: Float, size: Float, accent: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(cx - size * 0.16f, cy - size * 0.16f, cx + size * 0.16f, cy + size * 0.16f, 0xFFFFFFFF.toInt(), accent, Shader.TileMode.CLAMP)
    canvas.drawCircle(cx, cy, size * 0.17f, p)
    p.shader = null
    p.color = accent
    p.strokeWidth = size * 0.055f
    p.strokeCap = Paint.Cap.ROUND
    for (i in 0 until 8) {
      val a = i * 45f * PI.toFloat() / 180f
      canvas.drawLine(
        cx + cos(a) * size * 0.22f,
        cy + sin(a) * size * 0.22f,
        cx + cos(a) * size * 0.32f,
        cy + sin(a) * size * 0.32f,
        p,
      )
    }
  }

  private fun brighten(color: Int, factor: Float): Int =
    Color.argb(
      Color.alpha(color),
      (Color.red(color) + (255 - Color.red(color)) * factor).toInt().coerceIn(0, 255),
      (Color.green(color) + (255 - Color.green(color)) * factor).toInt().coerceIn(0, 255),
      (Color.blue(color) + (255 - Color.blue(color)) * factor).toInt().coerceIn(0, 255),
    )

  private fun darken(color: Int, factor: Float): Int =
    Color.argb(
      Color.alpha(color),
      (Color.red(color) * factor).toInt().coerceIn(0, 255),
      (Color.green(color) * factor).toInt().coerceIn(0, 255),
      (Color.blue(color) * factor).toInt().coerceIn(0, 255),
    )

  private fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
