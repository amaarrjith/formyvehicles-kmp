package org.example.project

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_add_plus
import formyvehiclesai.shared.generated.resources.ic_chevron_right_figma
import formyvehiclesai.shared.generated.resources.ic_empty_garage
import formyvehiclesai.shared.generated.resources.ic_home
import formyvehiclesai.shared.generated.resources.ic_notification_bell
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import org.example.project.data.model.UserVehicle
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehiclePhoto
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddVehicleClick: () -> Unit,
    onVehicleClick: (Vehicle) -> Unit,
    onLogoutClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onViewAllClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()

    AppBackHandler(enabled = true) {
        // Do nothing on back gesture to prevent returning to previous screen
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        HomeScreenContent(
            uiState = uiState,
            vehicles = uiState.vehicleList,
            userName = uiState.userName,
            onRefresh = {
                viewModel.refreshUser()
            },
            onAddVehicleTrigger = { viewModel.setSheetOpen(true) },
            onDeleteVehicle = { vehicle ->
                viewModel.deleteVehicle(vehicle)
            },
            onVehicleClick = onVehicleClick,
            onProfileClick = onProfileClick,
            onNotificationClick = onNotificationClick,
            onViewAllClick = onViewAllClick,
            loadVehiclePhoto = viewModel::getVehiclePhoto
        )
        // Modal Bottom Sheet with Drag Handle
        if (uiState.isSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val focusManager = LocalFocusManager.current

            ModalBottomSheet(
                onDismissRequest = {
                    if (!uiState.isVehicleSubmitLoading) {
                        focusManager.clearFocus()
                        viewModel.setSheetOpen(false)
                    }
                },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                sheetGesturesEnabled = !uiState.isVehicleSubmitLoading,
                properties = ModalBottomSheetProperties(
                    shouldDismissOnBackPress = !uiState.isVehicleSubmitLoading,
                    shouldDismissOnClickOutside = !uiState.isVehicleSubmitLoading
                ),
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(
                    topStart = 14.dp,
                    topEnd = 14.dp
                ),
                containerColor = Color.White,
                contentWindowInsets = {
                    BottomSheetDefaults.standardWindowInsets
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(vertical = 24.dp)
                ) {
                    Text(
                        text = "Add New Vehicle",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.32.sp,
                        color = Color(0xFF1A232C)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Scrollable Form inputs
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AppTextField(
                            value = uiState.regNumber,
                            onValueChange = { viewModel.onRegNumberChange(it) },
                            title = "Registration Number",
                            isMandatory = true,
                            isSecure = false,
                            placeholder = "Ex. KL 56 X 0000"
                        )

                        AppDropdown(
                            selectedItem = uiState.selectedVehicleType,
                            onItemSelected = { viewModel.onVehicleTypeSelected(it) },
                            title = "Vehicle Type",
                            options = uiState.vehicleTypes,
                            getLabel = { it.name },
                            isMandatory = true,
                            isLoading = uiState.isTypesLoading,
                            loadingText = "Vehicle types are loading...",
                            placeholder = "Select Vehicle Type",
                            enabled = !uiState.isTypesLoading
                        )

                        AppDropdown(
                            selectedItem = uiState.selectedBrand,
                            onItemSelected = { viewModel.onBrandSelected(it) },
                            title = "Brand",
                            options = uiState.availableBrands,
                            getLabel = { it.name },
                            isMandatory = true,
                            isLoading = uiState.isBrandsLoading,
                            loadingText = "Brands are loading...",
                            placeholder = if (uiState.selectedVehicleType == null) "Select Vehicle Type first" else "Select Brand",
                            enabled = uiState.selectedVehicleType != null && !uiState.isBrandsLoading
                        )

                        AppDropdown(
                            selectedItem = uiState.selectedModel,
                            onItemSelected = { viewModel.onModelSelected(it) },
                            title = "Model",
                            options = uiState.modelsList,
                            getLabel = { it.name },
                            isMandatory = true,
                            isLoading = uiState.isModelsLoading,
                            loadingText = "Models are loading...",
                            placeholder = if (uiState.selectedBrand == null) "Select Brand first" else "Select Model",
                            enabled = uiState.selectedBrand != null && !uiState.isModelsLoading
                        )

                        AppDropdown(
                            value = uiState.selectedYear,
                            onValueChange = { viewModel.onYearSelected(it) },
                            title = "Year",
                            options = (1980..2026).map { it.toString() },
                            isMandatory = true,
                            placeholder = "Select Year"
                        )

                        AppDropdown(
                            value = uiState.selectedFuelType,
                            onValueChange = { viewModel.onFuelTypeSelected(it) },
                            title = "Fuel Type",
                            options = uiState.fuelTypes,
                            isMandatory = true,
                            placeholder = "Select Fuel Type"
                        )

                        AppDropdown(
                            value = uiState.selectedGearType,
                            onValueChange = { viewModel.onGearTypeSelected(it) },
                            title = "Gear Type",
                            options = uiState.gearTypes,
                            isMandatory = true,
                            placeholder = "Select Gear Type"
                        )

//                        Text(
//                            text = if (uiState.isMoreDetailsVisible) "- Hide Extra Details" else "+ Add More Details",
//                            color = Color(0xFF682BF7),
//                            fontSize = 13.sp,
//                            letterSpacing = 0.26.sp,
//                            fontWeight = FontWeight.SemiBold,
//                            modifier = Modifier
//                                .clickable {
//                                    focusManager.clearFocus()
//                                    viewModel.toggleMoreDetails()
//                                }
//                                .padding(vertical = 4.dp)
//                        )

                        if (uiState.isMoreDetailsVisible) {
                            AppDropdown(
                                value = uiState.selectedColor,
                                onValueChange = { viewModel.onColorSelected(it) },
                                title = "Vehicle Color",
                                options = uiState.vehicleColors,
                                isMandatory = false,
                                placeholder = "Select Color"
                            )

                            AppDropdown(
                                value = uiState.selectedCategory,
                                onValueChange = { viewModel.onCategorySelected(it) },
                                title = "Vehicle Category",
                                options = uiState.vehicleCategories,
                                isMandatory = false,
                                placeholder = "Select Category (Ex. Hatchback)"
                            )

                            AppDropdown(
                                value = uiState.selectedSeatingCapacity,
                                onValueChange = { viewModel.onSeatingCapacitySelected(it) },
                                title = "Seating Capacity",
                                options = uiState.seatingCapacities,
                                isMandatory = false,
                                placeholder = "Select Seating Capacity"
                            )

                            AppTextField(
                                value = uiState.mileageInput,
                                onValueChange = { viewModel.onMileageChange(it) },
                                title = "Mileage in KM (Approx)",
                                isMandatory = false,
                                isSecure = false,
                                placeholder = "Ex. 18.5"
                            )

                            AppDropdown(
                                value = uiState.selectedIsTaxi,
                                onValueChange = { viewModel.onIsTaxiSelected(it) },
                                title = "Is this a Taxi?",
                                options = listOf("No", "Yes"),
                                isMandatory = false,
                                placeholder = "Select Yes / No"
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Button actions row
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        AppPrimaryButton(
                            title = "Submit",
                            enabled = uiState.isFormValid,
                            isLoading = uiState.isVehicleSubmitLoading,
                            onClick = {
                                viewModel.submitVehicle()
                            },
                        )

                        TextButton(
                            onClick = { viewModel.setSheetOpen(false) },
                            enabled = !uiState.isVehicleSubmitLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                color = Color(0xFF1A232C),
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.28.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Global Toast Notification Host for Home screen
        BaseToastHost(viewModel = viewModel)
    }
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    vehicles: List<UserVehicle>,
    userName: String,
    onRefresh: () -> Unit,
    onAddVehicleTrigger: () -> Unit,
    onDeleteVehicle: (Vehicle) -> Unit,
    onVehicleClick: (Vehicle) -> Unit,
    onProfileClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onViewAllClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    loadVehiclePhoto: (suspend (VehicleImageRequest) -> VehiclePhoto?)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(top = 8.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hi, Welcome back",
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.22.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF607181)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = userName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.32.sp,
                    color = Color(0xFF1A232C)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Notification Bell with Badge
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

                // Avatar Circle with Initials
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFFEEF2F6), CircleShape)
                        .border(0.8.dp, Color(0xFFD0DAED), CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    val initials = remember(userName) {
                        val trimmed = userName.trim()
                        if (trimmed.isEmpty()) "U"
                        else {
                            val parts = trimmed.split("\\s+".toRegex())
                            if (parts.size == 1) parts[0].take(2).uppercase()
                            else (parts[0].take(1) + parts[1].take(1)).uppercase()
                        }
                    }
                    Text(
                        text = initials,
                        color = Color(0xFF682BF7),
                        fontSize = 14.sp,
                        letterSpacing = 0.14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            uiState.isLoading -> {
                HomeScreenShimmer()
            }
            uiState.errorMessage!= null -> {
                AppErrorScreen(
                    errorMessage = uiState.errorMessage,
                    action = {
                        onRefresh()
                    }
                )
            }
            else -> {
                // Premium Home Banner
                Image(
                    painter = painterResource(Res.drawable.ic_home),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.FillWidth
                )

                Spacer(modifier = Modifier.height(28.dp))
                if (vehicles.isEmpty()) {
                    // Use common EmptyStateView
                    EmptyStateView(
                        icon = {
                            Image(
                                painter = painterResource(Res.drawable.ic_empty_garage),
                                contentDescription = "No Vehicles Added",
                                modifier = Modifier.size(width = 101.dp, height = 55.dp)
                            )
                        },
                        title = "No Vehicle Added Yet",
                        description = "This app's features work based on your added vehicles.\nPlease add your vehicle details first.",
                        modifier = Modifier.weight(1f),
                        actionButton = {
                            Button(
                                onClick = onAddVehicleTrigger,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .padding(horizontal = 14.dp),
                                shape = RoundedCornerShape(30.dp),
                                border = BorderStroke(1.dp, Color(0xFF682BF7)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color(0xFF682BF7)
                                )
                            ) {
                                Text(
                                    text = "Add Your First Vehicles",
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    letterSpacing = 0.32.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    )
                } else {
                    // Vehicle listing view (Mockup Image 3)
                    Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "My Vehicles",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.32.sp,
                                color = Color(0xFF1A232C)
                            )

                            Row(
                                modifier = Modifier.clickable { onViewAllClick() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View All (${vehicles.size})",
                                    fontSize = 14.sp,
                                    letterSpacing = 0.42.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF682BF7)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Image(
                                    painter = painterResource(Res.drawable.ic_chevron_right_figma),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(Color(0xFF682BF7)),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(vehicles) { vehicle ->
                                VehicleCard(
                                    vehicle = vehicle,
                                    onDeleteClick = {  },
                                    onVehicleClick = onVehicleClick,
                                    loadVehiclePhoto = loadVehiclePhoto
                                )
                            }

                            // Add Vehicle button at the bottom of the list
                            item {
                                Row(
                                    modifier = Modifier
                                        .clickable { onAddVehicleTrigger() }
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .background(Color(0xFF1A232C), RoundedCornerShape(2.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.ic_add_plus),
                                            contentDescription = "Add Vehicle",
                                            modifier = Modifier.size(9.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Add Vehicle",
                                        fontSize = 12.sp,
                                        letterSpacing = 0.24.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1A232C)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreenShimmer() {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Banner placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .shimmerEffect(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Section header placeholder
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 110.dp, height = 20.dp)
                    .shimmerEffect(RoundedCornerShape(6.dp))
            )
            Box(
                modifier = Modifier
                    .size(width = 72.dp, height = 16.dp)
                    .shimmerEffect(RoundedCornerShape(6.dp))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Vehicle cards placeholder
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(3) {
                VehicleCardShimmer()
            }
        }
    }
}

@Composable
internal fun VehicleCardShimmer() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, Color(0xFFEAECEF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 117.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 133.dp, height = 97.dp)
                    .shimmerEffect(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(16.dp)
                        .shimmerEffect(RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp)
                        .shimmerEffect(RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(14.dp)
                        .shimmerEffect(RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicle: UserVehicle,
    onDeleteClick: () -> Unit,
    onVehicleClick: (Vehicle) -> Unit,
    loadVehiclePhoto: (suspend (VehicleImageRequest) -> VehiclePhoto?)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onVehicleClick(
                    Vehicle(
                        registrationNumber = vehicle.registrationNumber,
                        vehicleType = vehicle.vehicleType.name,
                        brand = vehicle.brand.name,
                        model = vehicle.vehicleModel.name,
                        year = vehicle.year.toIntOrNull() ?: 0,
                        fuelType = vehicle.fuelType,
                        gearType = vehicle.gearType,
                        imageRes = vehicle.imageUrl
                    )
                )
            },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, Color(0xFFC5C6CC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 117.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VehicleThumbnail(
                vehicle = vehicle,
                useBikePlaceholder = vehicle.isBike() || vehicle.imageUrl == "img_bike_glamour",
                modifier = Modifier.size(width = 133.dp, height = 97.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Vehicle Text details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vehicle.registrationNumber,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A232C)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = vehicle.vehicleModel.name,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A232C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = vehicle.brand.name,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.24.sp,
                    color = Color(0xFF1A232C)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${vehicle.year}  ${vehicle.fuelType}  ${vehicle.gearType}",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.24.sp,
                    color = Color(0xFF1A232C)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right arrow chevron
            Image(
                painter = painterResource(Res.drawable.ic_chevron_right_figma),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color(0xFF607181)),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

