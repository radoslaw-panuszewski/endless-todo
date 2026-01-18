# Tasks: Daily Todo List

**Input**: Design documents from `/specs/001-daily-todo-list/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Tests**: TDD approach enabled. Each user story includes test tasks that MUST be written FIRST and verified to FAIL before implementation.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Compose Multiplatform**: `composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/`
- **iOS Specific**: `composeApp/src/iosMain/kotlin/dev/panuszewski/endlesstodo/`
- **JVM Specific**: `composeApp/src/jvmMain/kotlin/dev/panuszewski/endlesstodo/`
- **SQLDelight**: `composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization, dependencies, and database schema

- [ ] T001 Add SQLDelight plugin to build.gradle.kts (project root)
- [ ] T002 Add SQLDelight runtime, coroutines-extensions, and kotlinx-datetime dependencies to composeApp/build.gradle.kts
- [ ] T003 [P] Add SQLDelight native-driver dependency for iosMain in composeApp/build.gradle.kts
- [ ] T004 [P] Add SQLDelight sqlite-driver dependency for jvmMain in composeApp/build.gradle.kts
- [ ] T005 Configure SQLDelight database "AppDatabase" with package dev.panuszewski.endlesstodo.db in composeApp/build.gradle.kts
- [ ] T006 Create SQLDelight schema file at composeApp/src/commonMain/sqldelight/dev/panuszewski/endlesstodo/Schema.sq with TodoSectionEntity and TodoItemEntity tables per data-model.md
- [ ] T007 Run Gradle to generate database interface and verify compilation succeeds

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core domain entities, repository interface, and infrastructure that MUST be complete before ANY user story can be implemented

**CRITICAL**: No user story work can begin until this phase is complete

- [ ] T008 [P] Create TodoSectionId inline value class in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/TodoSectionId.kt
- [ ] T009 [P] Create TodoSectionType enum (DATE_BASED, CUSTOM) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/TodoSectionType.kt
- [ ] T010 [P] Create DateRange value object with factory methods in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/DateRange.kt
- [ ] T011 [P] Create TodoItem value object (immutable) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/TodoItem.kt
- [ ] T012 Create TodoSection aggregate root (mutable) with item operations and ordering methods in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/TodoSection.kt
- [ ] T013 Create TodoSectionRepository interface in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/TodoSectionRepository.kt
- [ ] T014 Implement SqlDelightTodoSectionRepository in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/SqlDelightTodoSectionRepository.kt
- [ ] T015 [P] Implement InMemoryTodoSectionRepository (for testing) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/InMemoryTodoSectionRepository.kt
- [ ] T016 Create platform database drivers: createDatabase() expect/actual functions for iOS and JVM
- [ ] T017 Create AppDependencies composition root in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/AppDependencies.kt

**Checkpoint**: Foundation ready - user story implementation can now begin

---

## Phase 3: User Story 1 - View and Manage Today's Tasks (Priority: P1)

**Goal**: Display "Today" section with empty task list on first app launch; show scrollable list of tasks for today

**Independent Test**: Open the app and verify "Today" section appears with proper header formatting and tasks are displayed in a scrollable list

### Implementation for User Story 1

- [ ] T018 [P] [US1] Create GetAllSectionsUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/GetAllSectionsUseCase.kt
- [ ] T019 [P] [US1] Create TodoSectionUiModel and TodoItemUiModel data classes in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoListUiModels.kt
- [ ] T020 [US1] Create TodoListViewModel with uiState Flow in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoListViewModel.kt
- [ ] T021 [P] [US1] Create TodoSectionHeader composable (displays section name, no "+" button yet) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoSectionHeader.kt
- [ ] T022 [P] [US1] Create TodoItemRow composable (displays task title, placeholder checkbox) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoItemRow.kt
- [ ] T023 [US1] Create TodoListScreen composable with LazyColumn displaying sections and items in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoListScreen.kt
- [ ] T024 [US1] Integrate TodoListScreen into App.kt entry point in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/App.kt
- [ ] T025 [US1] Add logic to create "Today" section on first app launch if no sections exist

**Checkpoint**: User Story 1 complete - "Today" section visible with task list

---

## Phase 4: User Story 2 - Create New Tasks (Priority: P1)

