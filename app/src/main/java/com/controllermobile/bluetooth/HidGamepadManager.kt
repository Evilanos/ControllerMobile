package com.controllermobile.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppQosSettings
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

sealed interface HidStatus {
    data object Idle : HidStatus
    data object Unsupported : HidStatus
    data object BluetoothOff : HidStatus
    data object Starting : HidStatus
    data object Ready : HidStatus
    data class Connecting(val name: String, val address: String) : HidStatus
    data class Connected(val name: String, val address: String) : HidStatus
    data class Error(val message: String) : HidStatus
}

/**
 * Mendaftarkan HP sebagai perangkat Bluetooth HID (gamepad) dan mengirim
 * input report ke host (PC) yang terhubung.
 *
 * Semua pemanggilan API Bluetooth di sini butuh izin BLUETOOTH_CONNECT
 * (Android 12+), yang diminta di MainActivity sebelum [start] dipanggil.
 */
@SuppressLint("MissingPermission")
class HidGamepadManager(context: Context) {

    private val appContext = context.applicationContext
    private val adapter: BluetoothAdapter? =
        appContext.getSystemService(BluetoothManager::class.java)?.adapter

    private val callbackExecutor = Executors.newSingleThreadExecutor()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _status = MutableStateFlow<HidStatus>(HidStatus.Idle)
    val status: StateFlow<HidStatus> = _status.asStateFlow()

    private val _state = MutableStateFlow(GamepadState())
    val state: StateFlow<GamepadState> = _state.asStateFlow()

    @Volatile private var hid: BluetoothHidDevice? = null
    @Volatile private var host: BluetoothDevice? = null
    @Volatile private var registered = false
    private var started = false

    private val sdp = BluetoothHidDeviceAppSdpSettings(
        "Controller Mobile",
        "Mobile Gamepad",
        "ControllerMobile",
        BluetoothHidDevice.SUBCLASS2_GAMEPAD,
        HidDescriptor.DESCRIPTOR,
    )

    private val qos = BluetoothHidDeviceAppQosSettings(
        BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
        800, 9, 0, 11250,
        BluetoothHidDeviceAppQosSettings.MAX,
    )

    init {
        // StateFlow otomatis menggabungkan update yang beruntun, jadi kalau
        // joystick bergerak sangat cepat hanya state terbaru yang dikirim.
        scope.launch {
            _state.collect { sendReport(it) }
        }
    }

    // ---------------------------------------------------------------- lifecycle

    fun start() {
        if (started) return
        val adapter = adapter ?: run {
            _status.value = HidStatus.Unsupported
            return
        }
        started = true
        ContextCompat.registerReceiver(
            appContext,
            bluetoothStateReceiver,
            IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        if (adapter.isEnabled) bindProfile() else _status.value = HidStatus.BluetoothOff
    }

    fun stop() {
        if (!started) return
        started = false
        runCatching { appContext.unregisterReceiver(bluetoothStateReceiver) }
        releaseProfile()
        _status.value = HidStatus.Idle
    }

    private fun bindProfile() {
        if (hid != null) return
        _status.value = HidStatus.Starting
        val ok = adapter?.getProfileProxy(appContext, profileListener, BluetoothProfile.HID_DEVICE) == true
        if (!ok) _status.value = HidStatus.Unsupported
    }

    private fun releaseProfile() {
        val proxy = hid ?: return
        runCatching {
            host?.let { proxy.disconnect(it) }
            proxy.unregisterApp()
        }
        runCatching { adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy) }
        hid = null
        host = null
        registered = false
    }

    // ---------------------------------------------------------------- public API

    fun isBluetoothEnabled(): Boolean = adapter?.isEnabled == true

    /** Perangkat yang sudah dipasangkan, komputer ditaruh paling atas. */
    fun bondedDevices(): List<BluetoothDevice> =
        runCatching { adapter?.bondedDevices?.toList().orEmpty() }
            .getOrDefault(emptyList())
            .sortedByDescending { it.isComputer() }

    fun connect(device: BluetoothDevice): Boolean {
        val proxy = hid ?: return false
        if (!registered) return false
        host?.let { if (it.address != device.address) proxy.disconnect(it) }
        return proxy.connect(device)
    }

    fun disconnect() {
        val proxy = hid ?: return
        host?.let { proxy.disconnect(it) }
    }

    fun setButton(button: GamepadButton, pressed: Boolean) =
        _state.update { it.withButton(button, pressed) }

