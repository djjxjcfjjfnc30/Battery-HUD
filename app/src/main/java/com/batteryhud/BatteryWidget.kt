
package com.batteryhud

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews

class BatteryWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateBattery(context, manager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, BatteryWidget::class.java)
            )

            updateBattery(context, manager, ids)
        }
    }

    companion object {
        fun updateBattery(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray
        ) {
            val batteryIntent = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )

            val level = batteryIntent?.getIntExtra(
                BatteryManager.EXTRA_LEVEL, -1
            ) ?: -1

            val scale = batteryIntent?.getIntExtra(
                BatteryManager.EXTRA_SCALE, -1
            ) ?: -1

            val percentage = if (level >= 0 && scale > 0) {
                (level * 100) / scale
            } else {
                -1
            }

            for (id in ids) {
                val views = RemoteViews(
                    context.packageName,
                    R.layout.battery_widget
                )

                val text = if (percentage >= 0) {
                    "$percentage%"
                } else {
                    "--%"
                }

                views.setTextViewText(
                    R.id.battery_percentage,
                    text
                )

                manager.updateAppWidget(id, views)
            }
        }
    }
}
 
