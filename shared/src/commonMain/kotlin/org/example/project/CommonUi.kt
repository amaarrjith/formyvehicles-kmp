package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Premium Loading Indicator centered on the screen.
 */
@Composable
fun AppLoader(
    modifier: Modifier = Modifier,
    message: String = "Loading your dashboard..."
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFBFC)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(56.dp),
                color = Color(0xFF682BF7),
                trackColor = Color(0xFF682BF7).copy(alpha = 0.2f),
                strokeWidth = 4.dp,
                strokeCap = StrokeCap.Round
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = message,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Common Empty State View that is fully customizable.
 */
@Composable
fun EmptyStateView(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionButton: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // ic_filter / Canvas
        icon()
        
        Spacer(modifier = Modifier.height(28.dp))
        
        // Title
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 22.sp,
            letterSpacing = 0.28.sp,
            color = Color(0xFF607181),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Description
        Text(
            text = description,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.24.sp,
            color = Color(0xFF607181).copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )
        
        if (actionButton != null) {
            Spacer(modifier = Modifier.height(36.dp))
            actionButton()
        }
    }
}

/**
 * Figma bottom-sheet drag handle (54x3.dp dark pill).
 */
@Composable
fun FigmaDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(3.dp)
                .background(Color(0xFF1A232C), RoundedCornerShape(100.dp))
        )
    }
}
