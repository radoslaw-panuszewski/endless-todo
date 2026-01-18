package dev.panuszewski.endlesstodo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import dev.panuszewski.endlesstodo.infrastructure.HapticFeedback
import dev.panuszewski.endlesstodo.infrastructure.HapticType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    viewModel: TodoListViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val hapticFeedback = remember { HapticFeedback() }

    // Refresh date labels when app returns to foreground
    LifecycleResumeEffect(Unit) {
        viewModel.refreshDateLabels()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Endless Todo") }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val listState = rememberLazyListState()
            
            // Detect scroll and collapse suggestion picker
            val isScrolling by remember {
                derivedStateOf { listState.isScrollInProgress }
            }
            LaunchedEffect(isScrolling) {
                if (isScrolling) {
                    viewModel.onScrollStarted()
                }
            }
            
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                uiState.sections.forEach { section ->
                    val isInputExpanded = uiState.expandedInputSectionId == section.id
                    val isSuggestionExpanded = uiState.expandedSuggestionSectionId == section.id
                    val suggestions = uiState.suggestions[section.id] ?: emptyList()

                    item(key = "header-${section.id.value}") {
                        DraggableSectionHeader(
                            sectionId = section.id,
                            displayName = section.displayName,
                            sectionType = section.type,
                            isExpanded = isInputExpanded,
                            onToggleExpand = { viewModel.onToggleInputExpand(section.id) },
                            canAddDayAfter = section.canAddDayAfter && suggestions.isNotEmpty(),
                            onAddDayAfter = { viewModel.onToggleSuggestionExpand(section.id) },
                            canRename = section.canRename,
                            isEditing = uiState.editingSectionId == section.id,
                            onStartEditing = { viewModel.onStartEditingSectionName(section.id) },
                            onConfirmRename = { newName -> viewModel.onSectionNameConfirmed(section.id, newName) },
                            onCancelEdit = { viewModel.onSectionNameEditCancelled() },
                            canDelete = section.canDelete,
                            onRequestDelete = { viewModel.onRequestDeleteSection(section.id) },
                            onDragStart = { sectionId ->
                                hapticFeedback.trigger(HapticType.DRAG_START)
                                viewModel.onSectionDragStart(sectionId)
                            },
                            onDrag = { /* offset tracked internally */ },
                            onDragEnd = { dragOffset ->
                                viewModel.onSectionDragEnd(section.id, dragOffset)
                            },
                            onDateBasedDragAttempt = {
                                hapticFeedback.trigger(HapticType.ERROR)
                                viewModel.onDateBasedDragAttempt()
                            }
                        )
                    }

                    item(key = "input-${section.id.value}") {
                        AnimatedVisibility(
                            visible = isInputExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            InlineTaskInput(
                                onSubmit = { title ->
                                    viewModel.onAddTask(section.id, title)
                                },
                                onCancel = { viewModel.onCancelInput() }
                            )
                        }
                    }
                    
                    // Day suggestion picker (only for DATE_BASED sections)
                    if (section.type == TodoSectionType.DATE_BASED) {
                        item(key = "suggestions-${section.id.value}") {
                            DaySuggestionPicker(
                                suggestions = suggestions,
                                isExpanded = isSuggestionExpanded,
                                onSuggestionSelected = { suggestion ->
                                    viewModel.onSuggestionSelected(section.id, suggestion)
                                }
                            )
                        }
                    }
                    
                    // Pending custom section input (shows after this section if it's the anchor)
                    if (uiState.pendingCustomSectionAfterSectionId == section.id) {
                        item(key = "custom-input-${section.id.value}") {
                            PendingCustomSectionInput(
                                onConfirm = { name -> viewModel.onCustomSectionNameConfirmed(name) },
                                onDiscard = { viewModel.onCustomSectionDiscarded() }
                            )
                        }
                    }

                    items(
                        items = section.items,
                        key = { item -> "item-${section.id.value}-${item.index}-${item.isCompleted}" }
                    ) { item ->
                        SwipeToDeleteContainer(
                            onDelete = {
                                viewModel.onDeleteItem(section.id, item.index)
                            },
                            modifier = Modifier.animateItem(
                                fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        ) {
                            DraggableTodoItemRow(
                                item = item,
                                onToggleComplete = {
                                    viewModel.onToggleComplete(section.id, item.index)
                                },
                                onDragStart = { /* haptic could be added here */ },
                                onDrag = { /* offset tracked internally */ },
                                onDragEnd = { dragOffset ->
                                    viewModel.onReorderItem(section.id, item.index, dragOffset)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Delete confirmation dialog
    uiState.sectionToDelete?.let { section ->
        DeleteConfirmationDialog(
            sectionName = section.displayName,
            taskCount = section.items.size,
            onConfirm = { viewModel.onConfirmDeleteSection() },
            onDismiss = { viewModel.onCancelDeleteSection() }
        )
    }
    
    // Toast message overlay
    ToastMessage(
        message = uiState.toastMessage,
        onDismiss = { viewModel.onDismissToast() }
    )
}
