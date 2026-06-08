package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun JutsuOverlayFilter(
    jutsufilter: String,
    modifier: Modifier = Modifier,
    scaleAmount: Float = 1.0f
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (jutsufilter) {
            "Sharingan" -> SharinganOverlay(modifier = Modifier.fillMaxSize(), scaleAmount)
            "Rasengan" -> RasenganOverlay(modifier = Modifier.fillMaxSize())
            "Chidori" -> ChidoriOverlay(modifier = Modifier.fillMaxSize())
            "Byakugan" -> ByakuganOverlay(modifier = Modifier.fillMaxSize())
            "Katon" -> KatonOverlay(modifier = Modifier.fillMaxSize())
            "Mokuton" -> MokutonOverlay(modifier = Modifier.fillMaxSize())
            "KageBunshin" -> {} // Handled at grid level in layout
            else -> {} // "None"
        }
    }
}

@Composable
fun SharinganOverlay(modifier: Modifier = Modifier, scaleAmount: Float = 1.0f) {
    val infiniteTransition = rememberInfiniteTransition(label = "sharingan")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension / 4f) * scaleAmount
        
        // Draw deep red glowing iris
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SharinganRed, Color(0xFF6A0000)),
                center = center,
                radius = radius * 1.2f
            ),
            radius = radius,
            center = center,
            alpha = 0.8f
        )
        
        // Draw black ring outer border
        drawCircle(
            color = Color.Black,
            radius = radius,
            center = center,
            style = Stroke(width = 8f)
        )

        // Draw center pupil black circle
        drawCircle(
            color = Color.Black,
            radius = radius * 0.18f,
            center = center
        )

        // Draw inner tomoe sync line ring
        drawCircle(
            color = Color.Black.copy(alpha = 0.4f),
            radius = radius * 0.62f,
            center = center,
            style = Stroke(width = 2f)
        )

        // Rotate and draw 3 Tomoes (comma shaped)
        rotate(angle, center) {
            for (i in 0 until 3) {
                val tomoeAngle = (i * 120.0) * Math.PI / 180.0
                val tomoeRadius = radius * 0.62f
                val tomoeCenter = Offset(
                    (center.x + tomoeRadius * cos(tomoeAngle)).toFloat(),
                    (center.y + tomoeRadius * sin(tomoeAngle)).toFloat()
                )
                
                // Base dot of the Tomoe comma
                drawCircle(
                    color = Color.Black,
                    radius = radius * 0.12f,
                    center = tomoeCenter
                )
                
                // Comma sweeping tail (draw with a small curved vector line or oval extension)
                rotate((i * 120f) - 30f, tomoeCenter) {
                    val tailPath = Path().apply {
                        moveTo(tomoeCenter.x - (radius * 0.12f), tomoeCenter.y)
                        quadraticTo(
                            tomoeCenter.x - (radius * 0.2f), tomoeCenter.y - (radius * 0.15f),
                            tomoeCenter.x + (radius * 0.05f), tomoeCenter.y - (radius * 0.28f)
                        )
                        quadraticTo(
                            tomoeCenter.x + (radius * 0.15f), tomoeCenter.y - (radius * 0.15f),
                            tomoeCenter.x + (radius * 0.12f), tomoeCenter.y
                        )
                    }
                    drawPath(path = tailPath, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun RasenganOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "rasengan")
    val angle1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)), label = "ang1"
    )
    val angle2 by infiniteTransition.animateFloat(
        initialValue = 360f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "ang2"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = (size.minDimension / 3.4f) * pulseScale

        // Background chakra aura glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ChakraBlue.copy(alpha = 0.8f),
                    Color(0xFF80D8FF).copy(alpha = 0.4f),
                    Color.Transparent
                ),
                center = center,
                radius = baseRadius * 1.5f
            ),
            radius = baseRadius * 1.5f,
            center = center
        )

        // Swirling internal storm elements 1 (Clockwise)
        rotate(angle1, center) {
            for (i in 0 until 6) {
                val arcLengthX = baseRadius * (0.6f + (i * 0.1f))
                val arcLengthY = baseRadius * (0.4f + (i * 0.05f))
                
                drawOval(
                    color = Color.White.copy(alpha = 0.7f),
                    topLeft = Offset(center.x - arcLengthX, center.y - arcLengthY),
                    size = Size(arcLengthX * 2f, arcLengthY * 2f),
                    style = Stroke(width = 4f)
                )
            }
        }

        // Swirling internal storm elements 2 (Counter-Clockwise)
        rotate(angle2, center) {
            for (i in 0 until 4) {
                val circleRadius = baseRadius * (0.3f + i * 0.15f)
                drawCircle(
                    color = Color(0xFFE0F7FA).copy(alpha = 0.5f),
                    radius = circleRadius,
                    center = center,
                    style = Stroke(width = 3f)
                )
            }
            
            // Draw custom chakra turbulence spikes
            val path = Path().apply {
                moveTo(center.x, center.y - baseRadius)
                quadraticTo(
                    center.x + baseRadius * 0.4f, center.y - baseRadius * 0.4f,
                    center.x + baseRadius, center.y
                )
                quadraticTo(
                    center.x + baseRadius * 0.4f, center.y + baseRadius * 0.4f,
                    center.x, center.y + baseRadius
                )
                quadraticTo(
                    center.x - baseRadius * 0.4f, center.y + baseRadius * 0.4f,
                    center.x - baseRadius, center.y
                )
                quadraticTo(
                    center.x - baseRadius * 0.4f, center.y - baseRadius * 0.4f,
                    center.x, center.y - baseRadius
                )
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.6f), style = Stroke(width = 5f))
        }
        
        // Shiny central sphere core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, ChakraBlue, Color.Transparent),
                center = center,
                radius = baseRadius * 0.4f
            ),
            radius = baseRadius * 0.4f,
            center = center
        )
    }
}

