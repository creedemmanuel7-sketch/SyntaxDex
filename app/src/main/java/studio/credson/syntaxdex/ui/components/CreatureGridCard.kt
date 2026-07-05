package studio.credson.syntaxdex.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.credson.syntaxdex.domain.model.Creature

@Composable
fun CreatureGridCard(creature: Creature, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (creature.isCaptured) Color(0xFF1A1A2E) else Color(0xFF0F0F1E)
        ),
        border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.83f)
            .clickable(onClick = onClick)
    ) {
        if (!creature.isCaptured) {
            // Silhouette — créature non capturée
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Grand "?" en fond
                Text(
                    text = "?",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.07f),
                    modifier = Modifier.align(Alignment.Center)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "???",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9E9E9E)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    RarityBadge(rarity = creature.rarity)
                }
            }
        } else {
            // Créature capturée
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    RarityBadge(rarity = creature.rarity)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = creature.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = creature.fullName,
                    fontSize = 11.sp,
                    color = Color(0xFF9E9E9E),
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    for (i in 0..4) {
                        Text(
                            text = if (i < creature.masteryLevel) "⭐" else "☆",
                            fontSize = 14.sp,
                            color = if (i < creature.masteryLevel) Color(0xFFFFD700) else Color(0xFF9E9E9E)
                        )
                    }
                }
            }
        }
    }
}
