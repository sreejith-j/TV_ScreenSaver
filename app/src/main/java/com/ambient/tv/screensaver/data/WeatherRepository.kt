package com.ambient.tv.screensaver.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

class WeatherRepository(context: Context) {
    private val prefs = PreferencesManager(context)

    suspend fun getWeather(forceRefresh: Boolean = false): WeatherData? = withContext(Dispatchers.IO) {
        if (!prefs.isWeatherEnabled) return@withContext null
        if (!forceRefresh && !prefs.shouldRefreshWeather()) {
            val cached = prefs.getCachedWeather()
            if (cached != null) return@withContext cached
        }

        try {
            var coords: Pair<Double, Double>?
            var city: String
            if (prefs.locationMode == LocationMode.MANUAL) {
                val manual = prefs.getManualLocation() ?: return@withContext prefs.getCachedWeather()
                coords = Pair(manual.first, manual.second)
                city = manual.third
            } else {
                coords = prefs.getCachedCoordinates()
                city = prefs.getCachedCity()
                if (coords == null || city.isEmpty()) {
                    val geo = fetchCoordinatesFromIp()
                    if (geo != null) {
                        coords = Pair(geo.first, geo.second)
                        city = geo.third
                        prefs.saveCoordinates(coords.first, coords.second, city)
                    }
                }
            }

            if (coords == null) {
                return@withContext prefs.getCachedWeather()
            }

            val weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=${coords.first}&longitude=${coords.second}&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,is_day&hourly=temperature_2m,precipitation_probability,weather_code&forecast_hours=12&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset&timezone=auto"
            val response = executeGet(weatherUrl, 5000) ?: return@withContext prefs.getCachedWeather()

            val json = JSONObject(response)
            val current = json.getJSONObject("current")
            val temp = current.getDouble("temperature_2m").toFloat()
            val feelsLike = current.optDouble("apparent_temperature", temp.toDouble()).toFloat()
            val humidity = current.optInt("relative_humidity_2m", 50)
            val code = current.getInt("weather_code")
            val isDayValue = current.optInt("is_day", -1)
            val isDay = if (isDayValue < 0) null else isDayValue == 1
            val currentTime = current.optString("time", "")

            val hourlyForecast = mutableListOf<HourlyForecast>()
            val hourly = json.optJSONObject("hourly")
            if (hourly != null) {
                val times = hourly.optJSONArray("time")
                val temperatures = hourly.optJSONArray("temperature_2m")
                val probabilities = hourly.optJSONArray("precipitation_probability")
                val codes = hourly.optJSONArray("weather_code")
                if (times != null && temperatures != null && probabilities != null && codes != null) {
                    val startIndex = (0 until times.length()).firstOrNull { times.optString(it) >= currentTime } ?: 0
                    for (index in startIndex until minOf(startIndex + 4, times.length(), temperatures.length(), probabilities.length(), codes.length())) {
                        hourlyForecast += HourlyForecast(
                            time = times.optString(index).substringAfter('T').take(5),
                            temperatureCelsius = temperatures.optDouble(index).toFloat(),
                            precipitationProbability = probabilities.optInt(index),
                            weatherCode = codes.optInt(index)
                        )
                    }
                }
            }

            var maxTemp = temp + 3f
            var minTemp = temp - 3f
            var sunrise: String? = null
            var sunset: String? = null
            if (json.has("daily")) {
                val daily = json.getJSONObject("daily")
                val maxArr = daily.optJSONArray("temperature_2m_max")
                val minArr = daily.optJSONArray("temperature_2m_min")
                if (maxArr != null && maxArr.length() > 0) {
                    maxTemp = maxArr.getDouble(0).toFloat()
                }
                if (minArr != null && minArr.length() > 0) {
                    minTemp = minArr.getDouble(0).toFloat()
                }
                sunrise = daily.optJSONArray("sunrise")?.optString(0)?.substringAfter('T')?.take(5)
                sunset = daily.optJSONArray("sunset")?.optString(0)?.substringAfter('T')?.take(5)
            }

            val weatherData = WeatherData(
                temperatureCelsius = temp,
                feelsLikeCelsius = feelsLike,
                tempMaxCelsius = maxTemp,
                tempMinCelsius = minTemp,
                humidityPercent = humidity,
                weatherCode = code,
                location = city,
                updatedAtMillis = System.currentTimeMillis(),
                isDay = isDay,
                sunrise = sunrise,
                sunset = sunset,
                hourlyForecast = hourlyForecast
            )

            prefs.saveWeather(weatherData)
            weatherData
        } catch (_: Exception) {
            prefs.getCachedWeather()
        }
    }

    suspend fun searchLocations(query: String): List<WeatherLocation> = withContext(Dispatchers.IO) {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return@withContext emptyList()
        try {
            val encodedQuery = URLEncoder.encode(normalizedQuery, "UTF-8")
            val language = Locale.getDefault().language.lowercase(Locale.ROOT)
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedQuery&count=8&language=$language&format=json"
            val response = executeGet(url, 5000) ?: return@withContext emptyList()
            val results = JSONObject(response).optJSONArray("results") ?: return@withContext emptyList()
            (0 until results.length()).mapNotNull { index ->
                val item = results.optJSONObject(index) ?: return@mapNotNull null
                if (!item.has("latitude") || !item.has("longitude")) return@mapNotNull null
                WeatherLocation(
                    name = item.optString("name"),
                    region = item.optString("admin1"),
                    country = item.optString("country"),
                    latitude = item.getDouble("latitude"),
                    longitude = item.getDouble("longitude")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchCoordinatesFromIp(): Triple<Double, Double, String>? {
        return try {
            val jsonStr = executeGet("https://ipwho.is/", 4000)
            if (jsonStr != null) {
                val json = JSONObject(jsonStr)
                if (json.optBoolean("success", true)) {
                    val lat = json.getDouble("latitude")
                    val lon = json.getDouble("longitude")
                    val city = json.optString("city", "Local")
                    return Triple(lat, lon, city)
                }
            }

            null
        } catch (_: Exception) {
            null
        }
    }

    private fun executeGet(urlStr: String, timeoutMs: Int): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = timeoutMs
            conn.readTimeout = timeoutMs
            conn.setRequestProperty("User-Agent", "AmbientTV/1.0")

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
