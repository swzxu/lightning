package com.hrdcoreee.lighty

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hrdcoreee.lighty.ble.BoundDevice
import com.hrdcoreee.lighty.ble.ConnectionState
import com.hrdcoreee.lighty.ble.LightyBleManager
import com.hrdcoreee.lighty.ble.ScannedDevice
import com.hrdcoreee.lighty.i18n.Language
import com.hrdcoreee.lighty.ui.theme.ThemeMode
import com.hrdcoreee.lighty.ui.theme.ThemePalette
import com.hrdcoreee.lighty.update.UpdateEvent
import com.hrdcoreee.lighty.update.UpdateInfo
import com.hrdcoreee.lighty.update.UpdateManager
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * UI-facing state holder for Jetpack Compose screens.
 * Delegates strip control and BLE connection management to [LightyBleManager].
 */
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val bleManager = LightyBleManager.getInstance(app)
    private val prefs = app.getSharedPreferences("lighty_settings", Context.MODE_PRIVATE)

    // ---- Settings ---------------------------------------------------------

    private val _language = MutableStateFlow(
        Language.fromCode(prefs.getString(KEY_LANGUAGE, null))
    )
    val language: StateFlow<Language> = _language.asStateFlow()

    private val _showAllDevices = MutableStateFlow(prefs.getBoolean(KEY_SHOW_ALL, false))
    val showAllDevices: StateFlow<Boolean> = _showAllDevices.asStateFlow()

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _dynamicColor = MutableStateFlow(
        prefs.getBoolean(KEY_DYNAMIC_COLOR, Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
    )
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    private val _palette = MutableStateFlow(readThemePalette())
    val palette: StateFlow<ThemePalette> = _palette.asStateFlow()

    private val _material1Enabled = MutableStateFlow(prefs.getBoolean(KEY_MATERIAL_1, false))
    val material1Enabled: StateFlow<Boolean> = _material1Enabled.asStateFlow()

    // ---- OTA updates ------------------------------------------------------

    private val updateManager = UpdateManager(app)

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _checkingUpdate = MutableStateFlow(false)
    val checkingUpdate: StateFlow<Boolean> = _checkingUpdate.asStateFlow()

    /** null = not downloading; 0..100 during an in-progress download. */
    private val _downloadProgress = MutableStateFlow<Int?>(null)
    val downloadProgress: StateFlow<Int?> = _downloadProgress.asStateFlow()

    private val _updateEvents = Channel<UpdateEvent>(Channel.BUFFERED)
    val updateEvents = _updateEvents.receiveAsFlow()

    // ---- BLE state (delegated to LightyBleManager) -------------------------

    val scanning: StateFlow<Boolean> = bleManager.scanning
    val devices: StateFlow<List<ScannedDevice>> = bleManager.devices
    val connectionState: StateFlow<ConnectionState> = bleManager.connectionState
    val connectedDevice: StateFlow<ScannedDevice?> = bleManager.connectedDevice
    val boundDevice: StateFlow<BoundDevice?> = bleManager.boundDevice

    // ---- Light state (delegated to LightyBleManager) -----------------------

    val isOn: StateFlow<Boolean> = bleManager.isOn
    val hue: StateFlow<Float> = bleManager.hue
    val saturation: StateFlow<Float> = bleManager.saturation
    val value: StateFlow<Float> = bleManager.value
    val color: StateFlow<Color> = bleManager.color

    init {
        bleManager.setShowAllDevices(_showAllDevices.value)

        // Quietly look for a newer release on launch.
        checkForUpdates(silent = true)
    }

    fun isBluetoothEnabled(): Boolean = bleManager.isBluetoothEnabled()

    // ---- OTA updates ------------------------------------------------------

    fun checkForUpdates(silent: Boolean = false) {
        if (_checkingUpdate.value) return
        viewModelScope.launch {
            _checkingUpdate.value = true
            val result = runCatching { updateManager.check() }
            _checkingUpdate.value = false
            result
                .onSuccess { info ->
                    when {
                        info != null -> _updateInfo.value = info
                        !silent -> _updateEvents.trySend(UpdateEvent.UP_TO_DATE)
                    }
                }
                .onFailure { if (!silent) _updateEvents.trySend(UpdateEvent.CHECK_FAILED) }
        }
    }

    fun dismissUpdate() {
        _updateInfo.value = null
    }

    fun downloadAndInstallUpdate() {
        val info = _updateInfo.value ?: return
        val apkUrl = info.apkUrl
        if (apkUrl == null) {
            updateManager.openPage(info.pageUrl)
            _updateInfo.value = null
            return
        }
        if (_downloadProgress.value != null) return
        viewModelScope.launch {
            _downloadProgress.value = 0
            val file = updateManager.downloadApk(apkUrl) { progress ->
                _downloadProgress.value = progress
            }
            _downloadProgress.value = null
            if (file != null) {
                _updateInfo.value = null
                updateManager.installApk(file)
            } else {
                _updateEvents.trySend(UpdateEvent.DOWNLOAD_FAILED)
            }
        }
    }

    // ---- Settings modification --------------------------------------------

    fun setLanguage(language: Language) {
        _language.value = language
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun setShowAllDevices(show: Boolean) {
        _showAllDevices.value = show
        prefs.edit().putBoolean(KEY_SHOW_ALL, show).apply()
        bleManager.setShowAllDevices(show)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    private fun readThemeMode(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, null) ?: "") }
            .getOrDefault(ThemeMode.AUTO)

    fun setDynamicColor(enabled: Boolean) {
        _dynamicColor.value = enabled
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun setThemePalette(palette: ThemePalette) {
        _palette.value = palette
        prefs.edit().putString(KEY_PALETTE, palette.id).apply()
    }

    fun setMaterial1Enabled(enabled: Boolean) {
        _material1Enabled.value = enabled
        prefs.edit().putBoolean(KEY_MATERIAL_1, enabled).apply()
    }

    private fun readThemePalette(): ThemePalette =
        ThemePalette.fromId(prefs.getString(KEY_PALETTE, null))

    // ---- Scanning ---------------------------------------------------------

    fun toggleScan() = bleManager.toggleScan()

    fun startScan() = bleManager.startScan()

    fun stopScan() = bleManager.stopScan()

    // ---- Binding ----------------------------------------------------------

    fun bindAndConnect(device: ScannedDevice) = bleManager.bindAndConnect(device)

    fun unbind() = bleManager.unbind()

    // ---- Light control ----------------------------------------------------

    fun togglePower() = bleManager.togglePower()

    fun setPower(on: Boolean) = bleManager.setPower(on)

    fun onHueChange(hue: Float) = bleManager.onHueChange(hue)

    fun onSaturationValueChange(saturation: Float, value: Float) =
        bleManager.onSaturationValueChange(saturation, value)

    fun onBrightnessChange(brightness: Float) = bleManager.onBrightnessChange(brightness)

    fun applyColor(color: Color) = bleManager.applyColor(color)

    companion object {
        private const val KEY_LANGUAGE = "language"
        private const val KEY_SHOW_ALL = "show_all_devices"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_PALETTE = "theme_palette"
        private const val KEY_MATERIAL_1 = "material_1_enabled"
    }
}
