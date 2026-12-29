package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.highlight.Highlight
import com.maxrave.domain.manager.DataStoreManager.Values.FALSE
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.extension.hasEyeLight
import com.maxrave.simpmusic.ui.component.liquidGlass
import com.maxrave.simpmusic.viewModel.SettingsViewModel

@Composable
fun HomeQuickToggles(
    viewModel: SettingsViewModel,
    backdrop: PlatformBackdrop,
    modifier: Modifier = Modifier,
) {
    val lyricsUdp by viewModel.lyricsUdpEnabled.collectAsStateWithLifecycle()
    val vuTcp by viewModel.vuTcpEnabled.collectAsStateWithLifecycle()
    val eyeLight by viewModel.eyeLightEnabled.collectAsStateWithLifecycle()

    // El instante en que todavia no se lee lo guardado (null) vale lo de fabrica: solo el X11 prendido.
    val lyricsUdpEnabled = lyricsUdp != FALSE
    val vuTcpEnabled = vuTcp == TRUE
    val eyeLightEnabled = eyeLight == TRUE

    val allOff = !lyricsUdpEnabled && !vuTcpEnabled && !eyeLightEnabled

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IoToggleChip(
            active = allOff,
            highlightColor = Color(0xFFE05353),
            backdrop = backdrop,
            onClick = {
                viewModel.setLyricsUdpEnabled(false)
                viewModel.setVuTcpEnabled(false)
                viewModel.setEyeLightEnabled(false)
            },
        ) {
            Text("0", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        IoToggleChip(
            active = vuTcpEnabled,
            highlightColor = Color(0xFF8A5CF6),
            backdrop = backdrop,
            onClick = { viewModel.setVuTcpEnabled(!vuTcpEnabled) },
        ) {
            ChipIcon(active = vuTcpEnabled)
        }

        IoToggleChip(
            active = lyricsUdpEnabled,
            highlightColor = Color(0xFF8A5CF6),
            backdrop = backdrop,
            onClick = { viewModel.setLyricsUdpEnabled(!lyricsUdpEnabled) },
        ) {
            Text(
                "X11",
                fontFamily = FontFamily.Cursive,
                fontStyle = FontStyle.Italic,
                fontSize = 15.sp,
            )
        }

        // El ojo trasero del nubia baila con la musica. En otro celular este boton no sale.
        if (hasEyeLight) {
            IoToggleChip(
                active = eyeLightEnabled,
                highlightColor = Color(0xFF12B5CF),
                backdrop = backdrop,
                onClick = { viewModel.setEyeLightEnabled(!eyeLightEnabled) },
            ) {
                EyeIcon(active = eyeLightEnabled)
            }
        }
    }
}

@Composable
private fun ChipIcon(active: Boolean, modifier: Modifier = Modifier.size(18.dp)) {
    val color = if (active) Color(0xFFDCD1FF) else Color(0xFFAAAAAA)
    Canvas(modifier = modifier) {
        val bodyInset = size.width * 0.22f
        val bodySize = Size(size.width - bodyInset * 2, size.height - bodyInset * 2)
        val bodyTopLeft = androidx.compose.ui.geometry.Offset(bodyInset, bodyInset)
        drawRoundRect(
            color = color,
            topLeft = bodyTopLeft,
            size = bodySize,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.08f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.width * 0.09f),
        )
        val pinLength = bodyInset * 0.9f
        val strokeW = size.width * 0.07f
        val xs = listOf(0.28f, 0.5f, 0.72f).map { it * size.width }
        for (x in xs) {
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(x, bodyTopLeft.y),
                end = androidx.compose.ui.geometry.Offset(x, bodyTopLeft.y - pinLength),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(x, bodyTopLeft.y + bodySize.height),
                end = androidx.compose.ui.geometry.Offset(x, bodyTopLeft.y + bodySize.height + pinLength),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun IoToggleChip(
    active: Boolean,
    highlightColor: Color,
    backdrop: PlatformBackdrop,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, if (active) highlightColor else Color(0x55FFFFFF)),
        modifier = Modifier
            .height(36.dp)
            .liquidGlass(
                backdrop = backdrop,
                shape = shape,
                interactive = true,
                highlight = Highlight.Plain,
            )
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            content()
        }
    }
}

/**
 * El ojo que el nubia Neo 5 trae atras: ceja en diagonal con dos cortes, medio iris en pedazos con
 * la pupila dorada, y el parpado de abajo en angulo. Al tocarlo parpadea.
 */
@Composable
private fun EyeIcon(
    active: Boolean,
    modifier: Modifier = Modifier.size(24.dp),
) {
    val light by animateColorAsState(if (active) Color(0xFF19E6FF) else Color(0xFFAAAAAA))
    val pupil by animateColorAsState(if (active) Color(0xFFFFD34D) else Color(0xFF8A8A8A))
    val open = remember { Animatable(1f) }
    var before by remember { mutableStateOf(active) }
    LaunchedEffect(active) {
        if (active == before) return@LaunchedEffect
        before = active
        repeat(if (active) 2 else 1) {
            open.animateTo(0.06f, tween(90))
            open.animateTo(1f, tween(210))
        }
    }
    val part = remember { Path() }
    val lid = remember { Path() }
    val below = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.width

        fun Path.shape(vararg points: Float) {
            reset()
            moveTo(points[0] * s, points[1] * s)
            for (i in 2 until points.size step 2) lineTo(points[i] * s, points[i + 1] * s)
            close()
        }

        fun brow(vararg points: Float) {
            part.shape(*points)
            drawPath(part, light)
        }
        brow(0f, .82f, .62f, .20f, .73f, .15f, .73f, .285f, .18f, .82f)
        brow(.785f, .265f, .785f, .135f, .85f, .07f, .85f, .20f)
        brow(.905f, .15f, .905f, .02f, 1f, -.02f, 1f, .07f)

        // Al parpadear, todo lo de abajo se junta contra la ceja.
        val hinge = Offset(.455f * s, .54f * s)
        withTransform({
            rotate(-45f, hinge)
            scale(1f, open.value, hinge)
            rotate(45f, hinge)
        }) {
            below.shape(.175f, .86f, .80f, .265f, 1.2f, .265f, 1.2f, 1.2f, .1f, 1.2f)
            clipPath(below) {
                val centre = Offset(.505f * s, .49f * s)
                val r = .235f * s
                for ((from, sweep) in listOf(-46f to 51f, 17f to 50f, 79f to 60f)) {
                    drawArc(
                        color = light,
                        startAngle = from,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(centre.x - r, centre.y - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = .11f * s),
                    )
                }
                drawCircle(pupil, .12f * s, centre)
            }
            lid.shape(
                .41f, 1f, .50f, 1f, .875f, .785f, .985f, .56f, .985f, .31f,
                .89f, .38f, .89f, .535f, .80f, .705f, .475f, .90f,
            )
            drawPath(lid, light)
        }
    }
}
