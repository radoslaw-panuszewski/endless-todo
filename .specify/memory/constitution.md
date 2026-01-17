<!--
================================================================================
SYNC IMPACT REPORT
================================================================================
Version change: 0.0.0 → 1.0.0 (MAJOR - initial constitution ratification)

Modified principles: N/A (initial version)

Added sections:
  - Core Principles (8 principles defined)
  - Technology Stack (Kotlin Compose Multiplatform requirements)
  - Quality Standards (testing discipline, code organization)
  - Governance (amendment procedures, compliance)

Removed sections: N/A (initial version)

Templates requiring updates:
  - .specify/templates/plan-template.md: No updates needed (generic)
  - .specify/templates/spec-template.md: No updates needed (generic)
  - .specify/templates/tasks-template.md: No updates needed (generic)
  - .specify/templates/agent-file-template.md: No updates needed (generic)
  - .specify/templates/checklist-template.md: No updates needed (generic)

Follow-up TODOs: None
================================================================================
-->

# Endless Todo Constitution

## Core Principles

### I. Clean Code

Code MUST be self-documenting and readable without inline comments.

- Code comments are PROHIBITED except for JavaDoc over public interfaces and their methods
- Private methods MUST follow top-to-bottom ordering: the order of private method definitions
  MUST match the order they are called from the public method
- Private methods MUST be placed directly below the public method that calls them
- Method and variable names MUST be descriptive enough to convey intent without comments

**Rationale**: Comments become outdated and misleading. Well-structured, self-documenting code
is the single source of truth.

### II. Clean Architecture

The domain layer MUST remain independent of infrastructure concerns.

- Infrastructure MUST depend on domain; domain MUST NEVER depend on infrastructure
- Domain layer MUST declare interfaces for any external dependencies
- Infrastructure layer MUST implement domain interfaces (Dependency Inversion)
- This separation MUST enable easy replacement of infrastructure implementations
- Business logic MUST reside in the domain layer, not in infrastructure

**Rationale**: Decoupling domain from infrastructure enables testability, maintainability,
and the ability to swap implementations (e.g., different databases, APIs) without touching
business logic.

### III. Mock-Free Testing

All tests MUST use real or faked implementations instead of mocks.

- Mocking frameworks and mock objects are PROHIBITED
- Tests MUST use faked implementations that behave like real dependencies
- Fakes MUST be maintained alongside the interfaces they implement
- In-memory implementations are preferred for external dependencies

**Rationale**: Mocks test implementation details rather than behavior. Fakes ensure tests
verify actual system behavior and remain valid during refactoring.

### IV. No Unit Tests

All tests MUST operate through well-defined application entrypoints only.

- Traditional unit tests (testing individual classes/functions in isolation) are PROHIBITED
- Tests MUST only interact with the system through its public entrypoints
- Tests MUST NOT access internal implementation details or private methods
- Each test MUST exercise a complete vertical slice of functionality

**Rationale**: Unit tests couple tests to implementation. Entrypoint-based tests verify
actual user-facing behavior and survive refactoring.

### V. Behavioral Testing

Tests MUST verify observable outputs and behaviors, not internal state.

- Tests MUST assert on outputs, side effects, and observable system behavior
- Tests MUST NOT verify internal state, method call counts, or implementation details
- If behavior is unchanged after refactoring, all tests MUST still pass

**Rationale**: Testing behavior over implementation ensures tests document what the system
does, not how it does it. This enables fearless refactoring.

### VI. Minimal Dependencies

External dependencies MUST be added only when absolutely necessary.

- Every new dependency MUST be justified with a clear rationale
- Prefer standard library solutions over third-party dependencies
- Dependencies MUST NOT be added for convenience when simple custom code suffices
- Each dependency increases maintenance burden and supply chain risk

**Rationale**: Fewer dependencies mean smaller attack surface, easier upgrades, better
understanding of the codebase, and reduced build times.

### VII. Latest Dependencies

All dependencies MUST use the latest stable, cutting-edge versions.

- Dependencies MUST be kept up-to-date with latest stable releases
- Security updates MUST be applied promptly
- Deprecated APIs MUST be migrated away from proactively
- Version constraints MUST allow for minor and patch updates

**Rationale**: Latest versions provide security fixes, performance improvements, and access
to modern APIs. Staying current prevents accumulation of technical debt.

### VIII. Delightful UI (NON-NEGOTIABLE)

The user interface MUST deliver a clean, smooth, and satisfying experience.

- UI MUST have an "Apple-like" aesthetic: polished, minimal, elegant
- Animations MUST be smooth, purposeful, and enhance user experience
- Transitions MUST feel natural and responsive
- Every interaction MUST provide appropriate visual feedback
- Performance MUST never compromise animation smoothness (target 60fps minimum)
- UX satisfaction is the PRIMARY metric; functionality without delight is insufficient

**Rationale**: This is the app's core differentiator. A delightful UI creates emotional
connection with users and elevates a simple tool into something people love to use.

## Technology Stack

### Platform Requirements

- **Framework**: Kotlin Compose Multiplatform
- **Target Platforms**: iOS, Desktop (JVM)
- **Future Platforms**: Android, Web (may be added later)
- **Architecture**: Shared UI and business logic across all platforms

### Platform-Specific Considerations

- Platform-specific code MUST be isolated in appropriate source sets (iosMain, jvmMain)
- Common code MUST reside in commonMain
- Platform abstractions MUST be defined in common code with platform implementations

## Quality Standards

### Code Organization

- Public API surfaces MUST have JavaDoc documentation
- File structure MUST reflect architectural boundaries (domain/, infrastructure/)
- Related functionality MUST be grouped in cohesive modules

### Testing Discipline

- Tests MUST be written for all user-facing functionality
- Tests MUST use faked infrastructure implementations
- Tests MUST verify behavior through application entrypoints
- Test names MUST describe the behavior being verified

### UI Standards

- All animations MUST be tested on actual devices/simulators
- UI MUST be responsive across different screen sizes
- Accessibility MUST be considered for all interactive elements

## Governance

This constitution defines the non-negotiable principles for the Endless Todo project.
All development decisions MUST align with these principles.

### Amendment Procedure

1. Proposed amendments MUST be documented with rationale
2. Amendments MUST not contradict the spirit of existing principles
3. Breaking changes to principles require MAJOR version increment
4. All team members MUST be notified of constitution changes

### Compliance

- All pull requests MUST be verified against constitution principles
- Code reviews MUST check for principle violations
- Violations MUST be justified in writing if absolutely unavoidable
- Principle VIII (Delightful UI) violations are NEVER acceptable

### Versioning Policy

- **MAJOR**: Principle removed, redefined, or backward-incompatible governance change
- **MINOR**: New principle added or existing principle materially expanded
- **PATCH**: Clarifications, wording improvements, non-semantic refinements

**Version**: 1.0.0 | **Ratified**: 2026-01-17 | **Last Amended**: 2026-01-17
