package com.ambient.tv.screensaver

import android.content.Intent
import android.net.Uri
import android.content.ComponentName
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import android.view.View
import android.app.TimePickerDialog
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.content.pm.PackageManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.ambient.tv.screensaver.data.AccentTheme
import com.ambient.tv.screensaver.data.DisplayMode
import com.ambient.tv.screensaver.data.ParticleMode
import com.ambient.tv.screensaver.data.LocationMode
import com.ambient.tv.screensaver.data.PreferencesManager
import com.ambient.tv.screensaver.data.WeatherRepository
import com.ambient.tv.screensaver.data.WeatherLocation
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
    private lateinit var cardSchedule: View
    private lateinit var cardDisplayScale: View
    private lateinit var cardSetupCheck: View
    private lateinit var cardPhotoScene: View
    private lateinit var cardSystemDimming: View
    private lateinit var cardQuickPreset: View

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
    private lateinit var tvScheduleValue: TextView
    private lateinit var tvDisplayScaleValue: TextView
    private lateinit var tvSetupCheckValue: TextView
    private lateinit var tvPhotoSceneValue: TextView
    private lateinit var tvSystemDimmingValue: TextView
    private lateinit var tvQuickPresetValue: TextView

    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val weatherRepository by lazy { WeatherRepository(applicationContext) }

    companion object {
        private const val DREAM_COMPONENT = "com.ambient.tv.screensaver/.AmbientDreamService"
        private const val REQUEST_PHOTOS = 501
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
        cardSchedule = findViewById(R.id.cardSchedule)
        cardDisplayScale = findViewById(R.id.cardDisplayScale)
        cardSetupCheck = findViewById(R.id.cardSetupCheck)
        cardPhotoScene = findViewById(R.id.cardPhotoScene)
        cardSystemDimming = findViewById(R.id.cardSystemDimming)
        cardQuickPreset = findViewById(R.id.cardQuickPreset)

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
        tvScheduleValue = findViewById(R.id.tvScheduleValue)
        tvDisplayScaleValue = findViewById(R.id.tvDisplayScaleValue)
        tvSetupCheckValue = findViewById(R.id.tvSetupCheckValue)
        tvPhotoSceneValue = findViewById(R.id.tvPhotoSceneValue)
        tvSystemDimmingValue = findViewById(R.id.tvSystemDimmingValue)
        tvQuickPresetValue = findViewById(R.id.tvQuickPresetValue)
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
        if (isCurrentlyDefaultDream() && isScreensaverEnabled()) {
            tvDreamSettingsValue.text = "Selected and enabled"
            tvDreamSettingsValue.setTextColor(resources.getColor(R.color.text_accent))
        } else if (isCurrentlyDefaultDream()) {
            tvDreamSettingsValue.text = "Selected, but screensaver is disabled in system settings"
            tvDreamSettingsValue.setTextColor(resources.getColor(R.color.text_secondary))
        } else {
            tvDreamSettingsValue.text = "Click to activate as default TV screensaver"
            tvDreamSettingsValue.setTextColor(resources.getColor(R.color.text_secondary))
        }
        tvSetupCheckValue.text = when {
            !isDreamServiceInstalled() -> "Service missing · reinstall the app"
            isCurrentlyDefaultDream() && isScreensaverEnabled() -> "Ready · preview or inspect device settings"
            else -> "Check service selection, system enable state, and device setup"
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
        tvScheduleValue.text = if (prefs.scheduleEnabled) {
            val state = if (prefs.isNightProfileActive()) "Night profile active" else "Day profile active"
            if (prefs.nightStartMinute == prefs.dayStartMinute) {
                "On, but start times match · no night interval"
            } else {
                "$state · ${prefs.formatScheduleMinute(prefs.nightStartMinute)}–${prefs.formatScheduleMinute(prefs.dayStartMinute)} · ${prefs.nightDisplayMode.displayName} / ${prefs.nightProfileBrightness}%"
            }
        } else "Off · day settings are always used"
        tvDisplayScaleValue.text = "${prefs.displayScalePercent}% · compact through large"
        val photoCount = prefs.getPhotoUris().size
        tvPhotoSceneValue.text = if (prefs.isPhotoSceneEnabled && photoCount > 0) "On · $photoCount selected photos" else "Off · $photoCount selected"
        tvSystemDimmingValue.text = if (prefs.allowSystemScreenDimming) "Allowed · device may still ignore app brightness" else "Blocked while active · app controls profile dimming"
        tvQuickPresetValue.text = "${prefs.displayMode.displayName} · ${if (prefs.isAuraEnabled) "aura" else "black background"} · ${prefs.particleMode.displayName}"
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
            "Search and save a city",
            "Choose a saved city",
            "Refresh weather now",
            "Turn weather off and clear saved weather/location"
        )
        AlertDialog.Builder(this)
            .setTitle("Weather and location")
            .setMessage("Weather is off by default. Automatic location sends your network IP to ipwho.is to estimate a city. City search sends the entered name to Open-Meteo Geocoding; it does not use the IP lookup. Coordinates are sent to Open-Meteo for weather.")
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
                    1 -> showCitySearchDialog()
                    2 -> showSavedWeatherLocations()
                    3 -> {
                        if (!prefs.isWeatherEnabled) {
                            Toast.makeText(this, "Enable weather first", Toast.LENGTH_SHORT).show()
                        } else refreshWeather()
                    }
                    4 -> AlertDialog.Builder(this)
                        .setTitle("Turn weather off?")
                        .setMessage("This removes cached weather, automatic coordinates, and saved city locations from this app.")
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

    private fun showCitySearchDialog() {
        val cityInput = EditText(this).apply {
            hint = "City name"
            setSingleLine(true)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Search city")
            .setMessage("The search term is sent to Open-Meteo Geocoding to find matching places. Saved coordinates stay on this device until cleared.")
            .setView(cityInput)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Search", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val query = cityInput.text.toString().trim()
                if (query.length < 2) {
                    Toast.makeText(this, "Enter at least two characters", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                dialog.dismiss()
                activityScope.launch {
                    val locations = weatherRepository.searchLocations(query)
                    if (locations.isEmpty()) {
                        Toast.makeText(this@MainActivity, "No places found; try adding a region or country", Toast.LENGTH_LONG).show()
                    } else {
                        showWeatherLocationResults(locations)
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showWeatherLocationResults(locations: List<WeatherLocation>) {
        AlertDialog.Builder(this)
            .setTitle("Choose location")
            .setItems(locations.map { it.label }.toTypedArray()) { _, index ->
                prefs.clearCachedForecast()
                prefs.saveWeatherLocation(locations[index])
                prefs.locationMode = LocationMode.MANUAL
                prefs.isWeatherEnabled = true
                updateCardSummaries()
                refreshWeather()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSavedWeatherLocations() {
        val locations = prefs.getSavedWeatherLocations()
        if (locations.isEmpty()) {
            Toast.makeText(this, "No saved cities yet", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Saved cities")
            .setItems(locations.map { it.label }.toTypedArray()) { _, index ->
                prefs.clearCachedForecast()
                prefs.setActiveWeatherLocation(locations[index])
                prefs.locationMode = LocationMode.MANUAL
                prefs.isWeatherEnabled = true
                updateCardSummaries()
                refreshWeather()
            }
            .setNegativeButton("Close", null)
            .show()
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

    private fun showScheduleSettings() {
        val options = arrayOf(
            if (prefs.scheduleEnabled) "Turn schedule off" else "Turn schedule on",
            "Set night profile start",
            "Set day profile start",
            "Choose night clock style",
            "Choose night particle effect",
            "Cycle night profile brightness",
            "Preview day profile",
            "Preview night profile"
        )
        AlertDialog.Builder(this)
            .setTitle("Day and night profiles")
            .setMessage("The day profile uses the main clock and particle settings. The night profile has its own clock, particle effect, and brightness.")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> prefs.scheduleEnabled = !prefs.scheduleEnabled
                    1 -> showScheduleTimePicker(true)
                    2 -> showScheduleTimePicker(false)
                    3 -> showNightClockChoices()
                    4 -> showNightParticleChoices()
                    5 -> prefs.cycleNightProfileBrightness()
                    6 -> launchProfilePreview(false)
                    7 -> launchProfilePreview(true)
                }
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun launchProfilePreview(isNight: Boolean) {
        startActivity(Intent(this, PreviewActivity::class.java).putExtra(PreviewActivity.EXTRA_PROFILE, if (isNight) "night" else "day"))
    }

    private fun showPhotoSceneSettings() {
        val uris = prefs.getPhotoUris()
        val actions = arrayOf("Select photos", if (prefs.isPhotoSceneEnabled) "Turn photo scene off" else "Turn photo scene on", "Clear selected photos")
        AlertDialog.Builder(this)
            .setTitle("Personal photo scene")
            .setMessage("Choose up to 30 images through Android's document picker. The app keeps access only to selected images; no broad storage permission is requested. Photos stay on this device.")
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> openPhotoPicker()
                    1 -> {
                        prefs.isPhotoSceneEnabled = !prefs.isPhotoSceneEnabled
                        updateCardSummaries()
                    }
                    2 -> {
                        uris.forEach { uri -> runCatching { contentResolver.releasePersistableUriPermission(Uri.parse(uri), Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
                        prefs.clearPhotoUris()
                        updateCardSummaries()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showQuickPresets() {
        val options = arrayOf("OLED Minimal", "Balanced Ambient", "Night Friendly")
        AlertDialog.Builder(this)
            .setTitle("Quick display preset")
            .setMessage("Presets change display appearance only. Weather, location, and photos keep their current settings.")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        prefs.displayMode = DisplayMode.HORIZONTAL
                        prefs.isAuraEnabled = false
                        prefs.particleMode = ParticleMode.OFF
                        prefs.isBurnInProtectionEnabled = true
                    }
                    1 -> {
                        prefs.displayMode = DisplayMode.HORIZONTAL
                        prefs.isAuraEnabled = true
                        prefs.particleMode = ParticleMode.AUTO
                        prefs.isBurnInProtectionEnabled = true
                    }
                    2 -> {
                        prefs.scheduleEnabled = true
                        prefs.nightDisplayMode = DisplayMode.STACKED
                        prefs.nightParticleMode = ParticleMode.OFF
                        prefs.nightProfileBrightness = 28
                    }
                }
                updateCardSummaries()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openPhotoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PHOTOS)
    }

    @Deprecated("Handled for ACTION_OPEN_DOCUMENT compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PHOTOS || resultCode != RESULT_OK || data == null) return
        val selected = buildList {
            data.clipData?.let { clip -> for (index in 0 until clip.itemCount) add(clip.getItemAt(index).uri) }
            data.data?.let(::add)
        }.distinct().take(30)
        if (selected.isEmpty()) return
        val accessFlags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        val uris = selected.mapNotNull { uri ->
            runCatching {
                contentResolver.takePersistableUriPermission(uri, accessFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
                uri.toString()
            }.getOrNull()
        }
        if (uris.isEmpty()) {
            Toast.makeText(this, "Could not keep access to the selected photos", Toast.LENGTH_LONG).show()
            return
        }
        prefs.getPhotoUris().filterNot { it in uris }.forEach { oldUri ->
            runCatching { contentResolver.releasePersistableUriPermission(Uri.parse(oldUri), Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
        prefs.setPhotoUris(uris)
        prefs.isPhotoSceneEnabled = true
        updateCardSummaries()
    }

    private fun showScheduleTimePicker(isNightStart: Boolean) {
        val currentMinute = if (isNightStart) prefs.nightStartMinute else prefs.dayStartMinute
        TimePickerDialog(
            this,
            { _, hour, minute ->
                if (isNightStart) prefs.nightStartMinute = hour * 60 + minute
                else prefs.dayStartMinute = hour * 60 + minute
                updateCardSummaries()
            },
            currentMinute / 60,
            currentMinute % 60,
            DateFormat.is24HourFormat(this)
        ).show()
    }

    private fun showNightClockChoices() {
        val modes = DisplayMode.entries.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Night clock style")
            .setSingleChoiceItems(modes.map { it.displayName }.toTypedArray(), modes.indexOf(prefs.nightDisplayMode)) { dialog, which ->
                prefs.nightDisplayMode = modes[which]
                dialog.dismiss()
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showNightParticleChoices() {
        val modes = ParticleMode.entries.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Night particle effect")
            .setSingleChoiceItems(modes.map { it.displayName }.toTypedArray(), modes.indexOf(prefs.nightParticleMode)) { dialog, which ->
                prefs.nightParticleMode = modes[which]
                dialog.dismiss()
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showSetupChecker() {
        val serviceAvailable = isDreamServiceInstalled()
        val selected = isCurrentlyDefaultDream()
        val enabled = isScreensaverEnabled()
        val writePermission = packageManager.checkPermission(
            "android.permission.WRITE_SECURE_SETTINGS",
            packageName
        ) == PackageManager.PERMISSION_GRANTED
        val report = listOf(
            "DreamService installed: ${if (serviceAvailable) "yes" else "no"}",
            "TV launcher feature reported: ${if (packageManager.hasSystemFeature("android.software.leanback")) "yes" else "no"}",
            "Selected as default: ${if (selected) "yes" else "no"}",
            "System screensaver enabled: ${if (enabled) "yes" else "no"}",
            "Direct settings permission: ${if (writePermission) "granted" else "not granted (ADB may be required)"}",
            "\nTV manufacturers may apply their own idle timeout or hide third-party screensavers. Use Preview to check rendering; it does not prove that the TV will launch the service automatically."
        ).joinToString("\n")

        AlertDialog.Builder(this)
            .setTitle("Screensaver setup check")
            .setMessage(report)
            .setPositiveButton("Set as default") { _, _ -> activateScreensaver() }
            .setNeutralButton("Preview") { _, _ -> startActivity(Intent(this, PreviewActivity::class.java)) }
            .setNegativeButton("System settings") { _, _ -> openDreamSettingsOrExplain() }
            .show()
    }

    private fun isDreamServiceInstalled(): Boolean = runCatching {
        packageManager.getServiceInfo(ComponentName(this, AmbientDreamService::class.java), 0)
    }.isSuccess

    private fun isScreensaverEnabled(): Boolean = runCatching {
        Settings.Secure.getInt(contentResolver, "screensaver_enabled", 0) == 1
    }.getOrDefault(false)

    private fun setupListeners() {
        cardPreview.setOnClickListener {
            val intent = Intent(this, PreviewActivity::class.java)
            startActivity(intent)
        }

        cardDreamSettings.setOnClickListener { activateScreensaver() }
        cardSetupCheck.setOnClickListener { showSetupChecker() }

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
        cardSchedule.setOnClickListener { showScheduleSettings() }
        cardDisplayScale.setOnClickListener {
            prefs.cycleDisplayScalePercent()
            updateCardSummaries()
        }
        cardPhotoScene.setOnClickListener { showPhotoSceneSettings() }
        cardSystemDimming.setOnClickListener {
            prefs.allowSystemScreenDimming = !prefs.allowSystemScreenDimming
            updateCardSummaries()
        }
        cardQuickPreset.setOnClickListener { showQuickPresets() }
    }

    private fun activateScreensaver() {
        try {
            val selected = Settings.Secure.putString(contentResolver, "screensaver_components", DREAM_COMPONENT)
            val enabled = Settings.Secure.putInt(contentResolver, "screensaver_enabled", 1)
            if (selected && enabled) {
                Toast.makeText(this, "Ambient TV is selected and enabled", Toast.LENGTH_LONG).show()
            } else {
                openDreamSettingsOrExplain()
            }
            updateCardSummaries()
        } catch (_: SecurityException) {
            openDreamSettingsOrExplain()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not set screensaver: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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
