# Feature Specification: Daily Todo List

**Feature Branch**: `001-daily-todo-list`  
**Created**: 2026-01-17  
**Status**: Draft  
**Input**: User description: "Scrollable TODO list with day-based sections, satisfying completion animations, and intelligent day suggestions"

## Clarifications

### Session 2026-01-17

- Q: How do users create new tasks? → A: "+" button next to section header reveals inline text field

## User Scenarios & Testing *(mandatory)*

### User Story 1 - View and Manage Today's Tasks (Priority: P1)

As a user, I want to see my TODO items for today in a beautifully designed scrollable list so that I can focus on what needs to be done. When I first open the app, I see only "Today" with an empty list ready for my tasks.

**Why this priority**: This is the core MVP - without a visible todo list, the app has no purpose. The "Today" view is the foundation for all other functionality.

**Independent Test**: Can be fully tested by opening the app and verifying the "Today" section appears with proper header formatting. Delivers immediate value as users can see and interact with their daily tasks.

**Acceptance Scenarios**:

1. **Given** a first-time user opens the app, **When** the app loads, **Then** only the "Today" section is displayed with an empty task list
2. **Given** a user has tasks for today, **When** viewing the list, **Then** all tasks appear in a scrollable list under the "Today" header
3. **Given** the current date is January 17th, 2026, **When** viewing the header, **Then** it displays "Today" (not the date)

---

### User Story 2 - Create New Tasks (Priority: P1)

As a user, I want to quickly add new tasks to any day section by tapping a "+" button next to the section header, so I can capture my todos with minimal friction.

**Why this priority**: Task creation is a core action - users cannot use the app without being able to add tasks. This completes the basic CRUD for the MVP.

**Independent Test**: Can be tested by tapping the "+" next to a section header, typing a task title, and verifying it appears in the list.

**Acceptance Scenarios**:

1. **Given** a day section header is displayed, **When** viewing the header, **Then** a subtle "+" button appears next to the header text
2. **Given** the "+" button next to a header is tapped, **When** the animation completes, **Then** an inline text field appears below the header with keyboard focus, and the "+" button rotates into an "X" button
3. **Given** the inline text field is visible, **When** the user types a task title and presses Enter/Return, **Then** the task is added to that day's list, the text field collapses, and the "X" rotates back into a "+" button
4. **Given** the inline text field is visible, **When** the user taps the "X" button, **Then** the text field collapses with a smooth animation and the "X" rotates back into a "+" button
5. **Given** the inline text field is visible, **When** the user taps outside the field or presses Escape, **Then** the text field collapses with a smooth animation and the "X" rotates back into a "+" button
6. **Given** the inline text field has text, **When** the user submits the task, **Then** the new task animates into the list at the appropriate position (above completed tasks)

---

### User Story 3 - Complete Tasks with Satisfying Feedback (Priority: P1)

As a user, I want marking a task as complete to feel deeply satisfying, with smooth animations that make the checkbox tick appear and the item gracefully fall to the bottom of the day's list.

**Why this priority**: The satisfying completion experience is the app's key differentiator and non-negotiable per the constitution. This emotional reward drives user engagement.

**Independent Test**: Can be tested by tapping a task's checkbox and verifying the animation sequence plays smoothly at 60fps, the tick appears, and the item animates to the bottom.

**Acceptance Scenarios**:

1. **Given** an incomplete task in today's list, **When** the user taps the checkbox, **Then** a tick mark animates into the checkbox with a satisfying visual effect
2. **Given** a task is marked complete, **When** the animation completes, **Then** the task smoothly animates/falls to the bottom of that day's section
3. **Given** multiple completed tasks exist, **When** viewing a day's list, **Then** all completed tasks appear below incomplete tasks with visible tick marks
4. **Given** a completed task, **When** the user taps its checkbox again, **Then** the tick mark animates out and the task returns to its position among incomplete items

---

### User Story 4 - Human-Friendly Day Headers (Priority: P2)

As a user, I want day sections to have intuitive, human-friendly names so I can quickly understand when tasks are scheduled without mental date math.

**Why this priority**: Human-friendly naming is essential for usability but depends on having the basic list structure from P1 stories.

