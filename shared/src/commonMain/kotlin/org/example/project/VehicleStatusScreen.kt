package org.example.project

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import org.example.project.data.model.UserVehicle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_add_plus
import formyvehiclesai.shared.generated.resources.ic_alarm_clock
import formyvehiclesai.shared.generated.resources.ic_calendar
import formyvehiclesai.shared.generated.resources.ic_chevron_down_status
import formyvehiclesai.shared.generated.resources.ic_chevron_left_figma
import formyvehiclesai.shared.generated.resources.ic_done_check
import formyvehiclesai.shared.generated.resources.ic_filter_figma
import formyvehiclesai.shared.generated.resources.ic_radio_checked
import formyvehiclesai.shared.generated.resources.ic_radio_unchecked
import formyvehiclesai.shared.generated.resources.ic_today_marker_pointer
import formyvehiclesai.shared.generated.resources.img_car_swift
import formyvehiclesai.shared.generated.resources.img_bike_glamour
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleStatusScreen(
    onBackClick: () -> Unit,
    regNumber: String? = null,
    modifier: Modifier = Modifier,
    viewModel: VehicleStatusViewModel = org.koin.compose.koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(regNumber) {
        viewModel.loadVehiclesAndStatus(regNumber)
    }

    val expandedDates = remember { mutableStateMapOf<String, Boolean>() }
    val todayDateString = viewModel.todayDateString
    val todayDays = getEpochDays(todayDateString)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Shadowed white top chrome matching Figma (20:895 / 20:1249)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppBackButton(onBackButtonPressed = onBackClick)

                        Spacer(modifier = Modifier.width(11.dp))

                        Text(
                            text = "My Vehicle Status",
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.3.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1A232C)
                        )
                    }

                    // Results selector dropdown & Filter badge row
                    val rotationAngle by animateFloatAsState(
                        targetValue = if (uiState.isChooseVehicleSheetOpen) 180f else 0f,
                        animationSpec = tween(durationMillis = 250)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 2.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left Selector
                        Column(
                            modifier = Modifier
                                .clickable { viewModel.openChooseVehicleSheet() }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "Result Showing for",
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.24.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF607181)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val currentSelectedFilter = uiState.selectedVehicleFilter
                                val displayText = if (currentSelectedFilter == null) {
                                    "All (${uiState.userVehicles.size} Vehicles)"
                                } else {
                                    "${currentSelectedFilter.brand.name} ${currentSelectedFilter.vehicleModel.name}"
                                }
                                Text(
                                    text = displayText,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.3.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A232C)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Image(
                                    painter = painterResource(Res.drawable.ic_chevron_down_status),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .rotate(rotationAngle)
                                )
                            }
                        }

                        // Filter Pill Button matching Figma (height 36.dp, 8.dp radius, 0.8.dp #C5C6CC border)
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .border(0.8.dp, Color(0xFFC5C6CC), RoundedCornerShape(8.dp))
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .clickable { viewModel.openChooseVehicleSheet() }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_filter_figma),
                                contentDescription = "Filter",
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Filter",
                                color = Color(0xFF1A232C),
                                fontSize = 14.sp,
                                letterSpacing = 0.42.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(Color(0xFF682BF7), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val filterCount = if (uiState.activeFilterCount > 0) uiState.activeFilterCount else (uiState.userVehicles.size.takeIf { it > 0 } ?: 2)
                                Text(
                                    text = filterCount.toString(),
                                    fontFamily = getInterFontFamily(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                AppLoader(message = "Generating status timeline...")
            } else if (uiState.errorMessage != null && uiState.statusList.isEmpty()) {
                AppErrorScreen(
                    errorMessage = uiState.errorMessage ?: "Failed To Load Status",
                    action = {
                        viewModel.loadVehiclesAndStatus(regNumber)
                    }
                )
            } else {
                if (uiState.statusList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No status available", fontSize = 16.sp, color = Color.Gray)
                    }
                } else {
                    val sortedStatuses = remember(uiState.statusList) {
                        uiState.statusList.sortedBy { getEpochDays(it.date) }
                    }
                    val groupedByDate = remember(sortedStatuses) {
                        sortedStatuses.groupBy { formatStandardDate(it.date) }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp)
                    ) {
                        val dates = groupedByDate.keys.toList()
                        var hasInsertedToday = false
                        var lastMonth = ""

                        dates.forEachIndexed { dateIndex, date ->
                            val dateStatuses = groupedByDate[date] ?: emptyList()
                            val currentMonth = getFullMonthHeader(date)
                            val dateDays = getEpochDays(date)

                            // Month header divider
                            if (currentMonth != lastMonth) {
                                item(key = "header_$date") {
                                    MonthHeaderDivider(monthName = currentMonth)
                                }
                                lastMonth = currentMonth
                            }

                            // Today marker row
                            if (!hasInsertedToday && todayDays <= dateDays) {
                                item(key = "today_marker") {
                                    TodayMarkerRow(dateString = todayDateString)
                                }
                                hasInsertedToday = true
                            }

                            val isExpanded = expandedDates[date] ?: false
                            val groupAllDone = dateStatuses.all { it.status == 1 }
                            val groupOffsetString = if (groupAllDone) "Done" else "Pending"

                            if (dateStatuses.size > 1 && !isExpanded) {
                                item(key = "group_$date") {
                                    TimelineGroupRow(
                                        date = date,
                                        statuses = dateStatuses,
                                        isDone = groupAllDone,
                                        daysOffset = groupOffsetString,
                                        onToggleExpand = {
                                            expandedDates[date] = true
                                        }
                                    )
                                }
                            } else {
                                itemsIndexed(dateStatuses, key = { _, s -> "status_${s.id}" }) { idx, status ->
                                    val isMultiExpanded = dateStatuses.size > 1 && isExpanded
                                    val itemIsDone = status.status == 1
                                    val itemOffsetString = if (itemIsDone) "Done" else "Pending"
                                    TimelineEventRow(
                                        status = status,
                                        displayDate = if (isMultiExpanded || idx == 0) date else "",
                                        isDone = itemIsDone,
                                        daysOffset = if (isMultiExpanded || idx == 0) itemOffsetString else "",
                                        vehicleSubtitle = getVehicleSubtitle(status, uiState.userVehicles, uiState.selectedVehicleFilter),
                                        subIndexLabel = if (isMultiExpanded) "# ${(idx + 1).toString().padStart(2, '0')}" else null,
                                        rowBackgroundColor = if (isMultiExpanded) Color(0xFFEBF1FD) else Color.Transparent,
                                        onStatusClick = {
                                            viewModel.setSelectedStatusDetail(status)
                                        }
                                    )
                                }

                                if (dateStatuses.size > 1 && isExpanded) {
                                    item(key = "collapse_$date") {
                                        TimelineCollapseRow(
                                            rowBackgroundColor = Color(0xFFEBF1FD),
                                            onCollapse = { expandedDates[date] = false }
                                        )
                                    }
                                }
                            }
                        }

                        if (!hasInsertedToday) {
                            item(key = "today_marker_end") {
                                TodayMarkerRow(dateString = todayDateString)
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button matching screenshot
        if (!uiState.isLoading) {
            FloatingActionButton(
                onClick = { viewModel.setAddStatusSheetOpen(true) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 44.dp),

                shape = CircleShape,
                containerColor = Color(0xFF682BF7),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_add_plus),
                    contentDescription = "Add Status",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // "Choose Vehicle" Modal Bottom Sheet matching Figma (20:1363)
        if (uiState.isChooseVehicleSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setChooseVehicleSheetOpen(false) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "Choose Vehicle",
                                fontSize = 16.sp,
                                letterSpacing = 0.32.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A232C)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Option 1: All Vehicle
                                val isAllSelected = uiState.tempSelectedVehicleFilter == null
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.setTempSelectedVehicleFilter(null) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        width = if (isAllSelected) 1.5.dp else 0.8.dp,
                                        color = if (isAllSelected) Color(0xFF682BF7) else Color(0xFFC5C6CC)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 86.dp)
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        SelectionRadioCircle(
                                            isSelected = isAllSelected,
                                            modifier = Modifier.padding(top = 1.dp)
                                        )

                                        Spacer(modifier = Modifier.width(15.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "All Vehicle",
                                                    fontSize = 14.sp,
                                                    lineHeight = 22.sp,
                                                    letterSpacing = 0.14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1A232C)
                                                )
                                                Text(
                                                    text = "Default",
                                                    fontSize = 12.sp,
                                                    lineHeight = 14.sp,
                                                    letterSpacing = 0.24.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFF607181)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Shows All Vehicle status in one Timeline",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Normal,
                                                lineHeight = 16.sp,
                                                letterSpacing = 0.24.sp,
                                                color = Color(0xFF1A232C)
                                            )
                                        }
                                    }
                                }

                                // Option 2...N: Vehicles added in DB
                                uiState.userVehicles.forEach { vehicle ->
                                    val isVehicleSelected = uiState.tempSelectedVehicleFilter?.id == vehicle.id
                                    val isBike = vehicle.vehicleType.name.contains("Bike", ignoreCase = true) ||
                                        vehicle.vehicleType.name.contains("Two", ignoreCase = true) ||
                                        vehicle.vehicleType.name.contains("Scooter", ignoreCase = true)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.setTempSelectedVehicleFilter(vehicle) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = if (isVehicleSelected) 1.5.dp else 0.8.dp,
                                            color = if (isVehicleSelected) Color(0xFF682BF7) else Color(0xFFC5C6CC)
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 107.dp)
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SelectionRadioCircle(isSelected = isVehicleSelected)

                                            Spacer(modifier = Modifier.width(15.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = vehicle.registrationNumber,
                                                    fontSize = 14.sp,
                                                    lineHeight = 22.sp,
                                                    letterSpacing = 0.14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1A232C)
                                                )
                                                Text(
                                                    text = "${vehicle.brand.name} ${vehicle.vehicleModel.name}",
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
                                                    fontWeight = FontWeight.Normal,
                                                    color = Color(0xFF1A232C)
                                                )
                                                Text(
                                                    text = "${vehicle.year}  ${vehicle.fuelType}  ${vehicle.gearType}",
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp,
                                                    letterSpacing = 0.24.sp,
                                                    fontWeight = FontWeight.Normal,
                                                    color = Color(0xFF1A232C)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Box(
                                                modifier = Modifier
                                                    .size(width = 109.dp, height = 79.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    painter = painterResource(
                                                        if (isBike) Res.drawable.img_bike_glamour else Res.drawable.img_car_swift
                                                    ),
                                                    contentDescription = vehicle.vehicleModel.name,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = if (isBike) ContentScale.Fit else ContentScale.Crop
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        SheetFooterBar(
                            actionLabel = "Continue",
                            onBack = { viewModel.setChooseVehicleSheetOpen(false) },
                            onAction = { viewModel.applyChooseVehicleSelection() }
                        )
                    }

                    BaseToastHost(
                        viewModel = viewModel,
                        modifier = Modifier.matchParentSize(),
                        fillParent = false
                    )
                }
            }
        }

        // Status Detail Modal Bottom Sheet when user taps any status card (Figma 20:1620)
        val selectedStatus = uiState.selectedStatusDetail
        if (uiState.isStatusDetailLoading || selectedStatus != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setSelectedStatusDetail(null) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                if (uiState.isStatusDetailLoading || selectedStatus == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AppLoader(message = "Loading status details...")
                    }
                } else {
                    val detailVehicleSubtitle = remember(selectedStatus, uiState.userVehicles, uiState.selectedVehicleFilter) {
                        getVehicleSubtitle(selectedStatus, uiState.userVehicles, uiState.selectedVehicleFilter)
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = selectedStatus.title,
                                fontSize = 15.sp,
                                letterSpacing = 0.3.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A232C)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = detailVehicleSubtitle,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                    letterSpacing = 0.24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF607181)
                                )
                                Text(
                                    text = selectedStatus.date,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                    letterSpacing = 0.24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF607181)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Summary card matching Figma #F1F4FA surface and #D0DAED border
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F4FA), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFD0DAED), RoundedCornerShape(8.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatusDetailSummaryRow(label = "Status Type", value = selectedStatus.type.name)
                                StatusDetailSummaryRow(
                                    label = "Status",
                                    value = if (selectedStatus.status == 1) "Done" else "Pending"
                                )
                                StatusDetailSummaryRow(label = "Scheduled Date", value = selectedStatus.date)
                                if (detailVehicleSubtitle.isNotBlank()) {
                                    StatusDetailSummaryRow(label = "Vehicle", value = detailVehicleSubtitle)
                                }
                            }

                            if (!selectedStatus.reminderTime.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Alarm Scheduled",
                                        fontSize = 15.sp,
                                        letterSpacing = 0.45.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A232C)
                                    )
                                    Text(
                                        text = "Active",
                                        fontSize = 13.sp,
                                        letterSpacing = 0.26.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF682BF7)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ClockReminderIcon(modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = selectedStatus.reminderTime,
                                        fontSize = 14.sp,
                                        lineHeight = 24.sp,
                                        letterSpacing = 0.42.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1A232C)
                                    )
                                }
                            }

                            selectedStatus.description?.let { desc ->
                                if (desc.overview.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text(
                                        text = "Overview",
                                        fontSize = 15.sp,
                                        letterSpacing = 0.45.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A232C)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF1F4FA), RoundedCornerShape(8.dp))
                                            .border(1.dp, Color(0xFFD0DAED), RoundedCornerShape(8.dp))
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        desc.overview.forEach { item ->
                                            StatusDetailSummaryRow(label = item.label, value = item.value)
                                        }
                                    }
                                }

                                desc.checklist?.let { checklist ->
                                    if (checklist.items.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Text(
                                            text = checklist.title?.takeIf { it.isNotBlank() } ?: "Checklist",
                                            fontSize = 15.sp,
                                            letterSpacing = 0.45.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A232C)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF6F2FF), RoundedCornerShape(8.dp))
                                                .border(1.dp, Color(0xFFDCD0FF), RoundedCornerShape(8.dp))
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            checklist.items.filter { it.isNotBlank() }.forEach { point ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 6.dp)
                                                            .size(6.dp)
                                                            .background(Color(0xFF682BF7), CircleShape)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = point.trim(),
                                                        fontSize = 13.sp,
                                                        lineHeight = 19.sp,
                                                        color = Color(0xFF1A232C),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                desc.importantChecklist?.let { important ->
                                    if (important.items.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Text(
                                            text = important.title?.takeIf { it.isNotBlank() } ?: "Important Checklist",
                                            fontSize = 15.sp,
                                            letterSpacing = 0.45.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A232C)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFFFF8EE), RoundedCornerShape(8.dp))
                                                .border(1.dp, Color(0xFFF2D4A6), RoundedCornerShape(8.dp))
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            important.items.filter { it.isNotBlank() }.forEach { point ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 6.dp)
                                                            .size(6.dp)
                                                            .background(Color(0xFFE07A00), CircleShape)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = point.trim(),
                                                        fontSize = 13.sp,
                                                        lineHeight = 19.sp,
                                                        color = Color(0xFF1A232C),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                            if (!important.note.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = important.note,
                                                    fontSize = 12.sp,
                                                    lineHeight = 17.sp,
                                                    color = Color(0xFF607181)
                                                )
                                            }
                                        }
                                    }
                                }

                                desc.estimatedCost?.let { cost ->
                                    if (cost.min != null || cost.max != null) {
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Text(
                                            text = cost.title?.takeIf { it.isNotBlank() } ?: "Estimated Cost",
                                            fontSize = 15.sp,
                                            letterSpacing = 0.45.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A232C)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF1F4FA), RoundedCornerShape(8.dp))
                                                .border(1.dp, Color(0xFFD0DAED), RoundedCornerShape(8.dp))
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val currency = cost.currency?.takeIf { it.isNotBlank() } ?: "INR"
                                            val rangeText = when {
                                                cost.min != null && cost.max != null -> "$currency ${cost.min} - ${cost.max}"
                                                cost.min != null -> "$currency ${cost.min}+"
                                                else -> "$currency ${cost.max}"
                                            }
                                            Text(
                                                text = rangeText,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF682BF7)
                                            )
                                            if (!cost.note.isNullOrBlank()) {
                                                Text(
                                                    text = cost.note,
                                                    fontSize = 12.sp,
                                                    lineHeight = 17.sp,
                                                    color = Color(0xFF607181)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Sticky Close footer bar matching Figma 20:1742
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shadowElevation = 6.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(0.5.dp)
                                        .background(Color(0xFFD3DAE0))
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 16.dp),
                                    horizontalArrangement = if (selectedStatus.status != 1) {
                                        Arrangement.spacedBy(12.dp)
                                    } else {
                                        Arrangement.End
                                    },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.setSelectedStatusDetail(null) },
                                        enabled = !uiState.isUpdatingStatus,
                                        modifier = if (selectedStatus.status != 1) {
                                            Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        } else {
                                            Modifier
                                                .width(138.dp)
                                                .height(48.dp)
                                        },
                                        shape = RoundedCornerShape(30.dp),
                                        border = BorderStroke(1.dp, Color(0xFF607181)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color(0xFFFEFEFE),
                                            contentColor = Color(0xFF1A232C)
                                        )
                                    ) {
                                        Text(
                                            text = "Close",
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                            letterSpacing = 0.32.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    if (selectedStatus.status != 1) {
                                        Button(
                                            onClick = { viewModel.markSelectedStatusAsCompleted() },
                                            enabled = !uiState.isUpdatingStatus,
                                            modifier = Modifier
                                                .weight(1.35f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(30.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF682BF7),
                                                contentColor = Color.White
                                            )
                                        ) {
                                            if (uiState.isUpdatingStatus) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    color = Color.White,
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Text(
                                                    text = "Mark as Completed",
                                                    fontSize = 14.sp,
                                                    lineHeight = 20.sp,
                                                    letterSpacing = 0.28.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    BaseToastHost(
                        viewModel = viewModel,
                        modifier = Modifier.matchParentSize(),
                        fillParent = false
                    )
                }
                }
            }
        }

        // "Add New Info" Modal Bottom Sheet
        if (uiState.isAddStatusSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setAddStatusSheetOpen(false) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                    Text(
                        text = "Add New Info",
                        fontSize = 16.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title Input
                        AppTextField(
                            value = uiState.statusTitle,
                            onValueChange = { viewModel.onStatusTitleChange(it) },
                            title = "Title",
                            isMandatory = false,
                            isSecure = false,
                            placeholder = "Ex. My Car Loan - ₹ 12000"
                        )

                        // Vehicle Dropdown
                        AppDropdown(
                            value = uiState.vehicleAssociation,
                            onValueChange = { viewModel.onVehicleAssociationChange(it) },
                            title = "Vehicle",
                            options = uiState.availableVehicleOptions,
                            isMandatory = true,
                            placeholder = "Select Vehicle"
                        )

                        // Type Dropdown
                        AppDropdown(
                            selectedItem = uiState.selectedInfoType,
                            onItemSelected = { viewModel.onInfoTypeSelected(it) },
                            title = "Type",
                            options = uiState.infoTypes,
                            getLabel = { it.name },
                            isLoading = uiState.isInfoTypesLoading,
                            isMandatory = true,
                            placeholder = "Select Type"
                        )


                        // Info Date (Date for which info is being added)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Date",
                                fontSize = 13.sp,
                                letterSpacing = 0.26.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A232C)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = uiState.infoDate,
                                onValueChange = { viewModel.onInfoDateChange(it) },
                                readOnly = true,
                                enabled = true,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    letterSpacing = 0.42.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setInfoDatePickerOpen(true) },
                                placeholder = {
                                    Text(
                                        text = "Select Info Date",
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        letterSpacing = 0.42.sp,
                                        color = Color(0xFF1A232C).copy(alpha = 0.4f)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { viewModel.setInfoDatePickerOpen(true) }) {
                                        Image(
                                            painter = painterResource(Res.drawable.ic_calendar),
                                            contentDescription = "Pick Date",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF682BF7),
                                    unfocusedBorderColor = Color(0xFFC5C6CC),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = Color(0xFF1A232C),
                                    unfocusedTextColor = Color(0xFF1A232C)
                                )
                            )
                        }

                        // Alert Time Input
                        AppTimePicker(
                            value = uiState.alertTime,
                            onTimeSelected = { viewModel.onAlertTimeChange(it) },
                            title = "Alert Time",
                            isMandatory = false,
                            placeholder = "Ex. 09:30 AM"
                        )

                        // Cycle Pill Selection (Initial selection is "Ones")

