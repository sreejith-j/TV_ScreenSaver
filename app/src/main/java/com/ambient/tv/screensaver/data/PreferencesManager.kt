package com.ambient.tv.screensaver.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ambient_tv_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_DISPLAY_MODE = "key_display_mode"
        const val KEY_ACCENT_THEME = "key_accent_theme"
        const val KEY_12_HOUR = "key_12_hour"
        const val KEY_IS_CELSIUS = "key_is_celsius"
        const val KEY_BURN_IN = "key_burn_in"
        const val KEY_AURA = "key_aura"
        const val KEY_PARTICLE_MODE = "key_particle_mode"
        const val KEY_DETAILED_WEATHER = "key_detailed_weather"
        const val KEY_NIGHT_DIMMER = "key_night_dimmer"
        const val KEY_NIGHT_DIM_PERCENT = "key_night_dim_percent"
        const val KEY_COMPACT_DATE = "key_compact_date"
        const val KEY_SHOW_SECONDS = "key_show_seconds"
        const val KEY_SCHEDULE_ENABLED = "key_schedule_enabled"
        const val KEY_NIGHT_START_MINUTE = "key_night_start_minute"
        const val KEY_DAY_START_MINUTE = "key_day_start_minute"
        const val KEY_NIGHT_DISPLAY_MODE = "key_night_display_mode"
        const val KEY_NIGHT_PARTICLE_MODE = "key_night_particle_mode"
        const val KEY_NIGHT_PROFILE_BRIGHTNESS = "key_night_profile_brightness"
        const val KEY_DISPLAY_SCALE_PERCENT = "key_display_scale_percent"
        const val KEY_PHOTO_SCENE_ENABLED = "key_photo_scene_enabled"
        const val KEY_PHOTO_URIS = "key_photo_uris"
        const val KEY_SYSTEM_DIMMING = "key_system_dimming"

        // Weather Cache Keys
        const val KEY_CACHED_TEMP = "key_cached_temp"
        const val KEY_CACHED_FEELS_LIKE = "key_cached_feels_like"
        const val KEY_CACHED_TEMP_MAX = "key_cached_temp_max"
        const val KEY_CACHED_TEMP_MIN = "key_cached_temp_min"
        const val KEY_CACHED_HUMIDITY = "key_cached_humidity"
        const val KEY_CACHED_CODE = "key_cached_code"
        const val KEY_CACHED_LOCATION = "key_cached_location"
        const val KEY_CACHED_CITY = "key_cached_city"
        const val KEY_CACHED_LAT = "key_cached_lat"
        const val KEY_CACHED_LON = "key_cached_lon"
        const val KEY_LAST_WEATHER_TIME = "key_last_weather_time"
        const val KEY_WEATHER_ENABLED = "key_weather_enabled"
        const val KEY_LOCATION_MODE = "key_location_mode"
        const val KEY_MANUAL_LAT = "key_manual_lat"
        const val KEY_MANUAL_LON = "key_manual_lon"
        const val KEY_MANUAL_CITY = "key_manual_city"
        const val KEY_SAVED_WEATHER_LOCATIONS = "key_saved_weather_locations"
        const val KEY_ACTIVE_WEATHER_LOCATION = "key_active_weather_location"
        const val KEY_CACHED_IS_DAY = "key_cached_is_day"
        const val KEY_CACHED_SUNRISE = "key_cached_sunrise"
        const val KEY_CACHED_SUNSET = "key_cached_sunset"
        const val KEY_CACHED_HOURLY = "key_cached_hourly"
    }

    var displayMode: DisplayMode
        get() = DisplayMode.fromId(prefs.getString(KEY_DISPLAY_MODE, DisplayMode.HORIZONTAL.id) ?: DisplayMode.HORIZONTAL.id)
        set(value) = prefs.edit().putString(KEY_DISPLAY_MODE, value.id).apply()

    var accentTheme: AccentTheme
        get() = AccentTheme.fromId(prefs.getString(KEY_ACCENT_THEME, AccentTheme.GOOGLE_BLUE.id) ?: AccentTheme.GOOGLE_BLUE.id)
        set(value) = prefs.edit().putString(KEY_ACCENT_THEME, value.id).apply()

    var is12HourFormat: Boolean
        get() = prefs.getBoolean(KEY_12_HOUR, true)
        set(value) = prefs.edit().putBoolean(KEY_12_HOUR, value).apply()

    var isCelsius: Boolean
        get() = prefs.getBoolean(KEY_IS_CELSIUS, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_CELSIUS, value).apply()

    var isBurnInProtectionEnabled: Boolean
        get() = prefs.getBoolean(KEY_BURN_IN, true)
        set(value) = prefs.edit().putBoolean(KEY_BURN_IN, value).apply()

    var isAuraEnabled: Boolean
        get() = prefs.getBoolean(KEY_AURA, true)
        set(value) = prefs.edit().putBoolean(KEY_AURA, value).apply()

    var particleMode: ParticleMode
        get() = ParticleMode.fromId(prefs.getString(KEY_PARTICLE_MODE, ParticleMode.AUTO.id) ?: ParticleMode.AUTO.id)
        set(value) = prefs.edit().putString(KEY_PARTICLE_MODE, value.id).apply()

    var isDetailedWeather: Boolean
        get() = prefs.getBoolean(KEY_DETAILED_WEATHER, true)
        set(value) = prefs.edit().putBoolean(KEY_DETAILED_WEATHER, value).apply()

    var isNightDimmerEnabled: Boolean
        get() = nightDimPercent > 0
        set(value) { nightDimPercent = if (value) 42 else 0 }

    var nightDimPercent: Int
        get() = prefs.getInt(KEY_NIGHT_DIM_PERCENT, if (prefs.getBoolean(KEY_NIGHT_DIMMER, true)) 42 else 0)
        set(value) {
            prefs.edit().putInt(KEY_NIGHT_DIM_PERCENT, value.coerceIn(0, 100)).putBoolean(KEY_NIGHT_DIMMER, value > 0).apply()
        }

    fun cycleNightDimPercent() {
        nightDimPercent = when (nightDimPercent) {
            42 -> 30
            30 -> 55
            55 -> 0
            else -> 42
        }
    }

    var isCompactDate: Boolean
        get() = prefs.getBoolean(KEY_COMPACT_DATE, false)
        set(value) = prefs.edit().putBoolean(KEY_COMPACT_DATE, value).apply()

    var isSecondsEnabled: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SECONDS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_SECONDS, value).apply()

    var scheduleEnabled: Boolean
        get() = prefs.getBoolean(KEY_SCHEDULE_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_SCHEDULE_ENABLED, value).apply()

    var nightStartMinute: Int
        get() = prefs.getInt(KEY_NIGHT_START_MINUTE, 22 * 60).coerceIn(0, 1439)
        set(value) = prefs.edit().putInt(KEY_NIGHT_START_MINUTE, value.coerceIn(0, 1439)).apply()

    var dayStartMinute: Int
        get() = prefs.getInt(KEY_DAY_START_MINUTE, 7 * 60).coerceIn(0, 1439)
        set(value) = prefs.edit().putInt(KEY_DAY_START_MINUTE, value.coerceIn(0, 1439)).apply()

    var nightDisplayMode: DisplayMode
        get() = DisplayMode.fromId(prefs.getString(KEY_NIGHT_DISPLAY_MODE, DisplayMode.STACKED.id) ?: DisplayMode.STACKED.id)
        set(value) = prefs.edit().putString(KEY_NIGHT_DISPLAY_MODE, value.id).apply()

    var nightParticleMode: ParticleMode
        get() = ParticleMode.fromId(prefs.getString(KEY_NIGHT_PARTICLE_MODE, ParticleMode.OFF.id) ?: ParticleMode.OFF.id)
        set(value) = prefs.edit().putString(KEY_NIGHT_PARTICLE_MODE, value.id).apply()

    var nightProfileBrightness: Int
        get() = prefs.getInt(KEY_NIGHT_PROFILE_BRIGHTNESS, 28).coerceIn(0, 100)
        set(value) = prefs.edit().putInt(KEY_NIGHT_PROFILE_BRIGHTNESS, value.coerceIn(0, 100)).apply()

    var displayScalePercent: Int
        get() = prefs.getInt(KEY_DISPLAY_SCALE_PERCENT, 100).coerceIn(75, 115)
        set(value) = prefs.edit().putInt(KEY_DISPLAY_SCALE_PERCENT, value.coerceIn(75, 115)).apply()

    var isPhotoSceneEnabled: Boolean
        get() = prefs.getBoolean(KEY_PHOTO_SCENE_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_PHOTO_SCENE_ENABLED, value).apply()

    var allowSystemScreenDimming: Boolean
        get() = prefs.getBoolean(KEY_SYSTEM_DIMMING, false)
        set(value) = prefs.edit().putBoolean(KEY_SYSTEM_DIMMING, value).apply()

    fun getPhotoUris(): List<String> = runCatching {
        val array = org.json.JSONArray(prefs.getString(KEY_PHOTO_URIS, "[]") ?: "[]")
        (0 until array.length()).map { array.getString(it) }
    }.getOrDefault(emptyList())

    fun setPhotoUris(uris: List<String>) {
        val array = org.json.JSONArray()
        uris.distinct().take(30).forEach(array::put)
        prefs.edit().putString(KEY_PHOTO_URIS, array.toString()).apply()
    }

    fun clearPhotoUris() {
        prefs.edit().remove(KEY_PHOTO_URIS).putBoolean(KEY_PHOTO_SCENE_ENABLED, false).apply()
    }

    fun cycleDisplayScalePercent() {
        displayScalePercent = when (displayScalePercent) {
            80 -> 90
            90 -> 100
            100 -> 110
            else -> 80
        }
    }

    fun isNightProfileActive(calendar: Calendar = Calendar.getInstance()): Boolean {
        if (!scheduleEnabled) return false
        val now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return ProfileSchedule.isNightProfileActive(nightStartMinute, dayStartMinute, now)
    }

    fun activeDisplayMode(calendar: Calendar = Calendar.getInstance()): DisplayMode =
        if (isNightProfileActive(calendar)) nightDisplayMode else displayMode

    fun activeParticleMode(calendar: Calendar = Calendar.getInstance()): ParticleMode =
        if (isNightProfileActive(calendar)) nightParticleMode else particleMode

    fun activeDimPercent(calendar: Calendar = Calendar.getInstance()): Int {
        if (scheduleEnabled) return if (isNightProfileActive(calendar)) nightProfileBrightness else 100
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return if (isNightDimmerEnabled && (hour >= 22 || hour < 7)) nightDimPercent else 100
    }

    fun formatScheduleMinute(minute: Int): String = String.format(
        java.util.Locale.getDefault(),
        "%02d:%02d",
        minute.coerceIn(0, 1439) / 60,
        minute.coerceIn(0, 1439) % 60
    )

    fun cycleNightProfileBrightness() {
        nightProfileBrightness = when (nightProfileBrightness) {
            28 -> 15
            15 -> 40
            40 -> 0
            else -> 28
        }
    }

    var isWeatherEnabled: Boolean
        get() = prefs.getBoolean(KEY_WEATHER_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_WEATHER_ENABLED, value).apply()

    var locationMode: LocationMode
        get() = LocationMode.fromId(prefs.getString(KEY_LOCATION_MODE, LocationMode.AUTO.id) ?: LocationMode.AUTO.id)
        set(value) = prefs.edit().putString(KEY_LOCATION_MODE, value.id).apply()

    fun getCachedWeather(): WeatherData? {
        val temp = prefs.getFloat(KEY_CACHED_TEMP, -999f)
        if (temp == -999f) return null
        val updatedAt = prefs.getLong(KEY_LAST_WEATHER_TIME, 0L)
        if (updatedAt == 0L || System.currentTimeMillis() - updatedAt > 12 * 60 * 60 * 1000L) return null
        val feels = prefs.getFloat(KEY_CACHED_FEELS_LIKE, temp)
        val max = prefs.getFloat(KEY_CACHED_TEMP_MAX, temp + 4f)
        val min = prefs.getFloat(KEY_CACHED_TEMP_MIN, temp - 4f)
        val humidity = prefs.getInt(KEY_CACHED_HUMIDITY, 50)
        val code = prefs.getInt(KEY_CACHED_CODE, 0)
        val loc = prefs.getString(KEY_CACHED_LOCATION, "") ?: ""
        val isDayValue = prefs.getInt(KEY_CACHED_IS_DAY, -1)
        val isDay = if (isDayValue < 0) null else isDayValue == 1
        val sunrise = prefs.getString(KEY_CACHED_SUNRISE, null)
        val sunset = prefs.getString(KEY_CACHED_SUNSET, null)
        val hourlyForecast = runCatching {
            val array = org.json.JSONArray(prefs.getString(KEY_CACHED_HOURLY, "[]") ?: "[]")
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                HourlyForecast(
                    time = item.getString("time"),
                    temperatureCelsius = item.getDouble("temperature").toFloat(),
                    precipitationProbability = item.getInt("precipitation"),
                    weatherCode = item.getInt("code")
                )
            }
        }.getOrDefault(emptyList())
        return WeatherData(temp, feels, max, min, humidity, code, loc, updatedAt, isDay, sunrise, sunset, hourlyForecast)
    }

    fun saveWeather(data: WeatherData) {
        val hourly = org.json.JSONArray().apply {
            data.hourlyForecast.forEach { forecast ->
                put(org.json.JSONObject()
                    .put("time", forecast.time)
                    .put("temperature", forecast.temperatureCelsius)
                    .put("precipitation", forecast.precipitationProbability)
                    .put("code", forecast.weatherCode))
            }
        }
        prefs.edit()
            .putFloat(KEY_CACHED_TEMP, data.temperatureCelsius)
            .putFloat(KEY_CACHED_FEELS_LIKE, data.feelsLikeCelsius)
            .putFloat(KEY_CACHED_TEMP_MAX, data.tempMaxCelsius)
            .putFloat(KEY_CACHED_TEMP_MIN, data.tempMinCelsius)
            .putInt(KEY_CACHED_HUMIDITY, data.humidityPercent)
            .putInt(KEY_CACHED_CODE, data.weatherCode)
            .putString(KEY_CACHED_LOCATION, data.location)
            .putInt(KEY_CACHED_IS_DAY, data.isDay?.let { if (it) 1 else 0 } ?: -1)
            .putString(KEY_CACHED_SUNRISE, data.sunrise)
            .putString(KEY_CACHED_SUNSET, data.sunset)
            .putString(KEY_CACHED_HOURLY, hourly.toString())
            .putLong(KEY_LAST_WEATHER_TIME, System.currentTimeMillis())
            .apply()
    }

    fun getCachedCoordinates(): Pair<Double, Double>? {
        val lat = prefs.getString(KEY_CACHED_LAT, null)?.toDoubleOrNull()
        val lon = prefs.getString(KEY_CACHED_LON, null)?.toDoubleOrNull()
        return if (lat != null && lon != null) Pair(lat, lon) else null
    }

    fun saveCoordinates(lat: Double, lon: Double, city: String) {
        prefs.edit()
            .putString(KEY_CACHED_LAT, lat.toString())
            .putString(KEY_CACHED_LON, lon.toString())
            .putString(KEY_CACHED_CITY, city)
            .apply()
    }

    fun getCachedCity(): String {
        return prefs.getString(KEY_CACHED_CITY, "") ?: ""
    }

    fun clearAutomaticCoordinates() {
        prefs.edit().remove(KEY_CACHED_LAT).remove(KEY_CACHED_LON).remove(KEY_CACHED_CITY).apply()
    }

    fun clearCachedForecast() {
        prefs.edit()
            .remove(KEY_CACHED_TEMP).remove(KEY_CACHED_FEELS_LIKE)
            .remove(KEY_CACHED_TEMP_MAX).remove(KEY_CACHED_TEMP_MIN)
            .remove(KEY_CACHED_HUMIDITY).remove(KEY_CACHED_CODE)
            .remove(KEY_CACHED_LOCATION).remove(KEY_LAST_WEATHER_TIME)
            .remove(KEY_CACHED_IS_DAY).remove(KEY_CACHED_SUNRISE).remove(KEY_CACHED_SUNSET)
            .remove(KEY_CACHED_HOURLY).apply()
    }

    fun saveManualLocation(latitude: Double, longitude: Double, city: String) {
        saveWeatherLocation(WeatherLocation(city, "", "", latitude, longitude))
    }

    fun saveWeatherLocation(location: WeatherLocation) {
        prefs.edit()
            .putString(KEY_MANUAL_LAT, location.latitude.toString())
            .putString(KEY_MANUAL_LON, location.longitude.toString())
            .putString(KEY_MANUAL_CITY, location.label)
            .putString(KEY_ACTIVE_WEATHER_LOCATION, location.id)
            .apply()

        val locations = getSavedWeatherLocations().toMutableList()
        val existingIndex = locations.indexOfFirst { it.id == location.id }
        if (existingIndex >= 0) locations[existingIndex] = location else locations.add(0, location)
        val retained = locations.take(5)
        val json = org.json.JSONArray().apply {
            retained.forEach { saved ->
                put(org.json.JSONObject()
                    .put("name", saved.name)
                    .put("region", saved.region)
                    .put("country", saved.country)
                    .put("latitude", saved.latitude)
                    .put("longitude", saved.longitude))
            }
        }
        prefs.edit().putString(KEY_SAVED_WEATHER_LOCATIONS, json.toString()).apply()
    }

    fun clearManualLocation() {
        prefs.edit().remove(KEY_MANUAL_LAT).remove(KEY_MANUAL_LON).remove(KEY_MANUAL_CITY).apply()
    }

    fun getManualLocation(): Triple<Double, Double, String>? {
        val activeId = prefs.getString(KEY_ACTIVE_WEATHER_LOCATION, null)
        val activeLocation = getSavedWeatherLocations().firstOrNull { it.id == activeId }
        if (activeLocation != null) return Triple(activeLocation.latitude, activeLocation.longitude, activeLocation.label)
        val latitude = prefs.getString(KEY_MANUAL_LAT, null)?.toDoubleOrNull() ?: return null
        val longitude = prefs.getString(KEY_MANUAL_LON, null)?.toDoubleOrNull() ?: return null
        val city = prefs.getString(KEY_MANUAL_CITY, null)?.takeIf { it.isNotBlank() } ?: return null
        return Triple(latitude, longitude, city)
    }

    fun getSavedWeatherLocations(): List<WeatherLocation> = runCatching {
        val array = org.json.JSONArray(prefs.getString(KEY_SAVED_WEATHER_LOCATIONS, "[]"))
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            WeatherLocation(
                name = item.optString("name"),
                region = item.optString("region"),
                country = item.optString("country"),
                latitude = item.optDouble("latitude", Double.NaN),
                longitude = item.optDouble("longitude", Double.NaN)
            ).takeIf { it.latitude.isFinite() && it.longitude.isFinite() }
        }
    }.getOrDefault(emptyList())

    fun setActiveWeatherLocation(location: WeatherLocation) {
        prefs.edit()
            .putString(KEY_ACTIVE_WEATHER_LOCATION, location.id)
            .putString(KEY_MANUAL_LAT, location.latitude.toString())
            .putString(KEY_MANUAL_LON, location.longitude.toString())
            .putString(KEY_MANUAL_CITY, location.label)
            .apply()
    }

    fun clearWeatherData() {
        prefs.edit()
            .remove(KEY_CACHED_TEMP).remove(KEY_CACHED_FEELS_LIKE)
            .remove(KEY_CACHED_TEMP_MAX).remove(KEY_CACHED_TEMP_MIN)
            .remove(KEY_CACHED_HUMIDITY).remove(KEY_CACHED_CODE)
            .remove(KEY_CACHED_LOCATION).remove(KEY_CACHED_CITY).remove(KEY_CACHED_LAT).remove(KEY_CACHED_LON)
            .remove(KEY_LAST_WEATHER_TIME).remove(KEY_MANUAL_LAT).remove(KEY_MANUAL_LON)
            .remove(KEY_MANUAL_CITY).remove(KEY_SAVED_WEATHER_LOCATIONS)
            .remove(KEY_ACTIVE_WEATHER_LOCATION).remove(KEY_CACHED_IS_DAY)
            .remove(KEY_CACHED_SUNRISE).remove(KEY_CACHED_SUNSET).remove(KEY_CACHED_HOURLY).apply()
    }

    fun getLastWeatherUpdateTime(): Long = prefs.getLong(KEY_LAST_WEATHER_TIME, 0L)

    fun shouldRefreshWeather(): Boolean {
        val last = prefs.getLong(KEY_LAST_WEATHER_TIME, 0L)
        // Refresh every 30 minutes
        return (System.currentTimeMillis() - last) > 30 * 60 * 1000
    }
}
