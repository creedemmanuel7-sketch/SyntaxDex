package studio.credson.syntaxdex.ui.screens.session

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import studio.credson.syntaxdex.ui.components.RarityBadge
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun SessionScreen(
    navController: NavController,
    viewModel: SessionViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val sessionComplete by viewModel.sessionComplete.collectAsState()
    val currentStep by viewModel.currentStep.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val options by viewModel.currentOptions.collectAsState()
    val lastAnswerCorrect by viewModel.lastAnswerCorrect.collectAsState()

    val totalCreatures = viewModel.totalCreatures
    val creature by viewModel.currentCreature.collectAsState()

    LaunchedEffect(sessionComplete) {
        if (sessionComplete) {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.HOME) { inclusive = true }
            }
        }
    }


    Scaffold(
        containerColor = Color(0xFF0D0D1A)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color(0xFF00BFFF),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (creature != null && !sessionComplete) {
                val currentCreature = creature!!
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentStep) {
                        SessionStep.FLASHCARD -> {
                            Text(
                                text = "Créature ${currentIndex + 1}/$totalCreatures",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 32.dp)
                            )
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                                border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        RarityBadge(rarity = currentCreature.rarity)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = currentCreature.name,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = currentCreature.fullName,
                                        fontSize = 14.sp,
                                        color = Color(0xFF9E9E9E),
                                        fontStyle = FontStyle.Italic
                                    )
                                    Spacer(modifier = Modifier.height(32.dp))
                                    HorizontalDivider(color = Color(0xFF7B2FBE))
                                    Spacer(modifier = Modifier.height(32.dp))
                                    Text(
                                        text = "Appuie pour révéler la définition",
                                        fontSize = 13.sp,
                                        color = Color(0xFF00BFFF),
                                        fontStyle = FontStyle.Italic
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                            Button(
                                onClick = { viewModel.onFlashcardRevealed() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
                            ) {
                                Text("Révéler", color = Color.White)
                            }
                        }

                        SessionStep.QCM -> {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                                border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 32.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RarityBadge(rarity = currentCreature.rarity)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = currentCreature.shortDef,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Text(
                                        text = "Quel est ce terme ?",
                                        fontSize = 14.sp,
                                        color = Color(0xFF00BFFF),
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }
                            
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                options.forEach { option ->
                                    OutlinedButton(
                                        onClick = { viewModel.onAnswerSelected(option) },
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, Color(0xFF7B2FBE)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                    ) {
                                        Text(option.text, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }

                        SessionStep.RESULT -> {
                            CaptureScreen(
                                creatureName = currentCreature.name,
                                wasCorrect = lastAnswerCorrect,
                                onAnimationFinished = { viewModel.onNextCreature() }
                            )
                        }
                    }
                }
            }
        }
    }
}
