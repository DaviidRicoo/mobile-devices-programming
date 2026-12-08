package com.example.myapp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Duracion de cada partida en segundos
const val GAME_TIME = 20

@Composable
fun GameScreen(modifier: Modifier = Modifier) {

    var score by remember { mutableStateOf(0) }
    var bestScore by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(GAME_TIME) }
    var isPlaying by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }

    // Posicion de la pelota dentro del area de juego (valores entre 0 y 1)
    var ballX by remember { mutableStateOf(0.5f) }
    var ballY by remember { mutableStateOf(0.5f) }

    // Cuenta atras: se lanza cada vez que empieza una partida
    LaunchedEffect(isPlaying) {
        while (isPlaying && timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        if (isPlaying) {
            isPlaying = false
            gameOver = true
            if (score > bestScore) bestScore = score
        }
    }

    fun startGame() {
        score = 0
        timeLeft = GAME_TIME
        ballX = 0.5f
        ballY = 0.5f
        gameOver = false
        isPlaying = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tap the Ball",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Score: ", fontSize = 20.sp)

                // Animacion de contenido: el numero sube cada vez que cambia
                AnimatedContent(
                    targetState = score,
                    transitionSpec = {
                        slideInVertically { it } + fadeIn() togetherWith
                                slideOutVertically { -it } + fadeOut()
                    },
                    label = "score"
                ) { value ->
                    Text(text = "$value", fontSize = 20.sp)
                }
            }

            Text(
                text = "Time: $timeLeft s",
                fontSize = 20.sp,
                color = if (timeLeft <= 5) Color.Red else Color.Unspecified
            )
        }

        Text(
            text = "Best: $bestScore",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Area de juego
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.LightGray, RoundedCornerShape(16.dp))
        ) {
            val ballSize = 70.dp

            // Animacion de valor: la pelota se desplaza suavemente a la nueva posicion
            val x by animateDpAsState(
                targetValue = (maxWidth - ballSize) * ballX,
                animationSpec = tween(300),
                label = "x"
            )
            val y by animateDpAsState(
                targetValue = (maxHeight - ballSize) * ballY,
                animationSpec = tween(300),
                label = "y"
            )

            if (isPlaying) {
                Ball(
                    modifier = Modifier
                        .offset(x, y)
                        .size(ballSize),
                    onClick = {
                        score++
                        ballX = Random.nextFloat()
                        ballY = Random.nextFloat()
                    }
                )
            }

            // Panel de inicio y de fin de partida
            StartPanel(
                visible = !isPlaying,
                gameOver = gameOver,
                score = score,
                onStart = { startGame() },
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun Ball(modifier: Modifier, onClick: () -> Unit) {

    // Animacion infinita: la pelota "late" todo el rato
    val infiniteTransition = rememberInfiniteTransition(label = "ball")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(Color(0xFFE91E63))
            .clickable { onClick() }
    )
}

@Composable
fun StartPanel(
    visible: Boolean,
    gameOver: Boolean,
    score: Int,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animacion de visibilidad: el panel aparece y desaparece con fade y escala
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
        modifier = modifier
    ) {
        Card(
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (gameOver) "Game Over!" else "Ready?",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(8.dp))

                if (gameOver) {
                    Text(text = "Your score: $score")
                } else {
                    Text(
                        text = "Tap the ball as many times as you can in $GAME_TIME seconds",
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(onClick = onStart) {
                    Text(if (gameOver) "Play again" else "Start")
                }
            }
        }
    }
}
