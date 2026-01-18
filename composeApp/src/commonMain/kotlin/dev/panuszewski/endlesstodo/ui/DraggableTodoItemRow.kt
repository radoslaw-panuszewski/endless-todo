package dev.panuszewski.endlesstodo.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * A TodoItemRow wrapper that supports long-press drag-to-reorder for incomplete items.
 * Completed items cannot be dragged.
 *
 * Features:
 * - Long-press to start dragging (incomplete items only)
 * - Lift effect animation when dragging
 * - Reports drag offset for reorder calculation
 */
@Composable
fun DraggableTodoItemRow(
    item: TodoItemUiModel,
    onToggleComplete: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: (totalDragOffset: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    
    // Lift effect animations
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isDragging) 4.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "elevation"
    )
    
    // Only allow dragging incomplete items
    val canDrag = !item.isCompleted
    
    val dragModifier = if (canDrag) {
        Modifier.pointerInput(item.index) {
            detectDragGesturesAfterLongPress(
                onDragStart = {
                    isDragging = true
                    dragOffsetY = 0f
                    onDragStart()
                },
                onDrag = { change, dragAmount ->
                    if (isDragging) {
                        change.consume()
                        dragOffsetY += dragAmount.y
                        onDrag(dragOffsetY)
                    }
                },
                onDragEnd = {
                    if (isDragging) {
                        val finalOffset = dragOffsetY
                        isDragging = false
                        dragOffsetY = 0f
                        onDragEnd(finalOffset)
                    }
                },
                onDragCancel = {
                    if (isDragging) {
                        isDragging = false
                        dragOffsetY = 0f
                        onDragEnd(0f)
                    }
                }
            )
        }
    } else {
        Modifier
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
            .then(dragModifier)
    ) {
        Surface(
            tonalElevation = elevation,
            shadowElevation = elevation,
            shape = RoundedCornerShape(4.dp),
            color = if (isDragging) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surface
            },
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = if (isDragging) dragOffsetY else 0f
                }
        ) {
            TodoItemRow(
                item = item,
                onToggleComplete = onToggleComplete
            )
        }
    }
}
