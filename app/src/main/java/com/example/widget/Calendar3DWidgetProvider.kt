package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.FestivalRepository
import com.example.data.WidgetConfigStore
import com.example.graphics.WidgetBitmapRenderer
import com.example.model.AppDate
import com.example.model.FontStylePreset
import com.example.model.WidgetConfig
import com.example.model.WidgetDeepLinkPage
import com.example.model.WidgetLayoutDesign
import com.example.model.WidgetSizePreset
import java.io.ByteArrayOutputStream
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class Calendar3DWidgetProvider : AppWidgetProvider() {

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    runCatching { scheduleMidnightRefresh(context) }
  }

  override fun onDisabled(context: Context) {
    super.onDisabled(context)
    runCatching { cancelMidnightRefresh(context) }
  }

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        var config = runCatching { WidgetConfigStore.getSnapshot(context) }.getOrDefault(WidgetConfig())
        if (config.autoLiveDate && config.widgetDayOffset != 0) {
          config = runCatching { WidgetConfigStore.shiftDayOffset(context, 0) }.getOrDefault(config)
        }
        appWidgetIds.forEach { appWidgetId ->
          safeUpdateWidget(appWidgetManager, context, config, appWidgetId, null)
        }
        runCatching { scheduleMidnightRefresh(context) }
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onAppWidgetOptionsChanged(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    newOptions: Bundle,
  ) {
    super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        val config = runCatching { WidgetConfigStore.getSnapshot(context) }.getOrDefault(WidgetConfig())
        safeUpdateWidget(appWidgetManager, context, config, appWidgetId, newOptions)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    val action = intent.action ?: return
    val isWidgetAction = action == ACTION_NEXT_DAY ||
      action == ACTION_PREV_DAY ||
      action == ACTION_RESET_TODAY ||
      action == ACTION_MIDNIGHT_REFRESH ||
      action == ACTION_REFRESH_WIDGETS ||
      action == Intent.ACTION_DATE_CHANGED ||
      action == Intent.ACTION_TIME_CHANGED ||
      action == Intent.ACTION_TIMEZONE_CHANGED ||
      action == Intent.ACTION_LOCALE_CHANGED ||
      action == Intent.ACTION_MY_PACKAGE_REPLACED

    if (!isWidgetAction) return

    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        val config = runCatching {
          when (action) {
            ACTION_NEXT_DAY -> WidgetConfigStore.shiftDayOffset(context, +1)
            ACTION_PREV_DAY -> WidgetConfigStore.shiftDayOffset(context, -1)
            ACTION_RESET_TODAY, ACTION_MIDNIGHT_REFRESH, Intent.ACTION_DATE_CHANGED -> {
              WidgetConfigStore.shiftDayOffset(context, 0)
            }
            else -> {
              val snap = WidgetConfigStore.getSnapshot(context)
              if (snap.autoLiveDate && snap.widgetDayOffset != 0) {
                WidgetConfigStore.shiftDayOffset(context, 0)
              } else {
                snap
              }
            }
          }
        }.getOrDefault(WidgetConfig())
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, Calendar3DWidgetProvider::class.java))
        ids.forEach { id ->
          safeUpdateWidget(manager, context, config, id, null)
        }
        runCatching { scheduleMidnightRefresh(context) }
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val ACTION_NEXT_DAY = "com.example.widget.ACTION_NEXT_DAY"
    const val ACTION_PREV_DAY = "com.example.widget.ACTION_PREV_DAY"
    const val ACTION_RESET_TODAY = "com.example.widget.ACTION_RESET_TODAY"
    const val ACTION_MIDNIGHT_REFRESH = "com.example.widget.ACTION_MIDNIGHT_REFRESH"
    const val ACTION_REFRESH_WIDGETS = "com.example.widget.ACTION_REFRESH_WIDGETS"
    const val EXTRA_INITIAL_TAB = "extra_initial_tab"
    const val EXTRA_OPEN_PAGE = "extra_open_page"

    // Safe limit well below Android's 1 MB Binder IPC transaction limit
    private const val MAX_UNIQUE_BITMAP_IPC_BYTES = 720_000

    private val CURRENT_SLIDE_IDS = intArrayOf(
      R.id.current_slide_1,
      R.id.current_slide_2,
      R.id.current_slide_3,
      R.id.current_slide_4,
    )

    private val SLIDE_IDS = intArrayOf(
      R.id.flash_slide_1,
      R.id.flash_slide_2,
      R.id.flash_slide_3,
      R.id.flash_slide_4,
      R.id.flash_slide_5,
    )

    private val CLOCK_VIEW_IDS = intArrayOf(
      R.id.widget_clock_modern,
      R.id.widget_clock_modern_reg,
      R.id.widget_clock_serif,
      R.id.widget_clock_serif_reg,
      R.id.widget_clock_script,
      R.id.widget_clock_script_reg,
    )

    fun updateAllWidgets(context: Context, config: WidgetConfig) {
      runCatching {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, Calendar3DWidgetProvider::class.java))
        if (ids.isEmpty()) return
        ids.forEach { id ->
          safeUpdateWidget(manager, context, config, id, null)
        }
      }
    }

    private fun safeUpdateWidget(
      manager: AppWidgetManager,
      context: Context,
      config: WidgetConfig,
      appWidgetId: Int,
      explicitOptions: Bundle?,
    ) {
      try {
        val views = buildRemoteViews(context, config, appWidgetId, explicitOptions)
        manager.updateAppWidget(appWidgetId, views)
      } catch (_: Throwable) {
        runCatching {
          val fallback = buildSafeFallbackRemoteViews(context, config, appWidgetId)
          manager.updateAppWidget(appWidgetId, fallback)
        }
      }
    }

    fun buildRemoteViews(
      context: Context,
      config: WidgetConfig,
      appWidgetId: Int,
      explicitOptions: Bundle? = null,
    ): RemoteViews = buildRemoteViewsInternal(
      context = context,
      config = config,
      appWidgetId = appWidgetId,
      explicitOptions = explicitOptions,
      compactMode = false,
    )

    private fun buildRemoteViewsInternal(
      context: Context,
      config: WidgetConfig,
      appWidgetId: Int,
      explicitOptions: Bundle?,
      compactMode: Boolean,
    ): RemoteViews {
      val layoutRes = when (config.layoutDesign) {
        WidgetLayoutDesign.CLASSIC_GLASS -> R.layout.widget_3d_classic
        WidgetLayoutDesign.SPLIT_BENTO -> R.layout.widget_3d_bento
        WidgetLayoutDesign.COMPACT_PILL -> R.layout.widget_3d_compact
        WidgetLayoutDesign.PANCHANG_PRO -> R.layout.widget_3d_panchang
      }

      val views = RemoteViews(context.packageName, layoutRes)
      val effectiveOffset = if (config.autoLiveDate && config.widgetDayOffset == 0) 0 else config.widgetDayOffset
      val anchorDate = AppDate.today().plusDays(effectiveOffset)

      // Determine launcher cell aspect ratio so fitXY never stretches corners, circles, or art
      val options = explicitOptions ?: runCatching {
        AppWidgetManager.getInstance(context).getAppWidgetOptions(appWidgetId)
      }.getOrNull()

      val defaultDpW = when {
        config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL -> 340f
        config.sizePreset == WidgetSizePreset.WIDE_5X2 -> 400f
        else -> 340f
      }
      val defaultDpH = when (config.layoutDesign) {
        WidgetLayoutDesign.COMPACT_PILL -> 92f
        WidgetLayoutDesign.SPLIT_BENTO -> 174f
        else -> when (config.sizePreset) {
          WidgetSizePreset.COMPACT_4X1 -> 122f
          WidgetSizePreset.CLASSIC_4X2 -> 152f
          WidgetSizePreset.WIDE_5X2 -> 158f
          WidgetSizePreset.GRAND_4X3 -> 182f
        }
      }

      val optW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)?.toFloat() ?: 0f
      val optH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)?.toFloat() ?: 0f
      val cellW = if (optW > 120f) optW else defaultDpW
      val cellH = if (optW > 120f && optH > 50f) optH else defaultDpH

      val desiredW = cellW * config.customLayoutWidthFraction.coerceIn(0.68f, 1.00f)
      val desiredH = config.customLayoutHeightDp.coerceIn(76f, 220f)
      val effectiveH = if (optW > 120f && optH > 50f) desiredH.coerceAtMost(cellH) else desiredH

      val density = context.resources.displayMetrics.density
      val padHPx = (((cellW - desiredW) / 2f).coerceAtLeast(0f) * density).toInt()
      val padVPx = (((cellH - effectiveH) / 2f).coerceAtLeast(0f) * density).toInt()
      views.setViewPadding(R.id.widget_root, padHPx, padVPx, padHPx, padVPx)

      val aspectW = desiredW.coerceAtLeast(120f)
      val aspectH = effectiveH.coerceAtLeast(64f)

      // Render at true native device DPI (up to 1080px wide) for crystal-clear home screen crispness,
      // then compress losslessly into Icon.createWithData so Binder IPC stays tiny (~150-260 KB).
      val hdScale = density.coerceAtLeast(2.25f)
      val baseW = if (compactMode) {
        720
      } else {
        (desiredW * hdScale).toInt().coerceIn(760, 1080)
      }
      val baseH = if (compactMode) {
        (baseW * (aspectH / aspectW)).toInt().coerceIn(160, 380)
      } else {
        (baseW * (aspectH / aspectW)).toInt().coerceIn(180, 600)
      }

      val losslessPass = !compactMode
      val baseBmp = WidgetBitmapRenderer.renderWidgetGlassBase(
        context = context,
        config = config,
        anchorDate = anchorDate,
        widthPx = baseW,
        heightPx = baseH,
      )
      val (baseIcon, baseBytes) = baseBmp.toCompressedIcon(lossless = losslessPass)
      baseBmp.recycle()
      views.setImageViewIcon(R.id.widget_glass_bg, baseIcon)

      val curW = if (compactMode) 330 else (baseW * 0.46f).toInt().coerceIn(340, 520)
      val curH = if (compactMode) 72 else (baseH * 0.21f).toInt().coerceIn(68, 120)
      val rawCurrentItems = FestivalRepository.getCurrentSummaryItems(anchorDate, config)
      val distinctCurrent = (rawCurrentItems.ifEmpty {
        FestivalRepository.getCurrentSummaryItems(anchorDate, WidgetConfig())
      }).take(CURRENT_SLIDE_IDS.size)

      val uniqueCurIcons = distinctCurrent.map { item ->
        val bmp = WidgetBitmapRenderer.renderCurrentSlideBitmap(
          context = context,
          item = item,
          config = config,
          widthPx = curW,
          heightPx = curH,
        )
        bmp.toCompressedIcon(lossless = losslessPass).also { bmp.recycle() }
      }

      if (uniqueCurIcons.size <= 1) {
        views.setViewVisibility(R.id.current_single_slide, View.VISIBLE)
        views.setImageViewIcon(R.id.current_single_slide, uniqueCurIcons.first().first)
        views.setViewVisibility(R.id.current_flipper, View.GONE)
      } else {
        views.setViewVisibility(R.id.current_single_slide, View.GONE)
        views.setViewVisibility(R.id.current_flipper, View.VISIBLE)
        CURRENT_SLIDE_IDS.forEachIndexed { idx, curSlideViewId ->
          views.setImageViewIcon(curSlideViewId, uniqueCurIcons[idx % uniqueCurIcons.size].first)
        }
        views.setInt(
          R.id.current_flipper,
          "setFlipInterval",
          config.flashSpeed.millis.coerceAtLeast(2500L).toInt(),
        )
      }

      val slideW = if (compactMode) 330 else (baseW * 0.46f).toInt().coerceIn(340, 520)
      val slideH = if (compactMode) 128 else (baseH * 0.39f).toInt().coerceIn(120, 220)
      val upcomingSlides = FestivalRepository.getWidgetUpcomingSlides(anchorDate, config, SLIDE_IDS.size)
        .ifEmpty { distinctCurrent }

      val uniqueSlideIcons = upcomingSlides.take(SLIDE_IDS.size).mapIndexed { idx, item ->
        val bmp = WidgetBitmapRenderer.renderFlashSlideBitmap(
          context = context,
          item = item,
          anchorDate = anchorDate,
          config = config,
          widthPx = slideW,
          heightPx = slideH,
          slideIndex = idx,
        )
        bmp.toCompressedIcon(lossless = losslessPass).also { bmp.recycle() }
      }

      SLIDE_IDS.forEachIndexed { idx, slideViewId ->
        views.setImageViewIcon(slideViewId, uniqueSlideIcons[idx % uniqueSlideIcons.size].first)
      }

      val totalCompressedBytes = baseBytes +
        uniqueCurIcons.sumOf { it.second } +
        uniqueSlideIcons.sumOf { it.second }

      if (!compactMode && totalCompressedBytes > MAX_UNIQUE_BITMAP_IPC_BYTES) {
        return buildRemoteViewsInternal(
          context = context,
          config = config,
          appWidgetId = appWidgetId,
          explicitOptions = explicitOptions,
          compactMode = true,
        )
      }

      runCatching {
        views.setInt(R.id.festival_flipper, "setFlipInterval", config.flashSpeed.millis.toInt())
      }

      applyClockConfiguration(views, config, aspectH, defaultDpH, density)
      bindWidgetClickIntents(views, context, config, appWidgetId)

      return views
    }

    private fun Bitmap.toCompressedIcon(lossless: Boolean): Pair<Icon, Int> {
      val baos = ByteArrayOutputStream(24 * 1024)
      val format = if (lossless) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          Bitmap.CompressFormat.WEBP_LOSSLESS
        } else {
          Bitmap.CompressFormat.PNG
        }
      } else {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          Bitmap.CompressFormat.WEBP_LOSSY
        } else {
          @Suppress("DEPRECATION")
          Bitmap.CompressFormat.WEBP
        }
      }
      compress(format, if (lossless) 100 else 94, baos)
      val bytes = baos.toByteArray()
      return Icon.createWithData(bytes, 0, bytes.size) to bytes.size
    }

    private fun buildSafeFallbackRemoteViews(
      context: Context,
      config: WidgetConfig,
      appWidgetId: Int,
    ): RemoteViews {
      val layoutRes = when (config.layoutDesign) {
        WidgetLayoutDesign.CLASSIC_GLASS -> R.layout.widget_3d_classic
        WidgetLayoutDesign.SPLIT_BENTO -> R.layout.widget_3d_bento
        WidgetLayoutDesign.COMPACT_PILL -> R.layout.widget_3d_compact
        WidgetLayoutDesign.PANCHANG_PRO -> R.layout.widget_3d_panchang
      }
      val views = RemoteViews(context.packageName, layoutRes)
      val anchorDate = AppDate.today()

      val baseBmp = WidgetBitmapRenderer.renderWidgetGlassBase(
        context = context,
        config = config,
        anchorDate = anchorDate,
        widthPx = 300,
        heightPx = 128,
      )
      views.setImageViewBitmap(R.id.widget_glass_bg, baseBmp)

      val curItem = FestivalRepository.getCurrentSummaryItems(anchorDate, config).first()
      val curBmp = WidgetBitmapRenderer.renderCurrentSlideBitmap(
        context = context,
        item = curItem,
        config = config,
        widthPx = 144,
        heightPx = 28,
      )
      views.setViewVisibility(R.id.current_single_slide, View.VISIBLE)
      views.setImageViewBitmap(R.id.current_single_slide, curBmp)
      views.setViewVisibility(R.id.current_flipper, View.GONE)

      val upItem = FestivalRepository.getWidgetUpcomingSlides(anchorDate, config, 1).firstOrNull() ?: curItem
      val upBmp = WidgetBitmapRenderer.renderFlashSlideBitmap(
        context = context,
        item = upItem,
        anchorDate = anchorDate,
        config = config,
        widthPx = 152,
        heightPx = 56,
        slideIndex = 0,
      )
      SLIDE_IDS.forEach { slideViewId ->
        views.setImageViewBitmap(slideViewId, upBmp)
      }

      val density = context.resources.displayMetrics.density
      applyClockConfiguration(views, config, aspectH = 152f, defaultDpH = 152f, density = density)
      bindWidgetClickIntents(views, context, config, appWidgetId)
      return views
    }

    private fun applyClockConfiguration(
      views: RemoteViews,
      config: WidgetConfig,
      aspectH: Float,
      defaultDpH: Float,
      density: Float,
    ) {
      val clockColor = config.clockTextColorHex.toInt()
      val scale = config.textScale.coerceIn(0.75f, 2.00f)
      val baseClockScale = (0.85f + (scale - 0.85f) * 0.20f).coerceIn(0.75f, 1.15f)
      val clockLayoutScale = config.clockLayoutScale.coerceIn(0.75f, 1.40f)
      val clockTimeScale = (baseClockScale * config.clockTimeScale.coerceIn(0.65f, 1.85f) * clockLayoutScale).coerceIn(0.60f, 1.80f)
      val heightFactor = (aspectH / defaultDpH).coerceIn(0.76f, 1.15f)
      val baseClockSp = (if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) 14.0f else 15.8f) * heightFactor
      val activeClockId = when (config.fontStyle) {
        FontStylePreset.FESTIVE_SCRIPT -> if (config.boldTextEnabled) R.id.widget_clock_script else R.id.widget_clock_script_reg
        FontStylePreset.ROYAL_CLASSIC -> if (config.boldTextEnabled) R.id.widget_clock_serif else R.id.widget_clock_serif_reg
        FontStylePreset.MODERN_TECH -> if (config.boldTextEnabled) R.id.widget_clock_modern else R.id.widget_clock_modern_reg
      }

      val clockPadPx = (((1.42f - clockLayoutScale) * 4.5f).coerceIn(0f, 5f) * density).toInt()
      views.setViewPadding(R.id.clock_container, clockPadPx, clockPadPx, clockPadPx, clockPadPx)

      val pattern = if (config.use24HourClock) "HH:mm" else "hh:mm"
      CLOCK_VIEW_IDS.forEach { clockId ->
        if (clockId == activeClockId) {
          views.setViewVisibility(clockId, View.VISIBLE)
          views.setTextColor(clockId, clockColor)
          views.setTextViewTextSize(clockId, TypedValue.COMPLEX_UNIT_SP, (baseClockSp * clockTimeScale).coerceIn(9f, 24f))
          runCatching {
            views.setCharSequence(clockId, "setFormat12Hour", pattern)
            views.setCharSequence(clockId, "setFormat24Hour", pattern)
          }
        } else {
          views.setViewVisibility(clockId, View.GONE)
        }
      }

      views.setTextColor(R.id.widget_ampm, clockColor)
      views.setTextViewTextSize(R.id.widget_ampm, TypedValue.COMPLEX_UNIT_SP, (7.6f * clockTimeScale * heightFactor).coerceIn(5.5f, 12f))
      views.setViewVisibility(R.id.widget_ampm, if (config.use24HourClock) View.GONE else View.VISIBLE)
      runCatching {
        val amPmPattern = if (config.use24HourClock) "" else "a"
        views.setCharSequence(R.id.widget_ampm, "setFormat12Hour", amPmPattern)
        views.setCharSequence(R.id.widget_ampm, "setFormat24Hour", amPmPattern)
      }
      views.setViewVisibility(R.id.widget_date_label, View.INVISIBLE)
    }

    private fun bindWidgetClickIntents(
      views: RemoteViews,
      context: Context,
      config: WidgetConfig,
      appWidgetId: Int,
    ) {
      val topLeftPage = if (config.layoutDesign == WidgetLayoutDesign.COMPACT_PILL) {
        WidgetDeepLinkPage.CURRENT_DETAILS
      } else {
        WidgetDeepLinkPage.MONTH_CALENDAR
      }
      views.setOnClickPendingIntent(
        R.id.btn_open_calendar,
        createOpenAppPendingIntent(context, requestCode = 100 + appWidgetId, appWidgetId = appWidgetId, openPage = topLeftPage),
      )
      views.setOnClickPendingIntent(
        R.id.btn_open_clock_month,
        createOpenAppPendingIntent(context, requestCode = 700 + appWidgetId, appWidgetId = appWidgetId, openPage = WidgetDeepLinkPage.MONTH_CALENDAR),
      )
      views.setOnClickPendingIntent(
        R.id.btn_open_festivals,
        createOpenAppPendingIntent(context, requestCode = 200 + appWidgetId, appWidgetId = appWidgetId, openPage = WidgetDeepLinkPage.CURRENT_DETAILS),
      )
      views.setOnClickPendingIntent(
        R.id.btn_open_upcoming,
        createOpenAppPendingIntent(context, requestCode = 600 + appWidgetId, appWidgetId = appWidgetId, openPage = WidgetDeepLinkPage.YEAR_UPCOMING),
      )

      if (config.layoutDesign != WidgetLayoutDesign.COMPACT_PILL) {
        views.setOnClickPendingIntent(
          R.id.btn_open_current_row,
          createOpenAppPendingIntent(context, requestCode = 800 + appWidgetId, appWidgetId = appWidgetId, openPage = WidgetDeepLinkPage.CURRENT_DETAILS),
        )
        views.setOnClickPendingIntent(
          R.id.btn_prev_day,
          createBroadcastPendingIntent(context, ACTION_PREV_DAY, 300 + appWidgetId),
        )
        views.setOnClickPendingIntent(
          R.id.btn_reset_today,
          createBroadcastPendingIntent(context, ACTION_RESET_TODAY, 400 + appWidgetId),
        )
        views.setOnClickPendingIntent(
          R.id.btn_next_day,
          createBroadcastPendingIntent(context, ACTION_NEXT_DAY, 500 + appWidgetId),
        )
      }
    }

    private fun createOpenAppPendingIntent(
      context: Context,
      requestCode: Int,
      appWidgetId: Int,
      openPage: WidgetDeepLinkPage,
    ): PendingIntent {
      val intent = Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        data = Uri.parse("homecal://open/${openPage.name}/$appWidgetId")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_INITIAL_TAB, 0)
        putExtra(EXTRA_OPEN_PAGE, openPage.name)
      }
      return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    private fun createBroadcastPendingIntent(
      context: Context,
      action: String,
      requestCode: Int,
    ): PendingIntent {
      val intent = Intent(context, Calendar3DWidgetProvider::class.java).apply {
        this.action = action
      }
      return PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    fun scheduleMidnightRefresh(context: Context) {
      runCatching {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nextMidnight = Calendar.getInstance().apply {
          add(Calendar.DAY_OF_YEAR, 1)
          set(Calendar.HOUR_OF_DAY, 0)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 5)
          set(Calendar.MILLISECOND, 0)
        }
        val pending = createBroadcastPendingIntent(context, ACTION_MIDNIGHT_REFRESH, 901)
        alarmManager.setAndAllowWhileIdle(
          AlarmManager.RTC,
          nextMidnight.timeInMillis,
          pending,
        )
      }
    }

    private fun cancelMidnightRefresh(context: Context) {
      runCatching {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = createBroadcastPendingIntent(context, ACTION_MIDNIGHT_REFRESH, 901)
        alarmManager.cancel(pending)
      }
    }
  }
}