@Composable
fun ChidoriOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "chidori")
    // Trigger recomposition on lightning tick frequency
    val animTick by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(100, easing = LinearEasing)), label = "tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val crackleRadius = size.minDimension / 2.5f

        // Center electric energy ball
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFB3E5FC), ChakraBlue.copy(alpha = 0.6f), Color.Transparent),
                center = center,
                radius = crackleRadius * 0.6f
            ),
            radius = crackleRadius * 0.6f,
            center = center
        )

        // Seed a constant random generator with tick key so it generates static lines per tick
        val rand = Random(animTick.toInt() + 42)
        
        // Draw 12 crackling electric lightning arcs pointing outward from the core
        for (i in 0 until 14) {
            val angleDeg = (i * (360f / 14f)) + rand.nextFloat() * 20f
            val angleRad = angleDeg * Math.PI / 180.0
            
            var currentPos = center
            val totalDistance = crackleRadius * (0.5f + rand.nextFloat() * 0.7f)
            val segmentsCount = 5
            val segmentLength = totalDistance / segmentsCount
            
            val path = Path().apply {
                moveTo(currentPos.x, currentPos.y)
                for (j in 1..segmentsCount) {
                    val baseTargetX = center.x + (j * segmentLength * cos(angleRad)).toFloat()
                    val baseTargetY = center.y + (j * segmentLength * sin(angleRad)).toFloat()
                    
                    // Add random lightning jitter perpendicular to direction
                    val perpAngle = angleRad + Math.PI / 2.0
                    val jitter = (rand.nextFloat() - 0.5f) * 45f
                    
                    val targetX = baseTargetX + (jitter * cos(perpAngle)).toFloat()
                    val targetY = baseTargetY + (jitter * sin(perpAngle)).toFloat()
                    
                    lineTo(targetX, targetY)
                    currentPos = Offset(targetX, targetY)
                }
            }
            
            // Draw electric blue shadow spark
            drawPath(
                path = path,
                color = ChakraBlue,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            // Draw super bright white inner spark core
            drawPath(
                path = path,
                color = Color.White,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun ByakuganOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        // Overlay full-screen light blue/gray color filter to simulate telescopic focus
        drawRect(
            color = Color(0xFFAEC4D0).copy(alpha = 0.35f),
            size = size
        )

        // Draw vignette outline frame
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0xFF607D8B).copy(alpha = 0.6f)),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.maxDimension * 0.8f
            ),
            size = size
        )

        // Draw white veins (Venulas de Chakra) branching from the edges to express Byakugan Activation
        val rand = Random(2026)
        val sideCount = 4
        
        // Add left side branching veins
        for (i in 0 until 5) {
            val startY = size.height * (0.15f + i * 0.18f)
            var current = Offset(0f, startY)
            val path = Path().apply {
                moveTo(current.x, current.y)
                var currentX = 0f
                while (currentX < size.width * 0.35f) {
                    val stepX = 20f + rand.nextFloat() * 30f
                    val stepY = (rand.nextFloat() - 0.5f) * 40f
                    currentX += stepX
                    lineTo(currentX, current.y + stepY)
                    current = Offset(currentX, current.y + stepY)
                }
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }

        // Add right side branching veins
        for (i in 0 until 5) {
            val startY = size.height * (0.15f + i * 0.18f)
            var current = Offset(size.width, startY)
            val path = Path().apply {
                moveTo(current.x, current.y)
                var currentX = size.width
                while (currentX > size.width * 0.65f) {
                    val stepX = 20f + rand.nextFloat() * 30f
                    val stepY = (rand.nextFloat() - 0.5f) * 40f
                    currentX -= stepX
                    lineTo(currentX, current.y + stepY)
                    current = Offset(currentX, current.y + stepY)
                }
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun KatonOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "katon")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 200f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "wave"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Reddish fiery color tint
        drawRect(
            color = Color(0xFFFF3D00).copy(alpha = 0.15f),
            size = size
        )

        // Draw blazing base flames vignette at the bottom
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, size.height * 0.8f)
            
            // Draw stylized fiery spikes
            val segments = 8
            val segWidth = size.width / segments
            for (i in 0..segments) {
                val targetX = i * segWidth
                // Modulate height using waveOffset
                val jitter = sin((i * 1.5 + waveOffset / 15f).toFloat()) * 30f
                val targetY = size.height * 0.85f + jitter
                
                if (i % 2 == 0) {
                    quadraticTo(
                        targetX - segWidth / 2f, size.height * 0.72f + jitter,
                        targetX, targetY
                    )
                } else {
                    quadraticTo(
                        targetX - segWidth / 2f, size.height * 0.78f + jitter,
                        targetX, targetY
                    )
                }
            }
            lineTo(size.width, size.height)
            close()
        }

        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFFFF9100).copy(alpha = 0.5f), Color(0xFFFF3D00).copy(alpha = 0.8f)),
                startY = size.height * 0.7f,
                endY = size.height
            )
        )

        // Draw fire particles flying up
        val rand = Random(4014)
        for (i in 0 until 18) {
            val baseStartX = size.width * (0.05f + i * 0.05f)
            val verticalJitter = (rand.nextFloat() * 150f)
            val sizeParticle = (4f + rand.nextFloat() * 8f).dp
            
            val animOffset = (waveOffset * (0.8f + rand.nextFloat() * 1.2f)) % (size.height * 0.4f)
            val finalX = baseStartX + sin((waveOffset / 10f + i).toFloat()) * 15f
            val finalY = size.height * 0.95f - verticalJitter - animOffset
            
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEA00), Color(0xFFFF3D00), Color.Transparent),
                    center = Offset(finalX, finalY),
                    radius = sizeParticle.toPx()
                ),
                radius = sizeParticle.toPx(),
                center = Offset(finalX, finalY)
            )
        }
    }
}

