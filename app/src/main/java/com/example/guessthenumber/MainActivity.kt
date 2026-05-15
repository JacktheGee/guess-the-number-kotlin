package com.example.guessthenumber

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guessthenumber.ui.theme.GuessTheNumberTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GuessTheNumberTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GuessingGameScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun GuessingGameScreen(modifier: Modifier = Modifier) {
    var guess by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("I have chosen a number, surely you know how to count from 1 to 100?") }
    var secretNumber by remember { mutableStateOf((1..100).random()) }
    var attempts by remember { mutableStateOf(0) }
    var lastGuess by remember { mutableStateOf("") }
    var annoyance by remember { mutableStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }
    var showEndDialog by remember { mutableStateOf(false) }
    var endTitle by remember { mutableStateOf("") }
    var endMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val badGuessSound = remember {
        MediaPlayer.create(context, R.raw.classic_hurt)
    }

    DisposableEffect(Unit) {
        onDispose {
            badGuessSound.release()
        }
    }

    val tooLowMessages = listOf(
        "Too low. Did you even try?",
        "Aim higher. Obviously.",
        "Low. Painfully low."
    )

    val tooHighMessages = listOf(
        "Do you always overshoot by this much?",
        "Too high. Rein it in.",
        "You soared past it. Predictably."
    )

    val resetMessages = listOf(
        "Fine, another round. Try better this time.",
        "If we must...",
        "Hurry up then, I've got places to be."
    )

    GameBackground(modifier = modifier) {
        GameContent(
            guess = guess,
            message = message,
            annoyance = annoyance,
            lastGuess = lastGuess,
            onGuessChange = { guess = it },
            onConsultOracle = {
                if (gameOver) {
                    message = "You lose. You get nothing!"
                    return@GameContent
                }

                val number = guess.toIntOrNull()

                if (number == null) {
                    message = "Numbers. I asked you for numbers."
                } else if (number !in 1..100) {
                    message = "Between 1 and 100, stupid."
                } else {
                    attempts++
                    lastGuess = number.toString()

                    val difference = abs(number - secretNumber)
                    val reduction = difference / 2

                    when {
                        number < secretNumber -> {
                            badGuessSound.seekTo(0)
                            badGuessSound.start()
                            annoyance = (annoyance + reduction).coerceAtMost(100)
                            message = tooLowMessages.random()
                        }

                        number > secretNumber -> {
                            badGuessSound.seekTo(0)
                            badGuessSound.start()
                            annoyance = (annoyance + reduction).coerceAtMost(100)
                            message = tooHighMessages.random()
                        }

                        else -> {
                            message = "Well... we got there in the end I guess. $attempts attempts!"
                            gameOver = true
                            endTitle = "You win, I hope you're happy."
                            endMessage = "You found it in $attempts attempts."
                            showEndDialog = true
                        }
                    }

                    if (annoyance >= 100) {
                        annoyance = 100
                        gameOver = true
                        message = "No more. You're clearly awful at this."
                        endTitle = "You truly are awful at this. It was $secretNumber."
                        endMessage = "No more. You made $attempts terrible guesses."
                        showEndDialog = true
                    }

                    guess = ""
                }
            }
        )
    }

    if (showEndDialog) {
        EndGameDialog(
            title = endTitle,
            message = endMessage,
            onRestart = {
                secretNumber = (1..100).random()
                guess = ""
                attempts = 0
                message = resetMessages.random()
                lastGuess = ""
                annoyance = 0
                gameOver = false
                showEndDialog = false
            }
        )
    }
}

@Composable
fun GameBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        content()
    }
}

@Composable
fun GameContent(
    guess: String,
    message: String,
    annoyance: Int,
    lastGuess: String,
    onGuessChange: (String) -> Unit,
    onConsultOracle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        GameTitle()

        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = (-40).dp)
        ) {
            OracleSection(
                message = message,
                annoyance = annoyance
            )

            Spacer(modifier = Modifier.height(16.dp))

            GuessInput(
                guess = guess,
                onGuessChange = onGuessChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onConsultOracle) {
                Text("Consult the Oracle?")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LastGuessText(lastGuess = lastGuess)
        }
    }
}

@Composable
fun GameTitle() {
    Text(
        text = "The Irritated Oracle!",
        color = Color(0xFFE6D6FF),
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.offset(y = 16.dp)
    )
}

@Composable
fun OracleSection(
    message: String,
    annoyance: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "oracleFloat")

    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = -65f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "oracleFloatOffset"
    )

    Box(contentAlignment = Alignment.BottomCenter) {
        Image(
            painter = painterResource(id = R.drawable.djinn_tier_5),
            contentDescription = "An angry oracle",
            modifier = Modifier
                .size(450.dp)
                .fillMaxWidth()
                .offset(y = floatOffset.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnnoyanceBar(annoyance = annoyance)

            Spacer(modifier = Modifier.height(20.dp))

            OracleMessage(message = message)

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun AnnoyanceBar(annoyance: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .height(24.dp)
            .offset(y = (-32).dp)
            .background(Color(0xFF8B1E1E)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(annoyance / 100f)
                .height(24.dp)
                .background(Color(0xFF4CAF50))
        )

        Text(
            text = "Annoyance: $annoyance",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OracleMessage(message: String) {
    Text(
        text = message,
        color = Color(0xFFE6D6FF),
        modifier = Modifier
            .background(Color(0x44301934))
            .padding(8.dp)
    )
}

@Composable
fun GuessInput(
    guess: String,
    onGuessChange: (String) -> Unit
) {
    TextField(
        value = guess,
        onValueChange = onGuessChange,
        placeholder = {
            Text("Enter a number")
        }
    )
}

@Composable
fun LastGuessText(lastGuess: String) {
    Text(
        text = "Last guess: ${if (lastGuess == "") "None" else lastGuess}",
        color = Color(0xFFE6D6FF)
    )
}

@Composable
fun EndGameDialog(
    title: String,
    message: String,
    onRestart: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(title)
        },
        text = {
            Text(message)
        },
        confirmButton = {
            Button(onClick = onRestart) {
                Text("Do you really want to try again?")
            }
        }
    )
}