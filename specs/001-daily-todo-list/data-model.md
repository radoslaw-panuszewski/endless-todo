# Data Model: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17  
**Updated**: 2026-01-17 - TodoSection as Aggregate Root with linked list ordering

## Domain Model Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    TodoSection                              │
│                  (Aggregate Root)                           │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ Consistency boundary for:                              │ │
│  │ - Item modifications                                   │ │
│  │ - Section ordering (nextSectionId)                     │ │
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
4. **Linked list ordering via `nextSectionId`** - section ordering is part of the aggregate, preventing concurrent move conflicts
5. **Future-proofed for multi-user collaboration** - aggregate pattern prevents concurrent modification conflicts

## Domain Entities

### TodoSection (Aggregate Root)

The central domain entity representing a group of tasks. Serves as the consistency boundary.

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | `TodoSectionId` (String) | Yes | Unique identifier, auto-generated UUID |
| `name` | `String` | Yes | Display name (e.g., "Today", "In my free time") |
| `dateRange` | `DateRange` | For DATE_BASED | Date range for date-based sections |
| `type` | `TodoSectionType` | Yes | DATE_BASED or CUSTOM |
| `nextSectionId` | `TodoSectionId?` | No | ID of the section that appears immediately after this one |
| `items` | `List<TodoItem>` | Yes | Owned TodoItems (aggregate boundary) |
| `createdAt` | `Instant` | Yes | Timestamp of creation |

**Section Types**:
- `DATE_BASED` - Sections with a date range like "Today", "Tomorrow", "Weekend", "During Christmas"
- `CUSTOM` - User-created sections without dates like "In my free time", positioned via `nextSectionId`

**Validation Rules**:
- `name` must not be blank
- `dateRange` required when `type` is DATE_BASED
- `dateRange` must be null when `type` is CUSTOM
- `dateRange.start` must be ≤ `dateRange.endInclusive`
- A section can have at most one `nextSectionId` (single linked list)

**Aggregate Invariants**:
- All modifications to TodoItems MUST go through the TodoSection
- TodoItems cannot exist outside a TodoSection
- Moving items between sections is a two-phase operation (remove from source, add to target)
- Section ordering changes MUST go through the section that will have its `nextSectionId` modified

**Behavior Methods**:
```kotlin
// Item operations
fun addItem(title: String): TodoSection
fun removeItem(itemId: TodoItemId): TodoSection
fun completeItem(itemId: TodoItemId): TodoSection
fun uncompleteItem(itemId: TodoItemId): TodoSection
fun renameItem(itemId: TodoItemId, newTitle: String): TodoSection

// Ordering operations
fun placeSectionRightAfter(sectionToPlace: TodoSection): TodoSection
fun removeSectionAfter(): TodoSection
```

### Section Ordering

**DATE_BASED sections** are ordered chronologically by `dateRange.start`. They do not use `nextSectionId`.

**CUSTOM sections** are positioned relative to DATE_BASED sections using `nextSectionId`. A CUSTOM section's `nextSectionId` points to the CUSTOM section that should appear immediately after it (if any).

The final display order is computed by:
1. Sort DATE_BASED sections by `dateRange.start`
2. Insert CUSTOM sections after their anchor DATE_BASED section (determined by `nextSectionId` chain)

**Example**:

```
DATE_BASED sections (ordered by dateRange):
  Today (Jan 17) → Tomorrow (Jan 18) → Weekend (Jan 18-19)

CUSTOM sections with positioning:
  "Free time" placed after "Today"
  "Someday" placed after "Free time"

Final display order:
┌─────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐
│ Today   │   │ Free    │   │ Someday │   │Tomorrow │   │ Weekend │
│(DATE)   │   │ time    │   │(CUSTOM) │   │(DATE)   │   │(DATE)   │
└─────────┘   │(CUSTOM) │   └─────────┘   └─────────┘   └─────────┘
              └─────────┘
              nextSectionId
              = Someday.id
```

**Key Rules**:
- `nextSectionId` is only used by CUSTOM sections
- `nextSectionId` can only point to another CUSTOM section (not DATE_BASED)
- DATE_BASED sections MUST NOT have `nextSectionId` set
- DATE_BASED sections MUST NOT be referenced by any `nextSectionId`

**Concurrent Move Prevention**:

