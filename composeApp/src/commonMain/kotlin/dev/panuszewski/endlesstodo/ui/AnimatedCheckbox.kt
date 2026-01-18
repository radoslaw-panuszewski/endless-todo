package dev.panuszewski.endlesstodo.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "checkProgress"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .size(24.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCheckedChange
            )
    ) {
        val boxSize = size.minDimension
        val strokeWidth = boxSize * 0.1f
        val cornerRadius = boxSize * 0.15f

        drawRoundedBox(
            color = if (checked) primaryColor else outlineColor,
            filled = checked,
            strokeWidth = strokeWidth,
            cornerRadius = cornerRadius
        )

        if (checkProgress > 0f) {
            drawCheckmark(
                color = Color.White,
                progress = checkProgress,
                strokeWidth = strokeWidth
            )
        }
    }
}

private fun DrawScope.drawRoundedBox(
    color: Color,
    filled: Boolean,
    strokeWidth: Float,
    cornerRadius: Float
) {
    val padding = strokeWidth / 2
    if (filled) {
        drawRoundRect(
            color = color,
            topLeft = Offset(padding, padding),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
    } else {
        drawRoundRect(
            color = color,
            topLeft = Offset(padding, padding),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawCheckmark(
    color: Color,
    progress: Float,
    strokeWidth: Float
) {
    val path = Path()

    val startX = size.width * 0.22f
    val startY = size.height * 0.5f

    val midX = size.width * 0.42f
    val midY = size.height * 0.7f

    val endX = size.width * 0.78f
    val endY = size.height * 0.32f

    val firstLegLength = kotlin.math.sqrt(
        (midX - startX) * (midX - startX) + (midY - startY) * (midY - startY)
    )
    val secondLegLength = kotlin.math.sqrt(
        (endX - midX) * (endX - midX) + (endY - midY) * (endY - midY)
    )
    val totalLength = firstLegLength + secondLegLength

    val firstLegRatio = firstLegLength / totalLength

    path.moveTo(startX, startY)

    if (progress <= firstLegRatio) {
        val legProgress = progress / firstLegRatio
        val currentX = startX + (midX - startX) * legProgress
        val currentY = startY + (midY - startY) * legProgress
        path.lineTo(currentX, currentY)
    } else {
        path.lineTo(midX, midY)
        val secondLegProgress = (progress - firstLegRatio) / (1f - firstLegRatio)
        val currentX = midX + (endX - midX) * secondLegProgress
        val currentY = midY + (endY - midY) * secondLegProgress
        path.lineTo(currentX, currentY)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
    )
}
