package org.example.project.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.banner_placeholder
import org.example.project.network.buildFullImageUrl
import org.jetbrains.compose.resources.painterResource

data class EmergencyItem(
    val id: Int,
    val title: String,
    val image: String
)

@Composable
fun EmergencyCard(
    item: EmergencyItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBgColors: List<Color> = listOf(
        Color(0xFFEAE6FD), // Lavender
        Color(0xFFE3F0FF), // Sky Blue
        Color(0xFFFDE4E0), // Peach
        Color(0xFFD9F6E2), // Mint
        Color(0xFFFFF0D6), // Cream
        Color(0xFFFFE1EC)  // Pink
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColors.random()),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = buildFullImageUrl(item.image),
                    placeholder = painterResource(Res.drawable.banner_placeholder),
                    error = painterResource(Res.drawable.banner_placeholder),
                    contentDescription = item.title,
                    modifier = Modifier.size(54.dp)
                )
            }

            Text(
                text = item.title,
                fontSize = 13.sp,
                letterSpacing = 0.13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A232C),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
