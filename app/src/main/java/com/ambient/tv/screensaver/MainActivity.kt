package com.ambient.tv.screensaver

import android.content.Intent
import android.net.Uri
import android.content.ComponentName
import android.os.Bundle
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.text.InputType
import android.text.format.DateFormat
import android.view.View
import android.view.KeyEvent
import android.app.TimePickerDialog
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import android.content.pm.PackageManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ambient.tv.screensaver.data.AccentTheme
import com.ambient.tv.screensaver.data.DisplayMode
import com.ambient.tv.screensaver.data.ParticleMode
import com.ambient.tv.screensaver.data.LocationMode
import com.ambient.tv.screensaver.data.PreferencesManager
import com.ambient.tv.screensaver.data.WeatherRepository
import com.ambient.tv.screensaver.data.WeatherLocation
import com.ambient.tv.screensaver.ui.AmbientDisplayView
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager

    private lateinit var inlineAmbientPreview: AmbientDisplayView
    private lateinit var btnSetDefault: TextView
    private lateinit var tvDefaultStatus: TextView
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
    private var leavingForExternalActivity = false
    private var photoPickerRequiresCopy = false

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

        inlineAmbientPreview.setInlinePreviewScale(0.30f)
        btnSetDefault.requestFocus()
    }

    override fun onStart() {
        super.onStart()
        inlineAmbientPreview.startAmbient()
    }

    override fun onStop() {
        inlineAmbientPreview.stopAmbient()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        leavingForExternalActivity = false
        updateCardSummaries()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Cleanly finish when the user presses Home on the TV remote
        // so the activity never lingers behind the launcher in the back stack.
        if (!leavingForExternalActivity) finish()
    }

    private fun initViews() {
        inlineAmbientPreview = findViewById(R.id.inlineAmbientPreview)
        btnSetDefault = findViewById(R.id.btnSetDefault)
        tvDefaultStatus = findViewById(R.id.tvDefaultStatus)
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
        val selectedAsDefault = isCurrentlyDefaultDream()
        val systemEnabled = isScreensaverEnabled()
        if (selectedAsDefault && systemEnabled) {
            tvDefaultStatus.text = "Selected and enabled"
            btnSetDefault.text = "Screensaver Is Default"
        } else if (selectedAsDefault) {
            tvDefaultStatus.text = "Selected, but disabled in system settings"
            btnSetDefault.text = "Enable Screensaver"
        } else {
            tvDefaultStatus.text = "Not selected as the TV screensaver"
            btnSetDefault.text = "Set as Default Screensaver"
        }
        tvSetupCheckValue.text = when {
            !isDreamServiceInstalled() -> "Service missing · reinstall the app"
            selectedAsDefault && systemEnabled -> "Ready · inspect device settings"
            else -> "Check service selection, system enable state, and device setup"
        }

        // Display mode
        val mode = prefs.displayMode
        tvDisplayModeValue.text = if (prefs.scheduleEnabled && prefs.isNightProfileActive()) {
            "${mode.displayName} (day) · Preview: ${prefs.nightDisplayMode.displayName}"
        } else {
            "${mode.displayName} · Press OK to cycle"
        }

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
            !prefs.isWeatherEnabled -> "Off · choose a city or turn weather on"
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

        inlineAmbientPreview.refreshInlinePreview()
    }

    private fun weatherCacheSummary(): String {
        val updatedAt = prefs.getLastWeatherUpdateTime()
        if (updatedAt == 0L) return "no cached weather"
        val ageMinutes = ((System.currentTimeMillis() - updatedAt).coerceAtLeast(0L) / 60_000L)
        return if (ageMinutes < 60) "updated ${ageMinutes}m ago" else "updated ${ageMinutes / 60}h ago"
    }

    private fun showWeatherSettings() {
        val savedCount = prefs.getSavedWeatherLocations().size
        val options = arrayOf(
            if (prefs.isWeatherEnabled) "Turn weather off" else "Turn weather on",
            "Search and save a city",
            if (savedCount > 0) "Choose a saved city ($savedCount)" else "Choose a saved city",
            "Use automatic network location",
            "Enter location coordinates",
            "Refresh weather now",
            "Turn weather off and clear saved weather/location",
            "Weather privacy and network use"
        )
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Weather and location")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        if (prefs.isWeatherEnabled) {
                            prefs.isWeatherEnabled = false
                            updateCardSummaries()
                        } else {
                            if (prefs.locationMode == LocationMode.MANUAL && prefs.getManualLocation() == null) {
                                prefs.locationMode = LocationMode.AUTO
                            }
                            prefs.isWeatherEnabled = true
                            refreshWeather()
                        }
                    }
                    1 -> showCitySearchDialog()
                    2 -> showSavedWeatherLocations()
                    3 -> {
                        prefs.locationMode = LocationMode.AUTO
                        prefs.clearCachedForecast()
                        prefs.clearAutomaticCoordinates()
                        prefs.isWeatherEnabled = true
                        refreshWeather()
                    }
                    4 -> showManualCoordinatesDialog()
                    5 -> {
                        if (!prefs.isWeatherEnabled) {
                            Toast.makeText(this, "Enable weather first", Toast.LENGTH_SHORT).show()
                        } else refreshWeather()
                    }
                    6 -> AlertDialog.Builder(this)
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
                    7 -> showWeatherPrivacy()
                }
            }
            .setNegativeButton("Close", null)
        )
    }

    private fun showWeatherPrivacy() {
        AlertDialog.Builder(this)
            .setTitle("Weather privacy")
            .setMessage("City search sends the entered name to Open-Meteo Geocoding. Weather coordinates go to Open-Meteo. Automatic location also sends your network IP to ipwho.is to estimate a city. Weather stays off until you enable it.")
            .setPositiveButton("Close", null)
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
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("No matching places")
                            .setMessage("Check the spelling or enter the location's coordinates instead.")
                            .setPositiveButton("Enter coordinates") { _, _ -> showManualCoordinatesDialog() }
                            .setNegativeButton("Close", null)
                            .show()
                    } else {
                        showWeatherLocationResults(locations)
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showManualCoordinatesDialog() {
        val cityInput = EditText(this).apply { hint = "Location name"; setSingleLine(true) }
        val latitudeInput = EditText(this).apply {
            hint = "Latitude (−90 to 90)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
        }
        val longitudeInput = EditText(this).apply {
            hint = "Longitude (−180 to 180)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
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
            .setTitle("Set location coordinates")
            .setMessage("Coordinates are saved on this device and sent to Open-Meteo for weather.")
            .setView(fields)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save and enable", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val label = cityInput.text.toString().trim()
                val latitude = latitudeInput.text.toString().toDoubleOrNull()
                val longitude = longitudeInput.text.toString().toDoubleOrNull()
                if (label.isBlank() || latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) {
                    Toast.makeText(this, "Enter a name and valid coordinates", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.clearCachedForecast()
                prefs.saveManualLocation(latitude, longitude, label)
                prefs.locationMode = LocationMode.MANUAL
                prefs.isWeatherEnabled = true
                dialog.dismiss()
                updateCardSummaries()
                refreshWeather()
            }
        }
        dialog.show()
    }

    private fun showWeatherLocationResults(locations: List<WeatherLocation>) {
        showTvChoiceDialog(AlertDialog.Builder(this)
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
        )
    }

    private fun showSavedWeatherLocations() {
        val locations = prefs.getSavedWeatherLocations()
        if (locations.isEmpty()) {
            Toast.makeText(this, "No saved cities yet", Toast.LENGTH_SHORT).show()
            return
        }
        showTvChoiceDialog(AlertDialog.Builder(this)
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
        )
    }

    private fun refreshWeather() {
        updateCardSummaries()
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
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Date and seconds")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> prefs.isCompactDate = !prefs.isCompactDate
                    1 -> prefs.isSecondsEnabled = !prefs.isSecondsEnabled
                }
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
        )
    }

    private fun showScheduleSettings() {
        val options = arrayOf(
            if (prefs.scheduleEnabled) "Turn schedule off" else "Turn schedule on",
            "Set night profile start",
            "Set day profile start",
            "Choose night clock style",
            "Choose night particle effect",
            "Cycle night profile brightness"
        )
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Day and night profiles")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> prefs.scheduleEnabled = !prefs.scheduleEnabled
                    1 -> showScheduleTimePicker(true)
                    2 -> showScheduleTimePicker(false)
                    3 -> showNightClockChoices()
                    4 -> showNightParticleChoices()
                    5 -> prefs.cycleNightProfileBrightness()
                }
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
        )
    }

    private fun showPhotoSceneSettings() {
        val uris = prefs.getPhotoUris()
        val actions = arrayOf("Select photos", if (prefs.isPhotoSceneEnabled) "Turn photo scene off" else "Turn photo scene on", "Clear selected photos", "Photo privacy and access")
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Personal photo scene")
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> openPhotoPicker()
                    1 -> {
                        prefs.isPhotoSceneEnabled = !prefs.isPhotoSceneEnabled
                        updateCardSummaries()
                    }
                    2 -> {
                        uris.forEach(::removeStoredPhoto)
                        prefs.clearPhotoUris()
                        updateCardSummaries()
                    }
                    3 -> AlertDialog.Builder(this)
                        .setTitle("Photo privacy")
                        .setMessage("Only images you select are accessed. Selected images stay on this device; no broad storage permission is requested. Clear selected photos to remove saved access.")
                        .setPositiveButton("Close", null)
                        .show()
                }
            }
            .setNegativeButton("Close", null)
        )
    }

    private fun showQuickPresets() {
        val options = arrayOf("OLED Minimal", "Balanced Ambient", "Night Friendly")
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Quick display preset")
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
        )
    }

    private fun openPhotoPicker() {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Intent(MediaStore.ACTION_PICK_IMAGES).apply {
                    type = "image/*"
                    putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, 30)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                } to false)
            }
            add(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            } to false)
            add(Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } to true)
        }
        val resolvedCandidates = candidates.filter { (intent, _) -> intent.resolveActivity(packageManager) != null }
        if (resolvedCandidates.isEmpty()) {
            Toast.makeText(this, "This TV does not provide an image picker", Toast.LENGTH_LONG).show()
            return
        }
        leavingForExternalActivity = true
        for ((intent, requiresCopy) in resolvedCandidates) {
            try {
                photoPickerRequiresCopy = requiresCopy
                @Suppress("DEPRECATION")
                startActivityForResult(intent, REQUEST_PHOTOS)
                return
            } catch (_: Exception) {
                // Continue to a compatible TV picker action.
            }
        }
        leavingForExternalActivity = false
        Toast.makeText(this, "Could not open the TV image picker", Toast.LENGTH_LONG).show()
    }

    @Deprecated("Handled for ACTION_OPEN_DOCUMENT compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PHOTOS) leavingForExternalActivity = false
        if (requestCode != REQUEST_PHOTOS || resultCode != RESULT_OK || data == null) return
        val selected = buildList {
            data.clipData?.let { clip -> for (index in 0 until clip.itemCount) add(clip.getItemAt(index).uri) }
            data.data?.let(::add)
        }.distinct().take(30)
        if (selected.isEmpty()) return
        val uris = selected.mapNotNull(::persistOrCopyPhoto)
        if (uris.isEmpty()) {
            Toast.makeText(this, "Could not keep access to the selected photos", Toast.LENGTH_LONG).show()
            return
        }
        prefs.getPhotoUris().filterNot { it in uris }.forEach(::removeStoredPhoto)
        prefs.setPhotoUris(uris)
        prefs.isPhotoSceneEnabled = true
        updateCardSummaries()
    }

    private fun persistOrCopyPhoto(uri: Uri): String? {
        if (!photoPickerRequiresCopy) {
            runCatching {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                return uri.toString()
            }
        }
        return runCatching {
            val photoDirectory = File(filesDir, "selected_photos").apply { mkdirs() }
            val destination = File(photoDirectory, "${UUID.randomUUID()}.img")
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destination).use { output -> input.copyTo(output) }
            } ?: return null
            Uri.fromFile(destination).toString()
        }.getOrNull()
    }

    private fun removeStoredPhoto(value: String) {
        val uri = Uri.parse(value)
        if (uri.scheme == "file") {
            uri.path?.let { File(it).delete() }
        } else {
            runCatching { contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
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
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Night clock style")
            .setSingleChoiceItems(modes.map { it.displayName }.toTypedArray(), modes.indexOf(prefs.nightDisplayMode)) { dialog, which ->
                prefs.nightDisplayMode = modes[which]
                dialog.dismiss()
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
        , initialIndex = modes.indexOf(prefs.nightDisplayMode))
    }

    private fun showNightParticleChoices() {
        val modes = ParticleMode.entries.toTypedArray()
        showTvChoiceDialog(AlertDialog.Builder(this)
            .setTitle("Night particle effect")
            .setSingleChoiceItems(modes.map { it.displayName }.toTypedArray(), modes.indexOf(prefs.nightParticleMode)) { dialog, which ->
                prefs.nightParticleMode = modes[which]
                dialog.dismiss()
                updateCardSummaries()
            }
            .setNegativeButton("Close", null)
        , initialIndex = modes.indexOf(prefs.nightParticleMode))
    }

    private fun showTvChoiceDialog(builder: AlertDialog.Builder, initialIndex: Int = 0) {
        val dialog = builder.create()
        var selectedIndex = initialIndex
        var choiceList: ListView? = null

        fun highlightSelection() {
            val list = choiceList ?: return
            list.setSelection(selectedIndex)
            for (childIndex in 0 until list.childCount) {
                val child = list.getChildAt(childIndex)
                val rowIndex = list.firstVisiblePosition + childIndex
                child.background = if (rowIndex == selectedIndex) {
                    ContextCompat.getDrawable(this, R.drawable.bg_card_focused)
                } else null
            }
        }

        dialog.setOnShowListener {
            val list: ListView = dialog.listView
            val itemCount = list.adapter?.count ?: 0
            if (itemCount > 0) {
                selectedIndex = initialIndex.coerceIn(0, itemCount - 1)
                choiceList = list
                list.isFocusable = true
                list.isFocusableInTouchMode = true
                list.setItemsCanFocus(false)
                list.selector = ContextCompat.getDrawable(this, R.drawable.bg_dialog_choice_selector)
                list.contentDescription = "Choice list. Use Up and Down, then OK to select."
                list.requestFocus()
                list.post { if (dialog.isShowing) highlightSelection() }
            }
        }
        dialog.setOnKeyListener { _, keyCode, event ->
            val list = choiceList
            val itemCount = list?.adapter?.count ?: 0
            if (list == null || itemCount == 0 || event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    selectedIndex = (selectedIndex + 1).coerceAtMost(itemCount - 1)
                    highlightSelection()
                    true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                    selectedIndex = (selectedIndex - 1).coerceAtLeast(0)
                    highlightSelection()
                    true
                }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    list.performItemClick(
                        list.getChildAt(selectedIndex - list.firstVisiblePosition),
                        selectedIndex,
                        list.adapter.getItemId(selectedIndex)
                    )
                    true
                }
                else -> false
            }
        }
        dialog.show()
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
            "\nTV manufacturers may apply their own idle timeout or hide third-party screensavers. The live preview shows rendering but does not prove that the TV will launch the service automatically."
        ).joinToString("\n")

        AlertDialog.Builder(this)
            .setTitle("Screensaver setup check")
            .setMessage(report)
            .setPositiveButton("Set as default") { _, _ -> activateScreensaver() }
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
        btnSetDefault.setOnClickListener { activateScreensaver() }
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
        if (isCurrentlyDefaultDream() && isScreensaverEnabled()) {
            Toast.makeText(this, "Ambient TV is already the default screensaver", Toast.LENGTH_SHORT).show()
            return
        }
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
        val dreamSettings = Intent(Settings.ACTION_DREAM_SETTINGS)
        val intent = if (dreamSettings.resolveActivity(packageManager) != null) dreamSettings else Intent(Settings.ACTION_SETTINGS)
        if (intent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, "Open the TV's Settings and choose Ambient TV in its screensaver options.", Toast.LENGTH_LONG).show()
            return
        }
        leavingForExternalActivity = true
        runCatching { startActivity(intent) }.onFailure {
            leavingForExternalActivity = false
            Toast.makeText(this, "Open the TV's Settings and choose Ambient TV in its screensaver options.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        inlineAmbientPreview.destroy()
        super.onDestroy()
    }
}
