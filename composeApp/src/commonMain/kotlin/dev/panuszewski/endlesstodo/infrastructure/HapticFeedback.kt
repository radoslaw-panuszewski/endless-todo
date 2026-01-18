package dev.panuszewski.endlesstodo.infrastructure

/**
 * Types of haptic feedback available in the app.
 */
enum class HapticType {
    /** Error feedback - used when an action is not allowed (e.g., trying to drag a date-based section) */
    ERROR,
    /** Drag start feedback - used when starting to drag a custom section */
    DRAG_START
}

/**
 * Platform-specific haptic feedback provider.
 * On iOS, uses UIImpactFeedbackGenerator.
 * On JVM/Desktop, this is a no-op (desktop doesn't have haptics).
 */
expect class HapticFeedback() {
    fun trigger(type: HapticType)
}
