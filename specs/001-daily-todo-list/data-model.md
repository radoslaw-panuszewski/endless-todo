# Data Model: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17  
**Updated**: 2026-01-17 - TodoSection promoted to Aggregate Root

## Domain Model Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    TodoSection                              │
│                  (Aggregate Root)                           │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ Consistency boundary for concurrent modifications      │ │
│  │                                                        │ │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │ │
│  │  │  TodoItem    │  │  TodoItem    │  │  TodoItem    │ │ │
│  │  │  (Entity)    │  │  (Entity)    │  │  (Entity)    │ │ │
│  │  └──────────────┘  └──────────────┘  └──────────────┘ │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

**Key Design Decisions**:
1. **TodoSection is the Aggregate Root** - ensures consistency when items are modified concurrently
2. **TodoSection is persisted** - supports custom sections like "In my free time", "During Christmas"
3. **TodoItems accessed only through their section** - enforces aggregate boundary
4. **Future-proofed for multi-user collaboration** - aggregate pattern prevents concurrent modification conflicts

## Domain Entities

### TodoSection (Aggregate Root)

The central domain entity representing a group of tasks. Serves as the consistency boundary.

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | `TodoSectionId` (String) | Yes | Unique identifier, auto-generated UUID |
| `name` | `String` | Yes | Display name (e.g., "Today", "In my free time") |
| `dateRange` | `DateRange?` | No | Optional date range; null for custom non-date sections |
| `type` | `TodoSectionType` | Yes | DATE_BASED or CUSTOM |
| `items` | `List<TodoItem>` | Yes | Owned TodoItems (aggregate boundary) |
| `sortOrder` | `Int` | Yes | Position in the list |
| `createdAt` | `Instant` | Yes | Timestamp of creation |

**Section Types**:
- `DATE_BASED` - Auto-generated sections like "Today", "Tomorrow", "Weekend"
- `CUSTOM` - User-created sections like "In my free time", "During Christmas"

**Validation Rules**:
- `name` must not be blank
- `dateRange` required when `type` is DATE_BASED
- `dateRange.start` must be ≤ `dateRange.endInclusive`

**Aggregate Invariants**:
- All modifications to TodoItems MUST go through the TodoSection
- TodoItems cannot exist outside a TodoSection
- Moving items between sections is a two-phase operation (remove from source, add to target)

**Behavior Methods**:
```kotlin
fun addItem(title: String): TodoSection
fun removeItem(itemId: TodoItemId): TodoSection
fun completeItem(itemId: TodoItemId): TodoSection
fun uncompleteItem(itemId: TodoItemId): TodoSection
fun moveItem(itemId: TodoItemId, toIndex: Int): TodoSection
fun renameItem(itemId: TodoItemId, newTitle: String): TodoSection
```

### TodoItem (Entity within Aggregate)

A task owned by a TodoSection. Cannot exist independently.

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | `TodoItemId` (String) | Yes | Unique identifier, auto-generated UUID |
| `title` | `String` | Yes | Task description (non-blank) |
| `isCompleted` | `Boolean` | Yes | Completion status, default `false` |
| `sortOrder` | `Int` | Yes | Position within the section |
| `createdAt` | `Instant` | Yes | Timestamp of creation |

**Note**: TodoItem no longer has `dateRange` - the schedule is determined by the owning TodoSection.

**Validation Rules**:
- `title` must not be blank

### DateRange (Value Object)

Immutable value representing a span of dates.

| Field | Type | Description |
|-------|------|-------------|
| `start` | `LocalDate` | First day (inclusive) |
| `endInclusive` | `LocalDate` | Last day (inclusive) |

**Derived Properties**:
- `isSingleDay: Boolean` - true if start equals end
- `contains(date: LocalDate): Boolean` - check if date falls within range

**Factory Methods**:
```kotlin
DateRange.singleDay(date: LocalDate): DateRange
DateRange.weekend(saturday: LocalDate): DateRange
DateRange.week(monday: LocalDate): DateRange
DateRange.custom(start: LocalDate, end: LocalDate): DateRange
```

### TodoSectionType (Enum)

```kotlin
enum class TodoSectionType {
    DATE_BASED,  // "Today", "Tomorrow", "Weekend", etc.
    CUSTOM       // "In my free time", "During Christmas", etc.
}
```

## Relationships