**Goal**: Allow users to add tasks via "+" button that reveals inline text field with +/X rotation animation

**Independent Test**: Tap "+" next to section header, type task title, press Enter - verify task appears in list with smooth animation

### Implementation for User Story 2

- [ ] T026 [P] [US2] Create AddItemToSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/AddItemToSectionUseCase.kt
- [ ] T027 [P] [US2] Create InlineTaskInput composable with text field and keyboard focus in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/InlineTaskInput.kt
- [ ] T028 [US2] Update TodoSectionHeader to include "+" button that rotates to "X" with animateFloatAsState in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/TodoSectionHeader.kt
- [ ] T029 [US2] Add expandedInputSectionId state to TodoListViewModel for tracking which section has input expanded
- [ ] T030 [US2] Integrate InlineTaskInput with AnimatedVisibility (expandVertically) in TodoListScreen
- [ ] T031 [US2] Connect onAddTask callback from InlineTaskInput through ViewModel to AddItemToSectionUseCase
- [ ] T032 [US2] Add item insertion animation using animateItemPlacement with Spring specs in LazyColumn

**Checkpoint**: User Story 2 complete - can add tasks via inline input with animations

---

## Phase 5: User Story 3 - Complete Tasks with Satisfying Feedback (Priority: P1)

**Goal**: Checkbox tick animation and task falling to bottom with smooth 60fps animations

**Independent Test**: Tap checkbox on incomplete task - verify tick animates in, task smoothly falls to bottom of section

### Implementation for User Story 3

- [ ] T033 [P] [US3] Create CompleteItemUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/CompleteItemUseCase.kt
- [ ] T034 [US3] Create AnimatedCheckbox composable with Canvas path drawing and Spring animation in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/AnimatedCheckbox.kt
- [ ] T035 [US3] Integrate AnimatedCheckbox into TodoItemRow replacing placeholder checkbox
- [ ] T036 [US3] Add onToggleComplete callback to TodoListViewModel connecting to CompleteItemUseCase
- [ ] T037 [US3] Configure animateItemPlacement with Spring(DampingRatioLowBouncy, StiffnessLow) for falling animation
- [ ] T038 [US3] Ensure LazyColumn items have stable keys (section.id + item.index) for proper animation

**Checkpoint**: User Story 3 complete - satisfying checkbox animation and falling task movement at 60fps

---

## Phase 6: User Story 4 - Human-Friendly Day Headers (Priority: P2)

**Goal**: Display "Today", "Tomorrow", weekday names instead of dates based on relative date logic

**Independent Test**: Create sections for various dates and verify headers display correct human-friendly names (Today, Tomorrow, Wednesday, Last Monday, etc.)

### Tests for User Story 4

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T039 [P] [US4] Write behavioral test for DateLabelService: today returns "Today" in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/DateLabelServiceTest.kt
- [ ] T040 [P] [US4] Write behavioral test for DateLabelService: tomorrow, day after tomorrow, yesterday, day before yesterday cases
- [ ] T041 [P] [US4] Write behavioral test for DateLabelService: weekday names (3-6 days future), "Last [weekday]" (3-7 days past)
- [ ] T042 [P] [US4] Write behavioral test for DateLabelService: "Month, Dayth" format (>7 days), year included for different year

### Implementation for User Story 4

- [ ] T043 [US4] Create DateLabelService in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/domain/DateLabelService.kt with getDisplayName(dateRange: DateRange, today: LocalDate) method implementing all naming rules from spec.md
- [ ] T044 [US4] Update GetAllSectionsUseCase to use DateLabelService for DATE_BASED section display names
- [ ] T045 [US4] Add Lifecycle observer to TodoListViewModel to refresh date labels when app returns to foreground
- [ ] T046 [US4] Handle midnight rollover: schedule date label refresh at midnight or detect date change on next user interaction

**Checkpoint**: User Story 4 complete - all date-based sections show human-friendly names, refresh on app resume and midnight rollover

---

## Phase 7: User Story 5 - Create New Day Sections (Priority: P2)

**Goal**: "+" button after sections expands to day suggestions (Tomorrow, Weekend, weekday names); selecting creates new chronologically-ordered section

**Independent Test**: Tap "+" after Today section, verify suggestions appear with animation, select one, verify new section appears in correct chronological position

