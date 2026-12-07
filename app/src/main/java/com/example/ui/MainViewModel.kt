package com.example.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FestivalRepository
import com.example.data.HinduPanchangEngine
import com.example.data.WidgetConfigStore
import com.example.model.AppDate
import com.example.model.AppLanguage
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.FlashingItem
import com.example.model.PanchangInfo
import com.example.model.TodayHighlights
import com.example.model.WidgetConfig
import com.example.model.WidgetDeepLinkPage
import com.example.widget.Calendar3DWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
  val config: WidgetConfig = WidgetConfig(),
  val selectedDate: AppDate = AppDate.today(),
  val currentTimeMillis: Long = System.currentTimeMillis(),
  val heroFestival: CalendarEvent = FestivalRepository.getCurrentHeroFestival(AppDate.today()),
  val todayPanchang: PanchangInfo = HinduPanchangEngine.getPanchangForDate(AppDate.today()),
  val highlights: TodayHighlights = FestivalRepository.getTodayHighlights(AppDate.today(), AppLanguage.ENGLISH),
  val flashingItems: List<FlashingItem> = FestivalRepository.getFlashingItems(AppDate.today(), WidgetConfig()),
  val activeFlashIndex: Int = 0,
  val upcomingTithis: List<PanchangInfo> = HinduPanchangEngine.getUpcomingMajorTithis(AppDate.today(), 60),
  val allEvents: List<CalendarEvent> = FestivalRepository.getAllEvents(),
  val searchQuery: String = "",
  val categoryFilter: EventCategory? = null,
  val placedWidgetCount: Int = 0,
  val activeDetailPage: WidgetDeepLinkPage = WidgetDeepLinkPage.NONE,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var widgetSyncJob: Job? = null
  private val syncMutex = kotlinx.coroutines.sync.Mutex()
  @Volatile private var localConfigVersion: Long = 0L

  init {
    refreshWidgetCount()

    viewModelScope.launch {
      WidgetConfigStore.observeConfig(application).collect { config ->
        if (localConfigVersion == 0L) {
          val effectiveOffset = if (config.autoLiveDate && config.widgetDayOffset == 0) 0 else config.widgetDayOffset
          val baseDate = AppDate.today().plusDays(effectiveOffset)
          recomputeForDate(baseDate, config)
        }
      }
    }

    // Live 1-second clock ticker + automatic midnight date rollover
    viewModelScope.launch {
      var lastSystemDate = AppDate.today()
      while (isActive) {
        delay(1000L)
        val nowSystemDate = AppDate.today()
        val nowMillis = System.currentTimeMillis()
        if (nowSystemDate != lastSystemDate) {
          lastSystemDate = nowSystemDate
          onSystemDateOrTimeChanged()
        } else {
          _uiState.update { it.copy(currentTimeMillis = nowMillis) }
        }
      }
    }

    // Continuous Festival / Tithi / Holiday Flasher loop
    viewModelScope.launch {
      while (isActive) {
        val speedMs = _uiState.value.config.flashSpeed.millis
        delay(speedMs)
        _uiState.update { state ->
          val count = state.flashingItems.size.coerceAtLeast(1)
          state.copy(activeFlashIndex = (state.activeFlashIndex + 1) % count)
        }
      }
    }
  }

  fun onSystemDateOrTimeChanged() {
    val currentCfg = _uiState.value.config
    val nextCfg = if (currentCfg.autoLiveDate) currentCfg.copy(widgetDayOffset = 0) else currentCfg
    val nextDate = AppDate.today().plusDays(nextCfg.widgetDayOffset)
    recomputeForDate(nextDate, nextCfg)
    viewModelScope.launch {
      val ctx = getApplication<Application>()
      withContext(Dispatchers.Default) {
        syncMutex.lock()
        try {
          if (currentCfg.autoLiveDate && currentCfg.widgetDayOffset != 0) {
            WidgetConfigStore.saveConfig(ctx, nextCfg)
          }
          Calendar3DWidgetProvider.updateAllWidgets(ctx, nextCfg)
        } finally {
          syncMutex.unlock()
        }
      }
    }
  }

  fun setLanguage(language: AppLanguage) {
    updateConfig { it.copy(language = language) }
  }

  fun updateConfig(transform: (WidgetConfig) -> WidgetConfig) {
    val prev = _uiState.value.config
    var nextConfig = transform(prev)
    if (!prev.autoLiveDate && nextConfig.autoLiveDate) {
      nextConfig = nextConfig.copy(widgetDayOffset = 0)
    }
    localConfigVersion++
    val anchorDate = if (nextConfig.autoLiveDate && nextConfig.widgetDayOffset == 0) {
      AppDate.today()
    } else {
      _uiState.value.selectedDate
    }
    recomputeForDate(anchorDate, nextConfig)

    widgetSyncJob?.cancel()
    widgetSyncJob = viewModelScope.launch {
      delay(60L)
      persistAndUpdateWidgets(nextConfig)
      refreshWidgetCount()
    }
  }

  fun applyNowToHomeScreen() {
    widgetSyncJob?.cancel()
    val cfg = _uiState.value.config
    viewModelScope.launch {
      persistAndUpdateWidgets(cfg)
      refreshWidgetCount()
    }
  }

  fun selectDate(date: AppDate) {
    val offset = AppDate.today().daysUntil(date)
    localConfigVersion++
    val nextConfig = _uiState.value.config.copy(widgetDayOffset = offset)
    recomputeForDate(date, nextConfig)
    widgetSyncJob?.cancel()
    widgetSyncJob = viewModelScope.launch {
      persistAndUpdateWidgets(nextConfig)
    }
  }

  private suspend fun persistAndUpdateWidgets(config: WidgetConfig) {
    val ctx = getApplication<Application>()
    withContext(NonCancellable + Dispatchers.Default) {
      syncMutex.lock()
      try {
        WidgetConfigStore.saveConfig(ctx, config)
        Calendar3DWidgetProvider.updateAllWidgets(ctx, config)
      } finally {
        syncMutex.unlock()
      }
    }
  }

  fun stepDay(delta: Int) {
    selectDate(_uiState.value.selectedDate.plusDays(delta))
  }

  fun resetToToday() {
    selectDate(AppDate.today())
  }

  fun setSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun setCategoryFilter(category: EventCategory?) {
    _uiState.update { it.copy(categoryFilter = category) }
  }

  fun cycleFlashItemManually() {
    _uiState.update { state ->
      val count = state.flashingItems.size.coerceAtLeast(1)
      state.copy(activeFlashIndex = (state.activeFlashIndex + 1) % count)
    }
  }

  fun openDetailPage(page: WidgetDeepLinkPage) {
    _uiState.update { it.copy(activeDetailPage = page) }
  }

  fun closeDetailPage() {
    _uiState.update { it.copy(activeDetailPage = WidgetDeepLinkPage.NONE) }
  }

  fun refreshWidgetCount() {
    val ctx = getApplication<Application>()
    val count = runCatching {
      val manager = AppWidgetManager.getInstance(ctx)
      manager.getAppWidgetIds(ComponentName(ctx, Calendar3DWidgetProvider::class.java)).size
    }.getOrDefault(0)
    _uiState.update { it.copy(placedWidgetCount = count) }
  }

  fun forceSyncWidgets() {
    val cfg = _uiState.value.config
    val syncedCfg = if (cfg.autoLiveDate) cfg.copy(widgetDayOffset = 0) else cfg
    if (syncedCfg != cfg) {
      updateConfig { syncedCfg }
    } else {
      applyNowToHomeScreen()
    }
  }

  private fun recomputeForDate(date: AppDate, config: WidgetConfig) {
    val lang = config.language
    val hero = FestivalRepository.getCurrentHeroFestival(date, lang)
    val panchang = HinduPanchangEngine.getPanchangForDate(date, lang)
    val highlights = FestivalRepository.getTodayHighlights(date, lang)
    val flash = FestivalRepository.getFlashingItems(date, config)
    val tithis = HinduPanchangEngine.getUpcomingMajorTithis(date, 60, lang)
    val allEvents = FestivalRepository.getAllEvents(lang)
    _uiState.update { state ->
      state.copy(
        config = config,
        selectedDate = date,
        currentTimeMillis = System.currentTimeMillis(),
        heroFestival = hero,
        todayPanchang = panchang,
        highlights = highlights,
        flashingItems = flash,
        activeFlashIndex = state.activeFlashIndex % flash.size.coerceAtLeast(1),
        upcomingTithis = tithis,
        allEvents = allEvents,
      )
    }
  }
}
