package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

object WidgetPinHelper {

  sealed class PinResult {
    data object Requested : PinResult()
    data object UnsupportedLauncher : PinResult()
  }

  fun requestPinWidget(context: Context): PinResult {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = AppWidgetManager.getInstance(context)
      if (manager.isRequestPinAppWidgetSupported) {
        val provider = ComponentName(context, Calendar3DWidgetProvider::class.java)
        val callbackIntent = Intent(context, Calendar3DWidgetProvider::class.java).apply {
          action = Calendar3DWidgetProvider.ACTION_REFRESH_WIDGETS
        }
        val successCallback = PendingIntent.getBroadcast(
          context,
          777,
          callbackIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val accepted = manager.requestPinAppWidget(provider, null, successCallback)
        if (accepted) return PinResult.Requested
      }
    }
    return PinResult.UnsupportedLauncher
  }
}