### Tests for User Story 5

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T047 [P] [US5] Write behavioral test for CreateSectionUseCase: creates DATE_BASED section with correct dateRange in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/CreateSectionUseCaseTest.kt
- [ ] T048 [P] [US5] Write behavioral test for day suggestion generation: excludes existing dates, starts from next day after section

### Implementation for User Story 5

- [ ] T049 [P] [US5] Create CreateSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/CreateSectionUseCase.kt
- [ ] T050 [US5] Create DaySuggestionPicker composable with horizontal list and AnimatedVisibility (expandHorizontally) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/DaySuggestionPicker.kt
- [ ] T051 [US5] Implement day suggestion generation logic: start from next day after section, exclude existing dates, include "Weekend" option
- [ ] T052 [US5] Add expandedSuggestionSectionId state to TodoListViewModel
- [ ] T053 [US5] Integrate DaySuggestionPicker after each section in TodoListScreen (show only when gap exists)
- [ ] T054 [US5] Add canAddDayAfter computed property to TodoSectionUiModel based on gaps between sections
- [ ] T055 [US5] Connect suggestion selection to CreateSectionUseCase and collapse picker
- [ ] T056 [US5] Collapse suggestion list when user scrolls the TodoListScreen

**Checkpoint**: User Story 5 complete - can add new date-based sections via suggestion picker

---

## Phase 8: User Story 6 - Create Custom Sections (Priority: P2)

**Goal**: Allow creating custom sections without dates (e.g., "In my free time") via suggestion picker + name input

**Independent Test**: Tap "+" after a section, select "Custom Section", enter name, verify custom section appears and persists

### Tests for User Story 6

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T057 [P] [US6] Write behavioral test for CreateCustomSectionUseCase: creates CUSTOM section with name and null dateRange in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/CreateCustomSectionUseCaseTest.kt
- [ ] T058 [P] [US6] Write behavioral test for custom section positioning: section placed after anchor section
- [ ] T059 [P] [US6] Write behavioral test for custom section discard: section not saved if name is empty

### Implementation for User Story 6

- [ ] T060 [P] [US6] Create CreateCustomSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/CreateCustomSectionUseCase.kt
- [ ] T061 [US6] Add "Custom" option as the LAST item in DaySuggestionPicker suggestions (always present per FR-034)
- [ ] T062 [US6] Add pendingCustomSectionAfterSectionId state to TodoListViewModel for tracking unsaved custom section location
- [ ] T063 [US6] When "Custom" is selected: collapse suggestions, rotate "+" to "X", immediately show new section with empty editable header and keyboard focus
- [ ] T064 [US6] Handle custom section name confirmation (Enter/Return): save section via CreateCustomSectionUseCase, rotate "X" back to "+"
- [ ] T065 [US6] Handle custom section discard (tap "X" or tap outside without name): remove unsaved section, rotate "X" back to "+" (per FR-036)

**Checkpoint**: User Story 6 complete - can create custom sections with immediate inline naming

---

## Phase 8b: User Story 6b - Rename Custom Sections (Priority: P2)

**Goal**: Allow users to rename custom sections by tapping on the header name

**Independent Test**: Tap on custom section header name, edit text, confirm - verify name updates and persists

### Tests for User Story 6b

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T066 [P] [US6b] Write behavioral test for RenameSectionUseCase: renames CUSTOM section in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/RenameSectionUseCaseTest.kt
- [ ] T067 [P] [US6b] Write behavioral test for RenameSectionUseCase: rejects renaming DATE_BASED sections

### Implementation for User Story 6b

- [ ] T068 [P] [US6b] Create RenameSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/RenameSectionUseCase.kt
- [ ] T069 [US6b] Add editingSectionId state to TodoListViewModel for tracking which section header is being edited
- [ ] T070 [US6b] Make custom section header name tappable - on tap, switch to editable text field with current name selected
- [ ] T071 [US6b] Handle rename confirmation (Enter/Return or tap outside): save via RenameSectionUseCase if name non-empty, restore original if empty
- [ ] T072 [US6b] Ensure date-based section headers are NOT tappable for rename (per FR-038)

**Checkpoint**: User Story 6b complete - can rename custom sections by tapping header

---

