# Research: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17

## 1. Local Storage Solution

### Decision: SQLDelight 2.2.1

### Rationale
- **Type-safe SQL**: Compile-time verification, generated Kotlin APIs
- **Full KMP support**: Native driver for iOS, JDBC driver for Desktop (JVM)
- **Minimal footprint**: 2 small dependencies (runtime + driver)
- **Migration support**: Built-in for schema evolution
- **Relational queries**: Efficient filtering by date range, sorting
- **Active maintenance**: 6.7k+ GitHub stars, backed by Square/Cash App
- **Constitution VI compliant**: Justified by structured data needs

### Alternatives Considered

| Option | Verdict | Reason |
|--------|---------|--------|
| Multiplatform Settings 1.3.0 | Rejected | Key-value only; no query capability; must load entire list to filter |
| Realm Kotlin SDK | Rejected | Deprecated Sept 2024; no pure JVM/Desktop support |
| File-based JSON | Rejected | No concurrent access protection; no queries; manual file I/O |
| DataStore wrapper | Rejected | Same limitations as Settings with more complexity |

### Dependencies Required

```kotlin
// build.gradle.kts (project level)
plugins {
    id("app.cash.sqldelight") version "2.2.1"
}

// composeApp/build.gradle.kts
commonMain.dependencies {
    implementation("app.cash.sqldelight:runtime:2.2.1")
    implementation("app.cash.sqldelight:coroutines-extensions:2.2.1")
}
iosMain.dependencies {
    implementation("app.cash.sqldelight:native-driver:2.2.1")
}
jvmMain.dependencies {
    implementation("app.cash.sqldelight:sqlite-driver:2.2.1")
}
```

---

## 2. Animation Strategy

### Decision: Built-in Compose Animation APIs

No external animation libraries required. Compose Multiplatform 1.10.0 provides all necessary APIs.

### Animation Mapping

| Animation | API | Spec |
|-----------|-----|------|
| Checkbox tick drawing | `animateFloatAsState` + Canvas Path | Spring(MediumBouncy, StiffnessLow) |
| Task falling to bottom | `animateItemPlacement` on LazyColumn | Spring(LowBouncy, StiffnessLow) |
| "+" → "X" rotation | `animateFloatAsState` + `graphicsLayer` | Spring(MediumBouncy, StiffnessMedium) |
| Text input expand/collapse | `AnimatedVisibility` + expandVertically | Spring(LowBouncy) enter, faster exit |
| Day suggestions expand | `AnimatedVisibility` + expandHorizontally | Spring(LowBouncy) + staggered fade |
| Item reordering | `animateItemPlacement` | Spring(MediumBouncy, StiffnessLow) |
| Color transitions | `animateColorAsState` | tween(200-300ms) |
| Opacity changes | `animateFloatAsState` | tween(150-200ms) |
| Section drag lift | `graphicsLayer` scale + shadow | Spring(MediumBouncy), scale to 1.02, elevation 8dp |
| Section drag movement | Offset + `graphicsLayer` | Follow pointer with slight lag |
| Section drop reposition | `animateItemPlacement` | Spring(LowBouncy, StiffnessLow) |

### 60fps Performance Best Practices

1. **Use `graphicsLayer` for transforms** - GPU-accelerated, no recomposition
   ```kotlin
   // GOOD
   Modifier.graphicsLayer { rotationZ = rotation; alpha = alpha }
   // BAD
   Modifier.rotate(rotation).alpha(alpha)
   ```

2. **Stable keys for LazyColumn** - Required for `animateItemPlacement`
   ```kotlin
   items(tasks, key = { it.id }) { task -> ... }
   ```

3. **Use `derivedStateOf`** - Reduce recompositions
   ```kotlin
   val sortedTasks by remember(tasks) {
       derivedStateOf { tasks.sortedBy { it.isCompleted } }
   }
   ```

4. **Spring vs Tween selection**:
   - Spring: Checkbox tick, movement, expand (organic feel)
   - Tween: Color, opacity (predictable timing)

### Satisfying Checkbox Animation Pattern

```kotlin
val checkProgress by animateFloatAsState(
    targetValue = if (checked) 1f else 0f,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,  // Satisfying bounce
        stiffness = Spring.StiffnessLow                   // Visible movement
    )
)
```

Draw checkmark path progressively in Canvas, with two-segment animation (short leg then long leg).

### Drag-and-Drop Section Reordering Pattern

For long-press drag-and-drop of custom sections:

```kotlin
// Long-press detection + drag
Modifier
    .pointerInput(sectionId) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> 
                // Trigger haptic feedback
                // Start lift animation
            },
            onDrag = { change, dragAmount ->
                // Update drag offset
                change.consume()
            },
            onDragEnd = {
                // Calculate drop position
                // Trigger reposition use case
                // Animate to final position
            },
            onDragCancel = {
                // Animate back to original position
            }
        )
    }

// Lift effect during drag
val scale by animateFloatAsState(
    targetValue = if (isDragging) 1.02f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
)
val elevation by animateDpAsState(
    targetValue = if (isDragging) 8.dp else 0.dp,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
)

Modifier.graphicsLayer {
    scaleX = scale
    scaleY = scale
    shadowElevation = elevation.toPx()
    translationY = dragOffset.y
}
```

