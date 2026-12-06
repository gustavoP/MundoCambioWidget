package com.mundocambio.widget

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

object ExchangeRateFetcher {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchAsync(context: Context, onComplete: ((Boolean) -> Unit)? = null) {
        val appContext = context.applicationContext
        executor.execute {
            var success = false
            try {
                val url = URL("https://open.er-api.com/v6/latest/BRL")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                }
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    if (json.optString("result") == "success") {
                        val ratesObj = json.getJSONObject("rates")
                        val map = mutableMapOf<String, Double>()
                        val keys = ratesObj.keys()
                        while (keys.hasNext()) {
                            val code = keys.next()
                            val brlToForeign = ratesObj.optDouble(code, 0.0)
                            if (brlToForeign > 0.0) {
                                map[code] = 1.0 / brlToForeign
                            }
                        }
                        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        WidgetPrefs.saveRatesToBrl(appContext, map, "Câmbio: $timeStr")
                        success = true
                    }
                }
                conn.disconnect()
            } catch (_: Exception) {
                success = false
            }

            WorldClockWidgetProvider.notifyAllWidgets(appContext)
            onComplete?.invoke(success)
        }
    }
}
