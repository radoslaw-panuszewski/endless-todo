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
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionType

/**
 * A section header that supports long-press drag-and-drop for CUSTOM sections.
 * DATE_BASED sections trigger haptic feedback and show a toast message when drag is attempted.
 *
 * Features:
 * - Long-press to start dragging (CUSTOM sections only)
 * - Lift effect animation (scale 1.02, elevation 8dp) when dragging
 * - Smooth Y-axis translation during drag
 * - Reports drag offset for drop position calculation
 */
@Composable
fun DraggableSectionHeader(
    sectionId: TodoSectionId,
    displayName: String,
    sectionType: TodoSectionType,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    canAddDayAfter: Boolean = false,
    onAddDayAfter: () -> Unit = {},
    canRename: Boolean = false,
    isEditing: Boolean = false,
    onStartEditing: () -> Unit = {},
    onConfirmRename: (String) -> Unit = {},
    onCancelEdit: () -> Unit = {},
    canDelete: Boolean = false,
    onRequestDelete: () -> Unit = {},
    onDragStart: (TodoSectionId) -> Unit = {},
    onDrag: (Float) -> Unit = {},
    onDragEnd: (totalDragOffset: Float) -> Unit = {},
    onDateBasedDragAttempt: () -> Unit = {},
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
        targetValue = if (isDragging) 8.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "elevation"
    )
    
    val dragModifier = if (!isEditing) {
        Modifier.pointerInput(sectionId, sectionType) {
            detectDragGesturesAfterLongPress(
                onDragStart = {
                    if (sectionType == TodoSectionType.CUSTOM) {
                        isDragging = true
                        dragOffsetY = 0f
                        onDragStart(sectionId)
                    } else {
                        // DATE_BASED sections can't be dragged - trigger haptic + toast
                        onDateBasedDragAttempt()
                    }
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
            shape = RoundedCornerShape(8.dp),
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
            TodoSectionHeader(
                displayName = displayName,
                isExpanded = isExpanded,
                onToggleExpand = onToggleExpand,
                canAddDayAfter = canAddDayAfter,
                onAddDayAfter = onAddDayAfter,
                canRename = canRename,
                isEditing = isEditing,
                onStartEditing = onStartEditing,
                onConfirmRename = onConfirmRename,
                onCancelEdit = onCancelEdit,
                canDelete = canDelete,
                onRequestDelete = onRequestDelete
            )
        }
    }
}
