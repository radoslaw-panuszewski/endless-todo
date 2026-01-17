# Quickstart: Daily Todo List

**Feature**: 001-daily-todo-list  
**Date**: 2026-01-17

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

**TodoItem.sq**:
```sql
CREATE TABLE TodoItemEntity (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    isCompleted INTEGER NOT NULL DEFAULT 0,
    startDate TEXT NOT NULL,
    endDate TEXT NOT NULL,
    createdAt TEXT NOT NULL
);

CREATE INDEX idx_todo_dates ON TodoItemEntity(startDate, endDate);

selectAll:
SELECT * FROM TodoItemEntity ORDER BY isCompleted ASC, createdAt ASC;

selectById:
SELECT * FROM TodoItemEntity WHERE id = ?;

upsert:
INSERT OR REPLACE INTO TodoItemEntity(id, title, isCompleted, startDate, endDate, createdAt)
VALUES (?, ?, ?, ?, ?, ?);

deleteById:
DELETE FROM TodoItemEntity WHERE id = ?;
```

### 3. Create Package Structure

```
composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/
├── domain/
│   ├── model/
│   │   ├── TodoItemId.kt
│   │   ├── DateRange.kt
│   │   ├── TodoItem.kt
│   │   └── TodoSection.kt
│   ├── repository/
│   │   └── TodoRepository.kt
│   └── service/
│       └── TodoSectionFactory.kt
├── application/
│   └── usecase/
│       ├── AddTodoUseCase.kt
│       ├── CompleteTodoUseCase.kt
│       └── GetTodoSectionsUseCase.kt
├── infrastructure/
│   ├── persistence/
│   │   ├── SqlDelightTodoRepository.kt
│   │   └── InMemoryTodoRepository.kt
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
| `domain/model/TodoItem.kt` | Core entity with business rules |
| `domain/repository/TodoRepository.kt` | Repository interface (port) |
| `infrastructure/persistence/SqlDelightTodoRepository.kt` | SQLDelight implementation |
| `domain/service/TodoSectionFactory.kt` | Groups items into day sections |
| `ui/viewmodel/TodoListViewModel.kt` | UI state management |
| `ui/screen/TodoListScreen.kt` | Main scrollable list |
| `ui/component/AnimatedCheckbox.kt` | Satisfying checkbox animation |

## Constitution Compliance Checklist

Before submitting code, verify:

- [ ] No inline comments (except JavaDoc on public interfaces)
- [ ] Private methods in top-to-bottom call order
- [ ] Domain layer has no infrastructure imports
- [ ] Tests use FakeTodoRepository, not mocks
- [ ] Tests assert on observable behavior, not internal state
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