## Phase 8c: User Story 6c - Delete Custom Sections (Priority: P2)

**Goal**: Allow users to delete custom sections via long-press context menu with confirmation

**Independent Test**: Long-press custom section, select Delete, confirm - verify section and tasks removed

### Tests for User Story 6c

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T073 [P] [US6c] Write behavioral test for DeleteSectionUseCase: deletes CUSTOM section and cascades to items in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/DeleteSectionUseCaseTest.kt
- [ ] T074 [P] [US6c] Write behavioral test for DeleteSectionUseCase: rejects deleting DATE_BASED sections

### Implementation for User Story 6c

- [ ] T075 [P] [US6c] Create DeleteSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/DeleteSectionUseCase.kt
- [ ] T076 [US6c] Create DeleteConfirmationDialog composable in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/DeleteConfirmationDialog.kt
- [ ] T077 [US6c] Add sectionToDelete state to TodoListViewModel for tracking pending deletion
- [ ] T078 [US6c] On custom section long-press: show context menu with "Delete" option (alongside drag behavior)
- [ ] T079 [US6c] On "Delete" tap: show DeleteConfirmationDialog warning about task deletion
- [ ] T080 [US6c] On confirm: execute DeleteSectionUseCase with collapse animation; on cancel: dismiss dialog
- [ ] T081 [US6c] Ensure date-based sections do NOT show delete option on long-press

**Checkpoint**: User Story 6c complete - can delete custom sections with confirmation

---

## Phase 9: User Story 7 - Position Custom Sections (Priority: P2)

**Goal**: Long-press drag-and-drop for custom sections with lift animation; haptic feedback + message when trying to drag date-based sections

**Independent Test**: Long-press custom section header, drag to new position, verify smooth animation and persistence; long-press date-based section, verify haptic + message

### Tests for User Story 7

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T082 [P] [US7] Write behavioral test for MoveSectionUseCase: updates linked list correctly when moving CUSTOM section in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/MoveSectionUseCaseTest.kt
- [ ] T083 [P] [US7] Write behavioral test for MoveSectionUseCase: rejects moving DATE_BASED sections

### Implementation for User Story 7

- [ ] T084 [P] [US7] Create MoveSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/MoveSectionUseCase.kt with linked list reordering logic from data-model.md
- [ ] T085 [P] [US7] Create HapticFeedback expect declaration with HapticType enum (ERROR, DRAG_START) in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/HapticFeedback.kt
- [ ] T086 [P] [US7] Implement HapticFeedback actual for iOS using UIImpactFeedbackGenerator in composeApp/src/iosMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/HapticFeedback.ios.kt
- [ ] T087 [P] [US7] Implement HapticFeedback actual for JVM as no-op in composeApp/src/jvmMain/kotlin/dev/panuszewski/endlesstodo/infrastructure/HapticFeedback.jvm.kt
- [ ] T088 [P] [US7] Create ToastMessage composable for brief popup messages in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/ToastMessage.kt
- [ ] T089 [US7] Create DraggableSectionHeader composable with detectDragGesturesAfterLongPress in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/ui/DraggableSectionHeader.kt
- [ ] T090 [US7] Implement lift effect animation (scale 1.02, elevation 8dp) with Spring during drag
- [ ] T091 [US7] Add drag offset tracking and graphicsLayer translationY for smooth drag movement
- [ ] T092 [US7] Implement drop position calculation based on drag Y coordinate
- [ ] T093 [US7] Add dragging state and toastMessage state to TodoListViewModel
- [ ] T094 [US7] Connect drag-and-drop to MoveSectionUseCase on drop
- [ ] T095 [US7] Add haptic feedback trigger on long-press for CUSTOM sections (DRAG_START)
- [ ] T096 [US7] Add haptic feedback (ERROR) + toast message "Date sections can't be moved" for DATE_BASED sections on long-press
- [ ] T097 [US7] Replace TodoSectionHeader with DraggableSectionHeader in TodoListScreen

**Checkpoint**: User Story 7 complete - custom sections can be repositioned via drag-and-drop with feedback

---

## Phase 10: User Story 8 - Only Show Days with Content (Priority: P3)

**Goal**: Hide empty date-based sections (except "Today" on first launch)

**Independent Test**: Delete all tasks from a section (not Today), verify section disappears; add task to that date, verify section reappears

