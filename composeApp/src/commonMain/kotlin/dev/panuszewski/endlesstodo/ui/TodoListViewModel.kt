package dev.panuszewski.endlesstodo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.panuszewski.endlesstodo.application.AddItemToSectionUseCase
import dev.panuszewski.endlesstodo.application.CompleteItemUseCase
import dev.panuszewski.endlesstodo.application.CreateCustomSectionUseCase
import dev.panuszewski.endlesstodo.application.CreateSectionUseCase
import dev.panuszewski.endlesstodo.application.DaySuggestion
import dev.panuszewski.endlesstodo.application.DaySuggestionService
import dev.panuszewski.endlesstodo.application.DeleteItemUseCase
import dev.panuszewski.endlesstodo.application.DeleteSectionUseCase
import dev.panuszewski.endlesstodo.application.GetAllSectionsUseCase
import dev.panuszewski.endlesstodo.application.MoveSectionUseCase
import dev.panuszewski.endlesstodo.application.MoveItemBetweenSectionsUseCase
import dev.panuszewski.endlesstodo.application.RenameSectionUseCase
import dev.panuszewski.endlesstodo.application.ReorderItemWithinSectionUseCase
import dev.panuszewski.endlesstodo.application.SectionWithDisplayName
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class TodoListUiState(
    val sections: List<TodoSectionUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val expandedInputSectionId: TodoSectionId? = null,
    val expandedSuggestionSectionId: TodoSectionId? = null,
    val suggestions: Map<TodoSectionId, List<DaySuggestion>> = emptyMap(),
    val pendingCustomSectionAfterSectionId: TodoSectionId? = null,
    val editingSectionId: TodoSectionId? = null,
    val sectionToDelete: TodoSectionUiModel? = null,
    val draggingSectionId: TodoSectionId? = null,
    val toastMessage: String? = null
)

