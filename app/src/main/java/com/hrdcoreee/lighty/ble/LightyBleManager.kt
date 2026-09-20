package com.hrdcoreee.lighty.ble

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.hrdcoreee.lighty.widget.LightyWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Central singleton orchestrating Bluetooth LE operations, persistent strip state,
 * background widget/device controls interactions, and idle power management.
 */
class LightyBleManager private constructor(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ble = BleController(appContext)
    private val prefs = appContext.getSharedPreferences("lighty_settings", Context.MODE_PRIVATE)

    // ---- Reactive state ----------------------------------------------------

    val scanning: StateFlow<Boolean> = ble.scanning
    val devices: StateFlow<List<ScannedDevice>> = ble.devices
    val connectionState: StateFlow<ConnectionState> = ble.connectionState
    val connectedDevice: StateFlow<ScannedDevice?> = ble.connectedDevice

    private val _boundDevice = MutableStateFlow(readBoundDevice())
    val boundDevice: StateFlow<BoundDevice?> = _boundDevice.asStateFlow()

    private val _isOn = MutableStateFlow(prefs.getBoolean(KEY_POWER, false))
    val isOn: StateFlow<Boolean> = _isOn.asStateFlow()

    private val _hue = MutableStateFlow(prefs.getFloat(KEY_HUE, 0f))
    val hue: StateFlow<Float> = _hue.asStateFlow()

    private val _saturation = MutableStateFlow(prefs.getFloat(KEY_SAT, 1f))
    val saturation: StateFlow<Float> = _saturation.asStateFlow()

    private val _value = MutableStateFlow(prefs.getFloat(KEY_VAL, 1f))
    val value: StateFlow<Float> = _value.asStateFlow()

    private val _color = MutableStateFlow(Color.hsv(_hue.value, _saturation.value, _value.value))
    val color: StateFlow<Color> = _color.asStateFlow()

    // Stream for external subscribers (e.g., ControlsProviderService)
    private val _stateUpdates = MutableSharedFlow<Unit>(
        replay = 1,
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val stateUpdates: SharedFlow<Unit> = _stateUpdates.asSharedFlow()

    // Paced queue for continuous color updates (HSV slider dragging)
    private val colorSendQueue = Channel<ByteArray>(Channel.CONFLATED)

    // Frames queued when a background interaction occurs while GATT is reconnecting
    private val pendingBackgroundFrames = ArrayList<ByteArray>()

    private var isForeground = false
    private var boundPingJob: Job? = null
    private var idleDisconnectJob: Job? = null

    init {
        _stateUpdates.tryEmit(Unit)

        // Color send worker
        scope.launch {
            for (frame in colorSendQueue) {
                ble.send(frame)
                persistLight()
                delay(COLOR_SEND_INTERVAL_MS)
            }
        }

        // Connection state observer
        scope.launch {
            ble.connectionState.collect { state ->
                when (state) {
                    ConnectionState.CONNECTED -> {
                        synchronized(pendingBackgroundFrames) {
                            if (pendingBackgroundFrames.isNotEmpty()) {
                                for (frame in pendingBackgroundFrames) {
                                    ble.send(frame)
                                }
                                pendingBackgroundFrames.clear()
                            } else {
                                applySavedStateToDevice()
                            }
                        }
                    }
                    ConnectionState.DISCONNECTED,
                    ConnectionState.FAILED -> {
                        synchronized(pendingBackgroundFrames) {
                            pendingBackgroundFrames.clear()
                        }
                    }
                    else -> Unit
                }
                notifyStateChanged()
            }
        }

        // Auto-connect if bound on launch
        if (_boundDevice.value != null) {
            connectBound()
        }
    }

    // ---- Foreground / Background lifecycle --------------------------------

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        if (foreground) {
            idleDisconnectJob?.cancel()
            idleDisconnectJob = null
            if (_boundDevice.value != null) {
                startBoundLoop()
                if (ble.connectionState.value == ConnectionState.DISCONNECTED ||
                    ble.connectionState.value == ConnectionState.FAILED
                ) {
                    connectBound()
                }
            }
        } else {
            boundPingJob?.cancel()
            boundPingJob = null
            scheduleIdleDisconnect()
        }
    }

    private fun scheduleIdleDisconnect() {
        if (!isForeground) {
            idleDisconnectJob?.cancel()
            idleDisconnectJob = scope.launch {
                delay(BACKGROUND_IDLE_TIMEOUT_MS)
                if (!isForeground && ble.connectionState.value != ConnectionState.DISCONNECTED) {
                    ble.disconnect()
                }
            }
        }
    }

    private fun ensureConnectedAndSend(frame: ByteArray) {
        val bound = _boundDevice.value ?: return
        if (ble.connectionState.value == ConnectionState.CONNECTED) {
            ble.send(frame)
        } else {
            synchronized(pendingBackgroundFrames) {
                pendingBackgroundFrames.add(frame)
            }
            if (ble.connectionState.value != ConnectionState.CONNECTING) {
                ble.connect(bound.toScannedDevice())
            }
        }
        scheduleIdleDisconnect()
    }

    // ---- Scanning & Device Management -------------------------------------

    fun isBluetoothEnabled(): Boolean = ble.isBluetoothEnabled()

    fun setShowAllDevices(show: Boolean) = ble.setShowAllDevices(show)

    fun toggleScan() = if (scanning.value) ble.stopScan() else ble.startScan()

    fun startScan() = ble.startScan()

    fun stopScan() = ble.stopScan()

    fun bindAndConnect(device: ScannedDevice) {
        val bound = BoundDevice(device.address, device.name)
        _boundDevice.value = bound
        prefs.edit()
            .putString(KEY_BOUND_ADDR, bound.address)
            .putString(KEY_BOUND_NAME, bound.name)
            .apply()
        ble.connect(device)
        if (isForeground) startBoundLoop()
        notifyStateChanged()
    }

    fun unbind() {
        boundPingJob?.cancel()
        boundPingJob = null
        _boundDevice.value = null
        prefs.edit().remove(KEY_BOUND_ADDR).remove(KEY_BOUND_NAME).apply()
        ble.disconnect()
        ble.startScan()
        notifyStateChanged()
    }

    private fun connectBound() {
        val bound = _boundDevice.value ?: return
        ble.connect(bound.toScannedDevice())
    }

    private fun startBoundLoop() {
        boundPingJob?.cancel()
        boundPingJob = scope.launch {
            while (isActive) {
                val bound = _boundDevice.value ?: break
                when (connectionState.value) {
                    ConnectionState.DISCONNECTED,
                    ConnectionState.FAILED -> ble.connect(bound.toScannedDevice())
                    ConnectionState.CONNECTED -> ble.pingRssi()
                    ConnectionState.CONNECTING -> Unit
                }
                delay(PING_INTERVAL_MS)
            }
        }
    }

    // ---- Light Controls ---------------------------------------------------

    fun togglePower() = setPower(!_isOn.value)

    fun setPower(on: Boolean) {
        _isOn.value = on
        persistLight()
        if (on) {
            ensureConnectedAndSend(ElkProtocol.POWER_ON)
            sendColorNow()
        } else {
            ensureConnectedAndSend(ElkProtocol.POWER_OFF)
        }
        notifyStateChanged()
    }

    fun onHueChange(hue: Float) {
        if (!_isOn.value) return
        updateHsv(hue = hue.coerceIn(0f, 360f))
    }

    fun onSaturationValueChange(saturation: Float, value: Float) {
        if (!_isOn.value) return
        updateHsv(
            saturation = saturation.coerceIn(0f, 1f),
            value = value.coerceIn(0f, 1f)
        )
    }

    fun onBrightnessChange(brightness: Float) {
        if (!_isOn.value) return
        updateHsv(value = brightness.coerceIn(0f, 1f))
    }

    fun stepBrightness(delta: Float) {
        if (!_isOn.value) return
        val current = _value.value
        val next = (current + delta).coerceIn(0.05f, 1f)
        onBrightnessChange(next)
    }

    fun applyColor(color: Color) {
        if (!_isOn.value) return
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        updateHsv(hue = hsv[0], saturation = hsv[1], value = hsv[2])
    }

    fun applyPreset(colorInt: Int) {
        if (!_isOn.value) {
            _isOn.value = true
            persistLight()
            ensureConnectedAndSend(ElkProtocol.POWER_ON)
        }
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorInt, hsv)
        updateHsv(hue = hsv[0], saturation = hsv[1], value = hsv[2])
    }

    private fun updateHsv(
        hue: Float = _hue.value,
        saturation: Float = _saturation.value,
        value: Float = _value.value
    ) {
        _hue.value = hue
        _saturation.value = saturation
        _value.value = value
        _color.value = Color.hsv(hue, saturation, value)
        enqueueColor(throttled = true)
        scheduleIdleDisconnect()
        notifyStateChanged()
    }

    private fun sendColorNow() = enqueueColor(throttled = false)

    private fun enqueueColor(throttled: Boolean) {
        val c = _color.value
        val frame = ElkProtocol.color(
            (c.red * 255f).roundToInt(),
            (c.green * 255f).roundToInt(),
            (c.blue * 255f).roundToInt()
        )
        if (throttled) {
            colorSendQueue.trySend(frame)
        } else {
            ensureConnectedAndSend(frame)
        }
    }

    private fun applySavedStateToDevice() {
        if (_isOn.value) {
            ble.send(ElkProtocol.POWER_ON)
            sendColorNow()
        } else {
            ble.send(ElkProtocol.POWER_OFF)
        }
    }

    // ---- Persistence & Notification ---------------------------------------

    private fun persistLight() {
        prefs.edit()
            .putBoolean(KEY_POWER, _isOn.value)
            .putFloat(KEY_HUE, _hue.value)
            .putFloat(KEY_SAT, _saturation.value)
            .putFloat(KEY_VAL, _value.value)
            .apply()
    }

    private fun readBoundDevice(): BoundDevice? {
        val address = prefs.getString(KEY_BOUND_ADDR, null) ?: return null
        return BoundDevice(address, prefs.getString(KEY_BOUND_NAME, null))
    }

    private fun notifyStateChanged() {
        _stateUpdates.tryEmit(Unit)
        runCatching {
            LightyWidgetProvider.updateAllWidgets(appContext)
        }
    }

    companion object {
        private const val COLOR_SEND_INTERVAL_MS = 30L
        private const val PING_INTERVAL_MS = 10_000L
        private const val BACKGROUND_IDLE_TIMEOUT_MS = 15_000L

        private const val KEY_POWER = "power"
        private const val KEY_HUE = "hue"
        private const val KEY_SAT = "saturation"
        private const val KEY_VAL = "value"
        private const val KEY_BOUND_ADDR = "bound_address"
        private const val KEY_BOUND_NAME = "bound_name"

        @Volatile
        private var instance: LightyBleManager? = null

        fun getInstance(context: Context): LightyBleManager =
            instance ?: synchronized(this) {
                instance ?: LightyBleManager(context.applicationContext).also { instance = it }
            }
    }
}
