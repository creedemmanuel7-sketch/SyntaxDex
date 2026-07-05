package studio.credson.syntaxdex.ui.screens.dex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import studio.credson.syntaxdex.ui.components.CreatureGridCard

@Composable
fun GalleryScreen(
    navController: NavController,
    viewModel: DexViewModel = hiltViewModel()
) {
    val filteredCreatures by viewModel.filteredCreatures.collectAsState()
    val activeWorldFilter by viewModel.activeWorldFilter.collectAsState()
    val activeRarityFilter by viewModel.activeRarityFilter.collectAsState()

    val captured = filteredCreatures.count { it.isCaptured }
    val total = filteredCreatures.size

    Scaffold(
        containerColor = Color(0xFF0D0D1A)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                Text(
                    text = "SyntaxDex",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$captured/$total",
                    fontSize = 14.sp,
                    color = Color(0xFF00BFFF),
                    fontWeight = FontWeight.Bold
                )
            }

            // FILTRES MONDE
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DexFilter.entries.toList()) { filter ->
                    val isSelected = activeWorldFilter == filter
                    val label = when (filter) {
                        DexFilter.ALL -> "Tous"
                        DexFilter.NETZONE -> "🌐 NetZone"
                        DexFilter.AISECTOR -> "🤖 AI Sector"
                        DexFilter.DEVCORE -> "💻 DevCore"
                        DexFilter.CLOUDVAULT -> "☁️ CloudVault"
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setWorldFilter(filter) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF7B2FBE),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF1A1A2E),
                            labelColor = Color(0xFF9E9E9E)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFF9E9E9E).copy(alpha = 0.4f),
                            selectedBorderColor = Color(0xFF7B2FBE)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // FILTRES RARETÉ
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RarityFilter.entries.toList()) { filter ->
                    val isSelected = activeRarityFilter == filter
                    val (label, color) = when (filter) {
                        RarityFilter.ALL -> "Toutes" to Color(0xFF9E9E9E)
                        RarityFilter.COMMON -> "Common" to Color(0xFF9E9E9E)
                        RarityFilter.RARE -> "Rare" to Color(0xFF2196F3)
                        RarityFilter.EPIC -> "Epic" to Color(0xFF9C27B0)
                        RarityFilter.LEGENDARY -> "✨ Legendary" to Color(0xFFFFD700)
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setRarityFilter(filter) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color,
                            containerColor = Color(0xFF1A1A2E),
                            labelColor = Color(0xFF9E9E9E)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFF9E9E9E).copy(alpha = 0.4f),
                            selectedBorderColor = color
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // GRILLE CRÉATURES
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCreatures) { creature ->
                    CreatureGridCard(
                        creature = creature,
                        onClick = { navController.navigate("creature/${creature.id}") }
                    )
                }
            }
        }
    }
}
