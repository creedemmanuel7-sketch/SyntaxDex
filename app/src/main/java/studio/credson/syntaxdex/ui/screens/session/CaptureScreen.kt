package studio.credson.syntaxdex.ui.screens.session

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlinx.coroutines.delay

@Composable
fun CaptureScreen(
    creatureName: String,
    wasCorrect: Boolean,
    onAnimationFinished: () -> Unit
) {
    // Animation d'entrée scale
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(300),
        label = "alpha"
    )

    // Pulse de l'emoji
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val emojiScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emojiScale"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(2000)
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale)
                .then(Modifier.run { this }),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (wasCorrect) {
                // Confettis simulés
                Box(modifier = Modifier.fillMaxWidth().height(60.dp)) {
                    val colors = listOf(
                        Color(0xFF7B2FBE), Color(0xFF00BFFF), Color(0xFFFFD700),
                        Color(0xFF00E676), Color(0xFFFF4081), Color(0xFFFF9100),
                        Color(0xFF40C4FF), Color(0xFFE040FB)
                    )
                    val offsets = listOf(0.1f, 0.2f, 0.35f, 0.5f, 0.6f, 0.72f, 0.83f, 0.92f)
                    colors.forEachIndexed { i, color ->
                        val confettiAnim by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 60f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800 + i * 120, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "confetti$i"
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .offset(
                                    x = (offsets[i] * 300).dp - 12.dp,
                                    y = (confettiAnim * 0.5f).dp
                                )
                                .background(color, shape = androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                }

                Text(
                    text = "⚡",
                    fontSize = 80.sp,
                    modifier = Modifier.scale(emojiScale)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "CAPTURÉ !",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00BFFF),
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = creatureName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7B2FBE),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "+ 10 XP",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700)
                )
            } else {
                Text(
                    text = "💨",
                    fontSize = 80.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "RATÉ",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = creatureName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Réessaie demain",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}
