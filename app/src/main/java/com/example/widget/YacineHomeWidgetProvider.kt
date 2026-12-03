package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.core.HardwareHelpers
import com.example.domain.ServiceCatalog

class YacineHomeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val openNow = ServiceCatalog.isWorkingHoursNow()
        val statusText = if (openNow) {
            "متاح الآن في تندوف • 08:00 - 19:00"
        } else {
            "خارج أوقات العمل • خدمة الطوارئ متاحة"
        }

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.yacine_home_widget)
            views.setTextViewText(R.id.widget_status, statusText)

            val bookIntent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.ACTION_OPEN_BOOKING"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val bookPendingIntent = PendingIntent.getActivity(
                context,
                101,
                bookIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_book, bookPendingIntent)

            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${HardwareHelpers.PHONE_DISPLAY}"))
            val dialPendingIntent = PendingIntent.getActivity(
                context,
                102,
                dialIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_call, dialPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
