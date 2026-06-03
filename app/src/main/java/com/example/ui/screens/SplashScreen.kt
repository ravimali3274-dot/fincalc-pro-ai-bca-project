package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppLogo
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation trigger keys
    var logoAnimated by remember { mutableStateOf(false) }
    var textAnimated by remember { mutableStateOf(false) }
    var credsAnimated by remember { mutableStateOf(false) }

    // Logo scale transition (spring overshoot for modern startup feeling)
    val logoScale by animateFloatAsState(
        targetValue = if (logoAnimated) 1.2f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (logoAnimated) 1.0f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearOutSlowInEasing),
        label = "logoAlpha"
    )

    // Title & subtitle fade-in
    val titleAlpha by animateFloatAsState(
        targetValue = if (textAnimated) 1.0f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic),
        label = "titleAlpha"
    )

    val credsAlpha by animateFloatAsState(
        targetValue = if (credsAnimated) 1.0f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = EaseOutQuad),
        label = "credsAlpha"
    )

    // Launch coroutine sequence
    LaunchedEffect(Unit) {
        delay(150)
        logoAnimated = true
        delay(600)
        textAnimated = true
        delay(400)
        credsAnimated = true
        
        // Final screen dwell-time then proceed
        delay(1600)
        onSplashComplete()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        FinBackground,
                        FinBackground,
                        Color(0xFF06090D) // Deep rich black-green base
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Animated App Logo representation
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .padding(bottom = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                AppLogo(size = 130.dp)
            }

            // App Name with fading effect
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(titleAlpha)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Fin",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FinPrimary,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "Calc",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "PRO",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = FinGoldLight,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FinPrimaryVariant,
                        letterSpacing = 2.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(30.dp))
            }

            // Developer attribution
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(credsAlpha)
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "Developed by",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ravi Mali & Prashant",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Fading status and copyright note at bottom of screen
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp)
                .alpha(credsAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "© 2026 Ravi Mali & Prashant",
                fontSize = 11.sp,
                color = TextSecondary.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "All Rights Reserved",
                fontSize = 10.sp,
                color = TextSecondary.copy(alpha = 0.5f),
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