### Tests for User Story 8

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T098 [P] [US8] Write behavioral test for GetAllSectionsUseCase: filters out empty DATE_BASED sections in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/GetAllSectionsUseCaseTest.kt
- [ ] T099 [P] [US8] Write behavioral test for GetAllSectionsUseCase: keeps "Today" section even if empty on first launch

### Implementation for User Story 8

- [ ] T100 [US8] Update GetAllSectionsUseCase to filter out empty DATE_BASED sections (except Today on first launch)
- [ ] T101 [US8] Add DeleteItemUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/DeleteItemUseCase.kt
- [ ] T102 [US8] Add swipe-to-delete or delete button to TodoItemRow
- [ ] T103 [US8] Ensure empty section filtering triggers automatically when last item is deleted

**Checkpoint**: User Story 8 complete - empty sections auto-hide, maintaining clean interface

---

## Phase 11: Polish & Cross-Cutting Concerns

**Purpose**: Additional use cases, refinements, and app-wide improvements

### Tests for Item Reordering (FR-031, FR-033)

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T104 [P] Write behavioral test for ReorderItemWithinSectionUseCase: moves incomplete item to new position in composeApp/src/commonTest/kotlin/dev/panuszewski/endlesstodo/ReorderItemWithinSectionUseCaseTest.kt
- [ ] T105 [P] Write behavioral test for ReorderItemWithinSectionUseCase: rejects reordering completed items (per FR-033)
- [ ] T106 [P] Write behavioral test for ReorderItemWithinSectionUseCase: rejects moving incomplete item into completed items area

### Implementation

- [ ] T107 [P] Create MoveItemBetweenSectionsUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/MoveItemBetweenSectionsUseCase.kt
- [ ] T108 [P] Create ReorderItemWithinSectionUseCase in composeApp/src/commonMain/kotlin/dev/panuszewski/endlesstodo/application/ReorderItemWithinSectionUseCase.kt (only allows reordering incomplete items per FR-033)
- [ ] T109 Add drag-to-reorder gesture for incomplete items within a section (per FR-031); completed items must not be draggable (per FR-033)
- [ ] T110 Add drag-to-move-item gesture or long-press context menu to TodoItemRow for moving items between sections
- [ ] T111 Ensure all animations use graphicsLayer for GPU acceleration per research.md
- [ ] T112 Verify 60fps performance on real iOS device and Desktop
- [ ] T113 Run quickstart.md validation - verify all commands work
- [ ] T114 Verify persistence: restart app and confirm all sections/items/ordering persists

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup (T007) - BLOCKS all user stories
- **User Stories (Phase 3-10)**: All depend on Foundational phase completion
- **Polish (Phase 11)**: Depends on core user stories (US1-US7) being complete

### User Story Dependencies

| Story | Priority | Can Start After | Notes |
|-------|----------|-----------------|-------|
| US-1 | P1 | Phase 2 | Core MVP - no dependencies on other stories |
| US-2 | P1 | Phase 2 | Uses components from US-1 (TodoSectionHeader) |
| US-3 | P1 | Phase 2 | Uses components from US-1 (TodoItemRow) |
| US-4 | P2 | Phase 2 | Independent - date formatting only |
| US-5 | P2 | Phase 2 + US-4 | Needs DateLabelService for suggestions |
| US-6 | P2 | Phase 2 + US-5 | Extends DaySuggestionPicker with "Custom" option |
| US-6b | P2 | Phase 2 + US-6 | Rename requires custom sections to exist |
| US-6c | P2 | Phase 2 + US-6 | Delete requires custom sections to exist |
| US-7 | P2 | Phase 2 + US-6 | Requires custom sections to exist |
| US-8 | P3 | Phase 2 + US-1 | Independent filtering logic |

### Within Each User Story

- Use cases can be created in parallel (different files)
- UI components can be created in parallel (different files)
- Integration tasks (connecting components) depend on component tasks
- ViewModel updates depend on use cases existing

### Parallel Opportunities

**Phase 1 (Setup)**:
- T003 and T004 can run in parallel (different platform configs)

**Phase 2 (Foundational)**:
- T008, T009, T010, T011 can run in parallel (independent value objects)
- T014 and T015 can run in parallel (different repository implementations)

