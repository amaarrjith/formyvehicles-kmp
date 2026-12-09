package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Country
import org.example.project.model.CountryPhoneInfo
import org.example.project.model.PhoneValidationState
import org.example.project.ui.CountryPickerModal
import org.example.project.viewmodel.CountryPickerUiState

@Composable
fun AppPhoneField(
    mobileNumber: String,
    onMobileNumberChange: (String) -> Unit,
    selectedCountry: Country,
    onCountrySelected: (Country) -> Unit,
    countriesState: CountryPickerUiState = CountryPickerUiState.Success(emptyList()),
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    validationInfo: CountryPhoneInfo = CountryPhoneInfo(PhoneValidationState.Empty, "", "", true),
    title: String = "Mobile Number",
    isMandatory: Boolean = true,
    placeholder: String = "9876543210",
    modifier: Modifier = Modifier
) {
    var isPickerOpen by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label with mandatory asterisk
        val labelText = buildAnnotatedString {
            append(title)
            if (isMandatory) {
                withStyle(style = SpanStyle(color = Color(0xFFEF4444))) {
                    append(" *")
                }
            }
        }

        Text(
            text = labelText,
            fontSize = 13.sp,
            letterSpacing = 0.26.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A232C)
        )

        Spacer(modifier = Modifier.height(8.dp))

        val isError = validationInfo.state == PhoneValidationState.Invalid || validationInfo.state == PhoneValidationState.ParsingError
        val isValid = validationInfo.state == PhoneValidationState.Valid
        val borderColor = when {
            isError -> Color(0xFFEF4444)
            isValid -> Color(0xFF10B981)
            isFocused -> Color(0xFF682BF7)
            else -> Color(0xFFC5C6CC)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(
                    border = BorderStroke(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = borderColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selectedCountry.dialCode}  ",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.42.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A232C)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (mobileNumber.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color(0xFF1A232C).copy(alpha = 0.4f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        letterSpacing = 0.42.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = mobileNumber,
                    onValueChange = onMobileNumberChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        letterSpacing = 0.42.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1A232C)
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(Color(0xFF682BF7))
                )
            }
        }

        // Validation Feedback Message
        if (validationInfo.message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            val messageColor = when (validationInfo.state) {
                PhoneValidationState.Valid -> Color(0xFF10B981) // Emerald Green
                PhoneValidationState.Invalid, PhoneValidationState.ParsingError -> Color(0xFFEF4444) // Red
                PhoneValidationState.Empty -> Color(0xFF64748B)
            }
            Text(
                text = validationInfo.message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = messageColor
            )
        }

        // Modal Bottom Sheet Picker
        CountryPickerModal(
            isOpen = isPickerOpen,
            onDismiss = { isPickerOpen = false },
            uiState = countriesState,
            selectedCountry = selectedCountry,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onCountrySelected = onCountrySelected,
            onRetry = onRetry
        )
    }
}
