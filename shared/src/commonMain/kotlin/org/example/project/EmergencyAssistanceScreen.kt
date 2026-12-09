package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_add_purple
import formyvehiclesai.shared.generated.resources.ic_chevron_down_status
import formyvehiclesai.shared.generated.resources.ic_mic_dark
import formyvehiclesai.shared.generated.resources.ic_radio_checked
import formyvehiclesai.shared.generated.resources.ic_radio_unchecked
import formyvehiclesai.shared.generated.resources.ic_send_white
import org.example.project.viewmodel.EmergencyAssistanceViewModel
import org.example.project.viewmodel.EmergencyChatMessage
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Figma-aligned Emergency AI Assistance screen (node 20:3018).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmergencyAssistanceScreen(
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: EmergencyAssistanceViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val interFont = getInterFontFamily()

    LaunchedEffect(uiState.messages.size, uiState.isSending) {
        if (uiState.messages.isNotEmpty()) {
            val targetIndex = uiState.messages.size - 1 + if (uiState.isSending) 1 else 0
            listState.animateScrollToItem(targetIndex.coerceAtLeast(0))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F3F9))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar matching Figma 20:3018
            Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(56.dp)
                        .padding(horizontal = 26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppBackButton(onBackButtonPressed = onBackClick)

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { viewModel.setVehicleSheetOpen(true) }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Assistance For",
                            fontFamily = interFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 14.sp,
                            letterSpacing = 0.24.sp,
                            color = Color(0xFF607181)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = viewModel.formatVehicleLabel(uiState.selectedVehicle),
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp,
                                letterSpacing = 0.26.sp,
                                color = Color(0xFF1A232C),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Image(
                                painter = painterResource(Res.drawable.ic_chevron_down_status),
                                contentDescription = "Select vehicle",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // Center Content: Hero Empty State or Chat Transcript
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 26.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val displayName = uiState.userName.ifBlank { "Vehicle Owner" }
                        Text(
                            text = "Hi, $displayName",
                            fontFamily = interFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 22.sp,
                            letterSpacing = 0.32.sp,
                            color = Color(0xFF607181)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFF682BF7),
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomEnd = 16.dp,
                                        bottomStart = 0.dp
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "AI Assistance",
                                fontFamily = interFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp,
                                letterSpacing = 0.28.sp,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color(0xFF607181))) {
                                    append("For Your ")
                                }
                                withStyle(SpanStyle(color = Color(0xFF1A232C))) {
                                    append("Vehicle\nEmergency ")
                                }
                                withStyle(SpanStyle(color = Color(0xFF607181))) {
                                    append("Situations.")
                                }
                            },
                            fontFamily = interFont,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 32.sp,
                            letterSpacing = 0.26.sp
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.messages, key = { it.id }) { msg ->
                            EmergencyMessageBubble(message = msg)
                        }
                        if (uiState.isSending) {
                            item {
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomEnd = 16.dp,
                                        bottomStart = 0.dp
                                    ),
                                    modifier = Modifier.widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        text = "Checking safety steps...",
                                        fontFamily = interFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF607181),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Composer Bar matching Figma 20:3018
            Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { viewModel.setQuickActionsSheetOpen(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.ic_add_purple),
                            contentDescription = "Quick prompts and AI settings",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .background(Color(0xFFF1F3F9), RoundedCornerShape(71.dp))
                            .padding(start = 16.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.inputText.isEmpty()) {
                                Text(
                                    text = "Yellow Warning Light",
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF607181),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.inputText,
                                onValueChange = { viewModel.onInputChange(it) },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = TextStyle(
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF1A232C)
                                ),
                                cursorBrush = SolidColor(Color(0xFF682BF7)),
                                maxLines = 4,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        keyboardController?.hide()
                                        viewModel.sendMessage()
                                    }
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { viewModel.triggerVoiceHint() },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_mic_dark),
                                contentDescription = "Voice assistance",
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    color = if (!uiState.isSending) {
                                        Color(0xFF682BF7)
                                    } else {
                                        Color(0xFF682BF7).copy(alpha = 0.6f)
                                    },
                                    shape = CircleShape
                                )
                                .clickable(enabled = !uiState.isSending) {
                                    keyboardController?.hide()
                                    viewModel.sendMessage()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_send_white),
                                contentDescription = "Send",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Vehicle Picker Modal Sheet
        if (uiState.isVehicleSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setVehicleSheetOpen(false) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Assistance For",
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.32.sp,
                        color = Color(0xFF1A232C)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (uiState.vehicles.isEmpty()) {
                        Text(
                            text = if (uiState.isVehiclesLoading) {
                                "Loading your vehicles..."
                            } else {
                                "No saved vehicles yet. Add a vehicle on Home to tailor emergency advice."
                            },
                            fontFamily = interFont,
                            fontSize = 13.sp,
                            color = Color(0xFF607181),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.vehicles.forEach { vehicle ->
                                val isSelected = uiState.selectedVehicle?.id == vehicle.id
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectVehicle(vehicle) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0xFFF6F2FF) else Color(0xFFF5F7FA)
                                    ),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) Color(0xFF682BF7) else Color(0xFFEBEBF0)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = viewModel.formatVehicleLabel(vehicle),
                                                fontFamily = interFont,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF1A232C)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${vehicle.year} • ${vehicle.fuelType} • ${vehicle.gearType}",
                                                fontFamily = interFont,
                                                fontSize = 12.sp,
                                                color = Color(0xFF607181)
                                            )
                                        }
                                        Image(
                                            painter = painterResource(
                                                if (isSelected) Res.drawable.ic_radio_checked else Res.drawable.ic_radio_unchecked
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Prompts & AI Settings Modal Sheet (opened by + button)
        if (uiState.isQuickActionsSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setQuickActionsSheetOpen(false) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Quick Emergency Help",
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.32.sp,
                        color = Color(0xFF1A232C)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewModel.quickEmergencyPrompts.forEach { prompt ->
                            Surface(
                                color = Color(0xFFF1F3F9),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E6EE)),
                                modifier = Modifier.clickable { viewModel.sendQuickPrompt(prompt) }
                            ) {
                                Text(
                                    text = prompt,
                                    fontFamily = interFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1A232C),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setApiKeySheetOpen(true) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F2FF)),
                        border = BorderStroke(1.dp, Color(0xFFDCD0FF)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.hasApiKey) "Gemini AI Connected" else "Set Gemini API Key",
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1A232C)
                                )
                                Text(
                                    text = if (uiState.hasApiKey) {
                                        "Using gemini-3.5-flash • Tap to update or clear"
                                    } else {
                                        "Optional • Enables live Gemini roadside diagnostics"
                                    },
                                    fontFamily = interFont,
                                    fontSize = 12.sp,
                                    color = Color(0xFF607181)
                                )
                            }
                            Text(
                                text = if (uiState.hasApiKey) "Edit" else "Add",
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF682BF7)
                            )
                        }
                    }

                    if (uiState.messages.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFFFF5F5),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFD6D6)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.clearConversation() }
                        ) {
                            Text(
                                text = "Clear Current Conversation",
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Gemini API Key Sheet
        if (uiState.isApiKeySheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setApiKeySheetOpen(false) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Gemini API Key",
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Stored privately on your device to power live AI responses via gemini-3.5-flash.",
                        fontFamily = interFont,
                        fontSize = 12.sp,
                        color = Color(0xFF607181)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.apiKeyInput,
                        onValueChange = { viewModel.onApiKeyInputChange(it) },
                        placeholder = { Text("Paste Gemini API key", fontFamily = interFont, fontSize = 13.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF682BF7),
                            unfocusedBorderColor = Color(0xFFD5DCE4)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF1F3F9),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setApiKeySheetOpen(false) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cancel",
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF607181)
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFF682BF7),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.saveApiKey() }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Save Key",
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        BaseToastHost(viewModel = viewModel)
    }
}

@Composable
private fun EmergencyMessageBubble(message: EmergencyChatMessage) {
    val interFont = getInterFontFamily()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isFromUser) {
            Surface(
                color = Color(0xFF682BF7),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 2.dp
                ),
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Text(
                    text = message.text,
                    fontFamily = interFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        } else {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 2.dp
                ),
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFF682BF7),
                                    shape = RoundedCornerShape(
                                        topStart = 8.dp,
                                        topEnd = 8.dp,
                                        bottomEnd = 8.dp,
                                        bottomStart = 0.dp
                                    )
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "AI Assistance",
                                fontFamily = interFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        if (!message.modelUsed.isNullOrBlank()) {
                            Text(
                                text = message.modelUsed,
                                fontFamily = interFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF607181)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message.text,
                        fontFamily = interFont,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp,
                        color = Color(0xFF1A232C)
                    )
                }
            }
        }
    }
}
