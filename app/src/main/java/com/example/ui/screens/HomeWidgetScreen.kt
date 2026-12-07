package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLocalization
import com.example.model.AppLanguage
import com.example.model.FontStylePreset
import com.example.model.Icon3DStyle
import com.example.model.WidgetConfig
import com.example.model.WidgetLayoutDesign
import com.example.model.WidgetSizePreset
import com.example.model.WidgetThemeColor
import com.example.ui.MainUiState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldHoliday
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardElevated

@Composable
fun HomeWidgetScreen(
  uiState: MainUiState,
  onRequestPinWidget: () -> Unit,
  onForceSync: () -> Unit,
  onUpdateConfig: ((WidgetConfig) -> WidgetConfig) -> Unit,
  onApplyPreset: (WidgetConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  val str = AppLocalization.strings(uiState.config.language)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Primary Pin-to-Home Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color(0x9906070A),
      border = androidx.compose.foundation.BorderStroke(1.3.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .background(Brush.linearGradient(listOf(Color(0xAD090B10), Color(0x8C030406))))
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Widgets,
            contentDescription = str.tabHomeWidget,
            tint = ElectricCyan,
            modifier = Modifier.size(34.dp),
          )
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = str.tabHomeWidget,
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
            )
            Text(
              text = if (uiState.placedWidgetCount > 0) {
                "${uiState.placedWidgetCount} ${str.activeWidgetsPrefix}"
              } else {
                str.readyToAddWidget
              },
              style = MaterialTheme.typography.bodyMedium,
              color = if (uiState.placedWidgetCount > 0) EmeraldHoliday else FestiveGold,
            )
          }
        }

        Button(
          onClick = onRequestPinWidget,
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF041020)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("home_pin_widget_button"),
        ) {
          Icon(Icons.Rounded.Widgets, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(str.add3DWidgetCta, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
          onClick = onForceSync,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("home_sync_widget_button"),
        ) {
          Icon(Icons.Rounded.Sync, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(str.refreshWidgetsBtn)
        }
      }
    }

    // Language & Auto-Date Settings Card
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x9406070A),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Translate, contentDescription = str.languageLabel, tint = FestiveGold)
          Spacer(Modifier.width(8.dp))
          Text(str.languageLabel, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AppLanguage.entries.forEach { lang ->
            FilterChip(
              selected = uiState.config.language == lang,
              onClick = { onUpdateConfig { it.copy(language = lang) } },
              label = { Text("${lang.nativeName} (${lang.shortLabel})") },
              modifier = Modifier.testTag("home_lang_${lang.name.lowercase()}"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(str.autoLiveDateToggle, style = MaterialTheme.typography.bodyLarge, color = Color.White)
            Text(str.autoLiveDateDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(
            checked = uiState.config.autoLiveDate,
            onCheckedChange = { enabled -> onUpdateConfig { it.copy(autoLiveDate = enabled) } },
          )
        }
      }
    }

    Text(
      text = str.presetsHeading,
      style = MaterialTheme.typography.titleMedium,
      color = Color.White,
    )

    PresetCard(
      title = "Reference Crystal Diwali (Default)",
      subtitle = "Sapphire cyan bevels • 56% transparent glass • Festive script • Diya artwork",
      accent = ElectricCyan,
      onClick = {
        onApplyPreset(
          WidgetConfig(
            layoutDesign = WidgetLayoutDesign.CLASSIC_GLASS,
            themeColor = WidgetThemeColor.SAPPHIRE_CYAN,
            sizePreset = WidgetSizePreset.CLASSIC_4X2,
            glassTransparency = 0.56f,
            bevelGlowIntensity = 0.90f,
            cornerRadiusDp = 28f,
            text3DDepth = 0.80f,
            fontStyle = FontStylePreset.FESTIVE_SCRIPT,
            icon3DStyle = Icon3DStyle.GLASS_CALENDAR,
            language = uiState.config.language,
            autoLiveDate = uiState.config.autoLiveDate,
          ),
        )
      },
    )

    PresetCard(
      title = "Black Transparent Crystal Glass",
      subtitle = "Pure smoked black 72% transparent glass • Crisp white & gold 3D text",
      accent = Color(0xFFE2E8F0),
      onClick = {
        onApplyPreset(
          uiState.config.copy(
            layoutDesign = WidgetLayoutDesign.CLASSIC_GLASS,
            themeColor = WidgetThemeColor.OBSIDIAN_BLACK,
            glassTransparency = 0.72f,
            bevelGlowIntensity = 0.85f,
            text3DDepth = 0.90f,
            customLayoutHeightDp = 152f,
          ),
        )
      },
    )

    PresetCard(
      title = "Ultra-Transparent Crystal Glass",
      subtitle = "84% clear glass • High-contrast 3D shadow • Crystal Frost",
      accent = Color(0xFF67E8F9),
      onClick = {
        onApplyPreset(
          uiState.config.copy(
            layoutDesign = WidgetLayoutDesign.CLASSIC_GLASS,
            themeColor = WidgetThemeColor.CRYSTAL_FROST,
            glassTransparency = 0.84f,
            bevelGlowIntensity = 0.95f,
            text3DDepth = 0.95f,
            customLayoutHeightDp = 152f,
          ),
        )
      },
    )

    PresetCard(
      title = "Royal Golden Utsav & Panchang Pro",
      subtitle = "Warm gold glass glow • 3D Diya icon • Panchang Tithi bar",
      accent = FestiveGold,
      onClick = {
        onApplyPreset(
          uiState.config.copy(
            layoutDesign = WidgetLayoutDesign.PANCHANG_PRO,
            themeColor = WidgetThemeColor.ROYAL_GOLD,
            accentGoldColorHex = 0xFFFFF3C4,
            glassTransparency = 0.52f,
            icon3DStyle = Icon3DStyle.GOLDEN_DIYA,
            customLayoutHeightDp = 152f,
            customLayoutWidthFraction = 1.00f,
          ),
        )
      },
    )

    Text(
      text = str.homeFeaturesHeading,
      style = MaterialTheme.typography.titleMedium,
      color = Color.White,
    )

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0x8C06070A),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        FeatureBullet(Icons.Rounded.Schedule, "Live Real-Time Clock & Auto Midnight Date Update", "Ticks every minute with automatic midnight week-strip & Tithi rollover.")
        FeatureBullet(Icons.Rounded.AutoAwesome, "Auto-Flashing Hindu Festivals, Tithi & Holidays", "Continuously cycles upcoming festivals, Ekadashi/Purnima, and Indian holidays beside the festival artwork.")
        FeatureBullet(Icons.Rounded.CheckCircle, "Manual Home Screen Widget Controls", "Tap the week strip or '»' directly on your home screen widget to browse upcoming dates.")
      }
    }
  }
}

@Composable
private fun PresetCard(
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0x8C06070A),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() },
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
      Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun FeatureBullet(
  icon: ImageVector,
  title: String,
  description: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    Icon(icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(10.dp))
    Column {
      Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
      Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
