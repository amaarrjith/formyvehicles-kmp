package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_mic_figma
import formyvehiclesai.shared.generated.resources.ic_search_figma
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    title: String? = null,
    isMandatory: Boolean = false,
    isSecure: Boolean = false,
    keyboardType: KeyboardType? = null,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    readOnly: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = {
        Image(
            painter = painterResource(Res.drawable.ic_search_figma),
            contentDescription = "Search",
            modifier = Modifier.size(20.dp)
        )
    },
    trailingIcon: @Composable (() -> Unit)? = {
        Image(
            painter = painterResource(Res.drawable.ic_mic_figma),
            contentDescription = "Voice Search",
            modifier = Modifier.size(18.dp)
        )
    }
) {
    var isFocused by remember { mutableStateOf(false) }
    val passwordVisible = false

    Column(modifier = modifier.fillMaxWidth()) {
        // Label with an optional red asterisk indicating a mandatory field
        if (!title.isNullOrEmpty()) {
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

            Spacer(modifier = Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(
                    border = BorderStroke(
                        width = if (isFocused) 1.3.dp else 0.8.dp,
                        color = Color(0xFF682BF7)
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color(0xFF1A232C).copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        letterSpacing = 0.42.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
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
                    readOnly = readOnly,
                    visualTransformation = if (isSecure && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType ?: KeyboardType.Text
                    ),
                    cursorBrush = SolidColor(Color(0xFF682BF7))
                )
            }

            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingIcon()
            }
        }
    }
}