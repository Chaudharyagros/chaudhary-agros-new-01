package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = twinSpringSpec(1500),
        label = "alpha"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1.1f else 0.8f,
        animationSpec = twinSpringSpec(1500),
        label = "scale"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2200) // Beautiful pause
        onNavigateToLogin()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BrandBlue, Color(0xFF07213A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .graphicsLayer {
                    this.alpha = alphaAnim
                    this.scaleX = scaleAnim
                    this.scaleY = scaleAnim
                }
        ) {
            // Draw stunning circular agricultural seal
            AgroCircularSeal()

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "CHAUDHARY AGROS",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = BrandGold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enterprise Labor & Payroll System",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 1.sp
            )
        }
        
        Text(
            text = "v1.0.0 • Offline Secure Data",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        )
    }
}

private fun <T> twinSpringSpec(duration: Int): AnimationSpec<T> {
    return spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessVeryLow
    )
}

@Composable
fun AgroCircularSeal() {
    Canvas(modifier = Modifier.size(130.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        // Base circle
        drawCircle(
            color = BrandGold.copy(alpha = 0.15f),
            radius = radius
        )

        // Outer rotating/dashed ring
        drawCircle(
            color = BrandGold,
            radius = radius - 8.dp.toPx(),
            style = Stroke(
                width = 3.dp.toPx(),
                miter = 0f
            )
        )

        // Draw inner visual crop representation (Golden wheat stems)
        val strokeWidth = 3.dp.toPx()
        val pathColor = BrandGold

        // Left leaf
        drawArc(
            color = pathColor,
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - 25.dp.toPx(), center.y - 40.dp.toPx()),
            size = Size(35.dp.toPx(), 60.dp.toPx()),
            style = Stroke(strokeWidth)
        )

        // Right leaf
        drawArc(
            color = pathColor,
            startAngle = 315f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - 10.dp.toPx(), center.y - 40.dp.toPx()),
            size = Size(35.dp.toPx(), 60.dp.toPx()),
            style = Stroke(strokeWidth)
        )

        // Center trunk
        drawLine(
            color = pathColor,
            start = Offset(center.x, center.y - 45.dp.toPx()),
            end = Offset(center.x, center.y + 35.dp.toPx()),
            strokeWidth = strokeWidth + 2f
        )

        // Golden dots
        drawCircle(color = pathColor, radius = 5f, center = Offset(center.x, center.y - 45.dp.toPx()))
        drawCircle(color = pathColor, radius = 4f, center = Offset(center.x - 15.dp.toPx(), center.y - 15.dp.toPx()))
        drawCircle(color = pathColor, radius = 4f, center = Offset(center.x + 15.dp.toPx(), center.y - 15.dp.toPx()))
    }
}