**Phase 3+ (User Stories)**:
- All tasks marked [P] within a phase can run in parallel
- Different user stories can be worked on in parallel by different team members (after Phase 2)

---

## Parallel Example: User Story 1

```bash
# Launch all parallelizable tasks together:
Task T018: "Create GetAllSectionsUseCase in .../application/GetAllSectionsUseCase.kt"
Task T019: "Create TodoSectionUiModel and TodoItemUiModel in .../ui/TodoListUiModels.kt"
Task T021: "Create TodoSectionHeader composable in .../ui/TodoSectionHeader.kt"
Task T022: "Create TodoItemRow composable in .../ui/TodoItemRow.kt"
```

## Parallel Example: User Story 4 (TDD)

```bash
# Launch all tests in parallel FIRST:
Task T039: "Write behavioral test for DateLabelService: today returns 'Today'"
Task T040: "Write behavioral test for DateLabelService: tomorrow, day after tomorrow..."
Task T041: "Write behavioral test for DateLabelService: weekday names..."
Task T042: "Write behavioral test for DateLabelService: 'Month, Dayth' format..."

# Verify all tests FAIL, then implement:
Task T043: "Create DateLabelService..."
```

## Parallel Example: User Story 7

```bash
# Launch all tests in parallel FIRST:
Task T082: "Write behavioral test for MoveSectionUseCase: updates linked list..."
Task T083: "Write behavioral test for MoveSectionUseCase: rejects moving DATE_BASED..."

# Verify tests FAIL, then launch parallelizable implementation tasks:
Task T084: "Create MoveSectionUseCase in .../application/MoveSectionUseCase.kt"
Task T085: "Create HapticFeedback expect in .../infrastructure/HapticFeedback.kt"
Task T086: "Implement HapticFeedback for iOS in .../infrastructure/HapticFeedback.ios.kt"
Task T087: "Implement HapticFeedback for JVM in .../infrastructure/HapticFeedback.jvm.kt"
Task T088: "Create ToastMessage composable in .../ui/ToastMessage.kt"
```

---

## Implementation Strategy

### MVP First (User Stories 1-3 Only)

1. Complete Phase 1: Setup (T001-T007)
2. Complete Phase 2: Foundational (T008-T017)
3. Complete Phase 3: User Story 1 - View Tasks (T018-T025)
4. Complete Phase 4: User Story 2 - Create Tasks (T026-T032)
5. Complete Phase 5: User Story 3 - Complete Tasks (T033-T038)
6. **STOP and VALIDATE**: Test MVP independently - users can view, add, and complete tasks
7. Deploy/demo if ready

### Incremental Delivery

1. Setup + Foundational -> Foundation ready
2. Add US-1 (View Tasks) -> Test independently -> Minimal viable display
3. Add US-2 (Create Tasks) -> Test independently -> Can add tasks
4. Add US-3 (Complete Tasks) -> Test independently -> **MVP Complete!**
5. Add US-4 (Friendly Headers) -> Test independently -> Better UX
6. Add US-5 (Day Sections) -> Test independently -> Can plan ahead
7. Add US-6 (Custom Sections) -> Test independently -> Flexible organization
8. Add US-7 (Position Sections) -> Test independently -> Full section control
9. Add US-8 (Auto-hide Empty) -> Test independently -> Clean interface
10. Polish phase -> Production ready

### TDD Workflow per User Story

1. Write behavioral tests FIRST (tasks marked with "Write behavioral test")
2. Run tests - verify they FAIL
3. Implement use cases and UI components
4. Run tests - verify they PASS
5. Commit and proceed to next story

### Parallel Team Strategy

With multiple developers after Phase 2 completes:

- **Developer A**: User Stories 1, 2, 3 (Core MVP)
- **Developer B**: User Stories 4, 5 (Date functionality)
- **Developer C**: User Stories 6, 7 (Custom sections)
- **Developer D**: User Story 8 + Polish

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story should be independently completable and testable
- **TDD Workflow**: Write tests first (verify FAIL), then implement (verify PASS)
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- All animations must target 60fps (use graphicsLayer, Spring specs from research.md)
- Items identified by index within section, not by ID
- Section ordering uses linked list via nextSectionId (see data-model.md)