**Independent Test**: Can be tested by creating lists for various dates and verifying each header displays the correct human-friendly name based on its relationship to today.

**Acceptance Scenarios**:

1. **Given** today is Friday January 17th 2026, **When** viewing section headers, **Then** they display:
   - January 17th, 2026 → "Today"
   - January 18th, 2026 → "Tomorrow"
   - January 19th, 2026 → "The day after tomorrow"
   - January 16th, 2026 → "Yesterday"
   - January 15th, 2026 → "The day before yesterday"
2. **Given** a day is 3-6 days in the future, **When** viewing its header, **Then** it displays the weekday name (e.g., "Wednesday", "Thursday")
3. **Given** a day is exactly 7 days in the future, **When** viewing its header, **Then** it displays "Next [weekday]" (e.g., "Next Friday")
4. **Given** a day is 3-6 days in the past, **When** viewing its header, **Then** it displays "Last [weekday]" (e.g., "Last Monday", "Last Tuesday")
5. **Given** a day is exactly 7 days in the past, **When** viewing its header, **Then** it displays "Last [weekday]" (e.g., "Last Friday")
6. **Given** a day is more than 7 days from today, **When** viewing its header, **Then** it displays the date as "Month, Day" (e.g., "January, 25th")
7. **Given** a day is in a different year, **When** viewing its header, **Then** it includes the year (e.g., "January, 1st, 2027")

---

### User Story 5 - Create New Day Sections (Priority: P2)

As a user, I want to create new day sections by tapping a "+" button after any existing day and selecting from intelligent suggestions, so I can plan tasks for future days without manually entering dates.

**Why this priority**: Adding new days expands the app's utility beyond just "today" but requires the core list infrastructure.

**Independent Test**: Can be tested by tapping the "+" button after a day section and verifying appropriate suggestions appear and animate smoothly.

**Acceptance Scenarios**:

1. **Given** a day section exists with available days after it, **When** viewing the list, **Then** a subtle "+" button appears after that section in a non-invasive color
2. **Given** the "+" button is displayed, **When** the user taps it, **Then** it smoothly expands into a horizontal list of day suggestions with a nice animation
3. **Given** only "Today" exists, **When** the user taps the "+" button after it, **Then** suggestions start from "Tomorrow" and include "The day after tomorrow", upcoming weekday names, and "Weekend"
4. **Given** "Today" and "Weekend" exist, **When** the user taps the "+" button after "Weekend", **Then** the first suggestion is "Monday" (the day after Weekend ends)
5. **Given** "Today" and "Tomorrow" exist consecutively, **When** viewing after "Today", **Then** no "+" button appears (no gap exists between Today and Tomorrow)
6. **Given** a multi-day range like "Weekend", **When** it is created, **Then** tasks added to it apply to that entire range (Saturday and Sunday)
7. **Given** a suggestion is selected, **When** confirmed, **Then** the new day section appears in chronological order, the suggestion list collapses, and if no available days remain after that section the "+" button disappears completely
8. **Given** the suggestion list is expanded, **When** the user taps outside of it, **Then** it collapses back to the "+" button with a smooth animation

---

### User Story 6 - Create Custom Sections (Priority: P2)

As a user, I want to create custom sections without specific dates (like "In my free time" or "Someday") so that I can organize tasks that don't have a specific deadline but still need to be tracked.

**Why this priority**: Custom sections expand the app's utility beyond date-based planning, allowing users to organize tasks that don't fit into specific days. This is essential for comprehensive task management.

**Independent Test**: Can be tested by creating a custom section, adding tasks to it, and verifying it persists and displays correctly.

**Acceptance Scenarios**:

