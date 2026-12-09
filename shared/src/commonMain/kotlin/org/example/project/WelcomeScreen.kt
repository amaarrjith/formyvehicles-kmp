package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.em
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.DrawableResource
import formyvehiclesai.shared.generated.resources.*

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToGuest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .background(Color.White)
        ) {
            // Background Grid of Images matching Figma layout (45:1171)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .padding(horizontal = 30.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Left Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    SplashImage(Res.drawable.ic_welcome_1, 125.dp)
                    SplashImage(Res.drawable.ic_welcome_1_2, 134.dp)
                    SplashImage(Res.drawable.ic_welcome_1_3, 168.dp)
                }

                // Middle Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    SplashImage(Res.drawable.ic_welcome_1_4, 168.dp)
                    SplashImage(Res.drawable.ic_welcome_1_5, 125.dp)
                    SplashImage(Res.drawable.ic_welcome_1_6, 135.dp)
                }

                // Right Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    SplashImage(Res.drawable.ic_welcome_1_7, 168.dp)
                    SplashImage(Res.drawable.hc_1, 134.dp)
                    SplashImage(Res.drawable.oth_1, 168.dp)
                }
            }

            // Gradient overlay to smoothly fade images to white at the bottom
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.28f to Color.White.copy(alpha = 0.14f),
                            0.58f to Color.White,
                            1.0f to Color.White
                        )
                    )
            )

            // Text content and buttons over the gradient matching Figma
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Welcome to",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 24.sp,
                    letterSpacing = 0.32.sp,
                    color = Color(0xFF607181).copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ForMyVehicles ",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 42.8.sp,
                        letterSpacing = 0.32.sp,
                        color = Color(0xFF1A232C)
                    )
                    Text(
                        text = "AI",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 42.8.sp,
                        letterSpacing = 0.32.sp,
                        color = Color(0xFF682BF7)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "An application to manage your vehicle's\nhealth and emergency support.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 20.sp,
                    letterSpacing = 0.56.sp,
                    color = Color(0xFF607181).copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(36.dp))
                Button(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF682BF7)
                    )
                ) {
                    Text(
                        text = "Login / Sign Up",
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateToGuest() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Continue as Guest",
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 0.16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF173F60).copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun SplashImage(
    image: DrawableResource,
    height: Dp
) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(9.dp)),
        contentScale = ContentScale.Crop
    )
}


@Preview
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen(onNavigateToLogin = {})
}