package com.ambient.tv.screensaver.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherEffectResolverTest {
    @Test
    fun mapsClearCloudFogRainSnowAndThunderCodes() {
        assertEquals(WeatherEffect.CLEAR, WeatherEffectResolver.resolve(0))
        assertEquals(WeatherEffect.CLOUDS, WeatherEffectResolver.resolve(3))
        assertEquals(WeatherEffect.FOG, WeatherEffectResolver.resolve(45))
        assertEquals(WeatherEffect.RAIN, WeatherEffectResolver.resolve(57))
        assertEquals(WeatherEffect.SNOW, WeatherEffectResolver.resolve(85))
        assertEquals(WeatherEffect.THUNDER, WeatherEffectResolver.resolve(99))
    }

    @Test
    fun unknownCodesFallBackToClouds() {
        assertEquals(WeatherEffect.CLOUDS, WeatherEffectResolver.resolve(-1))
    }
}
