package com.mundocambio.widget

import android.content.Context
import org.json.JSONObject

object WidgetPrefs {
    private const val PREFS_NAME = "mundo_cambio_prefs"
    private const val KEY_COUNTRIES = "countries_json"
    private const val KEY_RATES = "rates_to_brl_json"
    private const val KEY_LAST_SYNC = "last_sync_label"

    private val FALLBACK_RATES_TO_BRL = mapOf(
        "BRL" to 1.0,
        "JPY" to 0.0355,
        "GBP" to 7.4076,
        "USD" to 5.7021,
        "EUR" to 6.15,
        "CHF" to 6.45,
        "CAD" to 4.05,
        "AUD" to 3.70,
        "CNY" to 0.79,
        "KRW" to 0.0041,
        "ARS" to 0.0056,
        "CLP" to 0.0058,
        "MXN" to 0.28,
        "AED" to 1.55
    )

    fun getCountries(context: Context): List<CountryEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_COUNTRIES, null)
        if (raw.isNullOrBlank()) {
            val defaults = CountryEntry.defaultCountries()
            saveCountries(context, defaults)
            return defaults
        }
        return try {
            CountryEntry.listFromJson(raw)
        } catch (_: Exception) {
            CountryEntry.defaultCountries()
        }
    }

    fun saveCountries(context: Context, list: List<CountryEntry>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COUNTRIES, CountryEntry.listToJson(list))
            .apply()
    }

    fun saveRatesToBrl(context: Context, rates: Map<String, Double>, syncLabel: String) {
        val obj = JSONObject()
        rates.forEach { (k, v) -> obj.put(k, v) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RATES, obj.toString())
            .putString(KEY_LAST_SYNC, syncLabel)
            .apply()
    }

    fun getRateToBrl(context: Context, currencyCode: String): Double? {
        if (currencyCode == "BRL") return 1.0
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_RATES, null)
        if (!raw.isNullOrBlank()) {
            try {
                val obj = JSONObject(raw)
                if (obj.has(currencyCode)) {
                    return obj.getDouble(currencyCode)
                }
            } catch (_: Exception) { }
        }
        return FALLBACK_RATES_TO_BRL[currencyCode]
    }

    fun getLastSync(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_SYNC, "Base local") ?: "Base local"
    }
}
