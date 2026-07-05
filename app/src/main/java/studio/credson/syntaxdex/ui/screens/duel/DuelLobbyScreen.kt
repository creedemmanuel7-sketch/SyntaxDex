package studio.credson.syntaxdex.ui.screens.duel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import studio.credson.syntaxdex.domain.model.Duel
import studio.credson.syntaxdex.ui.navigation.Routes
import studio.credson.syntaxdex.ui.screens.profile.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuelLobbyScreen(
    navController: NavController,
    viewModel: DuelViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val progress by profileViewModel.progress.collectAsState()
    val activeDuels by viewModel.activeDuels.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var opponentIdInput by remember { mutableStateOf("") }
    var opponentPseudoInput by remember { mutableStateOf("") }

    val myUid = FirebaseAuth.getInstance().currentUser?.uid

    val globalLevel = progress?.globalLevel ?: 0

    if (globalLevel < 5) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D0D1A))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚔️ Duels verrouillés",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Atteins le niveau 5 pour débloquer les duels",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { navController.navigate(Routes.SESSION) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
            ) {
                Text("Jouer et XP", color = Color(0xFFE8E8F0))
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(16.dp)
    ) {
        // HEADER
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.navigateUp() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = Color(0xFFE8E8F0)
                )
            }
            Text(
                text = "⚔️ Duels",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE8E8F0)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // CRÉER UN DUEL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Défier un joueur",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE8E8F0)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = opponentIdInput,
                    onValueChange = { opponentIdInput = it },
                    label = { Text("ID du joueur adverse", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7B2FBE),
                        unfocusedBorderColor = Color(0xFF7B2FBE).copy(alpha = 0.5f),
                        focusedTextColor = Color(0xFFE8E8F0),
                        unfocusedTextColor = Color(0xFFE8E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = opponentPseudoInput,
                    onValueChange = { opponentPseudoInput = it },
                    label = { Text("Pseudo adverse", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7B2FBE),
                        unfocusedBorderColor = Color(0xFF7B2FBE).copy(alpha = 0.5f),
                        focusedTextColor = Color(0xFFE8E8F0),
                        unfocusedTextColor = Color(0xFFE8E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        if (opponentIdInput.isNotBlank() && opponentPseudoInput.isNotBlank()) {
                            viewModel.createDuel(opponentIdInput, opponentPseudoInput)
                            opponentIdInput = ""
                            opponentPseudoInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Envoyer le défi", color = Color(0xFFE8E8F0))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Mes duels en cours",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE8E8F0)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        if (activeDuels.isEmpty()) {
            Text(
                text = "Aucun duel en cours",
                fontSize = 14.sp,
                color = Color.Gray,
                fontStyle = FontStyle.Italic
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeDuels) { duel ->
                    val isChallenger = duel.challengerId == myUid
                    val opponentName = if (isChallenger) duel.opponentPseudo else duel.challengerPseudo
                    
                    val myStatus = when (duel.status) {
                        "pending" -> if (isChallenger) "En attente de l'adversaire" else "À ton tour !"
                        "active" -> if (isChallenger) "À ton tour !" else "En attente de l'adversaire"
                        "challenger_done" -> if (isChallenger) "En attente de l'adversaire" else "À ton tour !"
                        else -> "Inconnu"
                    }
                    
                    val canPlay = (isChallenger && (duel.status == "pending" || duel.status == "active" && duel.challengerAnswers.isEmpty())) ||
                                  (!isChallenger && (duel.status == "pending" || duel.status == "active" || duel.status == "challenger_done") && duel.opponentAnswers.isEmpty())
                                  
                    val timeRemaining = maxOf(0L, (duel.expiresAt - System.currentTimeMillis()) / (1000 * 60 * 60))
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canPlay) {
                                viewModel.selectDuel(duel)
                                navController.navigate(Routes.DUEL_SESSION)
                            },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
                        border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "vs $opponentName",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE8E8F0)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = myStatus,
                                    fontSize = 13.sp,
                                    color = if (canPlay) Color(0xFF00BFFF) else Color.Gray
                                )
                                Text(
                                    text = "Expire dans ${timeRemaining}h",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            if (canPlay) {
                                Button(
                                    onClick = {
                                        viewModel.selectDuel(duel)
                                        navController.navigate(Routes.DUEL_SESSION)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
                                ) {
                                    Text("Jouer", color = Color(0xFFE8E8F0))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
