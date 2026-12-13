package com.ambient.tv.screensaver

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.ambient.tv.screensaver.data.AccentTheme
import com.ambient.tv.screensaver.data.DisplayMode
import com.ambient.tv.screensaver.data.ParticleMode
import com.ambient.tv.screensaver.data.LocationMode
import com.ambient.tv.screensaver.data.PreferencesManager
import com.ambient.tv.screensaver.data.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager

    private lateinit var cardPreview: View
    private lateinit var cardDreamSettings: View
    private lateinit var cardDisplayMode: View
    private lateinit var cardAccentTheme: View
    private lateinit var cardAuraGlow: View
    private lateinit var cardParticles: View
    private lateinit var cardWeatherDetails: View
    private lateinit var cardNightDimmer: View
    private lateinit var cardTimeFormat: View
    private lateinit var cardTempUnit: View
    private lateinit var cardBurnIn: View
    private lateinit var cardWeatherLocation: View
    private lateinit var cardDateSeconds: View

    private lateinit var tvDreamSettingsValue: TextView
    private lateinit var tvDisplayModeValue: TextView
    private lateinit var tvAccentThemeValue: TextView
    private lateinit var tvAuraGlowValue: TextView
    private lateinit var tvParticlesValue: TextView
    private lateinit var tvWeatherDetailsValue: TextView
    private lateinit var tvNightDimmerValue: TextView
    private lateinit var tvTimeFormatValue: TextView
    private lateinit var tvTempUnitValue: TextView
    private lateinit var tvBurnInValue: TextView
    private lateinit var tvWeatherLocationValue: TextView
    private lateinit var tvDateSecondsValue: TextView

    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val weatherRepository by lazy { WeatherRepository(applicationContext) }

    companion object {
        private const val DREAM_COMPONENT = "com.ambient.tv.screensaver/.AmbientDreamService"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = PreferencesManager(this)
        initViews()
        updateCardSummaries()
        setupListeners()

        cardPreview.requestFocus()
    }

    override fun onResume() {
        super.onResume()
        updateCardSummaries()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Cleanly finish when the user presses Home on the TV remote
        // so the activity never lingers behind the launcher in the back stack.
        finish()
    }

    private fun initViews() {
        cardPreview = findViewById(R.id.cardPreview)
        cardDreamSettings = findViewById(R.id.cardDreamSettings)
        cardDisplayMode = findViewById(R.id.cardDisplayMode)
        cardAccentTheme = findViewById(R.id.cardAccentTheme)
        cardAuraGlow = findViewById(R.id.cardAuraGlow)
        cardParticles = findViewById(R.id.cardParticles)
        cardWeatherDetails = findViewById(R.id.cardWeatherDetails)
        cardNightDimmer = findViewById(R.id.cardNightDimmer)
        cardTimeFormat = findViewById(R.id.cardTimeFormat)
        cardTempUnit = findViewById(R.id.cardTempUnit)
        cardBurnIn = findViewById(R.id.cardBurnIn)
        cardWeatherLocation = findViewById(R.id.cardWeatherLocation)
        cardDateSeconds = findViewById(R.id.cardDateSeconds)

        tvDreamSettingsValue = findViewById(R.id.tvDreamSettingsValue)
        tvDisplayModeValue = findViewById(R.id.tvDisplayModeValue)
        tvAccentThemeValue = findViewById(R.id.tvAccentThemeValue)
        tvAuraGlowValue = findViewById(R.id.tvAuraGlowValue)
        tvParticlesValue = findViewById(R.id.tvParticlesValue)
        tvWeatherDetailsValue = findViewById(R.id.tvWeatherDetailsValue)
        tvNightDimmerValue = findViewById(R.id.tvNightDimmerValue)
        tvTimeFormatValue = findViewById(R.id.tvTimeFormatValue)
        tvTempUnitValue = findViewById(R.id.tvTempUnitValue)
        tvBurnInValue = findViewById(R.id.tvBurnInValue)
        tvWeatherLocationValue = findViewById(R.id.tvWeatherLocationValue)
        tvDateSecondsValue = findViewById(R.id.tvDateSecondsValue)
    }

    private fun isCurrentlyDefaultDream(): Boolean {
        return try {
            val current = Settings.Secure.getString(contentResolver, "screensaver_components")
            current?.contains("com.ambient.tv.screensaver") == true
        } catch (e: Exception) {
            false
        }
    }

    private fun updateCardSummaries() {
        // Screensaver active status
        if (isCurrentlyDefaultDream()) {
            tvDreamSettingsValue.text = "Active Screensaver (Runs automatically when TV is idle)"
            tvDreamSettingsValue.setTextColor(resources.getColor(R.color.text_accent))
        } else {
            tvDreamSettingsValue.text = "Click to activate as default TV screensaver"
            tvDreamSettingsValue.setTextColor(resources.getColor(R.color.text_secondary))
        }

        // Display mode
        val mode = prefs.displayMode
        tvDisplayModeValue.text = "${mode.displayName} — ${mode.subtitle}"

        // Accent Theme
        val theme = prefs.accentTheme
        tvAccentThemeValue.text = if (theme == AccentTheme.CIRCADIAN) {
            "Dynamic Circadian (Auto-adjusts with time of day)"
        } else {
            theme.displayName
        }

        // Aura Glow
        tvAuraGlowValue.text = if (prefs.isAuraEnabled) {
            "Breathing Ambient Aura (Soft glow matching theme)"
        } else {
            "Pure OLED Black (Deep zero-light background)"
        }

        // Particle Effects
        val p = prefs.particleMode
        tvParticlesValue.text = "${p.displayName} — ${p.subtitle}"

        // Weather Details
        tvWeatherDetailsValue.text = if (prefs.isDetailedWeather) {
            "Detailed (Feels Like • High / Low • Humidity)"
        } else {
            "Compact (Current temperature & condition only)"
        }

        // Night Dimmer
        tvNightDimmerValue.text = if (prefs.isNightDimmerEnabled) {
            "Dim to ${prefs.nightDimPercent}% at night (10 PM – 7 AM)"
        } else {
            "Night dimming off"
        }

        // Time format
        tvTimeFormatValue.text = if (prefs.is12HourFormat) {
            "12-Hour format (e.g. 02:45 PM)"
        } else {
            "24-Hour format (e.g. 14:45)"
        }

        // Temp unit
        tvTempUnitValue.text = if (prefs.isCelsius) {
            "Celsius (°C)"
        } else {
            "Fahrenheit (°F)"
        }

        // Burn In
        tvBurnInValue.text = if (prefs.isBurnInProtectionEnabled) {
            "Smooth pixel shift every 2 mins (Anti-Burn-In)"
        } else {
            "Fixed center position"
        }

        tvWeatherLocationValue.text = when {
            !prefs.isWeatherEnabled -> "Off · no location or weather requests"
            prefs.locationMode == LocationMode.MANUAL -> {
                val location = prefs.getManualLocation()?.third ?: "Location not set"
                "Manual: $location · ${weatherCacheSummary()}"
            }
            else -> "Automatic by network IP · ${weatherCacheSummary()}"
        }
        tvDateSecondsValue.text = "${if (prefs.isCompactDate) "Short date" else "Full weekday"} · Digital seconds ${if (prefs.isSecondsEnabled) "on" else "off"}"
    }

    private fun weatherCacheSummary(): String {
        val updatedAt = prefs.getLastWeatherUpdateTime()
        if (updatedAt == 0L) return "no cached weather"
        val ageMinutes = ((System.currentTimeMillis() - updatedAt).coerceAtLeast(0L) / 60_000L)
        return if (ageMinutes < 60) "updated ${ageMinutes}m ago" else "updated ${ageMinutes / 60}h ago"
    }

    private fun showWeatherSettings() {
        val options = arrayOf(
            "Enable / refresh automatic network location",
            "Set a manual location",
            "Refresh weather now",
            "Turn weather off and clear saved weather/location"
        )
        AlertDialog.Builder(this)
            .setTitle("Weather and location")
            .setMessage("Weather is off by default. Automatic location sends your network IP to ipwho.is to estimate a city; the resulting coordinates are sent to Open-Meteo for weather. A manual location avoids the IP lookup.")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        prefs.clearManualLocation()
                        prefs.clearCachedForecast()
                        prefs.clearAutomaticCoordinates()
                        prefs.locationMode = LocationMode.AUTO
                        prefs.isWeatherEnabled = true
                        refreshWeather()
                    }
                    1 -> showManualLocationDialog()
                    2 -> {
                        if (!prefs.isWeatherEnabled) {
                            Toast.makeText(this, "Enable weather first", Toast.LENGTH_SHORT).show()
                        } else refreshWeather()
                    }
                    3 -> AlertDialog.Builder(this)
                        .setTitle("Turn weather off?")
                        .setMessage("This removes cached weather, automatic coordinates, and any manual location from this app.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Turn off and clear") { _, _ ->
                            prefs.isWeatherEnabled = false
                            prefs.clearWeatherData()
                            updateCardSummaries()
                            Toast.makeText(this, "Weather data cleared", Toast.LENGTH_SHORT).show()
                        }
                        .show()
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showManualLocationDialog() {
        val cityInput = EditText(this).apply {
            hint = "City label (for example, London)"
            setSingleLine(true)
        }
        val latitudeInput = EditText(this).apply {
            hint = "Latitude (-90 to 90)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
        }
        val longitudeInput = EditText(this).apply {
            hint = "Longitude (-180 to 180)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
        }
        val existing = prefs.getManualLocation()
        if (existing != null) {
            cityInput.setText(existing.third)
            latitudeInput.setText(existing.first.toString())
            longitudeInput.setText(existing.second.toString())
        }
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, 0)
            addView(cityInput)
            addView(latitudeInput)
            addView(longitudeInput)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Manual weather location")
            .setMessage("Enter coordinates for the forecast. These are stored on this device and sent to Open-Meteo.")
            .setView(fields)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save and enable", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val city = cityInput.text.toString().trim()
                val latitude = latitudeInput.text.toString().toDoubleOrNull()
                val longitude = longitudeInput.text.toString().toDoubleOrNull()
                if (city.isEmpty() || latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
                    Toast.makeText(this, "Enter a label and valid coordinates", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.clearWeatherData()
                prefs.saveManualLocation(latitude, longitude, city)
                prefs.locationMode = LocationMode.MANUAL
                prefs.isWeatherEnabled = true
                dialog.dismiss()
                refreshWeather()
            }
        }
        dialog.show()
    }

    private fun refreshWeather() {
        activityScope.launch {
            val previousUpdate = prefs.getLastWeatherUpdateTime()
            val weather = weatherRepository.getWeather(forceRefresh = true)
            updateCardSummaries()
            Toast.makeText(
                this@MainActivity,
                when {
                    weather == null -> "Weather unavailable; check the network and location"
                    prefs.getLastWeatherUpdateTime() > previousUpdate -> "Weather updated"
                    else -> "Showing cached weather; update failed"
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showClockOptions() {
        val options = arrayOf(
            "Toggle compact date",
            "Toggle seconds in digital clock"
        )
        AlertDialog.Builder(this)
            .setTitle("Date and seconds")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> prefs.isCompactDate = !prefs.isCompactDate
                    1 -> prefs.isSecondsEnabled = !prefs.isSecondsEnabled
                }
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun setupListeners() {
        cardPreview.setOnClickListener {
            val intent = Intent(this, PreviewActivity::class.java)
            startActivity(intent)
        }

        cardDreamSettings.setOnClickListener {
            try {
                val selected = Settings.Secure.putString(contentResolver, "screensaver_components", DREAM_COMPONENT)
                val enabled = Settings.Secure.putInt(contentResolver, "screensaver_enabled", 1)
                if (selected && enabled) {
                    Toast.makeText(this, "Ambient TV is active as your TV screensaver!", Toast.LENGTH_LONG).show()
                } else {
                    openDreamSettingsOrExplain()
                }
                updateCardSummaries()
            } catch (e: SecurityException) {
                openDreamSettingsOrExplain()
            } catch (e: Exception) {
                Toast.makeText(this, "Could not set screensaver: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        cardDisplayMode.setOnClickListener {
            prefs.displayMode = DisplayMode.next(prefs.displayMode)
            updateCardSummaries()
        }

        cardAccentTheme.setOnClickListener {
            prefs.accentTheme = AccentTheme.next(prefs.accentTheme)
            updateCardSummaries()
        }

        cardAuraGlow.setOnClickListener {
            prefs.isAuraEnabled = !prefs.isAuraEnabled
            updateCardSummaries()
        }

        cardParticles.setOnClickListener {
            prefs.particleMode = ParticleMode.next(prefs.particleMode)
            updateCardSummaries()
        }

        cardWeatherDetails.setOnClickListener {
            prefs.isDetailedWeather = !prefs.isDetailedWeather
            updateCardSummaries()
        }

        cardNightDimmer.setOnClickListener {
            prefs.cycleNightDimPercent()
            updateCardSummaries()
        }

        cardTimeFormat.setOnClickListener {
            prefs.is12HourFormat = !prefs.is12HourFormat
            updateCardSummaries()
        }

        cardTempUnit.setOnClickListener {
            prefs.isCelsius = !prefs.isCelsius
            updateCardSummaries()
        }

        cardBurnIn.setOnClickListener {
            prefs.isBurnInProtectionEnabled = !prefs.isBurnInProtectionEnabled
            updateCardSummaries()
        }

        cardWeatherLocation.setOnClickListener { showWeatherSettings() }
        cardDateSeconds.setOnClickListener { showClockOptions() }
    }

    private fun openDreamSettingsOrExplain() {
        val intent = Intent(Settings.ACTION_DREAM_SETTINGS)
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(
                this,
                "This TV does not expose screensaver settings here. Follow the ADB setup instructions in the project README.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }
}
