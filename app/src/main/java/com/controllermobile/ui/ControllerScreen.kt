package com.controllermobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.controllermobile.bluetooth.GamepadButton
import com.controllermobile.bluetooth.HidGamepadManager
import com.controllermobile.ui.components.DPadControl
import com.controllermobile.ui.components.DiamondLayout
import com.controllermobile.ui.components.FaceButton
import com.controllermobile.ui.components.Joystick
import com.controllermobile.ui.components.LabelButton
import com.controllermobile.ui.theme.TextSecondary

private val Neutral = Color(0xFFB8C0CC)

@Composable
fun ControllerScreen(
    manager: HidGamepadManager,
    style: LayoutStyle,
    onExit: () -> Unit,
) {
    val status by manager.status.collectAsStateWithLifecycle()
    val (statusColor, statusText) = status.describe()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(style.background)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        // ------------------------------------------------------- bahu & status
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabelButton(style.lt, style.accent, { manager.setTrigger(left = true, pressed = it) }, 84.dp, 40.dp,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            Box(Modifier.size(8.dp))
            LabelButton(style.lb, style.accent, { manager.setButton(GamepadButton.LB, it) }, 84.dp, 40.dp,
                shape = RoundedCornerShape(8.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(statusColor, CircleShape)
                )
                Text(
                    statusText,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 6.dp, end = 4.dp),
                )
                TextButton(onClick = onExit) { Text("Menu", fontSize = 12.sp) }
            }

            LabelButton(style.rb, style.accent, { manager.setButton(GamepadButton.RB, it) }, 84.dp, 40.dp,
                shape = RoundedCornerShape(8.dp))
            Box(Modifier.size(8.dp))
            LabelButton(style.rt, style.accent, { manager.setTrigger(left = false, pressed = it) }, 84.dp, 40.dp,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
        }

        // ------------------------------------------------------- badan controller
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 8.dp),
        ) {
            // Kiri: stik kiri + D-pad (urutan beda antara Xbox dan PS)
            Box(Modifier.weight(1f).fillMaxHeight()) {
                val leftStick = @Composable { m: Modifier ->
                    Joystick(style.accent, { x, y -> manager.setLeftStick(x, y) }, m)
                }
                val dpad = @Composable { m: Modifier ->
                    DPadControl(Neutral, { manager.setDpad(it) }, m)
                }
                if (style.leftStickOnTop) {
                    leftStick(Modifier.align(Alignment.TopStart))
                    dpad(Modifier.align(Alignment.BottomEnd))
                } else {
                    dpad(Modifier.align(Alignment.TopStart))
                    leftStick(Modifier.align(Alignment.BottomEnd))
                }
            }

            // Tengah: View/Share, Home, Menu/Options, L3, R3
            Column(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                LabelButton(style.home, style.accent, { manager.setButton(GamepadButton.HOME, it) }, 52.dp, 52.dp,
                    shape = CircleShape, fontSize = 12)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabelButton(style.back, Neutral, { manager.setButton(GamepadButton.BACK, it) }, 72.dp, 32.dp, fontSize = 12)
                    LabelButton(style.start, Neutral, { manager.setButton(GamepadButton.START, it) }, 72.dp, 32.dp, fontSize = 12)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabelButton(style.l3, Neutral, { manager.setButton(GamepadButton.L3, it) }, 52.dp, 30.dp, fontSize = 11)
                    LabelButton(style.r3, Neutral, { manager.setButton(GamepadButton.R3, it) }, 52.dp, 30.dp, fontSize = 11)
                }
            }

            // Kanan: tombol muka + stik kanan
            Box(Modifier.weight(1f).fillMaxHeight()) {
                DiamondLayout(
                    cell = 50.dp,
                    top = { FaceButton(style.top, { manager.setButton(GamepadButton.Y, it) }) },
                    right = { FaceButton(style.right, { manager.setButton(GamepadButton.B, it) }) },
                    bottom = { FaceButton(style.bottom, { manager.setButton(GamepadButton.A, it) }) },
                    left = { FaceButton(style.left, { manager.setButton(GamepadButton.X, it) }) },
                    modifier = Modifier.align(Alignment.TopEnd),
                )
                Joystick(
                    accent = style.accent,
                    onMove = { x, y -> manager.setRightStick(x, y) },
                    modifier = Modifier.align(Alignment.BottomStart),
                )
            }
        }
    }
}
