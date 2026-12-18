package org.example.project.ui

import androidx.compose.runtime.collectAsState
import org.example.project.shimmerEffect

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
import coil3.compose.AsyncImage
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.banner_placeholder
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
import org.example.project.AppCarousel
import org.example.project.AppSearchField
import org.example.project.BaseToastHost
import org.example.project.network.buildFullImageUrl
import org.example.project.viewmodel.OthersViewModel
import org.jetbrains.compose.resources.painterResource

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun OthersScreen(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    userName: String = "",
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    viewModel: OthersViewModel = org.koin.compose.koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val address = uiState.userAddress
    val isLoading = uiState.isLocationLoading
    var searchText by remember { mutableStateOf("") }
    var hasSearched by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(searchText) {
        if (!hasSearched && searchText.isEmpty()) return@LaunchedEffect
        hasSearched = true
        kotlinx.coroutines.delay(400)
        viewModel.loadServices(search = searchText.trim().takeIf { it.isNotEmpty() })
    }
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

            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                isRefreshing = uiState.isContentLoading,
                onRefresh = { viewModel.loadOthersContent() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
            if (uiState.contentError != null && !uiState.isContentLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    org.example.project.AppErrorScreen(
                        errorMessage = uiState.contentError.orEmpty(),
                        action = {
                            viewModel.loadOthersContent(search = searchText.trim().takeIf { it.isNotEmpty() })
                        }
                    )
                }
            } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
            if (uiState.isContentLoading) {
                OthersScreenShimmer()
            } else {
                if (searchText.isBlank()) {
                val bannerUrls: List<String> =
                    uiState.bannersData?.topBanners?.map { it.url }.orEmpty()
            AppCarousel(
                images = bannerUrls,
                height = 160.dp,
                autoScrollDurationMs = 3000L,
                enableAutoScroll = true,
                onImageClick = { index ->
                    println("Carousel image $index clicked")
                }
            )
            Spacer(modifier = Modifier.height(25.dp))
            val emergencyItems = uiState.emergencyServicesData?.items?.map { EmergencyItem(id = it.id, title = it.title, image = it.iconUrl) }
            val chunkedEmergency = remember(emergencyItems) { emergencyItems?.chunked(3) }
            if (emergencyItems?.isNotEmpty() == true) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                        val emergencyTotal = uiState.emergencyServicesData?.totalCount ?: emergencyItems.size
                        Text(
                            if (emergencyTotal > 0) "View All ($emergencyTotal) >" else "View All >",
                            fontSize = 12.sp,
                            letterSpacing = 0.36.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF682BF7)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    chunkedEmergency?.forEach { rowItems ->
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
            }
            Spacer(
                Modifier.height(20.dp)
            )
            AsyncImage(
                model = buildFullImageUrl(uiState.bannersData?.promoBanner?.url),
                contentDescription = "Carousel Image",
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.banner_placeholder),
                error = painterResource(Res.drawable.banner_placeholder),
                modifier = Modifier.fillMaxSize()
            )
            Spacer(
                Modifier.height(20.dp)
            )
                }
            uiState.servicesData?.sections.orEmpty().forEach { section ->
                if (section.items.isNotEmpty()) {
                    HorizontalCardView(
                        title = section.title,
                        viewAllCount = if (section.totalCount > 0) section.totalCount else section.items.size,
                        images = section.items.map { item ->
                            HorizontalCardItem(
                                title = item.title,
                                image = buildFullImageUrl(item.imageUrl).orEmpty()
                            )
                        }
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
            }
            }
            }
            }
        }
    }

    BaseToastHost(viewModel = viewModel)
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
    val image: String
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
            val viewAllText = if (viewAllCount != null && viewAllCount > 0) "View All ($viewAllCount) >" else "View All >"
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
        AsyncImage(
            model = item.image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.banner_placeholder),
            error = painterResource(Res.drawable.banner_placeholder),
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

@Composable
fun OthersScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Top carousel banner placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .shimmerEffect(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Emergency Services header placeholder
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 140.dp, height = 18.dp)
                    .shimmerEffect(RoundedCornerShape(6.dp))
            )
            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 14.dp)
                    .shimmerEffect(RoundedCornerShape(6.dp))
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3-column Emergency Services grid placeholder (2 rows)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .shimmerEffect(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Promo banner placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .shimmerEffect(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Horizontal service sections placeholder
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 155.dp, height = 18.dp)
                        .shimmerEffect(RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .size(width = 76.dp, height = 14.dp)
                        .shimmerEffect(RoundedCornerShape(6.dp))
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .shimmerEffect(RoundedCornerShape(12.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}