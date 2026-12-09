package org.example.project.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.banner1
import formyvehiclesai.shared.generated.resources.banner2
import formyvehiclesai.shared.generated.resources.eme_accident
import formyvehiclesai.shared.generated.resources.eme_break
import formyvehiclesai.shared.generated.resources.eme_elec
import formyvehiclesai.shared.generated.resources.eme_mech
import formyvehiclesai.shared.generated.resources.eme_medical
import formyvehiclesai.shared.generated.resources.eme_tyre
import formyvehiclesai.shared.generated.resources.hc_1
import formyvehiclesai.shared.generated.resources.hc_2
import formyvehiclesai.shared.generated.resources.hc_3
import formyvehiclesai.shared.generated.resources.hc_4
import formyvehiclesai.shared.generated.resources.hc_5
import formyvehiclesai.shared.generated.resources.ic_filter_figma
import formyvehiclesai.shared.generated.resources.ic_location
import formyvehiclesai.shared.generated.resources.ic_notification_bell
import formyvehiclesai.shared.generated.resources.ic_profile_user
import formyvehiclesai.shared.generated.resources.oth_1
import formyvehiclesai.shared.generated.resources.oth_2
import formyvehiclesai.shared.generated.resources.oth_3
import formyvehiclesai.shared.generated.resources.oth_4
import formyvehiclesai.shared.generated.resources.rm_1
import formyvehiclesai.shared.generated.resources.rm_2
import formyvehiclesai.shared.generated.resources.rm_3
import formyvehiclesai.shared.generated.resources.rm_4
import formyvehiclesai.shared.generated.resources.rm_5
import formyvehiclesai.shared.generated.resources.rm_6
import formyvehiclesai.shared.generated.resources.rm_7
import formyvehiclesai.shared.generated.resources.us_1
import formyvehiclesai.shared.generated.resources.us_2
import formyvehiclesai.shared.generated.resources.us_3
import formyvehiclesai.shared.generated.resources.us_4
import io.ktor.http.ContentType
import org.example.project.AppCarousel
import org.example.project.AppSearchField
import org.example.project.BaseToastHost
import org.example.project.viewmodel.OthersViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.getKoin

