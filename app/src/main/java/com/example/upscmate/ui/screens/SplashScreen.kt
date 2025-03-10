package com.example.upscmate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upscmate.R
import kotlinx.coroutines.delay
import timber.log.Timber
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Configurable constants
private const val DEFAULT_DURATION_MS = 3000 // Shorter duration for better UX
private const val PARTICLE_COUNT = 20 // Reduced for performance
private const val ORBIT_COUNT = 3 // Reduced for performance
private const val TEXT_PADDING = 100
private const val ANIMATION_DELAY_MS = 200L

// Logo colors (theme-based for consistency)
private val LOGO_BLUE = Color(0xFF3F51B5)
private val LOGO_GOLD = Color(0xFFFFD700)

// Simplified animation states
enum class SplashState {
    INITIAL, LOGO, PARTICLES, TEXT, FINISHED
}

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    logoSize: Dp = 200.dp, // Smaller for performance and elegance
    durationMs: Int = DEFAULT_DURATION_MS,
    onSplashFinished: () -> Unit
) {
    var splashState by remember { mutableStateOf(SplashState.INITIAL) }
    val infiniteTransition = rememberInfiniteTransition(label = "Infinite Background")

    // Subtle background gradient rotation
    val gradientRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs * 3, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Gradient Rotation"
    )

    // Logo animations
    val logoScale by animateFloatAsState(
        targetValue = if (splashState == SplashState.INITIAL) 0.5f else 1f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = 300f
        ),
        label = "Logo Scale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (splashState == SplashState.FINISHED) 0f else 1f,
        animationSpec = tween(durationMillis = 500),
        label = "Logo Alpha"
    )

    // Particle alpha
    val particleAlpha by animateFloatAsState(
        targetValue = if (splashState in listOf(SplashState.PARTICLES, SplashState.TEXT)) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "Particle Alpha"
    )

    // Text alpha
    val textAlpha by animateFloatAsState(
        targetValue = if (splashState == SplashState.TEXT || splashState == SplashState.FINISHED) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "Text Alpha"
    )

    LaunchedEffect(key1 = true) {
        Timber.tag("SplashScreen").d("Starting splash animation sequence")
        delay(ANIMATION_DELAY_MS)
        splashState = SplashState.LOGO
        delay(800)
        splashState = SplashState.PARTICLES
        delay(800)
        splashState = SplashState.TEXT
        delay(800)
        splashState = SplashState.FINISHED
        delay(500)
        onSplashFinished()
    }

    val backgroundColor = MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val accentColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LOGO_BLUE.copy(alpha = 0.1f),
                        Color.Transparent
                    ),
                    center = Offset.Unspecified,
                    radius = Float.POSITIVE_INFINITY
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle background pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(gradientRotation) {
                val centerX = size.width / 2
                val centerY = size.height / 2
                val radius = size.minDimension * 0.4f

                drawCircle(
                    color = LOGO_BLUE.copy(alpha = 0.05f),
                    radius = radius,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            }
        }

        // Simplified particle system (fewer particles, simpler motion)
        val particles = remember {
            List(PARTICLE_COUNT) { createRandomParticle(LOGO_BLUE, LOGO_GOLD) }
        }
        Canvas(modifier = Modifier.fillMaxSize().alpha(particleAlpha)) {
            particles.forEach { particle ->
                val animationProgress = (System.currentTimeMillis() % 5000) / 5000f
                val distance = size.minDimension * 0.2f * particle.distanceFactor
                val angle = particle.baseAngle + particle.rotationSpeed * animationProgress * 360f

                val x = size.width / 2 + cos(Math.toRadians(angle.toDouble()).toFloat()) * distance
                val y = size.height / 2 + sin(Math.toRadians(angle.toDouble()).toFloat()) * distance

                drawCircle(
                    color = particle.color.copy(alpha = particle.alpha * particleAlpha),
                    radius = particle.size,
                    center = Offset(x, y)
                )
            }
        }

        // Logo with subtle glow
        Box(
            modifier = Modifier
                .size(logoSize * 0.9f) // Slightly smaller for better proportion
                .scale(logoScale)
                .alpha(logoAlpha)
        ) {
            // Create a professional container for the logo with rounded corners like Apple icons
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(40.dp))  // More rounded corners for Apple-like appearance
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                LOGO_BLUE,
                                LOGO_BLUE.copy(red = 0.35f, green = 0.45f, blue = 0.8f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
            )
            
            // Add subtle shadow/highlight effect for 3D appearance
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.2f),
                    radius = size.minDimension * 0.35f,
                    center = Offset(size.width * 0.35f, size.height * 0.35f)
                )
            }
            
            Image(
                painter = painterResource(id = R.mipmap.logo_foreground),
                contentDescription = "UPSC Mate Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .semantics { contentDescription = "UPSC Mate Logo" },
                contentScale = ContentScale.Fit
            )
        }

        // App Name with fade-in
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = TEXT_PADDING.dp)
                .alpha(textAlpha)
        ) {
            Text(
                text = "UPSC MATE",
                color = textColor,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { contentDescription = "UPSC Mate App Name" }
            )
        }

        // Tagline with slide-in
        AnimatedVisibility(
            visible = splashState == SplashState.TEXT || splashState == SplashState.FINISHED,
            enter = fadeIn(animationSpec = tween(800)) + slideInVertically(
                animationSpec = tween(800),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut(animationSpec = tween(500)) + slideOutVertically(
                animationSpec = tween(500),
                targetOffsetY = { it / 2 }
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (TEXT_PADDING - 40).dp)
        ) {
            Text(
                text = "Your Ultimate UPSC Companion",
                color = LOGO_BLUE.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(
                        color = LOGO_BLUE.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .semantics { contentDescription = "UPSC Mate Tagline" }
            )
        }
    }
}

data class Particle(
    val baseAngle: Float,
    val rotationSpeed: Float,
    val distanceFactor: Float,
    val size: Float,
    val alpha: Float,
    val color: Color
)

private fun createRandomParticle(logoBlue: Color, logoGold: Color): Particle {
    val colors = listOf(logoBlue, logoGold)
    return Particle(
        baseAngle = Random.nextFloat() * 360f,
        rotationSpeed = (Random.nextFloat() * 0.2f + 0.05f) * if (Random.nextBoolean()) 1f else -1f,
        distanceFactor = Random.nextFloat() * 0.6f + 0.4f,
        size = Random.nextFloat() * 4f + 2f,
        alpha = Random.nextFloat() * 0.4f + 0.6f,
        color = colors[Random.nextInt(colors.size)]
    )
}