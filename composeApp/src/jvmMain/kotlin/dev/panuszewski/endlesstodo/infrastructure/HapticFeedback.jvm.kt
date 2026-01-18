package dev.panuszewski.endlesstodo.infrastructure

/**
 * JVM/Desktop implementation of HapticFeedback.
 * Desktop platforms don't have haptic feedback, so this is a no-op.
 */
actual class HapticFeedback actual constructor() {
    actual fun trigger(type: HapticType) {
        // No-op on desktop - haptic feedback is not available
    }
}