```
┌─────────────────────────┐
│     TodoSection         │
│   (Aggregate Root)      │
│                         │
│  id: TodoSectionId      │
│  name: String           │
│  dateRange: DateRange?  │
│  type: TodoSectionType  │
│  sortOrder: Int         │
└───────────┬─────────────┘
            │ owns (1:N)
            │ consistency boundary
            ▼
┌─────────────────────────┐
│      TodoItem           │
│      (Entity)           │
│                         │
│  id: TodoItemId         │
│  title: String          │
│  isCompleted: Boolean   │
│  sortOrder: Int         │
└─────────────────────────┘
```

- TodoSection **owns** its TodoItems (aggregate composition)
- TodoItems are **always accessed through** their owning TodoSection
- Deleting a TodoSection **cascades** to its TodoItems
- Moving a TodoItem between sections requires coordinated updates to both aggregates

## Database Schema (SQLDelight)

```sql
-- File: composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/Schema.sq

-- TodoSection table (Aggregate Root)
CREATE TABLE TodoSectionEntity (
    id TEXT NOT NULL PRIMARY KEY,
    name TEXT NOT NULL,
    startDate TEXT,           -- NULL for CUSTOM sections without dates
    endDate TEXT,             -- NULL for CUSTOM sections without dates
    type TEXT NOT NULL,       -- 'DATE_BASED' or 'CUSTOM'
    sortOrder INTEGER NOT NULL,
    createdAt TEXT NOT NULL
);

CREATE INDEX idx_section_sort ON TodoSectionEntity(sortOrder);
CREATE INDEX idx_section_dates ON TodoSectionEntity(startDate, endDate);

-- TodoItem table (owned by TodoSection)
CREATE TABLE TodoItemEntity (
    id TEXT NOT NULL PRIMARY KEY,
    sectionId TEXT NOT NULL,
    title TEXT NOT NULL,
    isCompleted INTEGER NOT NULL DEFAULT 0,
    sortOrder INTEGER NOT NULL,
    createdAt TEXT NOT NULL,
    FOREIGN KEY (sectionId) REFERENCES TodoSectionEntity(id) ON DELETE CASCADE
);

CREATE INDEX idx_item_section ON TodoItemEntity(sectionId);
CREATE INDEX idx_item_sort ON TodoItemEntity(sectionId, sortOrder);

-- Queries for TodoSection
selectAllSections:
SELECT * FROM TodoSectionEntity ORDER BY sortOrder ASC;

selectSectionById:
SELECT * FROM TodoSectionEntity WHERE id = ?;

selectSectionsByDateRange:
SELECT * FROM TodoSectionEntity 
WHERE startDate IS NOT NULL AND startDate <= ? AND endDate >= ?
ORDER BY sortOrder ASC;

upsertSection:
INSERT OR REPLACE INTO TodoSectionEntity(id, name, startDate, endDate, type, sortOrder, createdAt)
VALUES (?, ?, ?, ?, ?, ?, ?);

deleteSectionById:
DELETE FROM TodoSectionEntity WHERE id = ?;

-- Queries for TodoItem (always scoped to section)
selectItemsBySection:
SELECT * FROM TodoItemEntity WHERE sectionId = ? ORDER BY isCompleted ASC, sortOrder ASC;

selectItemById:
SELECT * FROM TodoItemEntity WHERE id = ?;

upsertItem:
INSERT OR REPLACE INTO TodoItemEntity(id, sectionId, title, isCompleted, sortOrder, createdAt)
VALUES (?, ?, ?, ?, ?, ?);

deleteItemById:
DELETE FROM TodoItemEntity WHERE id = ?;

deleteItemsBySection:
DELETE FROM TodoItemEntity WHERE sectionId = ?;
```

**Notes**:
- Foreign key with `ON DELETE CASCADE` ensures items are deleted with their section
- Dates stored as ISO-8601 strings (`YYYY-MM-DD`), NULL for dateless custom sections
- `sortOrder` enables manual reordering within sections and between sections

## Kotlin Domain Model

