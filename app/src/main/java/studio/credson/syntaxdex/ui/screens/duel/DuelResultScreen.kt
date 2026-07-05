package studio.credson.syntaxdex.ui.screens.duel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun DuelResultScreen(
    navController: NavController,
    viewModel: DuelViewModel = hiltViewModel()
) {
    val currentDuel by viewModel.currentDuel.collectAsState()
    val myAnswers by viewModel.myAnswers.collectAsState()

    val myScore = myAnswers.count { it }
    val total = currentDuel?.questions?.size ?: 10
    val isWinner = myScore > total / 2

    val title = if (isWinner) "🏆 Victoire !" else "💪 Bien joué !"
    val titleColor = if (isWinner) Color(0xFFFFD700) else Color(0xFF00BFFF)
    val xpReward = if (isWinner) "+15 XP" else "+5 XP"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = titleColor
        )

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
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
                    text = "Ton score",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$myScore/$total",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE8E8F0)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = xpReward,
                    fontSize = 16.sp,
                    color = Color(0xFF00BFFF),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Résultat en attente si l'adversaire n'a pas encore joué.",
            fontSize = 13.sp,
            color = Color.Gray,
            fontStyle = FontStyle.Italic,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                navController.navigate(Routes.DUEL_LOBBY) {
                    popUpTo(Routes.DUEL_LOBBY) { inclusive = false }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
        ) {
            Text("Retour aux duels", color = Color(0xFFE8E8F0), fontSize = 16.sp)
        }
    }
}
