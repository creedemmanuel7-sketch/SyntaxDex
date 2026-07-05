package studio.credson.syntaxdex.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.credson.syntaxdex.domain.model.Rarity

@Composable
fun RarityBadge(rarity: Rarity) {
    val (label, color) = when (rarity) {
        Rarity.COMMON -> "Common" to Color(0xFF9E9E9E)
        Rarity.RARE -> "Rare" to Color(0xFF2196F3)
        Rarity.EPIC -> "Epic" to Color(0xFF9C27B0)
        Rarity.LEGENDARY -> "Legendary" to Color(0xFFFFD700)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
