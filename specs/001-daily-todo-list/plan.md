# Implementation Plan: Daily Todo List

**Branch**: `001-daily-todo-list` | **Date**: 2026-01-17 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-daily-todo-list/spec.md`

## Summary

Implement a scrollable TODO list with day-based sections (TodoSection), satisfying completion animations, and intelligent day suggestions. The feature uses Kotlin Compose Multiplatform with DDD principles, local storage (no backend), and the Compose animation system for smooth 60fps interactions.

## Technical Context

**Language/Version**: Kotlin 2.3.0  
**Primary Dependencies**: Compose Multiplatform 1.10.0, Lifecycle ViewModel 2.9.6, Kotlinx Coroutines 1.10.2  
**Storage**: SQLDelight 2.2.1 (local SQLite, native driver for iOS, JDBC for JVM)  
**Testing**: kotlin-test, JUnit 4.13.2  
**Target Platform**: iOS (arm64, simulator), Desktop (JVM)  
**Project Type**: Multiplatform mobile/desktop app  
**Performance Goals**: 60fps animations for all transitions (per FR-018 and Constitution VIII)  
**Constraints**: Offline-capable (local storage only), responsive UI across screen sizes  
**Scale/Scope**: Single feature scope - daily todo list with ~6 user stories

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| I. Clean Code | ✅ COMPLIANT | Self-documenting code, no inline comments, top-to-bottom method ordering |
| II. Clean Architecture | ✅ COMPLIANT | Domain layer (TodoItem, TodoSection) independent of infrastructure (storage). DDD principles enforced per user request |
| III. Mock-Free Testing | ✅ COMPLIANT | Will use faked implementations (in-memory storage) for tests |
| IV. No Unit Tests | ✅ COMPLIANT | Tests via application entrypoints (Compose UI tests, ViewModel interactions) |
| V. Behavioral Testing | ✅ COMPLIANT | Assert on observable UI state and outputs |
| VI. Minimal Dependencies | ✅ COMPLIANT | SQLDelight justified for structured data with queries (see research.md) |
| VII. Latest Dependencies | ✅ COMPLIANT | Using Kotlin 2.3.0, Compose 1.10.0, latest versions |
| VIII. Delightful UI (NON-NEGOTIABLE) | ✅ CRITICAL FOCUS | 60fps animations, checkbox tick animation, falling completed tasks, smooth transitions |

**Gate Status**: PASS

## Project Structure

### Documentation (this feature)

```text
specs/001-daily-todo-list/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output (N/A - no backend)
└── tasks.md             # Phase 2 output (created by /speckit.tasks)
```

### Source Code (repository root)

```text
composeApp/
├── src/
│   ├── commonMain/kotlin/dev/panuszewski/endlesstodo/
│   │   ├── App.kt                          # Entry point, existing
│   │   ├── domain/                         # Domain layer (DDD)
│   │   │   ├── model/
│   │   │   │   ├── TodoSection.kt          # Aggregate Root - owns items
│   │   │   │   ├── TodoSectionId.kt        # Value object (inline class)
│   │   │   │   ├── TodoSectionType.kt      # Enum: DATE_BASED, CUSTOM
│   │   │   │   ├── TodoItem.kt             # Entity within aggregate
│   │   │   │   ├── TodoItemId.kt           # Value object (inline class)
│   │   │   │   └── DateRange.kt            # Value object
│   │   │   ├── service/
│   │   │   │   └── DateLabelService.kt     # Human-friendly date formatting
│   │   │   └── repository/
│   │   │       └── TodoSectionRepository.kt # Repository for aggregate root
│   │   ├── application/                    # Application layer
│   │   │   └── usecase/
│   │   │       ├── AddItemToSectionUseCase.kt
│   │   │       ├── CompleteItemUseCase.kt
│   │   │       ├── CreateSectionUseCase.kt
│   │   │       ├── MoveItemBetweenSectionsUseCase.kt
│   │   │       └── GetAllSectionsUseCase.kt
│   │   ├── infrastructure/                 # Infrastructure layer
│   │   │   └── persistence/
│   │   │       ├── SqlDelightTodoSectionRepository.kt
│   │   │       └── InMemoryTodoSectionRepository.kt
│   │   └── ui/                             # Presentation layer
│   │       ├── components/
│   │       │   ├── TodoItemRow.kt          # Single todo item with checkbox
│   │       │   ├── TodoSectionHeader.kt    # Section header with "+" button
│   │       │   ├── InlineTaskInput.kt      # Expandable task input field
│   │       │   ├── DaySuggestionPicker.kt  # Horizontal day suggestion list
│   │       │   └── AnimatedCheckbox.kt     # Satisfying checkbox animation
│   │       ├── screen/
│   │       │   └── TodoListScreen.kt       # Main scrollable list screen
│   │       └── viewmodel/
│   │           └── TodoListViewModel.kt    # UI state management
│   ├── commonTest/kotlin/dev/panuszewski/endlesstodo/
│   │   └── TodoListFeatureTest.kt          # Behavioral tests via entrypoints
│   ├── iosMain/kotlin/dev/panuszewski/endlesstodo/
│   │   └── MainViewController.kt           # iOS entry, existing
│   └── jvmMain/kotlin/dev/panuszewski/endlesstodo/
│       └── main.kt                         # Desktop entry, existing
```

**Structure Decision**: Using existing Kotlin Compose Multiplatform structure with DDD layering:
- **domain/**: Pure Kotlin, no framework dependencies. TodoSection is the aggregate root owning TodoItems.
- **application/**: Use cases orchestrating aggregate operations
- **infrastructure/**: Implements domain interfaces with concrete storage solutions
- **ui/**: Compose components, screens, and ViewModels

## Complexity Tracking

> **No violations requiring justification. Design follows constitution principles.**

| Aspect | Decision | Rationale |
|--------|----------|-----------|
| DDD Structure | 4 layers (domain, application, infrastructure, ui) | User requested DDD principles; aligns with Constitution II (Clean Architecture) |
| Aggregate Root | TodoSection owns TodoItems | Consistency boundary for concurrent modifications; supports future collaboration; enables custom sections |
| Storage Library | SQLDelight 2.2.1 | Type-safe SQL with queries; minimal footprint (2 deps); see research.md |
| Animation Approach | Compose built-in animations | No external library needed; Constitution VI compliant |

## Post-Design Constitution Re-Check

*Re-evaluated after Phase 1 design completion.*

| Principle | Status | Design Evidence |
|-----------|--------|-----------------|
| I. Clean Code | ✅ PASS | data-model.md defines self-documenting entities with behavior methods |
| II. Clean Architecture | ✅ PASS | TodoSectionRepository interface in domain/; SqlDelightTodoSectionRepository in infrastructure/ |
| III. Mock-Free Testing | ✅ PASS | InMemoryTodoSectionRepository fake defined; tests use real Flow behavior |
| IV. No Unit Tests | ✅ PASS | Tests through ViewModel entrypoints only (see quickstart.md) |
| V. Behavioral Testing | ✅ PASS | Test assertions on uiState.value.sections, not internal state |
| VI. Minimal Dependencies | ✅ PASS | Only 3 new deps: SQLDelight runtime, driver, kotlinx-datetime (all justified) |
| VII. Latest Dependencies | ✅ PASS | SQLDelight 2.2.1, kotlinx-datetime 0.6.1 (latest stable) |
| VIII. Delightful UI | ✅ PASS | research.md documents Spring animations for checkbox/movement, 60fps patterns |

**Final Gate Status**: PASS - Design compliant with all constitution principles.
