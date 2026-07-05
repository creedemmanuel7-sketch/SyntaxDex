package studio.credson.syntaxdex.ui.screens.dex

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.domain.model.Creature
import studio.credson.syntaxdex.domain.model.Worlds
import studio.credson.syntaxdex.ui.components.RarityBadge
import studio.credson.syntaxdex.ui.navigation.Routes
import javax.inject.Inject

@Composable
fun CreatureDetailScreen(
    navController: NavController,
    creatureId: String,
    viewModel: DexViewModel = hiltViewModel()
) {
    // On écoute la liste complète et on filtre localement
    val allCreatures by viewModel.filteredCreatures.collectAsState()

    // Utiliser directement le repository : on passe par un side-channel via LaunchedEffect
    var creature by remember { mutableStateOf<Creature?>(null) }

    LaunchedEffect(creatureId, allCreatures) {
        // Cherche d'abord dans la liste déjà chargée
        creature = allCreatures.find { it.id == creatureId }
    }

    Scaffold(
        containerColor = Color(0xFF0D0D1A)
    ) { padding ->
        val c = creature
        if (c == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00BFFF))
            }
        } else if (!c.isCaptured) {
            // Créature non capturée
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Créature inconnue",
                    fontSize = 24.sp,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Capture cette créature pour en apprendre plus",
                    fontSize = 14.sp,
                    color = Color(0xFF9E9E9E),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { navController.navigate(Routes.SESSION) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
                ) {
                    Text("Jouer maintenant", color = Color.White)
                }
            }
        } else {
            // Créature capturée — affiche les détails
            val world = Worlds.all.find { it.id == c.worldId }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // HEADER
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CARTE PRINCIPALE
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            RarityBadge(rarity = c.rarity)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = c.name,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = c.fullName,
                            fontSize = 16.sp,
                            color = Color(0xFF9E9E9E),
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = Color(0xFF7B2FBE).copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(24.dp))

                        // ÉTOILES MAÎTRISE
                        Text(text = "Maîtrise", fontSize = 13.sp, color = Color(0xFF00BFFF))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            for (i in 0..4) {
                                Text(
                                    text = if (i < c.masteryLevel) "⭐" else "☆",
                                    fontSize = 22.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val (masteryLabel, masteryColor) = when {
                            c.masteryLevel == 0 -> "Non maîtrisée" to Color(0xFF9E9E9E)
                            c.masteryLevel <= 2 -> "En apprentissage" to Color(0xFF9E9E9E)
                            c.masteryLevel <= 4 -> "Bien connue" to Color(0xFF00BFFF)
                            else -> "✨ Maîtrisée !" to Color(0xFFFFD700)
                        }
                        Text(text = masteryLabel, fontSize = 14.sp, color = masteryColor, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // DÉFINITION
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "Définition", fontSize = 13.sp, color = Color(0xFF00BFFF), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = c.shortDef, fontSize = 15.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // EXEMPLE RÉEL
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                    border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "Exemple concret", fontSize = 13.sp, color = Color(0xFF00BFFF), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 ${c.realExample}",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                if (world != null) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // MONDE
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                        border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = world.emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = "Monde", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                                Text(text = world.displayName, fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
