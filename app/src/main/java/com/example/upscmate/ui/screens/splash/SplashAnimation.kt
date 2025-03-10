package com.example.upscmate.ui.screens.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.R
import com.example.upscmate.ui.theme.BackwardCompatColors
import kotlinx.coroutines.delay

@Composable
fun SplashAnimation(
    modifier: Modifier = Modifier,
    onAnimationFinished: () -> Unit = {}
) {
    var isAnimationStarted by remember { mutableStateOf(false) }
    var isAnimationDone by remember { mutableStateOf(false) }
    val scaleAnimation by animateFloatAsState(
        targetValue = if (isAnimationStarted) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "Scale Animation"
    )
    val alphaAnimation by animateFloatAsState(
        targetValue = if (isAnimationStarted) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "Alpha Animation"
    )

    // Infinite pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse Animation")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse Scale Animation"
    )

    LaunchedEffect(key1 = true) {
        isAnimationStarted = true
        delay(3000) // Total animation duration
        isAnimationDone = true
        delay(300) // Small delay for final fade
        onAnimationFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),   // White start
                        Color(0xFFF2F4FF)    // Very light blue end
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Logo in circle with rotating border
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scaleAnimation * (if (isAnimationStarted && !isAnimationDone) pulseScale else 1f))
                    .alpha(alphaAnimation),
                contentAlignment = Alignment.Center
            ) {
                // Animated rotating border
                RotatingBorder(
                    isAnimating = isAnimationStarted && !isAnimationDone
                )

                // Logo background circle
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF3949AB), // Slightly darker start for depth
                                    Color(0xFF5C6BC0)  // Lighter end for highlight
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Add subtle inner shadow for 3D effect
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.15f),
                            radius = size.minDimension * 0.4f,
                            center = Offset(size.width * 0.3f, size.height * 0.3f)
                        )
                    }
                    
                    Icon(
                        painter = painterResource(id = R.mipmap.logo_foreground),
                        contentDescription = "UPSC Mate Logo",
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(84.dp)
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App name with fade and scale animation
            AnimatedVisibility(
                visible = isAnimationStarted && !isAnimationDone,
                enter = fadeIn(
                    animationSpec = tween(1000, 500, FastOutSlowInEasing)
                ) + scaleIn(
                    animationSpec = tween(1000, 500, FastOutSlowInEasing),
                    initialScale = 0.8f
                ),
                exit = fadeOut() + scaleOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "UPSC MATE",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Your Complete UPSC Preparation Partner",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun RotatingBorder(
    isAnimating: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Border Rotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 4000,
                easing = LinearEasing
            )
        ),
        label = "Rotating Angle"
    )

    Canvas(
        modifier = Modifier
            .size(150.dp)
            .alpha(if (isAnimating) 1f else 0f)
    ) {
        val strokeWidth = 8.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val centerX = size.width / 2
        val centerY = size.height / 2

        // Gradient stroke effect
        val progressColors = listOf(
            BackwardCompatColors.study,
            BackwardCompatColors.practice,
            BackwardCompatColors.revision,
            BackwardCompatColors.study
        )

        drawArc(
            color = progressColors[0],
            startAngle = angle,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(centerX - radius, centerY - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawArc(
            color = progressColors[1],
            startAngle = angle + 120f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(centerX - radius, centerY - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawArc(
            color = progressColors[2],
            startAngle = angle + 240f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(centerX - radius, centerY - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}