```kotlin
// domain/model/TodoSectionId.kt
@JvmInline
value class TodoSectionId(val value: String = uuid4().toString())

// domain/model/TodoItemId.kt
@JvmInline
value class TodoItemId(val value: String = uuid4().toString())

// domain/model/TodoSectionType.kt
enum class TodoSectionType {
    DATE_BASED,
    CUSTOM
}

// domain/model/DateRange.kt
data class DateRange(
    val start: LocalDate,
    val endInclusive: LocalDate
) {
    init {
        require(start <= endInclusive) { "start must be <= endInclusive" }
    }
    
    val isSingleDay: Boolean get() = start == endInclusive
    
    fun contains(date: LocalDate): Boolean = date in start..endInclusive
    
    companion object {
        fun singleDay(date: LocalDate) = DateRange(date, date)
        
        fun weekend(saturday: LocalDate): DateRange {
            require(saturday.dayOfWeek == DayOfWeek.SATURDAY) { "Must be Saturday" }
            return DateRange(saturday, saturday.plus(1, DateTimeUnit.DAY))
        }
        
        fun week(monday: LocalDate): DateRange {
            require(monday.dayOfWeek == DayOfWeek.MONDAY) { "Must be Monday" }
            return DateRange(monday, monday.plus(6, DateTimeUnit.DAY))
        }
    }
}

// domain/model/TodoItem.kt (Entity within Aggregate)
data class TodoItem(
    val id: TodoItemId = TodoItemId(),
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int,
    val createdAt: Instant = Clock.System.now()
) {
    init {
        require(title.isNotBlank()) { "Title cannot be blank" }
    }
    
    internal fun complete(): TodoItem = copy(isCompleted = true)
    internal fun uncomplete(): TodoItem = copy(isCompleted = false)
    internal fun rename(newTitle: String): TodoItem {
        require(newTitle.isNotBlank()) { "Title cannot be blank" }
        return copy(title = newTitle)
    }
    internal fun reorder(newSortOrder: Int): TodoItem = copy(sortOrder = newSortOrder)
}

// domain/model/TodoSection.kt (Aggregate Root)
data class TodoSection(
    val id: TodoSectionId = TodoSectionId(),
    val name: String,
    val dateRange: DateRange? = null,
    val type: TodoSectionType,
    val items: List<TodoItem> = emptyList(),
    val sortOrder: Int,
    val createdAt: Instant = Clock.System.now()
) {
    init {
        require(name.isNotBlank()) { "Name cannot be blank" }
        if (type == TodoSectionType.DATE_BASED) {
            requireNotNull(dateRange) { "DATE_BASED sections must have a dateRange" }
        }
    }
    
    val isEmpty: Boolean get() = items.isEmpty()
    val completedCount: Int get() = items.count { it.isCompleted }
    val totalCount: Int get() = items.size
    val incompleteItems: List<TodoItem> get() = items.filter { !it.isCompleted }
    val completedItems: List<TodoItem> get() = items.filter { it.isCompleted }
    
    fun addItem(title: String): TodoSection {
        val newItem = TodoItem(
            title = title,
            sortOrder = incompleteItems.size  // Add at end of incomplete items
        )
        val updatedItems = incompleteItems + newItem + completedItems
        return copy(items = updatedItems.reindex())
    }
    
    fun removeItem(itemId: TodoItemId): TodoSection {
        val updatedItems = items.filter { it.id != itemId }
        return copy(items = updatedItems.reindex())
    }
    
    fun completeItem(itemId: TodoItemId): TodoSection {
        val updatedItems = items.map { item ->
            if (item.id == itemId) item.complete() else item
        }
        // Re-sort: incomplete first, then completed
        val sorted = updatedItems.filter { !it.isCompleted } + 
                     updatedItems.filter { it.isCompleted }
        return copy(items = sorted.reindex())
    }
    
    fun uncompleteItem(itemId: TodoItemId): TodoSection {
        val updatedItems = items.map { item ->
            if (item.id == itemId) item.uncomplete() else item
        }
        val sorted = updatedItems.filter { !it.isCompleted } + 
                     updatedItems.filter { it.isCompleted }
        return copy(items = sorted.reindex())
    }
    
    fun renameItem(itemId: TodoItemId, newTitle: String): TodoSection {
        val updatedItems = items.map { item ->
            if (item.id == itemId) item.rename(newTitle) else item
        }
        return copy(items = updatedItems)
    }
    
    fun rename(newName: String): TodoSection {
        require(newName.isNotBlank()) { "Name cannot be blank" }
        return copy(name = newName)
    }
    
    private fun List<TodoItem>.reindex(): List<TodoItem> =
        mapIndexed { index, item -> item.reorder(index) }
    
    companion object {
        fun dateBased(
            name: String,
            dateRange: DateRange,
            sortOrder: Int
        ) = TodoSection(
            name = name,
            dateRange = dateRange,
            type = TodoSectionType.DATE_BASED,
            sortOrder = sortOrder
        )
        
        fun custom(
            name: String,
            dateRange: DateRange? = null,
            sortOrder: Int
        ) = TodoSection(
            name = name,
            dateRange = dateRange,
            type = TodoSectionType.CUSTOM,
            sortOrder = sortOrder
        )
    }
}
```

