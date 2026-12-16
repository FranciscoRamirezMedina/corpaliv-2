package cl.corpaliv.app.ui.screens

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class Confeti(
    val x: Float, val y: Float, val drift: Float,
    val giro: Float, val color: Color
)

@Composable
internal fun ConfettiAnimation(codigo: String) {
    val progreso = remember(codigo) { Animatable(0f) }
    val colores = listOf(Teal, MarcaRosa, MarcaAmarillo, MarcaCeleste, Green)
    val piezas = remember(codigo) {
        val random = Random(42)
        List(36) {
            Confeti(
                random.nextFloat(), random.nextFloat() * 0.5f,
                random.nextFloat() - 0.5f, random.nextFloat() * 720f,
                colores[it % colores.size]
            )
        }
    }
    LaunchedEffect(codigo) {
        if (ValueAnimator.areAnimatorsEnabled()) {
            progreso.animateTo(1f, tween(1700, easing = LinearEasing))
        } else {
            progreso.snapTo(1f)
        }
    }
    Box(
        Modifier.fillMaxWidth().height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("✓", color = Green, style = MaterialTheme.typography.displayLarge)
        Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            val t = progreso.value
            if (t < 1f) {
                piezas.forEachIndexed { index, pieza ->
                    val x = (pieza.x + pieza.drift * t * 0.4f) * size.width
                    val y = (pieza.y - 0.45f + t * t * 1.5f) * size.height
                    val lado = 5.dp.toPx()
                    rotate(pieza.giro * t, Offset(x, y)) {
                        drawRect(
                            color = pieza.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                            topLeft = Offset(x, y),
                            size = Size(lado, lado * (0.65f + 0.35f * sin(t * PI.toFloat() * 4 + index)))
                        )
                    }
                }
            }
        }
    }
}
