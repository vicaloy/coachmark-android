package com.example.coachmark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.coachmark.ui.theme.CoachmarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoachmarkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    CoachMarkDemo()
                }
            }
        }
    }
}

@Composable
fun CoachMarkDemo() {
    var showCoachMark by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Botón que activa el coachmark
        Button(
            onClick = { showCoachMark = true },
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text("Mostrar CoachMark")
        }

        // Coordenadas del agujero
        val holeRect = Rect(
            offset = Offset(300f, 700f),
            size = Size(200f, 100f)
        )

        // AnimatedVisibility con animación de entrada
        AnimatedVisibility(
            visible = showCoachMark,
            enter = fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(animationSpec = tween(200)),
        ) {
            HighlightOverlay(
                holeRect = holeRect,
                onDismiss = { showCoachMark = false }
            )
        }
    }
}



@Preview
@Composable
fun CoachMark() {
    val holeRect = Rect(
        offset = Offset(150f, 400f),
        size = Size(200f, 120f)
    )
    HighlightOverlay(holeRect) { }
}

@Composable
fun HighlightOverlay(
    holeRect: Rect, // Coordenadas del agujero
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    onDismiss()
                }
            }
    ) {
        // Dibuja overlay con "agujero"
        OverlayWithHoleUsingFloats(holeRect)

        // Flecha animada
        ArrowIndicator(targetRect = holeRect)
    }
}

@Composable
fun OverlayWithHoleUsingFloats(baseRect: Rect) {
    val pulseScale = remember { Animatable(1f) }

    // Animación de pulso infinita
    LaunchedEffect(Unit) {
        while (true) {
            pulseScale.animateTo(
                targetValue = 1.05f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
        }
    }

    // Calcula el nuevo rect escalado desde el centro
    val scaledRect = remember(pulseScale.value, baseRect) {
        val center = baseRect.center
        val newWidth = baseRect.width * pulseScale.value
        val newHeight = baseRect.height * pulseScale.value

        Rect(
            offset = Offset(
                x = center.x - newWidth / 2,
                y = center.y - newHeight / 2
            ),
            size = Size(newWidth, newHeight)
        )
    }

    // Dibujo del overlay y agujero
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(alpha = 0.99f) // importante para transparencia
    ) {
        drawRect(
            color = Color.Black.copy(alpha = 0.7f),
            size = size
        )

        drawIntoCanvas { canvas ->
            val clearPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                xfermode = android.graphics.PorterDuffXfermode(
                    android.graphics.PorterDuff.Mode.CLEAR
                )
            }

            canvas.nativeCanvas.drawRoundRect(
                scaledRect.left,
                scaledRect.top,
                scaledRect.right,
                scaledRect.bottom,
                32f,
                32f,
                clearPaint
            )
        }
    }
}



@Composable
fun ArrowIndicator(targetRect: Rect) {
    val offsetY = remember { Animatable(0f) }

    // Animación de rebote
    LaunchedEffect(Unit) {
        while (true) {
            offsetY.animateTo(
                targetValue = -20f,
                animationSpec = tween(500, easing = LinearOutSlowInEasing)
            )
            offsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(500, easing = FastOutLinearInEasing)
            )
        }
    }

    Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = "Arrow",
        tint = Color.Red,
        modifier = Modifier
            .offset {
                IntOffset(
                    targetRect.center.x.toInt() - 24, // Centrar icono (suponiendo 48dp)
                    (targetRect.center.y - 100 + offsetY.value).toInt()
                )
            }
            .size(48.dp)
    )
}


