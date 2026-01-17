# Quickstart: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17  
**Updated**: 2026-01-17 - TodoSection as Aggregate Root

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
    sortOrder INTEGER NOT NULL,
    createdAt TEXT NOT NULL
);

CREATE INDEX idx_section_sort ON TodoSectionEntity(sortOrder);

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

-- Section queries
selectAllSections:
SELECT * FROM TodoSectionEntity ORDER BY sortOrder ASC;

selectSectionById:
SELECT * FROM TodoSectionEntity WHERE id = ?;

upsertSection:
INSERT OR REPLACE INTO TodoSectionEntity(id, name, startDate, endDate, type, sortOrder, createdAt)
VALUES (?, ?, ?, ?, ?, ?, ?);

deleteSectionById:
DELETE FROM TodoSectionEntity WHERE id = ?;

-- Item queries (always scoped to section)
selectItemsBySection:
SELECT * FROM TodoItemEntity WHERE sectionId = ? ORDER BY isCompleted ASC, sortOrder ASC;

upsertItem:
INSERT OR REPLACE INTO TodoItemEntity(id, sectionId, title, isCompleted, sortOrder, createdAt)
VALUES (?, ?, ?, ?, ?, ?);

deleteItemById:
DELETE FROM TodoItemEntity WHERE id = ?;
```

### 3. Create Package Structure

```
composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/
├── domain/
│   ├── model/
│   │   ├── TodoSection.kt           # Aggregate Root
│   │   ├── TodoSectionId.kt
│   │   ├── TodoSectionType.kt
│   │   ├── TodoItem.kt              # Entity within aggregate
│   │   ├── TodoItemId.kt
│   │   └── DateRange.kt
│   ├── repository/
│   │   └── TodoSectionRepository.kt # Repository for aggregate root only
│   └── service/
│       └── DateLabelService.kt
├── application/
│   └── usecase/
│       ├── AddItemToSectionUseCase.kt
│       ├── CompleteItemUseCase.kt
│       ├── CreateSectionUseCase.kt
│       ├── MoveItemBetweenSectionsUseCase.kt
│       └── GetAllSectionsUseCase.kt
├── infrastructure/
│   ├── persistence/
│   │   ├── SqlDelightTodoSectionRepository.kt
│   │   └── InMemoryTodoSectionRepository.kt
│   └── di/
│       └── AppDependencies.kt
└── ui/
    ├── viewmodel/
    │   └── TodoListViewModel.kt
    ├── screen/
    │   └── TodoListScreen.kt
    └── component/
        ├── AnimatedCheckbox.kt
        ├── TodoItemRow.kt
        ├── TodoSectionHeader.kt
        ├── InlineTaskInput.kt
        └── DaySuggestionPicker.kt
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
| `domain/model/TodoSection.kt` | Aggregate root - owns TodoItems, enforces consistency |
| `domain/model/TodoItem.kt` | Entity within aggregate - accessed only through section |
| `domain/repository/TodoSectionRepository.kt` | Repository interface for aggregate root |
| `infrastructure/persistence/SqlDelightTodoSectionRepository.kt` | SQLDelight implementation |
| `domain/service/DateLabelService.kt` | Human-friendly date label generation |
| `ui/viewmodel/TodoListViewModel.kt` | UI state management |
| `ui/screen/TodoListScreen.kt` | Main scrollable list |
| `ui/component/AnimatedCheckbox.kt` | Satisfying checkbox animation |

## Aggregate Pattern Quick Reference

```kotlin
// All item operations go through the aggregate root
val section = repository.getById(sectionId)

// Add item
val updated = section.addItem("Buy milk")
repository.save(updated)

// Complete item
val updated = section.completeItem(itemId)
repository.save(updated)

// WRONG: Never access items directly
// val item = itemRepository.getById(itemId)  // No such repository!
```

## Constitution Compliance Checklist

Before submitting code, verify:

- [ ] No inline comments (except JavaDoc on public interfaces)
- [ ] Private methods in top-to-bottom call order
- [ ] Domain layer has no infrastructure imports
- [ ] Tests use InMemoryTodoSectionRepository, not mocks
- [ ] Tests assert on observable behavior (uiState), not internal state
- [ ] All item operations go through TodoSection aggregate
- [ ] All animations maintain 60fps (test on real device)
- [ ] New dependencies justified in PR description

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