1. **Given** the user taps the "+" button after a section, **When** the suggestion list expands, **Then** "Custom" appears as the last suggestion (always present)
2. **Given** the suggestion list is expanded, **When** the user taps "Custom", **Then** the "+" rotates to "X", the suggestion list collapses, and a new section immediately appears below with an empty header and keyboard focus on the header text field
3. **Given** the new custom section has keyboard focus, **When** the user types a name and presses Enter/Return, **Then** the section is saved with that name and the "X" rotates back to "+"
4. **Given** the new custom section has keyboard focus, **When** the user taps the "X" button, **Then** the unsaved section disappears and the "X" rotates back to "+"
5. **Given** the new custom section has keyboard focus, **When** the user taps outside the section without providing a name, **Then** the unsaved section disappears and the "X" rotates back to "+"
6. **Given** a custom section exists, **When** viewing the section header, **Then** it displays the user-provided name (not a date-derived name)
7. **Given** a custom section exists, **When** the user taps the "+" button next to its header, **Then** they can add tasks to it just like date-based sections

---

### User Story 6b - Rename Custom Sections (Priority: P2)

As a user, I want to rename my custom sections so I can update their names as my workflow evolves.

**Acceptance Scenarios**:

1. **Given** a custom section exists, **When** the user taps on the section header name, **Then** the header becomes an editable text field with the current name selected and keyboard focus
2. **Given** the header is being edited, **When** the user types a new name and presses Enter/Return, **Then** the section is renamed and the text field returns to display mode
3. **Given** the header is being edited, **When** the user taps outside the text field, **Then** the changes are saved and the text field returns to display mode
4. **Given** the header is being edited, **When** the user clears the name completely and tries to confirm, **Then** the rename is cancelled and the original name is restored
5. **Given** a date-based section exists, **When** the user taps on its header name, **Then** nothing happens (date-based sections cannot be renamed)

---

### User Story 6c - Delete Custom Sections (Priority: P2)

As a user, I want to delete custom sections I no longer need so my list stays organized.

**Acceptance Scenarios**:

1. **Given** a custom section exists, **When** the user long-presses on the section header, **Then** a context menu appears with "Delete" option (in addition to drag-to-reorder behavior)
2. **Given** the delete context menu is shown, **When** the user taps "Delete", **Then** a confirmation dialog appears warning that all tasks in the section will be deleted
3. **Given** the confirmation dialog is shown, **When** the user confirms deletion, **Then** the section and all its tasks are removed with a smooth collapse animation
4. **Given** the confirmation dialog is shown, **When** the user cancels, **Then** the dialog closes and nothing is deleted
5. **Given** a date-based section exists, **When** the user long-presses on its header, **Then** no delete option is shown (only the "Date sections can't be moved" message per US7)

---

### User Story 7 - Position Custom Sections (Priority: P2)

As a user, I want to position my custom sections relative to date-based sections so that I can organize my view in a way that makes sense for my workflow (e.g., "In my free time" appears after "Today").

**Why this priority**: Positioning custom sections is essential for usability - without it, custom sections would appear in an arbitrary order, making the list confusing.

**Independent Test**: Can be tested by creating multiple custom sections and positioning them between date-based sections, verifying the order persists.

**Acceptance Scenarios**:

1. **Given** a custom section is created via the "+" button after "Today", **When** the section is created, **Then** it is automatically positioned right after "Today" (where the "+" button was)
2. **Given** custom sections exist, **When** viewing the list, **Then** date-based sections appear in chronological order by their date range
3. **Given** a custom section is positioned after "Today", **When** viewing the list, **Then** the custom section appears immediately after "Today" and before the next date-based section (e.g., "Tomorrow")
4. **Given** a custom section "A" exists after "Today", **When** the user creates another custom section via the "+" button after "Today", **Then** the new section is inserted between "Today" and "A", pushing "A" down
5. **Given** a custom section exists, **When** the user long-presses on its header, **Then** the section visually lifts up and can be dragged to a new position with a smooth animation
6. **Given** a custom section is being dragged, **When** the user drops it between other sections, **Then** it animates into its new position and the ordering persists
7. **Given** a date-based section exists, **When** the user long-presses on its header, **Then** haptic feedback is triggered and a brief pop-up message appears saying "Date sections can't be moved"
8. **Given** sections are reordered, **When** the app is restarted, **Then** the custom order persists

---

### User Story 8 - Only Show Days with Content (Priority: P3)

As a user, I want only days that have tasks to be visible in my list, so the interface stays clean and focused on what matters.

