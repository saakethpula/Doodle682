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

@Composable
private fun DoodleScreen(modifier: Modifier = Modifier) {
    val marks = remember { mutableStateListOf<List<Offset>>() }
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Doodle",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val points = mutableStateListOf(down.position)
                        marks.add(points)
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
            val brushWidth = 8.dp.toPx()

            for (points in marks) {
                drawCircle(
                    color = Color.Black,
                    radius = brushWidth / 2,
                    center = points.first()
                )

                for (index in 1 until points.size) {
                    drawLine(
                        color = Color.Black,
                        start = points[index - 1],
                        end = points[index],
                        strokeWidth = brushWidth,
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