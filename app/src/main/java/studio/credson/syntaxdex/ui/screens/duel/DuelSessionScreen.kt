package studio.credson.syntaxdex.ui.screens.duel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun DuelSessionScreen(
    navController: NavController,
    viewModel: DuelViewModel = hiltViewModel()
) {
    val currentDuel by viewModel.currentDuel.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val duelComplete by viewModel.duelComplete.collectAsState()

    LaunchedEffect(duelComplete) {
        if (duelComplete) {
            navController.navigate(Routes.DUEL_RESULT) {
                popUpTo(Routes.DUEL_SESSION) { inclusive = true }
            }
        }
    }

    if (currentDuel == null) return

    val questions = currentDuel!!.questions
    val question = questions.getOrNull(currentIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${currentIndex + 1}/${questions.size}",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = Color(0xFF00BFFF),
            trackColor = Color(0xFF1A1A2E)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // CARD CENTRALE
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Quel est ce terme ?",
                    fontSize = 16.sp,
                    color = Color(0xFF00BFFF)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = question.creatureName,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE8E8F0),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // OPTIONS
        question.options.forEach { option ->
            OutlinedButton(
                onClick = { viewModel.answerQuestion(option) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFFE8E8F0)
                ),
                border = BorderStroke(1.dp, Color(0xFF7B2FBE)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = option,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