**Why this priority**: This is a polish feature that improves UX but is not essential for core functionality.

**Independent Test**: Can be tested by removing all tasks from a day section and verifying it disappears from the view.

**Acceptance Scenarios**:

1. **Given** a day section has no tasks, **When** the last task is deleted, **Then** the empty day section is hidden from view
2. **Given** a day section has tasks but all are marked as done, **When** viewing the list, **Then** the day section remains visible with its completed tasks
3. **Given** the user is on first login, **When** the app loads, **Then** only "Today" appears (even if empty, as the default starting point)
4. **Given** a hidden day previously had tasks, **When** the user adds a task to that date again, **Then** the day section reappears in its chronological position

---

### Edge Cases

- What happens when the user's device date changes while the app is open? (Assumption: Headers refresh on app resume)
- What happens when a task is moved between days? (Assumption: Task moves with appropriate animation to new section)
- What happens at midnight when "Today" becomes "Yesterday"? (Assumption: Sections relabel appropriately on next app interaction)
- What happens if a "Weekend" section already has tasks and Saturday arrives? (Resolved: Weekend behaves as a single section until it passes completely - see FR-039)
- How are tasks ordered within a day? (Resolved: New tasks appear at top; incomplete tasks can be reordered by user; completed tasks stay at bottom and cannot be reordered - see FR-030 to FR-033)
- What happens when suggestions are expanded and user scrolls the list? (Assumption: Suggestion list collapses on scroll)
- What if all possible future days already have sections? (Assumption: "+" button does not appear when there are no available days to add)
- Can custom sections be deleted? (Resolved: Yes, with confirmation dialog - see US6c)
- What happens if a custom section has the same name as another? (Assumption: Duplicate names are allowed - sections are identified by ID, not name)
- Can custom sections be renamed? (Resolved: Yes, by tapping on header name - see US6b)
- What if user taps outside while creating a custom section without entering a name? (Resolved: Section is discarded - see US6 scenario 5)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST display TODO items in a vertically scrollable list
- **FR-002**: System MUST group tasks by day with each day as a distinct visual section
- **FR-003**: System MUST display a "+" button next to each section header to add new tasks
- **FR-004**: System MUST reveal an inline text field when the header "+" button is tapped, with the "+" rotating into an "X" button
- **FR-005**: System MUST add a new task to the section when user submits text via Enter/Return
- **FR-006**: System MUST collapse the inline text field and rotate "X" back to "+" when user taps the "X" button, taps outside, or presses Escape
- **FR-007**: System MUST display human-friendly day names following the naming rules:
  - "Today", "Tomorrow", "The day after tomorrow" for current/next 2 days
  - "Yesterday", "The day before yesterday" for previous 2 days
  - Weekday names (e.g., "Wednesday") for 3-6 days in the future
  - "Next [weekday]" for exactly 7 days in the future (e.g., "Next Friday")
  - "Last [weekday]" for 3-7 days in the past (inclusive)
  - "Month, Dayth" format for dates more than 7 days away
  - Year included for dates in different years
