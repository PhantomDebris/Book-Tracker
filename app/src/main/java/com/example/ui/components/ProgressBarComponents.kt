package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ReadingStatus

/**
 * Standard Animated Progress Bar for Books.
 */
@Composable
fun BookProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    gradientColors: List<Color>? = null
) {
    val targetProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "book_progress_anim"
    )

    val activeProgressColor by animateColorAsState(
        targetValue = if (targetProgress >= 1f) Color(0xFF4CAF50) else progressColor,
        animationSpec = tween(400),
        label = "progress_color_anim"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
    ) {
        if (gradientColors != null && gradientColors.size >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(Brush.horizontalGradient(gradientColors))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(activeProgressColor)
            )
        }
    }
}

/**
 * Interactive Animated Progress Bar with interactive scrub & tap support,
 * milestone notches, live percentage tooltips, and completion visual feedback.
 */
@Composable
fun InteractiveBookProgressBar(
    currentPage: Int,
    totalPages: Int,
    status: ReadingStatus,
    onProgressChanged: (newPage: Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    showMilestones: Boolean = true,
    showPageLabels: Boolean = true
) {
    val total = if (totalPages > 0) totalPages else 1
    val currentProgress = (currentPage.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = currentProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "interactive_progress_anim"
    )

    val progressColor by animateColorAsState(
        targetValue = when (status) {
            ReadingStatus.COMPLETED -> Color(0xFF4CAF50)
            ReadingStatus.READING -> MaterialTheme.colorScheme.primary
            ReadingStatus.WANT_TO_READ -> MaterialTheme.colorScheme.secondary
            ReadingStatus.DID_NOT_FINISH -> MaterialTheme.colorScheme.error
        },
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "interactive_color_anim"
    )

    val progressGradient = when (status) {
        ReadingStatus.COMPLETED -> listOf(Color(0xFF66BB6A), Color(0xFF2E7D32), Color(0xFF81C784))
        ReadingStatus.READING -> listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
        )
        ReadingStatus.WANT_TO_READ -> listOf(
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.secondary
        )
        ReadingStatus.DID_NOT_FINISH -> listOf(
            MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
            MaterialTheme.colorScheme.error
        )
    }

    var barWidthPx by remember { mutableFloatStateOf(1f) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showPageLabels) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "p. $currentPage of $totalPages",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (status == ReadingStatus.COMPLETED) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = progressColor.copy(alpha = 0.15f),
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = progressColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // The interactive bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height + 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // Track & progress canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(total) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / barWidthPx).coerceIn(0f, 1f)
                            val newPage = (fraction * total).toInt()
                            onProgressChanged(newPage)
                        }
                    }
                    .pointerInput(total) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                            val newPage = (fraction * total).toInt()
                            onProgressChanged(newPage)
                        }
                    }
                    .testTag("interactive_progress_bar_canvas")
            ) {
                val trackRadius = CornerRadius(height.toPx() / 2, height.toPx() / 2)
                val barW = size.width
                val barH = size.height

                // Draw background track
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.08f),
                    size = Size(barW, barH),
                    cornerRadius = trackRadius
                )

                // Draw animated filled progress
                val filledWidth = (barW * animatedProgress).coerceIn(0f, barW)
                if (filledWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = progressGradient,
                            startX = 0f,
                            endX = barW
                        ),
                        size = Size(filledWidth, barH),
                        cornerRadius = trackRadius
                    )
                }

                // Draw milestone notch marks (25%, 50%, 75%)
                if (showMilestones) {
                    val milestones = listOf(0.25f, 0.5f, 0.75f)
                    milestones.forEach { m ->
                        val markX = barW * m
                        val isPassed = animatedProgress >= m
                        drawCircle(
                            color = if (isPassed) Color.White.copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.35f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(markX, barH / 2)
                        )
                    }
                }
            }

            // Draggable Thumb Indicator
            val thumbOffset = ((barWidthPx * animatedProgress) - 10.dp.value).coerceAtLeast(0f)
            Box(
                modifier = Modifier
                    .padding(start = (animatedProgress * 100).dp.coerceIn(0.dp, 300.dp))
                    .size(height + 6.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .pointerInput(total) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                            val newPage = (fraction * total).toInt()
                            onProgressChanged(newPage)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(height - 2.dp)
                        .clip(CircleShape)
                        .background(progressColor)
                )
            }
        }
    }
}

/**
 * Circular Goal Progress with smooth animated arcs.
 */
@Composable
fun CircularGoalProgress(
    progress: Float,
    completed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    strokeWidth: Dp = 10.dp,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "circular_goal_anim"
    )

    val activeColor by animateColorAsState(
        targetValue = if (progress >= 1f) Color(0xFF4CAF50) else progressColor,
        animationSpec = tween(400),
        label = "circular_color_anim"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            // Track
            drawCircle(
                color = trackColor,
                style = stroke
            )
            // Progress Arc
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = stroke
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$completed / $target",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