//                        Column(modifier = Modifier.fillMaxWidth()) {
//                            Text(
//                                text = "Cycle",
//                                fontSize = 13.sp,
//                                letterSpacing = 0.26.sp,
//                                fontWeight = FontWeight.Medium,
//                                color = Color(0xFF1A232C)
//                            )
//                            Spacer(modifier = Modifier.height(8.dp))
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .horizontalScroll(rememberScrollState()),
//                                horizontalArrangement = Arrangement.spacedBy(8.dp),
//                                verticalAlignment = Alignment.CenterVertically
//                            ) {
//                                uiState.cycleOptions.forEach { cycle ->
//                                    val isSelected = cycle == uiState.selectedCycle
//                                    Box(
//                                        modifier = Modifier
//                                            .clip(RoundedCornerShape(20.dp))
//                                            .background(if (isSelected) Color(0xFF682BF7) else Color(0xFFF3F5F3))
//                                            .clickable { viewModel.onCycleSelected(cycle) }
//                                            .padding(horizontal = 16.dp, vertical = 10.dp),
//                                        contentAlignment = Alignment.Center
//                                    ) {
//                                        Text(
//                                            text = cycle,
//                                            fontSize = 14.sp,
//                                            fontWeight = FontWeight.SemiBold,
//                                            color = if (isSelected) Color.White else Color(0xFF1A232C)
//                                        )
//                                    }
//                                }
//                            }
//                        }
                        }
                    }

                    SheetFooterBar(
                        actionLabel = "Create",
                        onBack = { viewModel.setAddStatusSheetOpen(false) },
                        onAction = { viewModel.submitStatus() }
                    )
                }

                BaseToastHost(
                    viewModel = viewModel,
                    modifier = Modifier.matchParentSize(),
                    fillParent = false
                )
            }
        }
    }

    // Info Date Picker Dialog
    if (uiState.isInfoDatePickerOpen) {
        val initialMillis = remember(uiState.infoDate) {
            utcMillisFromDateString(uiState.infoDate)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )
        DatePickerDialog(
            onDismissRequest = { viewModel.setInfoDatePickerOpen(false) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            viewModel.onInfoDateChange(dateStringFromUtcMillis(selectedMillis))
                        }
                        viewModel.setInfoDatePickerOpen(false)
                    }
                ) {
                    Text("OK", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setInfoDatePickerOpen(false) }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

        BaseToastHost(
            viewModel = viewModel,
            modifier = Modifier.padding(
                vertical = 20.dp
            )
        )
    }
}