### Haptic Feedback for Date-Based Sections

When user long-presses a date-based section (which cannot be moved):

```kotlin
// In commonMain - expect declaration
expect fun performHapticFeedback(type: HapticType)

enum class HapticType {
    ERROR,      // For "can't move" feedback
    DRAG_START  // For successful drag start
}

// In androidMain
actual fun performHapticFeedback(type: HapticType) {
    val view = LocalView.current
    when (type) {
        HapticType.ERROR -> view.performHapticFeedback(HapticFeedbackConstants.REJECT)
        HapticType.DRAG_START -> view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

// In iosMain
actual fun performHapticFeedback(type: HapticType) {
    when (type) {
        HapticType.ERROR -> {
            val generator = UINotificationFeedbackGenerator()
            generator.notificationOccurred(UINotificationFeedbackTypeError)
        }
        HapticType.DRAG_START -> {
            val generator = UIImpactFeedbackGenerator(style = UIImpactFeedbackStyleMedium)
            generator.impactOccurred()
        }
    }
}

// In jvmMain (desktop - no-op)
actual fun performHapticFeedback(type: HapticType) {
    // No haptic feedback on desktop
}
```

---

## 3. DDD Architecture

### Decision: DDD with TodoSection as Aggregate Root

Three layers with clear dependency direction: UI → Application → Domain ← Infrastructure

**Key Design Decision**: TodoSection is the Aggregate Root, not a read model.

### Why TodoSection as Aggregate Root

1. **Consistency Boundary**: When multiple users collaborate (future), concurrent modifications to items within a section must be consistent
2. **Persistence Requirement**: Custom sections like "In my free time" or "During Christmas" need to be persisted
3. **Ownership Semantics**: TodoItems belong to a section and cannot exist independently
4. **Transaction Boundary**: All item operations (add, complete, move) happen through the section

### Aggregate Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                    TodoSection                              │
│                  (Aggregate Root)                           │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ Consistency boundary for concurrent modifications      │ │
│  │                                                        │ │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │ │
│  │  │  TodoItem    │  │  TodoItem    │  │  TodoItem    │ │ │
│  │  │(Value Object)│  │(Value Object)│  │(Value Object)│ │ │
│  │  └──────────────┘  └──────────────┘  └──────────────┘ │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### Package Structure

```
composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/
├── domain/                              # Flat - all domain classes directly
│   ├── TodoSection.kt                   # Aggregate Root (mutable)
│   ├── TodoSectionId.kt                 # Value object (inline class)
│   ├── TodoSectionType.kt               # Enum: DATE_BASED, CUSTOM
│   ├── TodoItem.kt                      # Value Object (immutable, no ID)
│   ├── DateRange.kt                     # Value object
│   ├── TodoSectionRepository.kt         # Interface (port) - sections only
│   └── DateLabelService.kt              # Human-friendly date formatting
│
├── application/                         # Flat - all use cases directly
│   ├── AddItemToSectionUseCase.kt
│   ├── CompleteItemUseCase.kt
│   ├── CreateSectionUseCase.kt
│   ├── MoveItemBetweenSectionsUseCase.kt
│   ├── GetAllSectionsUseCase.kt
│   └── AppDependencies.kt
│
├── infrastructure/                      # Flat
│   ├── SqlDelightTodoSectionRepository.kt
│   ├── InMemoryTodoSectionRepository.kt
│   └── HapticFeedback.kt
│
└── ui/                                  # Flat
    ├── TodoListScreen.kt
    ├── TodoListViewModel.kt
    ├── AnimatedCheckbox.kt
    ├── TodoItemRow.kt
    ├── TodoSectionHeader.kt
    ├── InlineTaskInput.kt
    └── DaySuggestionPicker.kt
```

### Aggregate Design

```kotlin
// TodoSection - Aggregate Root (mutable)
class TodoSection(
    val id: TodoSectionId,
    var name: String,
    val dateRange: DateRange?,        // Null for dateless custom sections
    val type: TodoSectionType,        // DATE_BASED or CUSTOM
    var nextSectionId: TodoSectionId?, // Linked list for ordering
    items: List<TodoItem> = emptyList(),
    val createdAt: Instant
) {
    private val _items: MutableList<TodoItem> = items.toMutableList()
    val items: List<TodoItem> get() = _items.toList()
    
    // All item mutations go through the aggregate (by index)
    fun addItem(title: String)
    fun removeItem(index: Int)
    fun completeItem(index: Int)
    fun uncompleteItem(index: Int)
    fun renameItem(index: Int, newTitle: String)
    
    // Section ordering
    fun placeRightAfter(sectionId: TodoSectionId)
    fun removeSectionAfter()
}

// TodoItem - Value Object (immutable, no ID)
data class TodoItem(
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Instant
) {
    fun complete(): TodoItem = copy(isCompleted = true)
    fun uncomplete(): TodoItem = copy(isCompleted = false)
    fun rename(newTitle: String): TodoItem = copy(title = newTitle)
}
```

