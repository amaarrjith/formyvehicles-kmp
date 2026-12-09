package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

/**
 * A custom reusable text field styled according to premium design guidelines.
 *
 * @param value The text input value.
 * @param onValueChange Callback invoked when the input changes.
 * @param title The title/label displayed above the input.
 * @param isMandatory If true, appends a red asterisk to the title.
 * @param isSecure If true, masks the text and displays a visibility toggle trailing icon.
 * @param keyboardType Optional KeyboardType parameter (defaults to KeyboardType.Text).
 * @param modifier The modifier for this text field layout.
 * @param placeholder The placeholder text when the field is empty.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    title: String,
    isMandatory: Boolean,
    isSecure: Boolean,
    keyboardType: KeyboardType? = null,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label with an optional red asterisk indicating a mandatory field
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(
                    border = BorderStroke(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) Color(0xFF682BF7) else Color(0xFFC5C6CC)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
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

            val resolvedTrailingIcon = trailingIcon ?: (if (isSecure) {
                {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(
                            text = if (passwordVisible) "Hide" else "Show",
                            color = Color(0xFF682BF7),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else null)

            if (resolvedTrailingIcon != null) {
                resolvedTrailingIcon()
            }
        }
    }
}
