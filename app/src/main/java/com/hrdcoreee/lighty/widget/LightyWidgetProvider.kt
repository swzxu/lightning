package com.hrdcoreee.lighty.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.hrdcoreee.lighty.MainActivity
import com.hrdcoreee.lighty.R
import com.hrdcoreee.lighty.ble.ConnectionState
import com.hrdcoreee.lighty.ble.LightyBleManager
import kotlin.math.roundToInt

/**
 * Smart home tile widget inspired by Apple Home / Google Home, styled in Material 3.
 * Supports horizontal compact (2x1) and square (2x2) tiles.
 */
class LightyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val bleManager = LightyBleManager.getInstance(context)
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val views = buildAdaptiveRemoteViews(context, bleManager, options)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val bleManager = LightyBleManager.getInstance(context)
        val views = buildAdaptiveRemoteViews(context, bleManager, newOptions)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val bleManager = LightyBleManager.getInstance(context)

        when (intent.action) {
            ACTION_TOGGLE_POWER -> {
                bleManager.togglePower()
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_POWER = "com.hrdcoreee.lighty.widget.ACTION_TOGGLE_POWER"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
            val componentName = ComponentName(context, LightyWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds == null || appWidgetIds.isEmpty()) return

            val bleManager = LightyBleManager.getInstance(context)
            for (appWidgetId in appWidgetIds) {
                val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
                val views = buildAdaptiveRemoteViews(context, bleManager, options)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun buildAdaptiveRemoteViews(
            context: Context,
            bleManager: LightyBleManager,
            options: Bundle? = null
        ): RemoteViews {
            val horizontalViews = RemoteViews(context.packageName, R.layout.widget_lighty)
            bindViews(horizontalViews, context, bleManager)

            val squareViews = RemoteViews(context.packageName, R.layout.widget_lighty_square)
            bindViews(squareViews, context, bleManager)

            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+ chooses the largest SizeF <= current widget size.
                // 1-row heights are ~70..115dp, so height >= 135dp strictly identifies 2-row square layouts.
                val viewMapping = mapOf(
                    SizeF(80f, 40f) to horizontalViews,   // 2x1 horizontal tile
                    SizeF(110f, 135f) to squareViews      // 2x2 square tile
                )
                RemoteViews(viewMapping)
            } else {
                val minHeight = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
                if (minHeight >= 135) squareViews else horizontalViews
            }
        }

        private fun bindViews(
            views: RemoteViews,
            context: Context,
            bleManager: LightyBleManager
        ) {
            // Card body click opens MainActivity
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

            // Power toggle action on bulb button
            val powerIntent = Intent(context, LightyWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_POWER
            }
            val powerPendingIntent = PendingIntent.getBroadcast(
                context,
                1,
                powerIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_power, powerPendingIntent)

            val bound = bleManager.boundDevice.value
            val isOn = bleManager.isOn.value
            val brightness = bleManager.value.value
            val connState = bleManager.connectionState.value

            // Device Name
            val title = bound?.name?.takeIf { it.isNotBlank() }
                ?: bound?.address
                ?: context.getString(R.string.app_name)
            views.setTextViewText(R.id.widget_device_name, title)

            // Status text (matching Apple Home / Google Home: e.g. "100%" when on, "Off" when off)
            val status = when {
                bound == null -> context.getString(R.string.widget_status_unbound)
                connState == ConnectionState.CONNECTING -> context.getString(R.string.widget_status_connecting)
                isOn -> "${(brightness * 100).roundToInt()}%"
                else -> context.getString(R.string.widget_status_off)
            }
            views.setTextViewText(R.id.widget_status_text, status)

            // Dynamic styling of bulb circle and text colors
            if (isOn) {
                val circleColor = com.hrdcoreee.lighty.ui.theme.getSafeTileAccentColor(
                    bleManager.hue.value,
                    bleManager.saturation.value,
                    bleManager.value.value
                )
                views.setInt(R.id.widget_power_bg, "setColorFilter", circleColor)
                views.setInt(R.id.widget_power_icon, "setColorFilter", android.graphics.Color.WHITE)
                views.setInt(
                    R.id.widget_device_name,
                    "setTextColor",
                    ContextCompat.getColor(context, R.color.widget_on_surface)
                )
                views.setInt(
                    R.id.widget_status_text,
                    "setTextColor",
                    ContextCompat.getColor(context, R.color.widget_on_surface_variant)
                )
            } else {
                val mutedBg = ContextCompat.getColor(context, R.color.widget_surface_container_high)
                val mutedIcon = ContextCompat.getColor(context, R.color.widget_outline)
                views.setInt(R.id.widget_power_bg, "setColorFilter", mutedBg)
                views.setInt(R.id.widget_power_icon, "setColorFilter", mutedIcon)
                views.setInt(
                    R.id.widget_device_name,
                    "setTextColor",
                    ContextCompat.getColor(context, R.color.widget_on_surface_variant)
                )
                views.setInt(
                    R.id.widget_status_text,
                    "setTextColor",
                    ContextCompat.getColor(context, R.color.widget_outline)
                )
            }
        }
    }
}
