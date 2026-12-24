package com.amrit.jaago.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.widget.RemoteViews
import com.amrit.jaago.MainActivity
import com.amrit.jaago.R
import com.amrit.jaago.alarm.AlarmScheduler
import com.amrit.jaago.model.AlarmStore
import com.amrit.jaago.model.Now

class NextAlarmWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        AlarmStore.init(context)
        val views = build(context)
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    override fun onEnabled(context: Context) {
        AlarmStore.init(context)
    }

    companion object {

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, NextAlarmWidget::class.java))
            if (ids.isNullOrEmpty()) return
            AlarmStore.init(context)
            val views = build(context)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private fun build(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_next_alarm)
            val is24 = DateFormat.is24HourFormat(context)
            val now = Now.millis()
            val next = AlarmScheduler.nextUp(now)

            if (next != null) {
                val (alarm, at) = next
                views.setTextViewText(R.id.widget_time, alarm.clockFull(is24))
                views.setTextViewText(R.id.widget_sub, AlarmScheduler.ringsInText(at, now))
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_alarm_on_fill)
            } else {
                views.setTextViewText(R.id.widget_time, "No alarm")
                views.setTextViewText(R.id.widget_sub, "Tap to set one")
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_alarm)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            return views
        }
    }
}