### Repository Pattern

**Single repository for the aggregate root only:**

```kotlin
interface TodoSectionRepository {
    suspend fun getAll(): List<TodoSection>
    suspend fun getById(id: TodoSectionId): TodoSection?
    suspend fun save(section: TodoSection)
    suspend fun delete(id: TodoSectionId)
    fun observeAll(): Flow<List<TodoSection>>
}
```

No `TodoItemRepository` - items are always loaded/saved with their owning section.

### Dependency Injection Without Framework

Manual constructor injection with composition root:

```kotlin
class AppDependencies(private val database: AppDatabase) {
    val sectionRepository: TodoSectionRepository by lazy { 
        SqlDelightTodoSectionRepository(database) 
    }
    val dateLabelService by lazy { DateLabelService() }
    
    val addItemUseCase by lazy { AddItemToSectionUseCase(sectionRepository) }
    val completeItemUseCase by lazy { CompleteItemUseCase(sectionRepository) }
    val createSectionUseCase by lazy { CreateSectionUseCase(sectionRepository) }
    val getAllSectionsUseCase by lazy { GetAllSectionsUseCase(sectionRepository, dateLabelService) }
    
    fun todoListViewModel() = TodoListViewModel(
        getAllSections = getAllSectionsUseCase,
        addItem = addItemUseCase,
        completeItem = completeItemUseCase,
        createSection = createSectionUseCase
    )
}
```

### Testing Strategy

1. **Fake Repository** (not mock):
   ```kotlin
   class FakeTodoSectionRepository : TodoSectionRepository {
       private val sections = MutableStateFlow<Map<TodoSectionId, TodoSection>>(emptyMap())
       // ... implement interface methods
   }
   ```

2. **Test through ViewModel** (entrypoint):
   ```kotlin
   @Test
   fun `completing item marks it as completed in section`() = runTest {
       val section = TodoSection.dateBased("Today", DateRange.singleDay(today))
       section.addItem("Test task")
       repository.givenSections(section)
       val viewModel = createViewModel()
       
       viewModel.onToggleComplete(section.id, index = 0)
       advanceUntilIdle()
       
       val item = viewModel.uiState.value.sections.first().items.first()
       assertTrue(item.isCompleted)
   }
   ```

3. **Assert observable behavior** - UI state, not internal state

### Patterns Used vs Skipped

| Pattern | Use? | Reason |
|---------|------|--------|
| Aggregate Root | ✅ | `TodoSection` is consistency boundary for items (mutable) |
| Value Object | ✅ | `TodoItem`, `DateRange`, `TodoSectionId` (immutable, no identity) |
| Repository Interface | ✅ | For aggregate root only (TodoSectionRepository) |
| Domain Service | ✅ | `DateLabelService` for display name generation |
| Use Cases | ✅ | Orchestrate aggregate operations |
| Entity | ❌ | `TodoItem` is now a Value Object (no ID, identified by index) |
| Domain Events | ❌ | No event sourcing needed (yet) |
| CQRS | ❌ | Single data model sufficient |

---

## 4. Date/Time Handling

### Decision: kotlinx-datetime

Already idiomatic for KMP. Provides:
- `LocalDate` for day-based operations
- `Instant` for timestamps
- `Clock` interface for testability
- `TimeZone` for local date calculations

### Human-Friendly Date Labels

Implementation in `TodoSectionFactory` (domain service):

| Condition | Display Name |
|-----------|--------------|
| Today | "Today" |
| Tomorrow | "Tomorrow" |
| Day after tomorrow | "The day after tomorrow" |
| Yesterday | "Yesterday" |
| Day before yesterday | "The day before yesterday" |
| 3-7 days future | Weekday name ("Wednesday") |
| 3-7 days past | "Last [weekday]" |
| Weekend range | "Weekend" |
| Beyond a week | "Month, Dayth" (e.g., "January, 25th") |
| Different year | Include year (e.g., "January, 1st, 2027") |

---

## 5. Summary

All NEEDS CLARIFICATION items resolved:

| Item | Resolution |
|------|------------|
| Storage library | SQLDelight 2.2.1 |
| Animation approach | Built-in Compose APIs |
| Architecture | DDD with Clean Architecture (3 layers) |
| Testing framework | kotlin-test with fake implementations |
| Date handling | kotlinx-datetime |

Constitution compliance verified:
- **VI. Minimal Dependencies**: SQLDelight justified for structured data; no other new deps
- **VII. Latest Dependencies**: All latest stable versions
- **VIII. Delightful UI**: Spring animations for satisfying feel, 60fps patterns documented
