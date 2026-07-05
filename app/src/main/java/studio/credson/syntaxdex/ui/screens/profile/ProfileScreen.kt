package studio.credson.syntaxdex.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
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
import studio.credson.syntaxdex.domain.model.Rarity
import studio.credson.syntaxdex.ui.components.BadgeCard
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val progress by viewModel.progress.collectAsState()
    val badges by viewModel.badges.collectAsState()
    val totalCaptured by viewModel.totalCaptured.collectAsState()
    val totalCreatures by viewModel.totalCreatures.collectAsState()
    val capturedByRarity by viewModel.capturedByRarity.collectAsState()

    Scaffold(containerColor = Color(0xFF0D0D1A)) { padding ->
        if (progress == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF00BFFF))
            }
        } else {
            val prog = progress!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mon Profil",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Paramètres",
                            tint = Color(0xFFE8E8F0)
                        )
                    }
                    TextButton(onClick = {
                        viewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Text("Déco", color = Color.Red, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // CARTE NIVEAU
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Niveau", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                                Text(
                                    text = "${prog.globalLevel}",
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7B2FBE)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "XP Total", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                                Text(
                                    text = "${prog.totalXP} XP",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00BFFF)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { (prog.totalXP % 100) / 100f },
                            color = Color(0xFF7B2FBE),
                            trackColor = Color(0xFF0D0D1A),
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${100 - (prog.totalXP % 100)} XP pour le prochain niveau",
                            fontSize = 11.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CARTE STREAK
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "🔥 Streak actuel", fontSize = 13.sp, color = Color(0xFF9E9E9E))
                            Text(
                                text = "${prog.currentStreak} jours",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00BFFF)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "🏆 Record", fontSize = 13.sp, color = Color(0xFF9E9E9E))
                            Text(
                                text = "${prog.bestStreak} jours",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD700)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CARTE COLLECTION
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(text = "Collection", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$totalCaptured/$totalCreatures créatures capturées",
                            fontSize = 14.sp,
                            color = Color(0xFF00BFFF)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (totalCreatures > 0) {
                            LinearProgressIndicator(
                                progress = { totalCaptured.toFloat() / totalCreatures },
                                color = Color(0xFF7B2FBE),
                                trackColor = Color(0xFF0D0D1A),
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        // Par rareté
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(
                                Rarity.COMMON to Color(0xFF9E9E9E),
                                Rarity.RARE to Color(0xFF2196F3),
                                Rarity.EPIC to Color(0xFF9C27B0),
                                Rarity.LEGENDARY to Color(0xFFFFD700)
                            ).forEach { (rarity, color) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${capturedByRarity[rarity] ?: 0}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                    Text(
                                        text = rarity.name.lowercase().replaceFirstChar { it.uppercase() },
                                        fontSize = 11.sp,
                                        color = Color(0xFF9E9E9E)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION BADGES
                Text(text = "Badges", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${badges.count { it.isUnlocked }}/${badges.size} obtenus",
                    fontSize = 13.sp,
                    color = Color(0xFF00BFFF)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Grille de badges (non scrollable — on est déjà dans un scroll)
                val rows = badges.chunked(3)
                rows.forEach { rowBadges ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowBadges.forEach { badge ->
                            Box(modifier = Modifier.weight(1f)) {
                                BadgeCard(badge = badge)
                            }
                        }
                        // Remplir les colonnes vides si la dernière ligne est incomplète
                        repeat(3 - rowBadges.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
