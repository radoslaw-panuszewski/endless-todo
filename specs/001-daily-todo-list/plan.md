# Implementation Plan: Daily Todo List

**Branch**: `001-daily-todo-list` | **Date**: 2026-01-17 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-daily-todo-list/spec.md`
**Updated**: 2026-01-18 - Added custom sections with drag-and-drop repositioning

## Summary

Implement a scrollable TODO list with day-based sections (TodoSection) and custom sections, satisfying completion animations, intelligent day suggestions, and drag-and-drop section reordering. The feature uses Kotlin Compose Multiplatform with DDD principles, local storage (no backend), and the Compose animation system for smooth 60fps interactions.

Key capabilities:
- **Date-based sections**: Ordered chronologically (Today, Tomorrow, Weekend, etc.)
- **Custom sections**: User-created sections without dates (e.g., "In my free time", "Someday")
- **Section positioning**: Custom sections positioned relative to date-based sections via linked list
- **Drag-and-drop reordering**: Long-press on custom section headers to reposition with smooth animations
- **Haptic feedback**: Date-based sections cannot be moved; haptic feedback + message shown on attempt

## Technical Context

**Language/Version**: Kotlin 2.3.0  
**Primary Dependencies**: Compose Multiplatform 1.10.0, Lifecycle ViewModel 2.9.6, Kotlinx Coroutines 1.10.2  
**Storage**: SQLDelight 2.2.1 (local SQLite, native driver for iOS, JDBC for JVM)  
**Testing**: kotlin-test, JUnit 4.13.2  
**Target Platform**: iOS (arm64, simulator), Desktop (JVM)  
**Project Type**: Multiplatform mobile/desktop app  
**Performance Goals**: 60fps animations for all transitions (per FR-018 and Constitution VIII)  
**Constraints**: Offline-capable (local storage only), responsive UI across screen sizes  
**Scale/Scope**: Single feature scope - daily todo list with 8 user stories (P1: 3, P2: 4, P3: 1)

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
│   │   ├── domain/                         # Domain layer (DDD) - flat structure
│   │   │   ├── TodoSection.kt              # Aggregate Root (mutable)
│   │   │   ├── TodoSectionId.kt            # Value object (inline class)
│   │   │   ├── TodoSectionType.kt          # Enum: DATE_BASED, CUSTOM
│   │   │   ├── TodoItem.kt                 # Value Object (immutable, no ID)
│   │   │   ├── DateRange.kt                # Value object
│   │   │   ├── DateLabelService.kt         # Human-friendly date formatting
│   │   │   └── TodoSectionRepository.kt    # Repository interface for aggregate root
│   │   ├── application/                    # Application layer - flat structure
│   │   │   ├── AddItemToSectionUseCase.kt
│   │   │   ├── CompleteItemUseCase.kt
│   │   │   ├── CreateSectionUseCase.kt
│   │   │   ├── CreateCustomSectionUseCase.kt
│   │   │   ├── MoveSectionUseCase.kt
│   │   │   ├── RenameSectionUseCase.kt
│   │   │   ├── DeleteSectionUseCase.kt
│   │   │   ├── MoveItemBetweenSectionsUseCase.kt
│   │   │   ├── ReorderItemWithinSectionUseCase.kt
│   │   │   └── GetAllSectionsUseCase.kt
│   │   ├── infrastructure/                 # Infrastructure layer
│   │   │   ├── SqlDelightTodoSectionRepository.kt
│   │   │   ├── InMemoryTodoSectionRepository.kt
│   │   │   └── HapticFeedback.kt           # expect/actual for haptic feedback
│   │   └── ui/                             # Presentation layer
│   │       ├── TodoItemRow.kt              # Single todo item with checkbox
│   │       ├── TodoSectionHeader.kt        # Section header with "+" button
│   │       ├── DraggableSectionHeader.kt   # Section header with long-press drag
│   │       ├── InlineTaskInput.kt          # Expandable task input field
│   │       ├── DaySuggestionPicker.kt      # Horizontal day/custom suggestion list
│   │       ├── AnimatedCheckbox.kt         # Satisfying checkbox animation
│   │       ├── ToastMessage.kt             # Brief popup message component
│   │       ├── DeleteConfirmationDialog.kt # Confirmation dialog for section deletion
│   │       ├── TodoListScreen.kt           # Main scrollable list screen
│   │       └── TodoListViewModel.kt        # UI state management
│   ├── androidMain/kotlin/dev/panuszewski/endlesstodo/
│   │   └── HapticFeedback.android.kt       # Android haptic implementation
│   ├── iosMain/kotlin/dev/panuszewski/endlesstodo/
│   │   ├── MainViewController.kt           # iOS entry, existing
│   │   └── HapticFeedback.ios.kt           # iOS haptic implementation
│   ├── jvmMain/kotlin/dev/panuszewski/endlesstodo/
│   │   ├── main.kt                         # Desktop entry, existing
│   │   └── HapticFeedback.jvm.kt           # Desktop no-op implementation
│   └── commonTest/kotlin/dev/panuszewski/endlesstodo/
│       ├── TodoListFeatureTest.kt          # Behavioral tests via entrypoints
│       └── CustomSectionFeatureTest.kt     # Custom section tests
```

