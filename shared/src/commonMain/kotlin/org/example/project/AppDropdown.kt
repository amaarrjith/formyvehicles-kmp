package org.example.project

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onGloballyPositioned
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_checkbox_check
import formyvehiclesai.shared.generated.resources.ic_chevron_down_field
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * An ultra-modern, custom reusable dropdown selector styled according to premium app design guidelines.
 *
 * @param value The currently selected value label.
 * @param onValueChange Callback invoked when an option is selected.
 * @param title The title/label displayed above the dropdown.
 * @param options List of options of type T to display in the dropdown menu.
 * @param getLabel Lambda to transform an option of type T into its display string. Defaults to `it.toString()`.
 * @param isMandatory If true, appends a red asterisk to the title.
 * @param modifier The modifier for this dropdown layout.
 * @param placeholder The placeholder text when no option is selected.
 * @param enabled Whether the dropdown is interactive.
 */
@Composable
fun <T> AppDropdown(
    value: String,
    onValueChange: (String) -> Unit,
    title: String,
    options: List<T>,
    getLabel: (T) -> String = { it.toString() },
    isMandatory: Boolean = false,
    modifier: Modifier = Modifier,
    placeholder: String = "Select Option",
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = "Loading..."
) {
    var expanded by remember { mutableStateOf(false) }
    var triggerWidthDp by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val isInteractive = enabled && !isLoading

    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 250)
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Label with an optional red asterisk indicating a mandatory field
        val labelText = buildAnnotatedString {
            append(title)
            if (isMandatory) {
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFFEF4444)
                    )
                ) {
                    append(" *")
                }
            }
        }

        Text(
            text = labelText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.26.sp,
            color = Color(0xFF1A232C)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Dropdown trigger box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .onGloballyPositioned { coordinates ->
                        triggerWidthDp = with(density) { coordinates.size.width.toDp() }
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isInteractive) Color.White else Color(0xFFF8FAFC))
                    .border(
                        border = BorderStroke(
                            width = if (expanded) 1.5.dp else 1.dp,
                            color = when {
                                !isInteractive -> Color(0xFFC5C6CC)
                                expanded -> Color(0xFF682BF7)
                                else -> Color(0xFFC5C6CC)
                            }
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = isInteractive) {
                        focusManager.clearFocus()
                        expanded = !expanded
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when {
                        isLoading -> loadingText
                        value.isNotEmpty() -> value
                        else -> placeholder
                    },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.42.sp,
                    fontWeight = if (value.isNotEmpty() && !isLoading) FontWeight.Medium else FontWeight.Normal,
                    color = when {
                        isLoading -> Color(0xFF682BF7)
                        !isInteractive -> Color(0xFF1A232C).copy(alpha = 0.4f)
                        value.isNotEmpty() -> Color(0xFF1A232C)
                        else -> Color(0xFF1A232C).copy(alpha = 0.4f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color(0xFF6366F1),
                        strokeWidth = 2.dp
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.ic_chevron_down_field),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isInteractive) Color(0xFF1A232C) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(rotationAngle)
                    )
                }
            }

            // Dropdown Menu matching exact trigger width
            DropdownMenu(
                expanded = expanded && isInteractive,
                onDismissRequest = {
                    expanded = false
                },
                modifier = Modifier
                    .then(
                        if (triggerWidthDp > 0.dp) Modifier.width(triggerWidthDp)
                        else Modifier.fillMaxWidth(0.92f)
                    )
                    .heightIn(max = 280.dp)
                    .background(Color.White, RoundedCornerShape(14.dp))
            ) {
                if (isLoading) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = loadingText,
                                fontSize = 14.sp,
                                color = Color(0xFF6366F1)
                            )
                        },
                        onClick = { expanded = false },
                        enabled = false
                    )
                } else if (options.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "No options available",
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        onClick = { expanded = false },
                        enabled = false
                    )
                } else {
                    options.forEach { option ->
                        val optionLabel = getLabel(option)
                        val isSelected = optionLabel == value

                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = optionLabel,
                                        fontSize = 14.sp,
                                        letterSpacing = 0.42.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFF682BF7) else Color(0xFF1A232C),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Image(
                                            painter = painterResource(Res.drawable.ic_checkbox_check),
                                            contentDescription = "Selected",
                                            colorFilter = ColorFilter.tint(Color(0xFF682BF7)),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                focusManager.clearFocus()
                                onValueChange(optionLabel)
                                expanded = false
                            },
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Color(0xFFEEF2FF) else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Overload of [AppDropdown] that works directly with typed objects [T] instead of raw strings.
 */
@Composable
fun <T> AppDropdown(
    selectedItem: T?,
    onItemSelected: (T) -> Unit,
    title: String,
    options: List<T>,
    getLabel: (T) -> String,
    isMandatory: Boolean = false,
    modifier: Modifier = Modifier,
    placeholder: String = "Select Option",
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = "Loading..."
) {
    AppDropdown(
        value = selectedItem?.let(getLabel) ?: "",
        onValueChange = { selectedLabel ->
            val match = options.firstOrNull { getLabel(it) == selectedLabel }
            if (match != null) {
                onItemSelected(match)
            }
        },
        title = title,
        options = options,
        getLabel = getLabel,
        isMandatory = isMandatory,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        isLoading = isLoading,
        loadingText = loadingText
    )
}
