package com.mundocambio.widget

import org.json.JSONArray
import org.json.JSONObject

data class CountryEntry(
    val id: String,
    val code: String,
    val city: String,
    val timeZoneId: String,
    val currencyCode: String,
    val currencySymbol: String,
    val roundAmount: Long,
    val isBase: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("code", code)
        put("city", city)
        put("timeZoneId", timeZoneId)
        put("currencyCode", currencyCode)
        put("currencySymbol", currencySymbol)
        put("roundAmount", roundAmount)
        put("isBase", isBase)
    }

    companion object {
        fun fromJson(obj: JSONObject): CountryEntry = CountryEntry(
            id = obj.getString("id"),
            code = obj.getString("code"),
            city = obj.getString("city"),
            timeZoneId = obj.getString("timeZoneId"),
            currencyCode = obj.getString("currencyCode"),
            currencySymbol = obj.getString("currencySymbol"),
            roundAmount = obj.getLong("roundAmount"),
            isBase = obj.optBoolean("isBase", false)
        )

        fun listToJson(list: List<CountryEntry>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(raw: String): List<CountryEntry> {
            val arr = JSONArray(raw)
            val result = mutableListOf<CountryEntry>()
            for (i in 0 until arr.length()) {
                result.add(fromJson(arr.getJSONObject(i)))
            }
            return result
        }

        fun defaultCountries(): List<CountryEntry> = listOf(
            CountryEntry("br", "BR", "Brasília", "America/Sao_Paulo", "BRL", "R$", 1, isBase = true),
            CountryEntry("jp", "JP", "Tóquio", "Asia/Tokyo", "JPY", "¥", 1000),
            CountryEntry("uk", "UK", "Londres", "Europe/London", "GBP", "£", 10)
        )

        fun catalog(): List<CountryEntry> = listOf(
            CountryEntry("br", "BR", "Brasília", "America/Sao_Paulo", "BRL", "R$", 1, isBase = true),
            CountryEntry("jp", "JP", "Tóquio", "Asia/Tokyo", "JPY", "¥", 1000),
            CountryEntry("uk", "UK", "Londres", "Europe/London", "GBP", "£", 10),
            CountryEntry("us_ny", "US", "Nova York", "America/New_York", "USD", "US$", 10),
            CountryEntry("us_la", "US", "Los Angeles", "America/Los_Angeles", "USD", "US$", 10),
            CountryEntry("pt", "PT", "Lisboa", "Europe/Lisbon", "EUR", "€", 10),
            CountryEntry("fr", "FR", "Paris", "Europe/Paris", "EUR", "€", 10),
            CountryEntry("de", "DE", "Berlim", "Europe/Berlin", "EUR", "€", 10),
            CountryEntry("es", "ES", "Madri", "Europe/Madrid", "EUR", "€", 10),
            CountryEntry("ch", "CH", "Zurique", "Europe/Zurich", "CHF", "CHF", 10),
            CountryEntry("ca", "CA", "Toronto", "America/Toronto", "CAD", "C$", 10),
            CountryEntry("au", "AU", "Sydney", "Australia/Sydney", "AUD", "A$", 10),
            CountryEntry("cn", "CN", "Xangai", "Asia/Shanghai", "CNY", "¥", 100),
            CountryEntry("kr", "KR", "Seul", "Asia/Seoul", "KRW", "₩", 10000),
            CountryEntry("ar", "AR", "Buenos Aires", "America/Argentina/Buenos_Aires", "ARS", "ARS", 1000),
            CountryEntry("cl", "CL", "Santiago", "America/Santiago", "CLP", "CLP", 10000),
            CountryEntry("mx", "MX", "Cidade do México", "America/Mexico_City", "MXN", "MX$", 100),
            CountryEntry("ae", "AE", "Dubai", "Asia/Dubai", "AED", "AED", 100)
        )
    }
}
