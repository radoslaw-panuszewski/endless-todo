# Quickstart: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17  
**Updated**: 2026-01-18 - Added custom sections with drag-and-drop repositioning

## Prerequisites

- JDK 17+ installed
- Xcode 15+ (for iOS development)
- IntelliJ IDEA or Android Studio with Kotlin Multiplatform plugin

## Project Setup

### 1. Add SQLDelight Plugin

**build.gradle.kts** (project root):
```kotlin
plugins {
    // ... existing plugins
    id("app.cash.sqldelight") version "2.2.1" apply false
}
```

**composeApp/build.gradle.kts**:
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    id("app.cash.sqldelight")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ... existing deps
            implementation("app.cash.sqldelight:runtime:2.2.1")
            implementation("app.cash.sqldelight:coroutines-extensions:2.2.1")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
        }
        iosMain.dependencies {
            implementation("app.cash.sqldelight:native-driver:2.2.1")
        }
        jvmMain.dependencies {
            implementation("app.cash.sqldelight:sqlite-driver:2.2.1")
        }
    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("dev.panuszewski.endlesstodo.db")
        }
    }
}
```

### 2. Create SQLDelight Schema

Create directory: `composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/`

**Schema.sq**:
```sql
-- TodoSection table (Aggregate Root)
CREATE TABLE TodoSectionEntity (
    id TEXT NOT NULL PRIMARY KEY,
    name TEXT NOT NULL,
    startDate TEXT,
    endDate TEXT,
    type TEXT NOT NULL,
    nextSectionId TEXT,
    createdAt TEXT NOT NULL,
    FOREIGN KEY (nextSectionId) REFERENCES TodoSectionEntity(id) ON DELETE SET NULL
);

CREATE INDEX idx_section_dates ON TodoSectionEntity(startDate, endDate);
CREATE INDEX idx_section_next ON TodoSectionEntity(nextSectionId);

-- TodoItem table (owned by TodoSection)
CREATE TABLE TodoItemEntity (
    sectionId TEXT NOT NULL,
    position INTEGER NOT NULL,
    title TEXT NOT NULL,
    isCompleted INTEGER NOT NULL DEFAULT 0,
    createdAt TEXT NOT NULL,
    PRIMARY KEY (sectionId, position),
    FOREIGN KEY (sectionId) REFERENCES TodoSectionEntity(id) ON DELETE CASCADE
);

CREATE INDEX idx_item_section ON TodoItemEntity(sectionId);

-- Section queries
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

-- Item queries (always scoped to section)
selectItemsBySection:
SELECT * FROM TodoItemEntity WHERE sectionId = ? ORDER BY position ASC;

insertItem:
INSERT INTO TodoItemEntity(sectionId, position, title, isCompleted, createdAt)
VALUES (?, ?, ?, ?, ?);

updateItem:
UPDATE TodoItemEntity SET title = ?, isCompleted = ? WHERE sectionId = ? AND position = ?;

deleteItem:
DELETE FROM TodoItemEntity WHERE sectionId = ? AND position = ?;

deleteAllItemsBySection:
DELETE FROM TodoItemEntity WHERE sectionId = ?;
```

### 3. Create Package Structure

```
composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/
├── domain/                              # Flat - all domain classes directly
│   ├── TodoSection.kt                   # Aggregate Root (mutable)
│   ├── TodoSectionId.kt
│   ├── TodoSectionType.kt
│   ├── TodoItem.kt                      # Value Object (immutable)
│   ├── DateRange.kt
│   ├── DateLabelService.kt
│   └── TodoSectionRepository.kt         # Repository interface
├── application/                         # Flat - all use cases directly
│   ├── AddItemToSectionUseCase.kt
│   ├── CompleteItemUseCase.kt
│   ├── CreateSectionUseCase.kt
│   ├── CreateCustomSectionUseCase.kt
│   ├── MoveSectionUseCase.kt
│   ├── RenameSectionUseCase.kt
│   ├── DeleteSectionUseCase.kt
│   ├── MoveItemBetweenSectionsUseCase.kt
│   ├── GetAllSectionsUseCase.kt
│   └── AppDependencies.kt
├── infrastructure/                      # Flat
│   ├── SqlDelightTodoSectionRepository.kt
│   ├── InMemoryTodoSectionRepository.kt
│   └── HapticFeedback.kt                # expect declaration
└── ui/                                  # Flat
    ├── TodoListScreen.kt
    ├── TodoListViewModel.kt
    ├── AnimatedCheckbox.kt
    ├── TodoItemRow.kt
    ├── TodoSectionHeader.kt
    ├── DraggableSectionHeader.kt        # Long-press drag-and-drop
    ├── InlineTaskInput.kt
    ├── InlineSectionNameInput.kt        # Custom section name input
    ├── DaySuggestionPicker.kt
    └── ToastMessage.kt                  # Brief popup for "can't move" message