val PrimaryPurple = Color(0xFF682BF7)
private val TimelineBarColor = Color(0xFFCBD5E1)

/**
 * Renders the 26.dp timeline track with a continuous 8.dp vertical gray bar
 * and optional overlay content (such as the event dot or today marker badge).
 */
@Composable
private fun TimelineBarTrack(
    contentAlignment: Alignment = Alignment.TopCenter,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .width(26.dp)
            .fillMaxHeight(),
        contentAlignment = contentAlignment
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(8.dp)
                .background(TimelineBarColor)
        )
        overlay()
    }
}

/**
 * Centered Month Separator line matching screenshot (e.g. February 2025)
 */
@Composable
fun MonthHeaderDivider(
    monthName: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Horizontal subtle divider line (drawn behind vertical bar and pill)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(1.dp)
                .background(Color(0xFFE2E8F0))
        )

        // Continuous vertical 8.dp bar spanning the full item height so it never breaks
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 20.dp)
        ) {
            Box(modifier = Modifier.width(60.dp))
            Spacer(modifier = Modifier.width(10.dp))
            TimelineBarTrack()
        }

        // Centered Month Pill Badge matching Figma 20:988 (#EFEFF5, 18.dp radius, no border)
        Box(
            modifier = Modifier
                .padding(vertical = 10.dp)
                .background(Color(0xFFEFEFF5), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = monthName,
                fontFamily = getInterFontFamily(),
                color = Color(0xFF1A232C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Today Marker Row matching screenshot:
 * Purple circle with white down-chevron on the timeline bar, followed by formatted today date in purple.
 */
@Composable
fun TodayMarkerRow(
    dateString: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Column: Blank (aligns with 60.dp date column)
        Box(modifier = Modifier.width(60.dp))

        Spacer(modifier = Modifier.width(10.dp))

        // Center Column: Continuous 8.dp bar with Figma Today Marker circle + white pointer
        TimelineBarTrack(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .size(30.dp)
                    .shadow(4.dp, CircleShape)
                    .background(PrimaryPurple, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_today_marker_pointer),
                    contentDescription = "Today",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right side: Today's date in purple
        Text(
            text = getTodayMarkerText(dateString),
            fontFamily = getInterFontFamily(),
            fontSize = 13.sp,
            letterSpacing = (-0.26).sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryPurple,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}

/**
 * Collapse action row shown beneath an expanded multi-event date group while keeping the vertical bar continuous.
 */
@Composable
fun TimelineCollapseRow(
    onCollapse: () -> Unit,
    rowBackgroundColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(rowBackgroundColor)
            .clickable { onCollapse() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(60.dp))

        Spacer(modifier = Modifier.width(10.dp))

        TimelineBarTrack(contentAlignment = Alignment.Center)

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Hide",
            color = PrimaryPurple,
            fontSize = 14.sp,
            letterSpacing = 0.42.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

/**
 * Collapsed multi-event row matching screenshot (e.g. 26 Jan in mockup: "16 Days" on left, "View All [2]" on right)
 */
@Composable
fun TimelineGroupRow(
    date: String,
    statuses: List<VehicleStatus>,
    isDone: Boolean,
    daysOffset: String,
    onToggleExpand: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable { onToggleExpand() }
            .padding(horizontal = 20.dp)
    ) {
        // Date Block (Left)
        Box(
            modifier = Modifier
                .width(60.dp)
                .padding(top = 8.dp, bottom = 16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Text(
                text = getTimelineDayMonth(date),
                fontSize = 14.sp,
                letterSpacing = 0.28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A232C)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Center: continuous 8.dp bar with white 5.dp dot
        TimelineBarTrack(contentAlignment = Alignment.TopCenter) {
            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .size(5.dp)
                    .background(Color.White, CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right content: Days on left, "View All [2]" on right
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Days offset / Done / Pending badge
            Box(modifier = Modifier.width(72.dp)) {
                StatusBadgeOrOffset(isDone = isDone, daysOffset = daysOffset)
            }

            // View All [2] (Right-aligned)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View All",
                    color = PrimaryPurple,
                    fontSize = 14.sp,
                    letterSpacing = 0.42.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(PrimaryPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${statuses.size}",
                        fontFamily = getInterFontFamily(),
                        color = Color.White,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Standard timeline row representing checkups, services, alerts, and loan items matching screenshot:
 * Left Date, Center 8.dp bar + white dot, Right-Left status/days, Right-Right title & vehicle (right-aligned).
 */
@Composable
fun TimelineEventRow(
    status: VehicleStatus,
    displayDate: String,
    isDone: Boolean,
    daysOffset: String,
    vehicleSubtitle: String,
    subIndexLabel: String? = null,
    rowBackgroundColor: Color = Color.Transparent,
    onStatusClick: (VehicleStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(rowBackgroundColor)
            .clickable { onStatusClick(status) }
            .padding(horizontal = 20.dp)
    ) {
        // Date Block (Left)
        Box(
            modifier = Modifier
                .width(60.dp)
                .padding(top = 8.dp, bottom = 16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            if (displayDate.isNotBlank()) {
                Text(
                    text = getTimelineDayMonth(displayDate),
                    fontSize = 14.sp,
                    letterSpacing = 0.28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A232C)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Center: continuous 8.dp bar with white 5.dp dot
        TimelineBarTrack(contentAlignment = Alignment.TopCenter) {
            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .size(5.dp)
                    .background(Color.White, CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right Content: Days/Status on left, Title/Vehicle on right
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Days offset / Status / Expanded Index (# 01)
            Box(
                modifier = Modifier.width(72.dp)
            ) {
                if (subIndexLabel != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = subIndexLabel,
                            fontFamily = getInterFontFamily(),
                            color = Color(0xFF71727A),
                            fontSize = 12.sp,
                            letterSpacing = (-0.24).sp,
                            fontWeight = FontWeight.Medium
                        )
                        StatusBadgeOrOffset(isDone = isDone, daysOffset = daysOffset, compact = true)
                    }
                } else {
                    StatusBadgeOrOffset(isDone = isDone, daysOffset = daysOffset)
                }
            }

            // Title, Subtitle, Reminder (Right-aligned!)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = status.title,
                    fontSize = 14.sp,
                    letterSpacing = 0.42.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 19.sp,
                    color = Color(0xFF1A232C),
                    textAlign = TextAlign.End
                )

                if (vehicleSubtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = vehicleSubtitle,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.22.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF607181),
                        textAlign = TextAlign.End
                    )
                }

                if (!status.reminderTime.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = status.reminderTime,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF607181)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        ClockReminderIcon()
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgeOrOffset(
    isDone: Boolean,
    daysOffset: String,
    compact: Boolean = false
) {
    val iconSize = if (compact) 12.dp else 13.dp
    val badgeFontSize = if (compact) 12.sp else 13.sp
    if (isDone) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.ic_done_check),
                contentDescription = "Done",
                modifier = Modifier.size(iconSize)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Done",
                fontFamily = getInterFontFamily(),
                color = Color(0xFF00A63A),
                fontSize = badgeFontSize,
                letterSpacing = (-0.13).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else if (daysOffset == "Pending") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.ic_alarm_clock),
                contentDescription = "Pending",
                modifier = Modifier.size(iconSize),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFFE07A00))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Pending",
                fontFamily = getInterFontFamily(),
                color = Color(0xFFE07A00),
                fontSize = badgeFontSize,
                letterSpacing = (-0.13).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else if (daysOffset.isNotBlank()) {
        Text(
            text = daysOffset,
            fontFamily = getInterFontFamily(),
            color = Color(0xFF71727A),
            fontSize = 12.sp,
            letterSpacing = (-0.24).sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ClockReminderIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.ic_alarm_clock),
        contentDescription = "Reminder",
        modifier = modifier.size(12.dp)
    )
}

fun getVehicleSubtitle(
    status: VehicleStatus,
    userVehicles: List<UserVehicle>,
    selectedFilter: UserVehicle?
): String {
    if (!status.vehicleModel.isNullOrBlank()) return status.vehicleModel
    if (!status.vehicleName.isNullOrBlank()) return status.vehicleName
    if (selectedFilter != null) {
        return "${selectedFilter.brand.name} ${selectedFilter.vehicleModel.name}".trim()
    }
    val titleLower = status.title.lowercase()
    if (titleLower.contains("car") || titleLower.contains("swift")) {
        val car = userVehicles.firstOrNull { it.vehicleType.name.contains("car", ignoreCase = true) || it.vehicleModel.name.contains("swift", ignoreCase = true) }
        if (car != null) return "${car.brand.name} ${car.vehicleModel.name}".trim()
    }
    if (titleLower.contains("bike") || titleLower.contains("glamour")) {
        val bike = userVehicles.firstOrNull { it.vehicleType.name.contains("bike", ignoreCase = true) || it.vehicleType.name.contains("two", ignoreCase = true) || it.vehicleModel.name.contains("glamour", ignoreCase = true) }
        if (bike != null) return "${bike.brand.name} ${bike.vehicleModel.name}".trim()
    }
    val matched = userVehicles.firstOrNull { it.vehicleType.id == status.type.id }
    if (matched != null) {
        return "${matched.brand.name} ${matched.vehicleModel.name}".trim()
    }
    if (userVehicles.isNotEmpty()) {
        val v = userVehicles[kotlin.math.abs(status.id) % userVehicles.size]
        return "${v.brand.name} ${v.vehicleModel.name}".trim()
    }
    return "Swift VXI Hatchback"
}

@Composable
private fun SelectionRadioCircle(
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            if (isSelected) Res.drawable.ic_radio_checked else Res.drawable.ic_radio_unchecked
        ),
        contentDescription = if (isSelected) "Selected" else "Unselected",
        modifier = modifier.size(20.dp)
    )
}

@Composable
private fun SheetFooterBar(
    actionLabel: String,
    onBack: () -> Unit,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(Color(0xFFD3DAE0))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_chevron_left_figma),
                        contentDescription = "Back",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back",
                        fontSize = 16.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )
                }

                Button(
                    onClick = onAction,
                    modifier = Modifier
                        .height(48.dp)
                        .width(166.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF682BF7),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDetailSummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            letterSpacing = 0.26.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF607181),
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = ":",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF607181),
            modifier = Modifier.padding(end = 10.dp)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            letterSpacing = 0.26.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A232C),
            modifier = Modifier.weight(1f)
        )
    }
}
