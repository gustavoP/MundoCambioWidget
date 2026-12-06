package com.mundocambio.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import java.text.NumberFormat
import java.util.Locale

class WorldClockWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return CountryRemoteViewsFactory(applicationContext)
    }
}

private class CountryRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private var entries: List<CountryEntry> = emptyList()
    private val ptBr = Locale("pt", "BR")

    override fun onCreate() {
        entries = WidgetPrefs.getCountries(context)
    }

    override fun onDataSetChanged() {
        entries = WidgetPrefs.getCountries(context)
    }

    override fun onDestroy() {
        entries = emptyList()
    }

    override fun getCount(): Int = entries.size

    override fun getViewAt(position: Int): RemoteViews {
        val entry = entries[position]
        val views = RemoteViews(context.packageName, R.layout.widget_country_item)

        views.setTextViewText(R.id.tv_code, entry.code)
        views.setTextViewText(R.id.tv_city, entry.city)

        views.setString(R.id.tc_time, "setTimeZone", entry.timeZoneId)
        views.setString(R.id.tc_date, "setTimeZone", entry.timeZoneId)

        val fxText = if (entry.isBase || entry.currencyCode == "BRL") {
            "Moeda base · BRL"
        } else {
            val rate = WidgetPrefs.getRateToBrl(context, entry.currencyCode)
            if (rate != null) {
                val intFmt = NumberFormat.getIntegerInstance(ptBr)
                val brlFmt = NumberFormat.getNumberInstance(ptBr).apply {
                    minimumFractionDigits = 2
                    maximumFractionDigits = 2
                }
                val totalBrl = entry.roundAmount * rate
                "${entry.currencySymbol} ${intFmt.format(entry.roundAmount)} = R$ ${brlFmt.format(totalBrl)}"
            } else {
                "${entry.currencySymbol} ${entry.roundAmount} = --"
            }
        }
        views.setTextViewText(R.id.tv_fx, fxText)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = false
}
