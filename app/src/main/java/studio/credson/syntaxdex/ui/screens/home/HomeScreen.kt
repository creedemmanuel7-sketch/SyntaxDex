package studio.credson.syntaxdex.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val userProgress by viewModel.userProgress.collectAsState()
    val todayCreatures by viewModel.todayCreatures.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        containerColor = Color(0xFF0D0D1A)
    ) { padding ->
        if (isLoading || userProgress == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00BFFF))
            }
        } else {
            val progress = userProgress!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // HEADER
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "SyntaxDex",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7B2FBE)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "🔥 ${progress.currentStreak} jours",
                        fontSize = 14.sp,
                        color = Color(0xFF00BFFF)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { navController.navigate(Routes.PROFILE) }) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil",
                            tint = Color(0xFFE8E8F0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // CARTE XP
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Niveau ${progress.globalLevel}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        val xpProgress = (progress.totalXP % 100) / 100f
                        LinearProgressIndicator(
                            progress = { xpProgress },
                            color = Color(0xFF7B2FBE),
                            trackColor = Color(0xFF1A1A2E),
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${progress.totalXP} XP",
                            fontSize = 12.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // SECTION "Session du jour"
                Text(
                    text = "Session du jour",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${todayCreatures.size} créatures t'attendent",
                    fontSize = 13.sp,
                    color = Color(0xFF00BFFF)
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                if (todayCreatures.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
                        border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🎉", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tout à jour !",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE8E8F0)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tu as révisé toutes tes créatures.\nReviens demain !",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { navController.navigate(Routes.SESSION) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
                    ) {
                        Text("Jouer maintenant", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // SECTION "Tes Mondes"
                Text(
                    text = "Tes Mondes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = { navController.navigate(Routes.WORLDMAP) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7B2FBE))
                ) {
                    Text("Voir la carte")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.navigate(Routes.DEX) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFF00BFFF)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00BFFF))
                ) {
                    Text("Mon SyntaxDex")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.navigate(Routes.DUEL_LOBBY) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7B2FBE))
                ) {
                    Text("⚔️ Duels")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { navController.navigate(Routes.LEADERBOARD) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFF00BFFF)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00BFFF))
                ) {
                    Text("🏆 Classement")
                }
            }
        }
    }
}