## Repository Interface

```kotlin
// domain/repository/TodoSectionRepository.kt
interface TodoSectionRepository {
    suspend fun getAll(): List<TodoSection>
    suspend fun getById(id: TodoSectionId): TodoSection?
    suspend fun save(section: TodoSection)
    suspend fun delete(id: TodoSectionId)
    
    fun observeAll(): Flow<List<TodoSection>>
    fun observeById(id: TodoSectionId): Flow<TodoSection?>
}
```

**Note**: No separate `TodoItemRepository` - items are always loaded/saved with their aggregate root.

## Display Name Generation

For DATE_BASED sections, display names are computed dynamically:

| Condition | Display Name | Example |
|-----------|--------------|---------|
| Single day = today | "Today" | - |
| Single day = tomorrow | "Tomorrow" | - |
| Single day = today + 2 | "The day after tomorrow" | - |
| Single day = yesterday | "Yesterday" | - |
| Single day = today - 2 | "The day before yesterday" | - |
| Single day 3-7 days future | Weekday name | "Wednesday" |
| Single day 3-7 days past | "Last [weekday]" | "Last Monday" |
| Weekend (Sat-Sun) | "Weekend" | - |
| Single day > 7 days, same year | "Month, Dayth" | "January, 25th" |
| Single day, different year | "Month, Dayth, Year" | "January, 1st, 2027" |

For CUSTOM sections, the user-provided `name` is displayed directly.

## Ordering Rules

### TodoSections in List

Sorted by `sortOrder` ascending. Default order:
1. Date-based sections in chronological order (by `dateRange.start`)
2. Custom sections at the end (or user-defined position)

### TodoItems within Section

1. Incomplete items first (sorted by `sortOrder`)
2. Completed items last (sorted by `sortOrder`)

## Cross-Aggregate Operations

Moving a TodoItem between sections requires coordination:

```kotlin
// application/usecase/MoveItemBetweenSectionsUseCase.kt
class MoveItemBetweenSectionsUseCase(
    private val repository: TodoSectionRepository
) {
    suspend operator fun invoke(
        itemId: TodoItemId,
        fromSectionId: TodoSectionId,
        toSectionId: TodoSectionId
    ) {
        val fromSection = repository.getById(fromSectionId) 
            ?: throw SectionNotFoundException(fromSectionId)
        val toSection = repository.getById(toSectionId) 
            ?: throw SectionNotFoundException(toSectionId)
        
        val item = fromSection.items.find { it.id == itemId }
            ?: throw ItemNotFoundException(itemId)
        
        // Remove from source, add to target
        val updatedFrom = fromSection.removeItem(itemId)
        val updatedTo = toSection.addItem(item.title) // Creates new item in target
        
        // Save both (should be transactional in production)
        repository.save(updatedFrom)
        repository.save(updatedTo)
    }
}
```

## UI State Model

```kotlin
// ui/viewmodel/TodoListUiState.kt
data class TodoListUiState(
    val sections: List<TodoSectionUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val expandedInputSectionId: TodoSectionId? = null,
    val expandedSuggestionSectionId: TodoSectionId? = null
)

data class TodoSectionUiModel(
    val id: TodoSectionId,
    val displayName: String,
    val dateRange: DateRange?,
    val type: TodoSectionType,
    val items: List<TodoItemUiModel>,
    val canAddDayAfter: Boolean
)

data class TodoItemUiModel(
    val id: TodoItemId,
    val title: String,
    val isCompleted: Boolean
)
```

## Future Considerations

### Multi-User Collaboration

When collaboration is added:
1. Each TodoSection becomes a lockable unit for concurrent access
2. Optimistic locking via version field can be added to TodoSection
3. Conflict resolution at the aggregate level, not individual items

### Custom Section Examples

```kotlin
// User-created sections
val freeTime = TodoSection.custom(
    name = "In my free time",
    dateRange = null,  // No specific dates
    sortOrder = 100
)

val christmas = TodoSection.custom(
    name = "During Christmas",
    dateRange = DateRange(
        LocalDate(2026, 12, 24),
        LocalDate(2026, 12, 26)
    ),
    sortOrder = 101
)
```
