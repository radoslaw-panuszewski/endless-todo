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
2. **Given** a day is 3-7 days in the future, **When** viewing its header, **Then** it displays the weekday name (e.g., "Wednesday", "Thursday")
3. **Given** a day is 3-7 days in the past, **When** viewing its header, **Then** it displays "Last [weekday]" (e.g., "Last Monday", "Last Tuesday")
4. **Given** a day is more than a week from today, **When** viewing its header, **Then** it displays the date as "Month, Day" (e.g., "January, 25th")
5. **Given** a day is in a different year, **When** viewing its header, **Then** it includes the year (e.g., "January, 1st, 2027")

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

### User Story 6 - Only Show Days with Content (Priority: P3)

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
- What happens if a "Weekend" section already has tasks and Saturday arrives? (Assumption: Weekend behaves as a single section until it passes completely)
- How are tasks ordered within a day? (Assumption: Incomplete tasks maintain creation order; completed tasks fall to bottom in completion order)
- What happens when suggestions are expanded and user scrolls the list? (Assumption: Suggestion list collapses on scroll)
- What if all possible future days already have sections? (Assumption: "+" button does not appear when there are no available days to add)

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
  - Weekday names (e.g., "Wednesday") for 3-7 days in the future
  - "Last [weekday]" for 3-7 days in the past
  - "Month, Dayth" format for dates beyond a week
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

### Key Entities

- **Todo Item**: Represents a single task. Attributes: title, completion status, creation timestamp, assigned day/range
- **Day Section**: A grouping of tasks for a specific day or date range. Attributes: date or date range, display name, list of todo items
- **Multi-Day Range**: A special day section spanning multiple consecutive days (e.g., Weekend = Saturday + Sunday). Attributes: start date, end date, display name

## Assumptions

- Tasks within a day are ordered by creation time (incomplete) then completion time (complete)
- The app refreshes day labels when returning from background
- "Weekend" refers to Saturday and Sunday
- "Next week" refers to the following Monday through Sunday
- Empty day sections (except initial "Today") are automatically hidden
- Task persistence is local to the device (no cloud sync in this feature scope)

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
