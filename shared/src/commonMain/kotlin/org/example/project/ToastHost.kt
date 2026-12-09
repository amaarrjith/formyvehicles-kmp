
package org.example.project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_checkbox_check
import formyvehiclesai.shared.generated.resources.ic_toast_error
import formyvehiclesai.shared.generated.resources.ic_toast_info
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

enum class ToastType {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class ToastData(
    val id: Long = 0L,
    val type: ToastType,
    val title: String,
    val message: String
)

@Composable
fun ToastHost(
    visible: Boolean,
    type: ToastType,
    title: Any,
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    fillParent: Boolean = true
) {
    LaunchedEffect(visible, type, title, message) {
        if (visible) {
            delay(3500)
            onDismiss()
        }
    }

    val containerModifier = if (fillParent) modifier.fillMaxSize() else modifier

    Box(
        modifier = containerModifier
            .padding(bottom = 20.dp)
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it }
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it }
            ) + fadeOut()
        ) {
            ToastCard(
                toast = ToastData(
                    type = type,
                    title = title as String,
                    message = message
                ),
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
fun ToastCard(
    toast: ToastData,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor: Color
    val backgroundColor: Color
    val borderColor: Color

    when (toast.type) {
        ToastType.SUCCESS -> {
            accentColor = Color(0xFF4DCE78)
            backgroundColor = Color(0xFFF0F9F2)
            borderColor = Color(0xFF4ADE80)
        }

        ToastType.INFO -> {
            accentColor = Color(0xFF378BE5)
            backgroundColor = Color(0xFFEDF5FF)
            borderColor = Color(0xFF378BE5)
        }

        ToastType.WARNING -> {
            accentColor = Color(0xFFF4BF22)
            backgroundColor = Color(0xFFFFFAE9)
            borderColor = Color(0xFFEFC52A)
        }

        ToastType.ERROR -> {
            accentColor = Color(0xFFED5C60)
            backgroundColor = Color(0xFFFFF0EE)
            borderColor = Color(0xFFF16A6A)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 10.dp,
                    top = 16.dp,
                    bottom = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ToastIcon(
                type = toast.type,
                modifier = Modifier.size(44.dp),
                accentColor = accentColor
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = toast.message,
                    color = Color(0xFF666666),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            }

//            Box(
//                modifier = Modifier
//                    .size(36.dp)
//                    .clickable(onClick = onDismiss),
//                contentAlignment = Alignment.Center
//            ) {
//                Canvas(
//                    modifier = Modifier.size(18.dp)
//                ) {
//                    val inset = size.minDimension * 0.2f
//
//                    drawLine(
//                        color = Color(0xFF777777),
//                        start = Offset(inset, inset),
//                        end = Offset(
//                            size.width - inset,
//                            size.height - inset
//                        ),
//                        strokeWidth = 1.8.dp.toPx(),
//                        cap = StrokeCap.Round
//                    )
//
//                    drawLine(
//                        color = Color(0xFF777777),
//                        start = Offset(
//                            size.width - inset,
//                            inset
//                        ),
//                        end = Offset(
//                            inset,
//                            size.height - inset
//                        ),
//                        strokeWidth = 1.8.dp.toPx(),
//                        cap = StrokeCap.Round
//                    )
//                }
//            }
        }
    }
}

@Composable
fun ToastIcon(
    type: ToastType,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = accentColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(
                    when (type) {
                        ToastType.SUCCESS -> Res.drawable.ic_checkbox_check
                        ToastType.ERROR -> Res.drawable.ic_toast_error
                        ToastType.WARNING, ToastType.INFO -> Res.drawable.ic_toast_info
                    }
                ),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