- **FR-008**: System MUST animate task completion with a checkbox tick animation
- **FR-009**: System MUST move completed tasks to the bottom of their day section with a smooth falling animation
- **FR-010**: System MUST allow toggling task completion status (complete/incomplete)
- **FR-011**: System MUST support multi-day ranges (e.g., "Weekend", "Next week") as single sections
- **FR-012**: System MUST display a subtle "+" button after each day section only if there are available days between it and the next section (or no next section exists)
- **FR-013**: System MUST expand the "+" button into a horizontal suggestion list with a smooth animation when tapped
- **FR-014**: System MUST only allow adding new day sections AFTER existing ones (not before)
- **FR-015**: System MUST show day suggestions starting from the next day after the current section, excluding days that already have sections
- **FR-016**: System MUST collapse the suggestion list back to "+" button when a selection is made or user taps outside
- **FR-017**: System MUST hide day sections that have no tasks (except "Today" on first login)
- **FR-018**: System MUST maintain smooth 60fps animations for all transitions
- **FR-019**: System MUST preserve task data across app restarts
- **FR-020**: System MUST allow users to create custom sections without dates (e.g., "In my free time", "Someday")
- **FR-021**: System MUST allow users to position custom sections relative to date-based sections
- **FR-022**: System MUST order date-based sections chronologically by their date range start
- **FR-023**: System MUST display custom sections between date-based sections according to user-defined positioning
- **FR-024**: System MUST persist custom section ordering across app restarts
- **FR-025**: System MUST allow custom sections to be repositioned via long-press drag-and-drop on the section header
- **FR-026**: System MUST animate the drag-and-drop reordering with a lift effect and smooth movement
- **FR-027**: System MUST provide haptic feedback and display a brief message when user attempts to long-press drag a date-based section
- **FR-028**: System MUST allow custom sections to be renamed by tapping on the header name
- **FR-029**: System MUST allow custom sections to be deleted (cascading to their tasks) with confirmation dialog
- **FR-030**: System MUST position newly created tasks at the top of the incomplete tasks in the section
- **FR-031**: System MUST allow users to reorder incomplete tasks within a section via drag-and-drop
- **FR-032**: System MUST keep all completed tasks at the bottom of the section, below all incomplete tasks
- **FR-033**: System MUST NOT allow reordering of completed tasks (user must un-complete first to reorder)
- **FR-034**: System MUST always show "Custom" as the last option in the day suggestion list
- **FR-035**: System MUST immediately create a new section with empty editable header when "Custom" is selected
- **FR-036**: System MUST discard unsaved custom section if user taps outside or taps "X" without entering a name
- **FR-037**: System MUST rotate the "+" button to "X" during custom section name entry (same as task input)
- **FR-038**: System MUST NOT allow renaming of date-based sections (tap on header has no effect)
- **FR-039**: System MUST treat multi-day range sections (e.g., "Weekend") as a single unit until all days in the range have passed; the section's display name follows the same human-friendly rules as single-day sections based on its start date

### Key Entities

- **Todo Item**: Represents a single task. Attributes: title, completion status, creation timestamp, sort order within section
- **Day Section (DATE_BASED)**: A grouping of tasks for a specific day or date range. Attributes: date range, display name (computed from date), list of todo items. Ordered chronologically by date range start.
- **Custom Section (CUSTOM)**: A user-created grouping of tasks without dates. Attributes: user-provided name, list of todo items, positioning relative to other sections. Ordered by user-defined positioning via linked list.
- **Multi-Day Range**: A special date-based section spanning multiple consecutive days (e.g., Weekend = Saturday + Sunday). Attributes: start date, end date, display name

## Assumptions

- New tasks appear at the top of incomplete tasks; users can reorder incomplete tasks; completed tasks stay at bottom and cannot be reordered
- The app refreshes day labels when returning from background
- "Weekend" refers to Saturday and Sunday
- "Next week" refers to the following Monday through Sunday
- Empty day sections (except initial "Today") are automatically hidden
- Task persistence is local to the device (no cloud sync in this feature scope)
- Custom sections can have duplicate names (identified by unique ID)
- Custom section positioning is maintained via a linked list structure pointing to the next custom section in the chain
- Date-based sections are always ordered chronologically; custom sections are inserted between them based on user-defined positioning
- "Custom" suggestion always appears last in the day suggestion list

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can add a new task to "Today" in under 5 seconds from app launch
- **SC-002**: Task completion animation plays smoothly at 60fps with no visible jank
- **SC-003**: 90% of users correctly identify what day a section represents based on its header name
- **SC-004**: Users can create a new day section in 2 taps (tap "+", tap suggestion)
- **SC-005**: Users report the task completion interaction as "satisfying" or "delightful" in qualitative feedback
- **SC-006**: The app feels responsive with no perceptible lag when scrolling through 100+ tasks
- **SC-007**: The "+" button expansion animation feels smooth and natural
- **SC-008**: Users understand they can only add days after existing ones without needing instructions
- **SC-009**: Users can create a custom section and add their first task in under 10 seconds
- **SC-010**: Custom section positioning persists correctly after app restart (100% reliability)
- **SC-011**: Users intuitively understand how to reposition custom sections without instructions