**Structure Decision**: Using existing Kotlin Compose Multiplatform structure with DDD layering (flat packages):
- **domain/**: Pure Kotlin, no framework dependencies. All domain classes in one package (models, services, repository interface). TodoSection is mutable aggregate root, TodoItem is immutable value object.
- **application/**: Use cases orchestrating aggregate operations directly in package (no nested usecase/).
- **infrastructure/**: Implements domain interfaces with concrete storage solutions + platform-specific haptic feedback.
- **ui/**: Compose components, screens, and ViewModels all in one package.

## Complexity Tracking

> **No violations requiring justification. Design follows constitution principles.**

| Aspect | Decision | Rationale |
|--------|----------|-----------|
| DDD Structure | 4 layers (domain, application, infrastructure, ui) | User requested DDD principles; aligns with Constitution II (Clean Architecture) |
| Aggregate Root | TodoSection (mutable) owns TodoItems (immutable value objects) | Consistency boundary for concurrent modifications; items identified by index; supports future collaboration; enables custom sections |
| Section Ordering | Linked list via `nextSectionId` | DATE_BASED ordered by dateRange.start; CUSTOM sections use nextSectionId for positioning relative to each other |
| Storage Library | SQLDelight 2.2.1 | Type-safe SQL with queries; minimal footprint (2 deps); see research.md |
| Animation Approach | Compose built-in animations | No external library needed; Constitution VI compliant |
| Drag-and-Drop | Compose Foundation + pointer input | Long-press detection with drag gestures; lift animation + smooth repositioning |
| Haptic Feedback | Platform-specific expect/actual | Android: HapticFeedbackConstants; iOS: UIImpactFeedbackGenerator |

## Post-Design Constitution Re-Check

*Re-evaluated after Phase 1 design completion.*

| Principle | Status | Design Evidence |
|-----------|--------|-----------------|
| I. Clean Code | ✅ PASS | data-model.md defines self-documenting entities with behavior methods |
| II. Clean Architecture | ✅ PASS | TodoSectionRepository interface in domain/; SqlDelightTodoSectionRepository in infrastructure/ |
| III. Mock-Free Testing | ✅ PASS | InMemoryTodoSectionRepository fake defined; tests use real Flow behavior |
| IV. No Unit Tests | ✅ PASS | Tests through ViewModel entrypoints only (see quickstart.md) |
| V. Behavioral Testing | ✅ PASS | Test assertions on uiState.value.sections, not internal state |
| VI. Minimal Dependencies | ✅ PASS | Only 3 new deps: SQLDelight runtime, driver, kotlinx-datetime (all justified). Haptic feedback uses platform APIs, no new deps. |
| VII. Latest Dependencies | ✅ PASS | SQLDelight 2.2.1, kotlinx-datetime 0.6.1 (latest stable) |
| VIII. Delightful UI | ✅ PASS | research.md documents Spring animations for checkbox/movement, 60fps patterns. Drag-and-drop uses lift effect + smooth repositioning animation. |

**Final Gate Status**: PASS - Design compliant with all constitution principles.

## User Story Coverage

| Story | Priority | Description | Key Components |
|-------|----------|-------------|----------------|
| US-1 | P1 | View and Manage Today's Tasks | TodoListScreen, TodoSectionHeader, TodoItemRow |
| US-2 | P1 | Create New Tasks | InlineTaskInput, +/X rotation animation |
| US-3 | P1 | Complete Tasks with Satisfying Feedback | AnimatedCheckbox, falling animation |
| US-4 | P2 | Human-Friendly Day Headers | DateLabelService |
| US-5 | P2 | Create New Day Sections | DaySuggestionPicker, CreateSectionUseCase |
| US-6 | P2 | Create Custom Sections | DaySuggestionPicker ("Custom" option), CreateCustomSectionUseCase, inline header editing |
| US-6b | P2 | Rename Custom Sections | RenameSectionUseCase, tappable header name |
| US-6c | P2 | Delete Custom Sections | DeleteSectionUseCase, DeleteConfirmationDialog, long-press context menu |
| US-7 | P2 | Position Custom Sections | DraggableSectionHeader, MoveSectionUseCase, HapticFeedback, ToastMessage |
| US-8 | P3 | Only Show Days with Content | GetAllSectionsUseCase (filtering) |

## Key Functional Requirements

### Custom Sections (FR-020 to FR-038)

| Requirement | Implementation |
|-------------|----------------|
| FR-020: Create custom sections without dates | `CreateCustomSectionUseCase`, `TodoSection.custom()` factory |
| FR-021: Position relative to date-based | `nextSectionId` linked list in TodoSection |
| FR-022: Date-based ordered chronologically | `dateRange.start` sorting in ordering algorithm |
| FR-023: Custom sections between date-based | Ordering algorithm inserts CUSTOM after anchor |
| FR-024: Persist ordering | `nextSectionId` stored in SQLDelight |
| FR-025: Long-press drag-and-drop | `DraggableSectionHeader` with pointer input |
| FR-026: Animate drag-and-drop | Lift effect (scale + shadow) + smooth repositioning |
| FR-027: Haptic feedback on date-based | `HapticFeedback` expect/actual + `ToastMessage` |
| FR-028: Rename custom sections | `RenameSectionUseCase` |
| FR-029: Delete custom sections | `DeleteSectionUseCase` with cascade |
