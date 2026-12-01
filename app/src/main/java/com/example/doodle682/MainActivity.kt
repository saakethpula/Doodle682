package com.example.doodle682

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.doodle682.ui.theme.Doodle682Theme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Doodle682Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DoodleScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

private class BrushStroke(val color: Color, val widthPx: Float, start: Offset) {
    val points = mutableStateListOf(start)
}

@Composable
private fun DoodleScreen(modifier: Modifier = Modifier) {
    val marks = remember { mutableStateListOf<BrushStroke>() }
    val palette = remember {
        listOf("Black" to Color.Black, "Blue" to Color.Blue, "Red" to Color.Red)
    }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableFloatStateOf(8f) }

    val currentColor by rememberUpdatedState(selectedColor)
    val currentSize by rememberUpdatedState(brushSize)
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Doodle",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        Row(modifier = Modifier.padding(horizontal = 16.dp)) {
            for ((name, color) in palette) {
                Button(
                    onClick = { selectedColor = color },
                    modifier = Modifier.padding(end = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color,
                        contentColor = Color.White
                    )
                ) {
                    Text(if (selectedColor == color) "✓ $name" else name)
                }
            }
        }

        Text(
            text = "Brush size: ${brushSize.toInt()} dp",
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Slider(
            value = brushSize,
            onValueChange = { brushSize = it },
            valueRange = 2f..32f,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Row(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(
                onClick = { marks.removeLastOrNull() },
                enabled = marks.isNotEmpty(),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("Undo")
            }

            Button(
                onClick = { marks.clear() },
                enabled = marks.isNotEmpty()
            ) {
                Text("Clear canvas")
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val stroke = BrushStroke(currentColor, currentSize.dp.toPx(), down.position)
                        marks.add(stroke)
                        val points = stroke.points
                        down.consume()

                        while (true) {
                            val change = awaitPointerEvent().changes
                                .firstOrNull { it.id == down.id } ?: break
                            if (change.isConsumed) break

                            if (change.position != points.last()) {
                                points.add(change.position)
                            }
                            change.consume()

                            if (!change.pressed) break
                        }
                    }
                }
        ) {
            for (stroke in marks) {
                val points = stroke.points

                drawCircle(
                    color = stroke.color,
                    radius = stroke.widthPx / 2,
                    center = points.first()
                )

                for (index in 1 until points.size) {
                    drawLine(
                        color = stroke.color,
                        start = points[index - 1],
                        end = points[index],
                        strokeWidth = stroke.widthPx,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoodleScreenPreview() {
    Doodle682Theme {
        DoodleScreen()
    }
}