class TodoListViewModel(
    private val getAllSectionsUseCase: GetAllSectionsUseCase,
    private val addItemToSectionUseCase: AddItemToSectionUseCase,
    private val completeItemUseCase: CompleteItemUseCase,
    private val createSectionUseCase: CreateSectionUseCase,
    private val createCustomSectionUseCase: CreateCustomSectionUseCase,
    private val renameSectionUseCase: RenameSectionUseCase,
    private val deleteSectionUseCase: DeleteSectionUseCase,
    private val deleteItemUseCase: DeleteItemUseCase,
    private val moveSectionUseCase: MoveSectionUseCase,
    private val reorderItemUseCase: ReorderItemWithinSectionUseCase,
    private val moveItemBetweenSectionsUseCase: MoveItemBetweenSectionsUseCase,
    private val sectionRepository: TodoSectionRepository,
    private val daySuggestionService: DaySuggestionService = DaySuggestionService(),
    private val clock: Clock = Clock.System
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoListUiState())
    val uiState: StateFlow<TodoListUiState> = _uiState.asStateFlow()
    
    private var observeJob: Job? = null
    private var midnightJob: Job? = null
    private var lastKnownDate: LocalDate? = null

    init {
        observeSections()
        ensureTodaySectionExists()
        scheduleMidnightRefresh()
    }

    /**
     * Called when the app resumes from background to refresh date labels.
     * This ensures "Today" is always accurate even if the date changed while backgrounded.
     */
    fun refreshDateLabels() {
        val currentDate = clock.todayIn(TimeZone.currentSystemDefault())
        val dateChanged = lastKnownDate != null && lastKnownDate != currentDate
        lastKnownDate = currentDate
        
        if (dateChanged) {
            // Date has changed, ensure "Today" section exists for new date
            ensureTodaySectionExists()
        }
        
        // Cancel and restart observation to get fresh date computations
        observeJob?.cancel()
        observeSections()
        
        // Reschedule midnight refresh in case we missed it
        scheduleMidnightRefresh()
    }

    fun onToggleInputExpand(sectionId: TodoSectionId) {
        _uiState.update { currentState ->
            val newExpandedId = if (currentState.expandedInputSectionId == sectionId) {
                null
            } else {
                sectionId
            }
            currentState.copy(expandedInputSectionId = newExpandedId)
        }
    }

    fun onAddTask(sectionId: TodoSectionId, title: String) {
        viewModelScope.launch {
            addItemToSectionUseCase.execute(sectionId, title)
        }
    }

    fun onCancelInput() {
        _uiState.update { currentState ->
            currentState.copy(expandedInputSectionId = null)
        }
    }

    fun onToggleComplete(sectionId: TodoSectionId, itemIndex: Int) {
        viewModelScope.launch {
            val section = sectionRepository.getById(sectionId) ?: return@launch
            val item = section.items.getOrNull(itemIndex) ?: return@launch
            completeItemUseCase.execute(sectionId, itemIndex, !item.isCompleted)
        }
    }
    
    fun onDeleteItem(sectionId: TodoSectionId, itemIndex: Int) {
        viewModelScope.launch {
            deleteItemUseCase.execute(sectionId, itemIndex)
        }
    }
    
    fun onReorderItem(sectionId: TodoSectionId, fromIndex: Int, dragOffset: Float) {
        // Calculate target index based on drag offset
        // Approximate row height is ~56dp
        val estimatedRowHeight = 56f
        val positionsToMove = (dragOffset / estimatedRowHeight).toInt()
        
        if (positionsToMove == 0) return
        
        val section = _uiState.value.sections.find { it.id == sectionId } ?: return
        val toIndex = (fromIndex + positionsToMove).coerceIn(0, section.items.size - 1)
        
        if (toIndex != fromIndex) {
            viewModelScope.launch {
                reorderItemUseCase.execute(sectionId, fromIndex, toIndex)
            }
        }
    }

    fun onToggleSuggestionExpand(sectionId: TodoSectionId) {
        _uiState.update { currentState ->
            val newExpandedId = if (currentState.expandedSuggestionSectionId == sectionId) {
                null
            } else {
                sectionId
            }
            currentState.copy(
                expandedSuggestionSectionId = newExpandedId,
                expandedInputSectionId = null // Close input when opening suggestions
            )
        }
    }

    fun onSuggestionSelected(anchorSectionId: TodoSectionId, suggestion: DaySuggestion) {
        viewModelScope.launch {
            when (suggestion) {
                is DaySuggestion.DateBased -> {
                    createSectionUseCase.execute(suggestion.dateRange)
                    // Collapse the suggestion picker after selection
                    _uiState.update { it.copy(expandedSuggestionSectionId = null) }
                }
                is DaySuggestion.Custom -> {
                    // Start custom section creation flow
                    _uiState.update { 
                        it.copy(
                            expandedSuggestionSectionId = null,
                            pendingCustomSectionAfterSectionId = anchorSectionId
                        )
                    }
                }
            }
        }
    }
    
    fun onCustomSectionNameConfirmed(name: String) {
        val anchorSectionId = _uiState.value.pendingCustomSectionAfterSectionId ?: return
        viewModelScope.launch {
            createCustomSectionUseCase.execute(name, anchorSectionId)
            _uiState.update { it.copy(pendingCustomSectionAfterSectionId = null) }
        }
    }
    
    fun onCustomSectionDiscarded() {
        _uiState.update { it.copy(pendingCustomSectionAfterSectionId = null) }
    }
    
    fun onStartEditingSectionName(sectionId: TodoSectionId) {
        // Only allow editing CUSTOM sections - check is done in UI
        _uiState.update { 
            it.copy(
                editingSectionId = sectionId,
                expandedInputSectionId = null,
                expandedSuggestionSectionId = null
            )
        }
    }
    
    fun onSectionNameConfirmed(sectionId: TodoSectionId, newName: String) {
        viewModelScope.launch {
            renameSectionUseCase.execute(sectionId, newName)
            _uiState.update { it.copy(editingSectionId = null) }
        }
    }
    
    fun onSectionNameEditCancelled() {
        _uiState.update { it.copy(editingSectionId = null) }
    }
    
    fun onRequestDeleteSection(sectionId: TodoSectionId) {
        // Find the section in current UI state
        val section = _uiState.value.sections.find { it.id == sectionId }
        if (section != null && section.canDelete) {
            _uiState.update { it.copy(sectionToDelete = section) }
        }
    }
    
    fun onConfirmDeleteSection() {
        val section = _uiState.value.sectionToDelete ?: return
        viewModelScope.launch {
            deleteSectionUseCase.execute(section.id)
            _uiState.update { it.copy(sectionToDelete = null) }
        }
    }
    
    fun onCancelDeleteSection() {
        _uiState.update { it.copy(sectionToDelete = null) }
    }
    
    fun onSectionDragStart(sectionId: TodoSectionId) {
        _uiState.update { 
            it.copy(
                draggingSectionId = sectionId,
                // Close any expanded elements during drag
                expandedInputSectionId = null,
                expandedSuggestionSectionId = null,
                editingSectionId = null
            )
        }
    }
    
    fun onSectionDragEnd(sectionId: TodoSectionId, dragOffset: Float) {
        // Calculate drop position based on drag offset and section positions
        val currentSections = _uiState.value.sections
        val draggingIndex = currentSections.indexOfFirst { it.id == sectionId }
        
        if (draggingIndex == -1) {
            _uiState.update { it.copy(draggingSectionId = null) }
            return
        }
        
        // Estimate row height (approx 60dp per section header)
        val estimatedRowHeight = 60f
        val positionsToMove = (dragOffset / estimatedRowHeight).toInt()
        
        if (positionsToMove != 0) {
            val targetIndex = (draggingIndex + positionsToMove).coerceIn(0, currentSections.size - 1)
            
            if (targetIndex != draggingIndex) {
                // Find the new anchor (the section before the target position)
                val newAnchor = if (targetIndex > 0) {
                    currentSections[targetIndex - 1]
                } else {
                    // Moving to the very first position - anchor is the first DATE_BASED section
                    currentSections.firstOrNull { it.type == TodoSectionType.DATE_BASED }
                }
                
                if (newAnchor != null && newAnchor.id != sectionId) {
                    viewModelScope.launch {
                        moveSectionUseCase.execute(sectionId, newAnchor.id)
                    }
                }
            }
        }
        
        _uiState.update { it.copy(draggingSectionId = null) }
    }
    
    fun onDateBasedDragAttempt() {
        _uiState.update { 
            it.copy(toastMessage = "Date sections can't be moved")
        }
    }
    
    fun onDismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun onScrollStarted() {
        // Collapse any expanded suggestion pickers when scrolling starts
        _uiState.update { currentState ->
            if (currentState.expandedSuggestionSectionId != null) {
                currentState.copy(expandedSuggestionSectionId = null)
            } else {
                currentState
            }
        }
    }

    private fun observeSections() {
        observeJob = viewModelScope.launch {
            getAllSectionsUseCase.execute().collect { sectionsWithNames ->
                val orderedSections = sectionsWithNames.toOrderedList()
                val uiModels = orderedSections.map { sectionWithName ->
                    sectionWithName.toUiModel()
                }
                
                // Compute suggestions for each DATE_BASED section
                val today = clock.todayIn(TimeZone.currentSystemDefault())
                val allSections = orderedSections.map { it.section }
                val suggestions = computeSuggestionsForSections(orderedSections, allSections, today)
                
                _uiState.update { currentState ->
                    currentState.copy(
                        sections = uiModels,
                        isLoading = false,
                        suggestions = suggestions
                    )
                }
            }
        }
    }
    
    private fun computeSuggestionsForSections(
        orderedSections: List<SectionWithDisplayName>,
        allSections: List<TodoSection>,
        today: LocalDate
    ): Map<TodoSectionId, List<DaySuggestion>> {
        val suggestions = mutableMapOf<TodoSectionId, List<DaySuggestion>>()
        
        val dateBasedSections = orderedSections
            .filter { it.section.type == TodoSectionType.DATE_BASED }
        
        dateBasedSections.forEachIndexed { index, sectionWithName ->
            val nextSection = dateBasedSections.getOrNull(index + 1)?.section
            val sectionSuggestions = daySuggestionService.getSuggestions(
                anchorSection = sectionWithName.section,
                existingSections = allSections,
                today = today,
                nextSection = nextSection
            )
            suggestions[sectionWithName.section.id] = sectionSuggestions
        }
        
        return suggestions
    }

    private fun ensureTodaySectionExists() {
        viewModelScope.launch {
            val sections = sectionRepository.getAll()
            val today = clock.todayIn(TimeZone.currentSystemDefault())
            val todaySection = sections.find { section ->
                section.type == TodoSectionType.DATE_BASED &&
                    section.dateRange?.contains(today) == true
            }

            if (todaySection == null) {
                val newTodaySection = TodoSection.dateBased(
                    name = "Today",
                    dateRange = DateRange.singleDay(today),
                    createdAt = clock.now()
                )
                sectionRepository.save(newTodaySection)
            }
        }
    }

    private fun scheduleMidnightRefresh() {
        midnightJob?.cancel()
        midnightJob = viewModelScope.launch {
            val timeZone = TimeZone.currentSystemDefault()
            val now = clock.now()
            val today = now.toLocalDateTime(timeZone).date
            
            // Calculate midnight (start of tomorrow)
            val tomorrow = today.plus(1, DateTimeUnit.DAY)
            val midnight = tomorrow.atTime(0, 0, 0)
            val midnightInstant = midnight.toInstant(timeZone)
            
            // Calculate delay until midnight (add small buffer of 100ms)
            val delayMillis = (midnightInstant - now).inWholeMilliseconds + 100
            
            if (delayMillis > 0) {
                delay(delayMillis)
                refreshDateLabels()
            }
        }
    }

    private fun SectionWithDisplayName.toUiModel(): TodoSectionUiModel {
        return TodoSectionUiModel(
            id = section.id,
            displayName = displayName,
            dateRange = section.dateRange,
            type = section.type,
            items = section.items.mapIndexed { index, item ->
                TodoItemUiModel(
                    index = index,
                    title = item.title,
                    isCompleted = item.isCompleted
                )
            },
            canAddDayAfter = section.type == TodoSectionType.DATE_BASED,
            canRename = section.type == TodoSectionType.CUSTOM,
            canDelete = section.type == TodoSectionType.CUSTOM
        )
    }

    private fun List<SectionWithDisplayName>.toOrderedList(): List<SectionWithDisplayName> {
        if (isEmpty()) return emptyList()

        val dateBasedSections = filter { it.section.type == TodoSectionType.DATE_BASED }
            .sortedBy { it.section.dateRange?.start }

        val customSections = filter { it.section.type == TodoSectionType.CUSTOM }
        val customSectionById = customSections.associateBy { it.section.id }

        val result = mutableListOf<SectionWithDisplayName>()

        for (dateBased in dateBasedSections) {
            result.add(dateBased)
            // Find custom sections that are linked after this date-based section
            // The anchor section's nextSectionId points to the custom section
            val customSectionId = dateBased.section.nextSectionId
            if (customSectionId != null) {
                val customSection = customSectionById[customSectionId]
                if (customSection != null) {
                    result.add(customSection)
                }
            }
        }
        
        // Add any custom sections that weren't linked to a date-based section
        // (edge case: custom sections without an anchor)
        val addedCustomIds = result.filter { it.section.type == TodoSectionType.CUSTOM }
            .map { it.section.id }
            .toSet()
        val orphanedCustomSections = customSections.filter { it.section.id !in addedCustomIds }
        result.addAll(orphanedCustomSections)

        return result
    }
}