If user A and user B both try to place a CUSTOM section after the same DATE_BASED anchor:

```
Initial: Today → [no custom sections yet]

User A wants to place "Free time" after Today
User B wants to place "Someday" after Today
```

Both operations require modifying Today's association with CUSTOM sections. The operation goes through the DATE_BASED section as the anchor point, and optimistic locking detects the conflict.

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
```

### TodoSectionType (Enum)

```kotlin
enum class TodoSectionType {
    DATE_BASED,  // Has dateRange: "Today", "Tomorrow", "Weekend", "During Christmas"
    CUSTOM       // No dateRange: "In my free time", "Someday"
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
│  dateRange: DateRange?  │◄─── Required for DATE_BASED
│  type: TodoSectionType  │     Null for CUSTOM
│  nextSectionId: ...?    │────▶ Points to next TodoSection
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
- TodoSection **links to** the next section via `nextSectionId`

## Database Schema (SQLDelight)

```sql
-- File: composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/Schema.sq

-- TodoSection table (Aggregate Root)
CREATE TABLE TodoSectionEntity (
    id TEXT NOT NULL PRIMARY KEY,
    name TEXT NOT NULL,
    startDate TEXT,           -- NULL for CUSTOM sections
    endDate TEXT,             -- NULL for CUSTOM sections
    type TEXT NOT NULL,       -- 'DATE_BASED' or 'CUSTOM'
    nextSectionId TEXT,       -- Linked list pointer, NULL = end of list
    createdAt TEXT NOT NULL,
    FOREIGN KEY (nextSectionId) REFERENCES TodoSectionEntity(id) ON DELETE SET NULL
);

CREATE INDEX idx_section_dates ON TodoSectionEntity(startDate, endDate);
CREATE INDEX idx_section_next ON TodoSectionEntity(nextSectionId);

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
SELECT * FROM TodoSectionEntity;

selectSectionById:
SELECT * FROM TodoSectionEntity WHERE id = ?;

selectHeadSection:
SELECT * FROM TodoSectionEntity 
WHERE id NOT IN (SELECT nextSectionId FROM TodoSectionEntity WHERE nextSectionId IS NOT NULL);

upsertSection:
INSERT OR REPLACE INTO TodoSectionEntity(id, name, startDate, endDate, type, nextSectionId, createdAt)
VALUES (?, ?, ?, ?, ?, ?, ?);

deleteSectionById:
DELETE FROM TodoSectionEntity WHERE id = ?;

-- Queries for TodoItem (always scoped to section)
selectItemsBySection:
SELECT * FROM TodoItemEntity WHERE sectionId = ? ORDER BY isCompleted ASC, sortOrder ASC;

upsertItem:
INSERT OR REPLACE INTO TodoItemEntity(id, sectionId, title, isCompleted, sortOrder, createdAt)
VALUES (?, ?, ?, ?, ?, ?);

deleteItemById:
DELETE FROM TodoItemEntity WHERE id = ?;
```

**Notes**:
- `nextSectionId` foreign key with `ON DELETE SET NULL` - if a section is deleted, the previous section's link becomes null
- Dates stored as ISO-8601 strings (`YYYY-MM-DD`), NULL for CUSTOM sections
- To get ordered list: start from head (section not referenced by any `nextSectionId`), follow links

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
    val nextSectionId: TodoSectionId? = null,
    val items: List<TodoItem> = emptyList(),
    val createdAt: Instant = Clock.System.now()
) {
    init {
        require(name.isNotBlank()) { "Name cannot be blank" }
        when (type) {
            TodoSectionType.DATE_BASED -> {
                requireNotNull(dateRange) { "DATE_BASED sections must have a dateRange" }
            }
            TodoSectionType.CUSTOM -> {
                require(dateRange == null) { "CUSTOM sections must not have a dateRange" }
            }
        }
    }
    
    val isEmpty: Boolean get() = items.isEmpty()
    val completedCount: Int get() = items.count { it.isCompleted }
    val totalCount: Int get() = items.size
    val incompleteItems: List<TodoItem> get() = items.filter { !it.isCompleted }
    val completedItems: List<TodoItem> get() = items.filter { it.isCompleted }
    
    // === Item operations ===
    
    fun addItem(title: String): TodoSection {
        val newItem = TodoItem(
            title = title,
            sortOrder = incompleteItems.size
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
    
    // === Ordering operations ===
    
    fun placeSectionRightAfter(sectionToPlace: TodoSection): TodoSection {
        require(sectionToPlace.id != this.id) { "Cannot place section after itself" }
        require(sectionToPlace.id != this.nextSectionId) { "Section is already right after this one" }
        return copy(nextSectionId = sectionToPlace.id)
    }
    
    fun removeSectionAfter(): TodoSection {
        return copy(nextSectionId = null)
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
            dateRange: DateRange
        ) = TodoSection(
            name = name,
            dateRange = dateRange,
            type = TodoSectionType.DATE_BASED
        )
        
        fun custom(
            name: String
        ) = TodoSection(
            name = name,
            dateRange = null,
            type = TodoSectionType.CUSTOM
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

**Note**: The repository returns unordered sections. The application layer is responsible for traversing the linked list to build the ordered view.

## Ordering Algorithm

To display sections in order:

```kotlin
fun List<TodoSection>.toOrderedList(): List<TodoSection> {
    if (isEmpty()) return emptyList()
    
    val byId = associateBy { it.id }
    val referenced = mapNotNull { it.nextSectionId }.toSet()
    
    // Find head: section not referenced by any nextSectionId
    val head = find { it.id !in referenced } ?: return this
    
    // Traverse linked list
    val ordered = mutableListOf<TodoSection>()
    var current: TodoSection? = head
    while (current != null) {
        ordered.add(current)
        current = current.nextSectionId?.let { byId[it] }
    }
    
    return ordered
}
```

## Display Name Generation

For DATE_BASED sections, display names can be computed dynamically based on `dateRange`:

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

### TodoItems within Section

1. Incomplete items first (sorted by `sortOrder`)
2. Completed items last (sorted by `sortOrder`)

## Cross-Aggregate Operations

### Moving a TodoItem between sections

```kotlin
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
        
        val updatedFrom = fromSection.removeItem(itemId)
        val updatedTo = toSection.addItem(item.title)
        
        repository.save(updatedFrom)
        repository.save(updatedTo)
    }
}
```

### Moving a CUSTOM section to a new position

```kotlin
class MoveSectionUseCase(
    private val repository: TodoSectionRepository
) {
    suspend operator fun invoke(
        sectionToMoveId: TodoSectionId,
        placeAfterId: TodoSectionId
    ) {
        val sectionToMove = repository.getById(sectionToMoveId)
            ?: throw SectionNotFoundException(sectionToMoveId)
        val placeAfter = repository.getById(placeAfterId)
            ?: throw SectionNotFoundException(placeAfterId)
        
        // Find and update the section that currently points to sectionToMove
        val allSections = repository.getAll()
        val previousSection = allSections.find { it.nextSectionId == sectionToMoveId }
        
        if (previousSection != null) {
            // Unlink: previous now points to what sectionToMove pointed to
            val updatedPrevious = previousSection.copy(nextSectionId = sectionToMove.nextSectionId)
            repository.save(updatedPrevious)
        }
        
        // Insert: sectionToMove now points to what placeAfter pointed to
        val updatedSectionToMove = sectionToMove.copy(nextSectionId = placeAfter.nextSectionId)
        repository.save(updatedSectionToMove)
        
        // Link: placeAfter now points to sectionToMove
        val updatedPlaceAfter = placeAfter.placeSectionRightAfter(sectionToMove)
        repository.save(updatedPlaceAfter)
    }
}
```

## UI State Model

```kotlin
data class TodoListUiState(
    val sections: List<TodoSectionUiModel> = emptyList(),  // Already ordered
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
4. Section reordering conflicts are naturally handled since only one section's `nextSectionId` is modified per operation

### Section Examples

```kotlin
// Date-based sections
val today = TodoSection.dateBased(
    name = "Today",
    dateRange = DateRange.singleDay(LocalDate(2026, 1, 17))
)

val christmas = TodoSection.dateBased(
    name = "During Christmas",
    dateRange = DateRange(
        LocalDate(2026, 12, 24),
        LocalDate(2026, 12, 26)
    )
)

// Custom section (no dates, positioned via linking)
val freeTime = TodoSection.custom(
    name = "In my free time"
)
```