    fun setDpad(mask: Int) = _state.update { it.copy(dpad = mask) }

    fun setLeftStick(x: Float, y: Float) = _state.update { it.copy(lx = x, ly = y) }

    fun setRightStick(x: Float, y: Float) = _state.update { it.copy(rx = x, ry = y) }

    /**
     * Trigger dikirim sebagai sumbu analog (0..1) sekaligus tombol digital
     * (aktif mulai [TRIGGER_BUTTON_THRESHOLD]) untuk game yang membaca tombol.
     */
    fun setTrigger(left: Boolean, value: Float) = _state.update {
        val v = value.coerceIn(0f, 1f)
        val pressed = v >= TRIGGER_BUTTON_THRESHOLD
        if (left) it.withButton(GamepadButton.LT, pressed).copy(lt = v)
        else it.withButton(GamepadButton.RT, pressed).copy(rt = v)
    }

    /** Lepas semua input (dipakai saat keluar dari layar controller). */
    fun resetInputs() {
        _state.value = GamepadState()
    }

    // ---------------------------------------------------------------- internals

    private fun sendReport(state: GamepadState) {
        val proxy = hid ?: return
        val device = host ?: return
        runCatching { proxy.sendReport(device, HidDescriptor.REPORT_ID, state.toReport()) }
    }

    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1)) {
                BluetoothAdapter.STATE_ON -> bindProfile()
                BluetoothAdapter.STATE_TURNING_OFF, BluetoothAdapter.STATE_OFF -> {
                    releaseProfile()
                    _status.value = HidStatus.BluetoothOff
                }
            }
        }
    }

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            val device = proxy as BluetoothHidDevice
            hid = device
            val ok = device.registerApp(sdp, null, qos, callbackExecutor, hidCallback)
            if (!ok) {
                _status.value = HidStatus.Error(
                    "Gagal mendaftarkan gamepad. Tutup aplikasi lain yang memakai mode Bluetooth HID lalu coba lagi."
                )
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            hid = null
            host = null
            registered = false
            if (started) {
                _status.value = if (isBluetoothEnabled()) HidStatus.Starting else HidStatus.BluetoothOff
            }
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            this@HidGamepadManager.registered = registered
            if (registered) {
                _status.value = HidStatus.Ready
                // Host terakhir yang "tercolok" -> coba sambung ulang otomatis.
                pluggedDevice?.let { hid?.connect(it) }
            } else {
                host = null
                if (hid != null && started) {
                    _status.value = HidStatus.Error("Gamepad tidak lagi terdaftar di Bluetooth.")
                }
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    host = device
                    _status.value = HidStatus.Connected(device.displayName(), device.address)
                    sendReport(_state.value)
                }
                BluetoothProfile.STATE_CONNECTING ->
                    _status.value = HidStatus.Connecting(device.displayName(), device.address)
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (host == null || host?.address == device.address) {
                        host = null
                        if (registered) _status.value = HidStatus.Ready
                    }
                }
            }
        }

        override fun onGetReport(device: BluetoothDevice, type: Byte, id: Byte, bufferSize: Int) {
            val proxy = hid ?: return
            if (type == BluetoothHidDevice.REPORT_TYPE_INPUT) {
                proxy.replyReport(device, type, HidDescriptor.REPORT_ID.toByte(), _state.value.toReport())
            } else {
                proxy.reportError(device, BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ)
            }
        }

        override fun onSetReport(device: BluetoothDevice, type: Byte, id: Byte, data: ByteArray) {
            hid?.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
        }
    }
}

private const val TRIGGER_BUTTON_THRESHOLD = 0.3f

fun HidStatus.label(): String = when (this) {
    HidStatus.Idle -> "Gamepad belum aktif"
    HidStatus.Unsupported -> "HP ini tidak mendukung mode gamepad Bluetooth (HID Device)."
    HidStatus.BluetoothOff -> "Bluetooth mati"
    HidStatus.Starting -> "Menyiapkan gamepad…"
    HidStatus.Ready -> "Siap — belum terhubung ke PC"
    is HidStatus.Connecting -> "Menghubungkan ke $name…"
    is HidStatus.Connected -> "Terhubung ke $name"
    is HidStatus.Error -> message
}

@SuppressLint("MissingPermission")
fun BluetoothDevice.displayName(): String = runCatching { name }.getOrNull() ?: address

@SuppressLint("MissingPermission")
fun BluetoothDevice.isComputer(): Boolean =
    runCatching { bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER }
        .getOrDefault(false)
