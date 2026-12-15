package com.controllermobile.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.bluetooth.HidStatus
import com.controllermobile.bluetooth.displayName
import com.controllermobile.bluetooth.isComputer
import com.controllermobile.bluetooth.label
import com.controllermobile.data.ControllerLayout
import com.controllermobile.data.TriggerMode
import com.controllermobile.ui.components.DiamondLayout
import com.controllermobile.ui.theme.AppBackground
import com.controllermobile.ui.theme.AppSurface
import com.controllermobile.ui.theme.StatusAmber
import com.controllermobile.ui.theme.StatusGreen
import com.controllermobile.ui.theme.StatusRed
import com.controllermobile.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    manager: HidGamepadManager,
    layout: ControllerLayout,
    onLayoutChange: (ControllerLayout) -> Unit,
    triggerMode: TriggerMode,
    onTriggerModeChange: (TriggerMode) -> Unit,
    permissionsGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onStartGamepad: () -> Unit,
    onStopGamepad: () -> Unit,
    onEditLayout: () -> Unit,
    onEditAppearance: () -> Unit,
    onPlay: () -> Unit,
) {
    val status by manager.status.collectAsStateWithLifecycle()
    var devices by remember { mutableStateOf<List<BluetoothDevice>>(emptyList()) }

    fun refresh() {
        devices = if (permissionsGranted) manager.bondedDevices() else emptyList()
    }

    LifecycleResumeEffect(permissionsGranted) {
        refresh()
        onPauseOrDispose { }
    }
    LaunchedEffect(status) { refresh() }

    val systemDialog = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refresh() }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // ---------------------------------------------------------- kiri: layout
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Controller Mobile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Pilih layout controller", color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ControllerLayout.entries.forEach { option ->
                    LayoutCard(
                        style = option.style(),
                        selected = option == layout,
                        onClick = { onLayoutChange(option) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Button(
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Mulai Main", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEditLayout, modifier = Modifier.weight(1f)) {
                    Text("Atur posisi tombol", maxLines = 1)
                }
                OutlinedButton(onClick = onEditAppearance, modifier = Modifier.weight(1f)) {
                    Text("Ubah tampilan", maxLines = 1)
                }
            }
            SettingRow(
                title = "Trigger analog",
                subtitle = if (triggerMode == TriggerMode.ANALOG) {
                    "Sentuh bagian atas trigger = ringan, geser ke bawah = penuh"
                } else {
                    "Trigger langsung penuh saat ditekan"
                },
                checked = triggerMode == TriggerMode.ANALOG,
                onCheckedChange = { onTriggerModeChange(if (it) TriggerMode.ANALOG else TriggerMode.DIGITAL) },
            )
        }

        // ---------------------------------------------------------- kanan: koneksi
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Koneksi Bluetooth", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            StatusCard(status)

            when {
                !permissionsGranted -> Button(onClick = onRequestPermissions, modifier = Modifier.fillMaxWidth()) {
                    Text("Izinkan akses Bluetooth")
                }

                status is HidStatus.Idle -> Button(onClick = onStartGamepad, modifier = Modifier.fillMaxWidth()) {
                    Text("Aktifkan gamepad")
                }

                status is HidStatus.BluetoothOff -> Button(
                    onClick = { systemDialog.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Nyalakan Bluetooth") }

                status is HidStatus.Unsupported -> Unit

                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                systemDialog.launch(
                                    Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                                        .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                                )
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Buat HP terlihat") }
                        if (status is HidStatus.Connected || status is HidStatus.Connecting) {
                            OutlinedButton(onClick = { manager.disconnect() }, modifier = Modifier.weight(1f)) {
                                Text("Putuskan")
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Perangkat terpasang",
                            color = TextSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { refresh() }) { Text("Muat ulang") }
                    }
                    if (devices.isEmpty()) {
                        Text("Belum ada perangkat yang dipasangkan.", color = TextSecondary, fontSize = 13.sp)
                    }
                    devices.forEach { device ->
                        DeviceRow(
                            device = device,
                            status = status,
                            canConnect = status is HidStatus.Ready || status is HidStatus.Connected,
                            onConnect = { manager.connect(device) },
                        )
                    }
                    PairingHelp()
                }
            }

            if (permissionsGranted && status !is HidStatus.Idle) {
                TextButton(onClick = onStopGamepad, modifier = Modifier.fillMaxWidth()) {
                    Text("Matikan gamepad", color = StatusRed)
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LayoutCard(
    style: LayoutStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = style.background),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) style.accent else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DiamondLayout(
                cell = 24.dp,
                top = { MiniFace(style.top) },
                right = { MiniFace(style.right) },
                bottom = { MiniFace(style.bottom) },
                left = { MiniFace(style.left) },
            )
            Text(style.name, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                style.summary,
                color = TextSecondary,
                fontSize = 10.sp,
                maxLines = 2,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
            )
            Text(
                if (selected) "Dipilih" else " ",
                color = style.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun MiniFace(face: FaceButtonStyle) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(face.color.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(face.label, color = face.color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusCard(status: HidStatus) {
    val (color, text) = status.describe()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(text, fontSize = 14.sp)
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun DeviceRow(
    device: BluetoothDevice,
    status: HidStatus,
    canConnect: Boolean,
    onConnect: () -> Unit,
) {
    val connected = (status as? HidStatus.Connected)?.address == device.address
    val connecting = (status as? HidStatus.Connecting)?.address == device.address
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(device.displayName(), maxLines = 1)
            Text(
                if (device.isComputer()) "Komputer" else "Perangkat lain",
                color = TextSecondary,
                fontSize = 12.sp,
            )
        }
        when {
            connected -> Text("Terhubung", color = StatusGreen, fontSize = 13.sp)
            connecting -> Text("Menghubungkan…", color = StatusAmber, fontSize = 13.sp)
            else -> TextButton(onClick = onConnect, enabled = canConnect) { Text("Hubungkan") }
        }
    }
}

@Composable
private fun PairingHelp() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppSurface, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Cara menyambungkan ke PC", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        val steps = listOf(
            "Tekan \"Buat HP terlihat\".",
            "Di PC: Settings › Bluetooth & devices › Add device › Bluetooth, pilih nama HP ini.",
            "Kalau HP sudah pernah dipasangkan dengan PC, hapus dulu (Remove device) di PC dan HP, lalu pasangkan ulang agar PC mengenalinya sebagai gamepad.",
            "Setelah terpasang, tekan \"Hubungkan\" di nama PC pada daftar di atas.",
            "Gamepad tetap aktif walau aplikasi ditutup. Matikan lewat notifikasi atau tombol \"Matikan gamepad\".",
        )
        steps.forEachIndexed { i, step ->
            Text("${i + 1}. $step", color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(2.dp))
    }
}

fun HidStatus.describe(): Pair<Color, String> {
    val color = when (this) {
        HidStatus.Idle -> TextSecondary
        HidStatus.Unsupported, HidStatus.BluetoothOff, is HidStatus.Error -> StatusRed
        HidStatus.Starting, HidStatus.Ready, is HidStatus.Connecting -> StatusAmber
        is HidStatus.Connected -> StatusGreen
    }
    return color to label()
}
