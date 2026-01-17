# Data Model: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17

## Domain Entities

### TodoItem (Entity)

The core domain entity representing a single task.

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | `TodoItemId` (String) | Yes | Unique identifier, auto-generated UUID |
| `title` | `String` | Yes | Task description (non-blank) |
| `isCompleted` | `Boolean` | Yes | Completion status, default `false` |
| `startDate` | `LocalDate` | Yes | First day the task is scheduled for |
| `endDate` | `LocalDate` | Yes | Last day (inclusive); equals `startDate` for single-day tasks |
| `createdAt` | `Instant` | Yes | Timestamp of creation |

**Validation Rules**:
- `title` must not be blank
- `startDate` must be ≤ `endDate`

**State Transitions**:
```
[Created] --complete()--> [Completed] --uncomplete()--> [Created]
```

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
- `DateRange.singleDay(date)` - Create single-day range
- `DateRange.weekend(saturday)` - Create Saturday-Sunday range

### TodoSection (Read Model)

Projection for UI display. **Not persisted** - computed from TodoItems.

| Field | Type | Description |
|-------|------|-------------|
| `dateRange` | `DateRange` | The date(s) this section covers |
| `displayName` | `String` | Human-friendly label (e.g., "Today", "Weekend") |
| `items` | `List<TodoItem>` | Tasks in this section, sorted by creation then completion |

## Relationships

```
┌─────────────────┐         ┌─────────────────┐
│   TodoSection   │ ◇─────▶ │    TodoItem     │
│  (Read Model)   │  1:N    │    (Entity)     │
└─────────────────┘         └─────────────────┘
        │                           │
        │                           │ has
        │                           ▼
        │                   ┌─────────────────┐
        └──────────────────▶│   DateRange     │
             has            │ (Value Object)  │
                            └─────────────────┘
```

- A `TodoSection` contains 0-N `TodoItem`s with overlapping date ranges
- Each `TodoItem` has exactly one `DateRange` (may span multiple days)
- `TodoSection.dateRange` determines which items belong to it

## Database Schema (SQLDelight)

```sql
-- File: composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/TodoItem.sq

CREATE TABLE TodoItemEntity (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    isCompleted INTEGER NOT NULL DEFAULT 0,
    startDate TEXT NOT NULL,
    endDate TEXT NOT NULL,
    createdAt TEXT NOT NULL
);

-- Indexes for common queries
CREATE INDEX idx_todo_dates ON TodoItemEntity(startDate, endDate);
CREATE INDEX idx_todo_completed ON TodoItemEntity(isCompleted);

-- Queries
selectAll:
SELECT * FROM TodoItemEntity ORDER BY isCompleted ASC, createdAt ASC;

selectById:
SELECT * FROM TodoItemEntity WHERE id = ?;

selectByDateRange:
SELECT * FROM TodoItemEntity 
WHERE startDate <= ? AND endDate >= ?
ORDER BY isCompleted ASC, createdAt ASC;

upsert:
INSERT OR REPLACE INTO TodoItemEntity(id, title, isCompleted, startDate, endDate, createdAt)
VALUES (?, ?, ?, ?, ?, ?);

deleteById:
DELETE FROM TodoItemEntity WHERE id = ?;

deleteCompleted:
DELETE FROM TodoItemEntity WHERE isCompleted = 1;
```

**Notes**:
- Dates stored as ISO-8601 strings (`YYYY-MM-DD`)
- `isCompleted` stored as INTEGER (0/1) per SQLite convention
- `createdAt` stored as ISO-8601 instant string

## Kotlin Domain Model

```kotlin
// domain/model/TodoItemId.kt
@JvmInline
value class TodoItemId(val value: String = uuid4().toString())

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
    }
}

// domain/model/TodoItem.kt
data class TodoItem(
    val id: TodoItemId = TodoItemId(),
    val title: String,
    val isCompleted: Boolean = false,
    val dateRange: DateRange,
    val createdAt: Instant = Clock.System.now()
) {
    init {
        require(title.isNotBlank()) { "Title cannot be blank" }
    }
    
    fun complete(): TodoItem = copy(isCompleted = true)
    fun uncomplete(): TodoItem = copy(isCompleted = false)
    fun reschedule(newRange: DateRange): TodoItem = copy(dateRange = newRange)
    fun rename(newTitle: String): TodoItem {
        require(newTitle.isNotBlank()) { "Title cannot be blank" }
        return copy(title = newTitle)
    }
}

// domain/model/TodoSection.kt (Read Model)
data class TodoSection(
    val dateRange: DateRange,
    val displayName: String,
    val items: List<TodoItem>
) {
    val isEmpty: Boolean get() = items.isEmpty()
    val completedCount: Int get() = items.count { it.isCompleted }
    val totalCount: Int get() = items.size
}
```

## Display Name Mapping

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
| Multi-day range (not weekend) | "Start - End" | "Mon, Jan 20 - Wed, Jan 22" |

## Ordering Rules

### Within a TodoSection

1. Incomplete items first (sorted by `createdAt` ascending)
2. Completed items last (sorted by completion order / `createdAt`)

### TodoSections in List

Sorted by `dateRange.start` ascending (chronological order).

## UI State Model

```kotlin
// ui/viewmodel/TodoListUiState.kt
data class TodoListUiState(
    val sections: List<TodoSectionUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val expandedInputSectionId: String? = null,  // Which section has input open
    val expandedSuggestionSectionId: String? = null  // Which "+" is expanded
)

data class TodoSectionUiModel(
    val id: String,  // Unique identifier based on date range
    val dateRange: DateRange,
    val displayName: String,
    val items: List<TodoItemUiModel>,
    val canAddDayAfter: Boolean  // Show "+" button after section
)

data class TodoItemUiModel(
    val id: String,
    val title: String,
    val isCompleted: Boolean
)
```
