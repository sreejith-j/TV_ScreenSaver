package com.ambient.tv.screensaver.ui

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.net.Uri
import android.graphics.BitmapFactory
import com.ambient.tv.screensaver.R
import com.ambient.tv.screensaver.data.DisplayMode
import com.ambient.tv.screensaver.data.ParticleMode
import com.ambient.tv.screensaver.data.PreferencesManager
import com.ambient.tv.screensaver.data.WeatherData
import com.ambient.tv.screensaver.data.WeatherRepository
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class AmbientDisplayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val prefs = PreferencesManager(context)
    private val weatherRepo = WeatherRepository(context)
    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val handler = Handler(Looper.getMainLooper())
    private var burnInProtector: BurnInProtector? = null

    // Views
    private lateinit var contentContainer: View
    private lateinit var photoSceneImage: ImageView
    private lateinit var auraView: AmbientAuraView
    private lateinit var particleView: WeatherParticleView

    private lateinit var layoutHorizontal: View
    private lateinit var layoutStacked: View
    private lateinit var layoutAnalog: View
    private lateinit var layoutDotMatrix: View

    private lateinit var tvClockHorizontal: TextView
    private lateinit var tvAmPm: TextView
    private lateinit var tvClockHours: TextView
    private lateinit var tvClockMinutes: TextView
    private lateinit var analogClockView: AmbientAnalogClockView
    private lateinit var tvClockDotMatrix: AmbientDotMatrixClockView
    private lateinit var tvAmPmDotMatrix: TextView

    private lateinit var tvDate: TextView
    private lateinit var ivWeatherIcon: ImageView
    private lateinit var tvTemperature: TextView
    private lateinit var tvWeatherSubtitle: TextView
    private lateinit var tvWeatherDetails: TextView
    private lateinit var tvWeatherStatus: TextView
    private lateinit var tvWeatherAttribution: TextView
    private lateinit var tvSunriseSunset: TextView
    private lateinit var hourlyForecastContainer: LinearLayout
    private lateinit var weatherDivider: View
    private var currentWeather: WeatherData? = null
    private var appliedAccentColor: Int = 0
    private var appliedDisplayMode: DisplayMode? = null
    private var appliedParticleMode: ParticleMode? = null
    private var inlinePreviewScale: Float? = null
    private var ambientRunning = false
    private var photoIndex = 0
    private val photoRunnable = object : Runnable {
        override fun run() { showNextPhoto(); handler.postDelayed(this, 30_000L) }
    }

    private val tickerRunnable = object : Runnable {
        override fun run() {
            updateDisplay()
            val now = System.currentTimeMillis()
            // If dot matrix shows seconds, tick every second; else tick on minute boundaries
            val interval = if (activeDisplayMode() == DisplayMode.DOT_MATRIX && prefs.isSecondsEnabled) {
                1000L - (now % 1000L)
            } else {
                60_000L - (now % 60_000L)
            }
            handler.postDelayed(this, interval)
        }
    }

    private val weatherRefreshRunnable = object : Runnable {
        override fun run() {
            if (!prefs.isWeatherEnabled) return
            fetchWeather()
            handler.postDelayed(this, 30 * 60 * 1000L)
        }
    }

    init {
        LayoutInflater.from(context).inflate(R.layout.view_ambient_display, this, true)
        initViews()
    }

    private fun initViews() {
        contentContainer = findViewById(R.id.ambientContentContainer)
        photoSceneImage = findViewById(R.id.photoSceneImage)
        auraView = findViewById(R.id.ambientAuraView)
        particleView = findViewById(R.id.weatherParticleView)

        layoutHorizontal = findViewById(R.id.layoutHorizontalClock)
        layoutStacked = findViewById(R.id.layoutStackedClock)
        layoutAnalog = findViewById(R.id.layoutAnalogClock)
        layoutDotMatrix = findViewById(R.id.layoutDotMatrixClock)

        tvClockHorizontal = findViewById(R.id.tvClockHorizontal)
        tvAmPm = findViewById(R.id.tvAmPm)
        tvClockHours = findViewById(R.id.tvClockHours)
        tvClockMinutes = findViewById(R.id.tvClockMinutes)
        analogClockView = findViewById(R.id.analogClockView)
        tvClockDotMatrix = findViewById(R.id.tvClockDotMatrix)
        tvAmPmDotMatrix = findViewById(R.id.tvAmPmDotMatrix)

        tvDate = findViewById(R.id.tvDate)
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvWeatherSubtitle = findViewById(R.id.tvWeatherSubtitle)
        tvWeatherDetails = findViewById(R.id.tvWeatherDetails)
        tvWeatherStatus = findViewById(R.id.tvWeatherStatus)
        tvWeatherAttribution = findViewById(R.id.tvWeatherAttribution)
        tvSunriseSunset = findViewById(R.id.tvSunriseSunset)
        hourlyForecastContainer = findViewById(R.id.hourlyForecastContainer)
        weatherDivider = findViewById(R.id.weatherDivider)

        burnInProtector = BurnInProtector(contentContainer)
    }

    fun startAmbient() {
        ambientRunning = true
        val cached = if (prefs.isWeatherEnabled) prefs.getCachedWeather() else null
        currentWeather = null
        applyThemeAndMode()
        updateDisplay()

        particleView.start()
        updatePhotoScene()

        handler.removeCallbacks(tickerRunnable)
        tickerRunnable.run()

        if (prefs.isBurnInProtectionEnabled && inlinePreviewScale == null) {
            burnInProtector?.start()
        }

        if (cached != null) {
            displayWeather(cached)
        } else if (!prefs.isWeatherEnabled) {
            setWeatherMetricsVisible(false)
            tvWeatherStatus.text = "Weather is off"
            tvWeatherStatus.visibility = View.VISIBLE
            tvWeatherAttribution.visibility = View.GONE
            tvWeatherSubtitle.visibility = View.GONE
            tvWeatherDetails.visibility = View.GONE
            tvSunriseSunset.visibility = View.GONE
            hourlyForecastContainer.visibility = View.GONE
        } else {
            setWeatherMetricsVisible(false)
            tvWeatherStatus.text = "Loading weather…"
            tvWeatherStatus.visibility = View.VISIBLE
            tvWeatherAttribution.visibility = View.GONE
            tvSunriseSunset.visibility = View.GONE
            hourlyForecastContainer.visibility = View.GONE
        }

        fetchWeather()
        handler.removeCallbacks(weatherRefreshRunnable)
        if (prefs.isWeatherEnabled) handler.postDelayed(weatherRefreshRunnable, 30 * 60 * 1000L)
    }

    fun stopAmbient() {
        ambientRunning = false
        handler.removeCallbacks(tickerRunnable)
        handler.removeCallbacks(weatherRefreshRunnable)
        handler.removeCallbacks(photoRunnable)
        burnInProtector?.stop()
        particleView.stop()
        coroutineScope.coroutineContext.cancelChildren()
    }

    fun destroy() {
        stopAmbient()
        coroutineScope.cancel()
    }

    private fun applyThemeAndMode() {
        val accentColor = prefs.accentTheme.getColor()

        // Apply colors
        tvAmPm.setTextColor(accentColor)
        tvClockMinutes.setTextColor(accentColor)
        tvClockDotMatrix.setDotColor(accentColor)
        analogClockView.setAccentColor(accentColor)

        // Aura & Particles
        auraView.setAuraColor(accentColor)
        auraView.setAuraEnabled(prefs.isAuraEnabled)
        appliedAccentColor = accentColor
        applyScheduledProfile()
    }

    private fun updateDisplay() {
        val calendar = Calendar.getInstance()
        applyScheduledProfile(calendar)
        updateAccentTheme()
        currentWeather?.let { updateWeatherStatus(it) }
        val contentScale = prefs.displayScalePercent / 100f * (inlinePreviewScale ?: 1f)
        contentContainer.scaleX = contentScale
        contentContainer.scaleY = contentScale
        val is12Hour = prefs.is12HourFormat

        val dimPercent = prefs.activeDimPercent(calendar)
        alpha = dimPercent / 100f

        // Date: "Saturday, Nov 14"
        val datePattern = if (prefs.isCompactDate) "EEE, MMM d" else "EEEE, MMM d"
        val dateFormat = SimpleDateFormat(datePattern, Locale.getDefault())
        tvDate.text = dateFormat.format(calendar.time)

        when (activeDisplayMode(calendar)) {
            DisplayMode.HORIZONTAL -> {
                val timePattern = if (is12Hour) "h:mm" else "HH:mm"
                val timeFormat = SimpleDateFormat(timePattern, Locale.getDefault())
                tvClockHorizontal.text = timeFormat.format(calendar.time)

                if (is12Hour) {
                    val amPmFormat = SimpleDateFormat("a", Locale.getDefault())
                    tvAmPm.text = amPmFormat.format(calendar.time).uppercase(Locale.getDefault())
                    tvAmPm.visibility = View.VISIBLE
                } else {
                    tvAmPm.visibility = View.GONE
                }
            }
            DisplayMode.STACKED -> {
                val hourPattern = if (is12Hour) "hh" else "HH"
                val hourFormat = SimpleDateFormat(hourPattern, Locale.getDefault())
                val minFormat = SimpleDateFormat("mm", Locale.getDefault())

                var hourStr = hourFormat.format(calendar.time)
                if (is12Hour && hourStr.startsWith("0")) {
                    hourStr = hourStr.substring(1)
                }
                tvClockHours.text = hourStr
                tvClockMinutes.text = minFormat.format(calendar.time)
            }
            DisplayMode.ANALOG -> {
                analogClockView.updateTime()
            }
            DisplayMode.DOT_MATRIX -> {
                val seconds = if (prefs.isSecondsEnabled) ":ss" else ""
                val dotPattern = (if (is12Hour) "hh:mm" else "HH:mm") + seconds
                val dotFormat = SimpleDateFormat(dotPattern, Locale.getDefault())
                tvClockDotMatrix.text = dotFormat.format(calendar.time)

                if (is12Hour) {
                    val amPmFormat = SimpleDateFormat("a", Locale.getDefault())
                    tvAmPmDotMatrix.text = amPmFormat.format(calendar.time).uppercase(Locale.getDefault())
                    tvAmPmDotMatrix.visibility = View.VISIBLE
                } else {
                    tvAmPmDotMatrix.visibility = View.GONE
                }
            }
        }
    }

    private fun fetchWeather() {
        coroutineScope.launch {
            val weather = weatherRepo.getWeather(forceRefresh = false)
            if (weather != null) {
                displayWeather(weather)
            } else if (prefs.isWeatherEnabled) {
                tvWeatherStatus.text = "Weather unavailable · check network or location"
                tvWeatherStatus.visibility = View.VISIBLE
            }
        }
    }

    private fun updateAccentTheme() {
        val accentColor = prefs.accentTheme.getColor()
        if (accentColor == appliedAccentColor) return
        appliedAccentColor = accentColor
        tvAmPm.setTextColor(accentColor)
        tvClockMinutes.setTextColor(accentColor)
        tvClockDotMatrix.setDotColor(accentColor)
        analogClockView.setAccentColor(accentColor)
        auraView.setAuraColor(accentColor)
    }

    private fun applyScheduledProfile(calendar: Calendar = Calendar.getInstance()) {
        val mode = activeDisplayMode(calendar)
        if (mode != appliedDisplayMode) {
            layoutHorizontal.visibility = if (mode == DisplayMode.HORIZONTAL) View.VISIBLE else View.GONE
            layoutStacked.visibility = if (mode == DisplayMode.STACKED) View.VISIBLE else View.GONE
            layoutAnalog.visibility = if (mode == DisplayMode.ANALOG) View.VISIBLE else View.GONE
            layoutDotMatrix.visibility = if (mode == DisplayMode.DOT_MATRIX) View.VISIBLE else View.GONE
            appliedDisplayMode = mode
        }

        val selectedParticleMode = prefs.activeParticleMode(calendar)
        val modeToApply = if (!prefs.isWeatherEnabled && selectedParticleMode == ParticleMode.AUTO) {
            ParticleMode.OFF
        } else selectedParticleMode
        if (modeToApply != appliedParticleMode) {
            particleView.setParticleMode(modeToApply)
            appliedParticleMode = modeToApply
        }
        particleView.setNightProfile(particleNightOverride(calendar))
    }

    private fun displayWeather(weather: WeatherData) {
        currentWeather = weather
        setWeatherMetricsVisible(true)
        val isC = prefs.isCelsius
        tvTemperature.text = weather.getFormattedTemp(isC)
        ivWeatherIcon.setImageResource(weather.getIconResId())

        particleView.setWeather(weather.weatherCode, weather.isDay)
        particleView.setNightProfile(particleNightOverride())

        val subtitle = if (weather.location.isNotEmpty()) {
            "${weather.getConditionDescription()} • ${weather.location}"
        } else {
            weather.getConditionDescription()
        }
        tvWeatherSubtitle.text = subtitle
        tvWeatherSubtitle.visibility = View.VISIBLE
        tvWeatherAttribution.visibility = View.VISIBLE
        tvWeatherAttribution.setOnClickListener {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/en/license"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
        updateWeatherStatus(weather)
        if (prefs.isDetailedWeather) {
            val details = "${weather.getFormattedFeelsLike(isC)}   •   ${weather.getFormattedHighLow(isC)}   •   💧 ${weather.humidityPercent}%"
            tvWeatherDetails.text = details
            tvWeatherDetails.visibility = View.VISIBLE
            tvSunriseSunset.text = listOfNotNull(
                weather.sunrise?.let { "Sunrise $it" },
                weather.sunset?.let { "Sunset $it" }
            ).joinToString("   •   ")
            tvSunriseSunset.visibility = if (tvSunriseSunset.text.isNotEmpty()) View.VISIBLE else View.GONE
            showHourlyForecast(weather, isC)
        } else {
            tvWeatherDetails.visibility = View.GONE
            tvSunriseSunset.visibility = View.GONE
            hourlyForecastContainer.visibility = View.GONE
        }
    }

    private fun showHourlyForecast(weather: WeatherData, isCelsius: Boolean) {
        hourlyForecastContainer.removeAllViews()
        if (weather.hourlyForecast.isEmpty()) {
            hourlyForecastContainer.visibility = View.GONE
            return
        }
        weather.hourlyForecast.forEach { forecast ->
            val label = TextView(context).apply {
                gravity = android.view.Gravity.CENTER
                text = "${forecast.time}\n${weather.getFormattedTemp(forecast.temperatureCelsius, isCelsius)}\n${forecast.precipitationProbability}% rain"
                setTextColor(resources.getColor(R.color.text_secondary))
                textSize = 12f
                setPadding(4, 4, 4, 4)
            }
            hourlyForecastContainer.addView(
                label,
                LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        hourlyForecastContainer.visibility = View.VISIBLE
    }

    private fun updateWeatherStatus(weather: WeatherData) {
        val ageMinutes = ((System.currentTimeMillis() - weather.updatedAtMillis).coerceAtLeast(0L) / 60_000L)
        tvWeatherStatus.text = when {
            weather.updatedAtMillis == 0L -> "Weather update time unknown"
            ageMinutes < 2 -> "Updated just now"
            ageMinutes < 60 -> "Updated ${ageMinutes}m ago${if (ageMinutes >= 30) " · may be stale" else ""}"
            else -> "Updated ${ageMinutes / 60}h ago · may be stale"
        }
        tvWeatherStatus.visibility = View.VISIBLE
    }

    private fun setWeatherMetricsVisible(visible: Boolean) {
        val visibility = if (visible) View.VISIBLE else View.GONE
        weatherDivider.visibility = visibility
        ivWeatherIcon.visibility = visibility
        tvTemperature.visibility = visibility
    }

    private fun activeDisplayMode(calendar: Calendar = Calendar.getInstance()): DisplayMode =
        prefs.activeDisplayMode(calendar)

    private fun particleNightOverride(calendar: Calendar = Calendar.getInstance()): Boolean? =
        if (prefs.scheduleEnabled) prefs.isNightProfileActive(calendar) else null

    fun setInlinePreviewScale(scale: Float) {
        inlinePreviewScale = scale.coerceIn(0.15f, 1f)
    }

    /** Immediately applies updated preferences to the settings-screen preview. */
    fun refreshInlinePreview() {
        appliedDisplayMode = null
        appliedAccentColor = 0
        appliedParticleMode = null
        applyThemeAndMode()
        updateDisplay()

        val weather = if (prefs.isWeatherEnabled) {
            currentWeather ?: prefs.getCachedWeather()
        } else null
        currentWeather = weather
        if (weather != null) {
            displayWeather(weather)
        } else {
            setWeatherMetricsVisible(false)
            tvWeatherStatus.text = if (prefs.isWeatherEnabled) "Weather loading…" else "Weather is off"
            tvWeatherStatus.visibility = View.VISIBLE
            tvWeatherAttribution.visibility = View.GONE
            tvWeatherSubtitle.visibility = View.GONE
            tvWeatherDetails.visibility = View.GONE
            tvSunriseSunset.visibility = View.GONE
            hourlyForecastContainer.visibility = View.GONE
        }
        if (ambientRunning) {
            handler.removeCallbacks(tickerRunnable)
            tickerRunnable.run()
        }
    }

    private fun updatePhotoScene() {
        val uris = prefs.getPhotoUris()
        if (!prefs.isPhotoSceneEnabled || uris.isEmpty()) {
            handler.removeCallbacks(photoRunnable)
            photoSceneImage.setImageDrawable(null)
            photoSceneImage.visibility = View.GONE
            return
        }
        photoSceneImage.visibility = View.VISIBLE
        showNextPhoto()
        handler.removeCallbacks(photoRunnable)
        handler.postDelayed(photoRunnable, 30_000L)
    }

    private fun showNextPhoto() {
        val uris = prefs.getPhotoUris()
        if (!prefs.isPhotoSceneEnabled || uris.isEmpty()) {
            photoSceneImage.visibility = View.GONE
            return
        }
        val uri = Uri.parse(uris[photoIndex % uris.size])
        photoIndex = (photoIndex + 1) % uris.size
        coroutineScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    val target = maxOf(resources.displayMetrics.widthPixels, resources.displayMetrics.heightPixels).coerceAtLeast(1)
                    var sample = 1
                    while (bounds.outWidth / sample > target || bounds.outHeight / sample > target) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                }.getOrNull()
            }
            if (bitmap != null && prefs.isPhotoSceneEnabled) {
                photoSceneImage.animate().cancel()
                photoSceneImage.alpha = 0f
                photoSceneImage.setImageBitmap(bitmap)
                photoSceneImage.visibility = View.VISIBLE
                photoSceneImage.animate().alpha(0.28f).setDuration(1500L).start()
            } else if (bitmap == null) {
                photoSceneImage.visibility = View.GONE
            }
        }
    }
}