@Composable
fun MokutonOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 14f
        val borderOffset = strokeWidth / 2f
        
        // Draw complete decorative wood border around the photo/video scroll
        drawRect(
            color = Color(0xFF5D4037), // Mahogany woody color
            style = Stroke(width = strokeWidth),
            topLeft = Offset(borderOffset, borderOffset),
            size = Size(size.width - strokeWidth, size.height - strokeWidth)
        )

        // Draw inner leaf-green dynamic line
        drawRect(
            color = Color(0xFF4CAF50),
            style = Stroke(width = 4f),
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(size.width - strokeWidth * 2f, size.height - strokeWidth * 2f)
        )

        // Draw corner wooden swirls (scroll seals)
        val cornerSize = size.minDimension * 0.08f
        
        // Top Left corner
        drawArc(
            color = Color(0xFF8D6E63),
            startAngle = 0f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(cornerSize, cornerSize),
            style = Stroke(width = 6f)
        )
        // Top Right corner
        drawArc(
            color = Color(0xFF8D6E63),
            startAngle = 270f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(size.width - strokeWidth - cornerSize, strokeWidth),
            size = Size(cornerSize, cornerSize),
            style = Stroke(width = 6f)
        )
        // Bottom Left corner
        drawArc(
            color = Color(0xFF8D6E63),
            startAngle = 90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(strokeWidth, size.height - strokeWidth - cornerSize),
            size = Size(cornerSize, cornerSize),
            style = Stroke(width = 6f)
        )
        // Bottom Right corner
        drawArc(
            color = Color(0xFF8D6E63),
            startAngle = 180f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(size.width - strokeWidth - cornerSize, size.height - strokeWidth - cornerSize),
            size = Size(cornerSize, cornerSize),
            style = Stroke(width = 6f)
        )
    }
}

@Composable
fun NinjaHandSealSequence(
    modifier: Modifier = Modifier,
    activeSeals: List<String>,
    onSealClick: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val sealItems = listOf("Carnero", "Tigre", "Dragón", "Liebre", "Pájaro", "Serpiente")
        for (seal in sealItems) {
            val isSelected = activeSeals.contains(seal)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) NarutoOrange else CharcoalBlue
                    )
                    .border(
                        2.dp,
                        if (isSelected) Color.White else Color(0xFF8D6E63),
                        CircleShape
                    )
                    .background(
                        if (isSelected) SharinganRed.copy(alpha = 0.2f) else Color.Transparent
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    .clip(CircleShape)
                    .wrapContentSize(Alignment.Center)
                    .size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.IconButton(
                    onClick = { onSealClick(seal) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = seal.substring(0, 3).uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        }
    }
}