@Composable
fun OthersScreen(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    userName: String = "",
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    viewModel: OthersViewModel = org.koin.compose.koinInject()
) {
    val address = viewModel.userAddress
    val isLoading = viewModel.isLoading
    var searchText by remember { mutableStateOf("") }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Shadowed white top header matching Figma (152:1027)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Others",
                            fontSize = 15.sp,
                            letterSpacing = 0.3.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1A232C)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Bell icon with purple dot
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { onNotificationClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(0xFFF3F5F3), CircleShape)
                                        .border(0.8.dp, Color(0xFFE2E8F0), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(Res.drawable.ic_notification_bell),
                                        contentDescription = "Notifications",
                                        colorFilter = ColorFilter.tint(Color(0xFF1A232C)),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .background(Color(0xFF682BF7), CircleShape)
                                )
                            }

                            // Profile Avatar Circle
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color(0xFFEEF2F6), CircleShape)
                                    .border(0.8.dp, Color(0xFFD0DAED), CircleShape)
                                    .clickable { onProfileClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (userName.isNotBlank()) {
                                    val initials = remember(userName) {
                                        val parts = userName.trim().split("\\s+".toRegex())
                                        if (parts.size == 1) parts[0].take(2).uppercase()
                                        else (parts[0].take(1) + parts[1].take(1)).uppercase()
                                    }
                                    Text(
                                        text = initials,
                                        color = Color(0xFF682BF7),
                                        fontSize = 14.sp,
                                        letterSpacing = 0.14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(Res.drawable.ic_profile_user),
                                        contentDescription = "Profile",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppSearchField(
                            modifier = Modifier.weight(1f),
                            value = searchText,
                            onValueChange = { searchText = it },
                            title = null,
                            placeholder = "Search services, hotels etc...",
                            isSecure = false,
                            isMandatory = false
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(0.8.dp, Color(0xFFC5C6CC), RoundedCornerShape(8.dp))
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_filter_figma),
                                contentDescription = "Filter",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.ic_location),
                            contentDescription = "Location",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        val locText = if (isLoading) {
                            "Fetching location..."
                        } else if (address != null) {
                            listOfNotNull(address.area, address.district, address.state)
                                .filter { !it.isNullOrBlank() }
                                .joinToString(", ")
                        } else {
                            "Location Unavailable"
                        }
                        Text(
                            text = locText,
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.24.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF607181)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
            val bannerImages = listOf(
                Res.drawable.banner2,
                Res.drawable.banner2
            )
            AppCarousel(
                images = bannerImages,
                height = 160.dp,
                autoScrollDurationMs = 3000L,
                enableAutoScroll = true,
                onImageClick = { index ->
                    println("Carousel image $index clicked")
                }
            )
            Spacer(modifier = Modifier.height(25.dp))
            Row(
                modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Emergency Services",
                    fontSize = 16.sp,
                    letterSpacing = 0.32.sp,
                    color = Color(0xFF1A232C),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier.weight(1f))
                Text(
                    "View All >",
                    fontSize = 12.sp,
                    letterSpacing = 0.36.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF682BF7)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val emergencyItems = remember { defaultEmergencyItems() }

            val chunkedEmergency = remember { emergencyItems.chunked(3) }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                chunkedEmergency.forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { item ->
                            Box(modifier = Modifier.weight(1f)) {
                                EmergencyCard(
                                    item = item,
                                    onClick = { }
                                )
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(
                Modifier.height(20.dp)
            )
            Image(
                modifier = Modifier.fillMaxWidth(),
                painter = painterResource(Res.drawable.banner1),
                contentDescription = null
            )
            Spacer(
                Modifier.height(20.dp)
            )
            val vehicleCareItems = listOf(
                HorizontalCardItem("Washing Service", Res.drawable.hc_1),
                HorizontalCardItem("Detailing / Polishing", Res.drawable.hc_2),
                HorizontalCardItem("Ceramic Coating", Res.drawable.hc_3),
                HorizontalCardItem("Body Painting Works", Res.drawable.hc_4),
                HorizontalCardItem("Interior Cleaning", Res.drawable.hc_5)
            )
            HorizontalCardView(
                title = "Vehicle Care Services",
                viewAllCount = 10,
                images = vehicleCareItems
            )
            Spacer(Modifier.height(20.dp))

            val repairItems = listOf(
                HorizontalCardItem("Engine Service", Res.drawable.rm_1),
                HorizontalCardItem("Clutch Service", Res.drawable.rm_2),
                HorizontalCardItem("Electrical Service", Res.drawable.rm_3),
                HorizontalCardItem("AC Repair Service", Res.drawable.rm_4),
                HorizontalCardItem("Oil & Lubrication", Res.drawable.rm_5),
                HorizontalCardItem("Towing Service", Res.drawable.rm_6),
                HorizontalCardItem("Bike Service", Res.drawable.rm_7)
            )
            HorizontalCardView(
                title = "Repair & Maintenance",
                viewAllCount = 12,
                images = repairItems
            )
            Spacer(Modifier.height(20.dp))

            val utilityItems = listOf(
                HorizontalCardItem("PUC Inspection", Res.drawable.us_1),
                HorizontalCardItem("LMV Spare Parts", Res.drawable.us_2),
                HorizontalCardItem("Insurance Services", Res.drawable.us_3),
                HorizontalCardItem("FASTag Services", Res.drawable.us_4)
            )
            HorizontalCardView(
                title = "Utility Services",
                viewAllCount = 9,
                images = utilityItems
            )
            Spacer(Modifier.height(20.dp))

            val othersItems = listOf(
                HorizontalCardItem("Pay Parking Area", Res.drawable.oth_1),
                HorizontalCardItem("Tour & Travels Services", Res.drawable.oth_2),
                HorizontalCardItem("Restaurants Near Me", Res.drawable.oth_3),
                HorizontalCardItem("Pharmacies Near Me", Res.drawable.oth_4)
            )
            HorizontalCardView(
                title = "Others",
                viewAllCount = 9,
                images = othersItems
            )
        }
    }

    BaseToastHost(viewModel = viewModel)
}
}

@Composable
private fun AddressChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF94A3B8),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            color = Color(0xFF1E293B),
            fontWeight = FontWeight.Bold
        )
    }
}

data class HorizontalCardItem(
    val title: String,
    val image: DrawableResource
)

@Composable
fun HorizontalCardView(
    title: String,
    viewAllCount: Int? = null,
    images: List<HorizontalCardItem>
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                fontSize = 16.sp,
                letterSpacing = 0.32.sp,
                color = Color(0xFF1A232C),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            val viewAllText = if (viewAllCount != null) "View All ($viewAllCount) >" else "View All >"
            Text(
                text = viewAllText,
                fontSize = 12.sp,
                letterSpacing = 0.36.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF682BF7)
            )
        }
        Spacer(
            modifier = Modifier.height(14.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            images.forEach { item ->
                HorizontalScrollCard(
                    item
                )
            }
        }
    }
}

@Composable
fun HorizontalScrollCard(
    item: HorizontalCardItem
) {
    Box(
        modifier = Modifier
            .width(120.dp)
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = painterResource(item.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        ),
                        startY = 50f
                    )
                )
        )
        Text(
            text = item.title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = 10.dp,
                    end = 8.dp,
                    bottom = 10.dp
                )
        )
    }
}