composeApp/src/androidMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/
└── HapticFeedback.android.kt            # Android actual implementation

composeApp/src/iosMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/
└── HapticFeedback.ios.kt                # iOS actual implementation

composeApp/src/jvmMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/
└── HapticFeedback.jvm.kt                # Desktop no-op implementation
```

## Running the App

### Desktop (JVM)
```bash
./gradlew :composeApp:run
```

### iOS Simulator
```bash
./gradlew :composeApp:iosSimulatorArm64Test
# Or open in Xcode: iosApp/iosApp.xcodeproj
```

## Development Workflow

### 1. Run Tests
```bash
# All tests
./gradlew :composeApp:allTests

# Desktop tests only
./gradlew :composeApp:jvmTest

# iOS tests
./gradlew :composeApp:iosSimulatorArm64Test
```

### 2. Hot Reload (Desktop)
The project has Compose Hot Reload enabled. Changes to composables will auto-refresh.

### 3. Database Regeneration
After modifying `.sq` files:
```bash
./gradlew :composeApp:generateCommonMainAppDatabaseInterface
```

## Key Implementation Files

| File | Purpose |
|------|---------|
| `domain/TodoSection.kt` | Aggregate root (mutable) - owns TodoItems, enforces consistency |
| `domain/TodoItem.kt` | Value object (immutable) - accessed only through section |
| `domain/TodoSectionType.kt` | Enum: DATE_BASED vs CUSTOM |
| `domain/TodoSectionRepository.kt` | Repository interface for aggregate root |
| `infrastructure/SqlDelightTodoSectionRepository.kt` | SQLDelight implementation |
| `infrastructure/HapticFeedback.kt` | expect/actual for haptic feedback |
| `domain/DateLabelService.kt` | Human-friendly date label generation |
| `application/MoveSectionUseCase.kt` | Handles drag-and-drop section repositioning |
| `application/CreateCustomSectionUseCase.kt` | Creates custom sections at specified position |
| `ui/TodoListViewModel.kt` | UI state management |
| `ui/TodoListScreen.kt` | Main scrollable list |
| `ui/AnimatedCheckbox.kt` | Satisfying checkbox animation |
| `ui/DraggableSectionHeader.kt` | Long-press drag-and-drop for sections |
| `ui/ToastMessage.kt` | Brief popup message (e.g., "Date sections can't be moved") |

## Aggregate Pattern Quick Reference

```kotlin
// TodoSection is mutable - operations modify in place
val section = repository.getById(sectionId)

// Add item (items identified by index, not ID)
section.addItem("Buy milk")
repository.save(section)

// Complete item by index
section.completeItem(index = 0)
repository.save(section)

// Create custom section after "Today" using linked list
val todaySection = repository.getById(todaySectionId)
val customSection = TodoSection.custom(name = "In my free time")

// Update linked list: customSection points to what Today pointed to
if (todaySection.nextSectionId != null) {
    customSection.placeRightAfter(todaySection.nextSectionId!!)
} else {
    customSection.removeSectionAfter()
}
todaySection.placeRightAfter(customSection.id)

repository.save(customSection)
repository.save(todaySection)

// WRONG: Never access items directly or by ID
// val item = itemRepository.getById(itemId)  // No such repository!
// section.completeItem(itemId)               // No item IDs!
```

## Section Ordering Quick Reference

```kotlin
// DATE_BASED sections: ordered by dateRange.start (chronologically)
// CUSTOM sections: positioned via nextSectionId linked list

// Display order algorithm:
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

## Constitution Compliance Checklist

Before submitting code, verify:

- [ ] No inline comments (except JavaDoc on public interfaces)
- [ ] Private methods in top-to-bottom call order
- [ ] Domain layer has no infrastructure imports
- [ ] Tests use InMemoryTodoSectionRepository, not mocks
- [ ] Tests assert on observable behavior (uiState), not internal state
- [ ] All item operations go through TodoSection aggregate (by index, not ID)
- [ ] TodoItem is immutable value object (no ID field)
- [ ] All animations maintain 60fps (test on real device)
- [ ] New dependencies justified in PR description
- [ ] Custom section ordering persists correctly via nextSectionId
- [ ] Drag-and-drop only works on CUSTOM sections
- [ ] Haptic feedback + message shown when attempting to drag DATE_BASED section

## Useful Commands

```bash
# Format code
./gradlew ktfmtFormat

# Build without running
./gradlew :composeApp:assemble

# Clean build
./gradlew clean :composeApp:assemble

# Generate database code
./gradlew :composeApp:generateCommonMainAppDatabaseInterface
```
