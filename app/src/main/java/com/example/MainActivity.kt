package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLocalization
import com.example.model.AppLanguage
import com.example.model.WidgetDeepLinkPage
import com.example.ui.MainViewModel
import com.example.ui.screens.CurrentFestivalDetailsPage
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.FullMonthCalendarPage
import com.example.ui.screens.FullYearUpcomingPage
import com.example.ui.screens.HomeWidgetScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.DeepGlassSurface
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.Utsav3DTheme
import com.example.widget.Calendar3DWidgetProvider
import com.example.widget.WidgetPinHelper
import kotlinx.coroutines.launch

private enum class AppTab(
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  STUDIO(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
  FESTIVALS(Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
  WIDGET(Icons.Rounded.Widgets, Icons.Outlined.Widgets),
}

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val initialTabIdx = intent?.getIntExtra(Calendar3DWidgetProvider.EXTRA_INITIAL_TAB, 0) ?: 0
    if (savedInstanceState == null) {
      applyDeepLinkFromIntent(intent)
    }

    setContent {
      Utsav3DTheme(darkTheme = true) {
        Utsav3DRootScreen(
          viewModel = viewModel,
          initialTabIndex = initialTabIdx.coerceIn(0, AppTab.entries.lastIndex),
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.onSystemDateOrTimeChanged()
    viewModel.refreshWidgetCount()
  }

  override fun onPause() {
    super.onPause()
    viewModel.applyNowToHomeScreen()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    applyDeepLinkFromIntent(intent)
  }

  private fun applyDeepLinkFromIntent(intent: Intent?) {
    val pageName = intent?.getStringExtra(Calendar3DWidgetProvider.EXTRA_OPEN_PAGE) ?: return
    val parsedPage = runCatching { WidgetDeepLinkPage.valueOf(pageName) }.getOrDefault(WidgetDeepLinkPage.NONE)
    if (parsedPage != WidgetDeepLinkPage.NONE) {
      viewModel.openDetailPage(parsedPage)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Utsav3DRootScreen(
  viewModel: MainViewModel,
  initialTabIndex: Int,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var selectedTabIdx by rememberSaveable { mutableIntStateOf(initialTabIndex) }
  var showManualPinDialog by remember { mutableStateOf(false) }
  var showLangMenu by remember { mutableStateOf(false) }

  val currentTab = AppTab.entries[selectedTabIdx]
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val str = AppLocalization.strings(uiState.config.language)

  // Listen dynamically for device date/time/timezone changes while app is open
  DisposableEffect(context) {
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        viewModel.onSystemDateOrTimeChanged()
      }
    }
    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_DATE_CHANGED)
      addAction(Intent.ACTION_TIME_CHANGED)
      addAction(Intent.ACTION_TIMEZONE_CHANGED)
    }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    onDispose {
      runCatching { context.unregisterReceiver(receiver) }
    }
  }

  BackHandler(enabled = selectedTabIdx != 0 && uiState.activeDetailPage == WidgetDeepLinkPage.NONE) {
    selectedTabIdx = 0
  }

  val handlePinWidget: () -> Unit = {
    when (WidgetPinHelper.requestPinWidget(context)) {
      WidgetPinHelper.PinResult.Requested -> {
        scope.launch {
          snackbarHostState.showSnackbar("Confirm 'Add' in the system popup to place your 3D Widget on the Home Screen.")
        }
      }
      WidgetPinHelper.PinResult.UnsupportedLauncher -> {
        showManualPinDialog = true
      }
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xF5020203),
            Color(0xDE0A0B0F),
            Color(0xF5020203),
          ),
        ),
      ),
  ) {
    val isWideLayout = maxWidth >= 600.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Image(
                painter = painterResource(id = R.drawable.ic_launcher_table_cal_1795545190788),
                contentDescription = "Home Calendar 3D Icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .border(1.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = "Home ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
              Text(
                text = "Calendar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = FestiveGold,
              )
            }
          },
          actions = {
            // Instant 1-Tap Language Switcher in TopAppBar
            Box(modifier = Modifier.padding(end = 12.dp)) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0x990A0B0F),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { showLangMenu = true }
                  .testTag("topbar_language_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = str.languageLabel,
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(5.dp))
                  Text(
                    text = uiState.config.language.nativeName,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              DropdownMenu(
                expanded = showLangMenu,
                onDismissRequest = { showLangMenu = false },
              ) {
                AppLanguage.entries.forEach { lang ->
                  DropdownMenuItem(
                    text = { Text("${lang.nativeName} (${lang.shortLabel})") },
                    trailingIcon = {
                      if (uiState.config.language == lang) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricCyan)
                      }
                    },
                    onClick = {
                      showLangMenu = false
                      viewModel.setLanguage(lang)
                    },
                    modifier = Modifier.testTag("menu_lang_${lang.name.lowercase()}"),
                  )
                }
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xB8040507),
          ),
        )
      },
      bottomBar = {
        if (!isWideLayout) {
          NavigationBar(
            containerColor = Color(0xCC050608),
          ) {
            AppTab.entries.forEachIndexed { idx, tab ->
              val selected = idx == selectedTabIdx
              val tabTitle = when (tab) {
                AppTab.STUDIO -> str.tabStudio
                AppTab.FESTIVALS -> str.tabFestivals
                AppTab.WIDGET -> str.tabHomeWidget
              }
              NavigationBarItem(
                selected = selected && uiState.activeDetailPage == WidgetDeepLinkPage.NONE,
                onClick = {
                  viewModel.closeDetailPage()
                  selectedTabIdx = idx
                },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tabTitle,
                  )
                },
                label = { Text(tabTitle, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = ElectricCyan,
                  selectedTextColor = ElectricCyan,
                  indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isWideLayout) {
          NavigationRail(
            containerColor = Color(0xB8050608),
            modifier = Modifier.fillMaxHeight(),
          ) {
            AppTab.entries.forEachIndexed { idx, tab ->
              val selected = idx == selectedTabIdx
              val tabTitle = when (tab) {
                AppTab.STUDIO -> str.tabStudio
                AppTab.FESTIVALS -> str.tabFestivals
                AppTab.WIDGET -> str.tabHomeWidget
              }
              NavigationRailItem(
                selected = selected && uiState.activeDetailPage == WidgetDeepLinkPage.NONE,
                onClick = {
                  viewModel.closeDetailPage()
                  selectedTabIdx = idx
                },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tabTitle,
                  )
                },
                label = { Text(tabTitle) },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (uiState.activeDetailPage) {
            WidgetDeepLinkPage.MONTH_CALENDAR -> FullMonthCalendarPage(
              selectedDate = uiState.selectedDate,
              config = uiState.config,
              onSelectDate = viewModel::selectDate,
              onPreviewOnWidget = { date ->
                viewModel.selectDate(date)
                viewModel.closeDetailPage()
                selectedTabIdx = 0
                scope.launch {
                  snackbarHostState.showSnackbar("Previewing ${date.formattedFull(uiState.config.language)} on 3D Widget")
                }
              },
              onBack = viewModel::closeDetailPage,
            )

            WidgetDeepLinkPage.CURRENT_DETAILS -> CurrentFestivalDetailsPage(
              selectedDate = uiState.selectedDate,
              config = uiState.config,
              onStepDay = viewModel::stepDay,
              onResetToday = viewModel::resetToToday,
              onBack = viewModel::closeDetailPage,
            )

            WidgetDeepLinkPage.YEAR_UPCOMING -> FullYearUpcomingPage(
              anchorDate = uiState.selectedDate,
              config = uiState.config,
              onPreviewDateOnWidget = { date ->
                viewModel.selectDate(date)
                viewModel.closeDetailPage()
                selectedTabIdx = 0
                scope.launch {
                  snackbarHostState.showSnackbar("Previewing ${date.formattedFull(uiState.config.language)} on 3D Widget")
                }
              },
              onBack = viewModel::closeDetailPage,
            )

            WidgetDeepLinkPage.NONE -> when (currentTab) {
              AppTab.STUDIO -> StudioScreen(
                uiState = uiState,
                isWideLayout = isWideLayout,
                onUpdateConfig = viewModel::updateConfig,
                onSelectDate = viewModel::selectDate,
                onStepDay = viewModel::stepDay,
                onResetToday = viewModel::resetToToday,
                onCycleFlash = viewModel::cycleFlashItemManually,
                onRequestPinWidget = handlePinWidget,
                onApplyToHomeScreen = {
                  viewModel.applyNowToHomeScreen()
                  if (uiState.placedWidgetCount == 0) {
                    handlePinWidget()
                  } else {
                    scope.launch {
                      snackbarHostState.showSnackbar(str.appliedToHomeMsg)
                    }
                  }
                },
                onOpenMonthCalendar = { viewModel.openDetailPage(WidgetDeepLinkPage.MONTH_CALENDAR) },
                onOpenCurrentDetails = { viewModel.openDetailPage(WidgetDeepLinkPage.CURRENT_DETAILS) },
                onOpenYearUpcoming = { viewModel.openDetailPage(WidgetDeepLinkPage.YEAR_UPCOMING) },
              )

              AppTab.FESTIVALS -> FestivalsScreen(
                uiState = uiState,
                onSearchChange = viewModel::setSearchQuery,
                onCategoryFilterChange = viewModel::setCategoryFilter,
                onPreviewDateOnWidget = { date ->
                  viewModel.selectDate(date)
                  selectedTabIdx = 0
                  scope.launch {
                    snackbarHostState.showSnackbar("Previewing ${date.formattedFull(uiState.config.language)} on 3D Widget")
                  }
                },
              )

              AppTab.WIDGET -> HomeWidgetScreen(
                uiState = uiState,
                onRequestPinWidget = handlePinWidget,
                onForceSync = {
                  viewModel.forceSyncWidgets()
                  scope.launch {
                    snackbarHostState.showSnackbar("Home Screen 3D Widgets synced!")
                  }
                },
                onUpdateConfig = viewModel::updateConfig,
                onApplyPreset = { presetConfig ->
                  viewModel.updateConfig { presetConfig }
                  selectedTabIdx = 0
                  scope.launch {
                    snackbarHostState.showSnackbar("Applied 3D Widget preset & synced!")
                  }
                },
              )
            }
          }
        }
      }
    }
  }

  if (showManualPinDialog) {
    AlertDialog(
      onDismissRequest = { showManualPinDialog = false },
      title = { Text(str.add3DWidgetCta) },
      text = {
        Column {
          Text("Your launcher requires adding widgets from the Home Screen:")
          Text("\n1. Long-press an empty space on your phone's Home Screen.")
          Text("2. Tap 'Widgets' -> find 'Home Calendar'.")
          Text("3. Drag the 'Home Calendar' widget onto your Home Screen and resize freely.")
        }
      },
      confirmButton = {
        TextButton(onClick = { showManualPinDialog = false }) {
          Text("OK")
        }
      },
    )
  }
}
