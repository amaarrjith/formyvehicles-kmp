package org.example.project.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.eme_accident
import formyvehiclesai.shared.generated.resources.eme_break
import formyvehiclesai.shared.generated.resources.eme_elec
import formyvehiclesai.shared.generated.resources.eme_mech
import formyvehiclesai.shared.generated.resources.eme_medical
import formyvehiclesai.shared.generated.resources.eme_tyre
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

data class EmergencyItem(
    val id: String,
    val title: String,
    val backgroundColor: Color,
    val imageRes: DrawableResource
)

fun defaultEmergencyItems(): List<EmergencyItem> = listOf(
    EmergencyItem("tyre", "Tyre Works", Color(0xFFEAE6FD), imageRes = Res.drawable.eme_tyre),
    EmergencyItem("mechanical", "Mechanical", Color(0xFFEAE6FD), imageRes = Res.drawable.eme_mech),
    EmergencyItem("medical", "Medical", Color(0xFFFDE4E0), imageRes = Res.drawable.eme_medical),
    EmergencyItem("electrical", "Electrical", Color(0xFFD9F6E2), imageRes = Res.drawable.eme_elec),
    EmergencyItem("breakdown", "Breakdown", Color(0xFFD9F6E2), imageRes = Res.drawable.eme_break),
    EmergencyItem("accident", "Accident", Color(0xFFFDE4E0), imageRes = Res.drawable.eme_accident),
)

@Composable
fun EmergencyServicesScreen(
    onCategoryClick: ((EmergencyItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val items = defaultEmergencyItems()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(top = 10.dp)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Emergency Services",
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 32.sp,
            letterSpacing = 0.26.sp,
            color = Color(0xFF1A232C)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Select a service for instant 24/7 roadside help",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.28.sp,
            color = Color(0xFF607181)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 3x3 GRID LAYOUT
        val chunkedItems = items.chunked(3)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            chunkedItems.forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { item ->
                        Box(modifier = Modifier.weight(1f)) {
                            EmergencyCard(
                                item = item,
                                onClick = { onCategoryClick?.invoke(item) }
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyCard(
    item: EmergencyItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = item.backgroundColor),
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
                Image(
                    painter = painterResource(item.imageRes),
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
