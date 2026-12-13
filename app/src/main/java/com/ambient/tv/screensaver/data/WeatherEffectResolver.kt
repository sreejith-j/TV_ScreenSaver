package com.ambient.tv.screensaver.data

enum class WeatherEffect {
    CLEAR,
    CLOUDS,
    FOG,
    RAIN,
    SNOW,
    THUNDER
}

object WeatherEffectResolver {
    fun resolve(weatherCode: Int): WeatherEffect = when (weatherCode) {
        0 -> WeatherEffect.CLEAR
        1, 2, 3 -> WeatherEffect.CLOUDS
        45, 48 -> WeatherEffect.FOG
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherEffect.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherEffect.SNOW
        95, 96, 99 -> WeatherEffect.THUNDER
        else -> WeatherEffect.CLOUDS
    }
}
