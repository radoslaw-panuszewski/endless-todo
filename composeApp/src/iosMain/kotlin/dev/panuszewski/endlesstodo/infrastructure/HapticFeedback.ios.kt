package dev.panuszewski.endlesstodo.infrastructure

import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType

actual class HapticFeedback actual constructor() {
    
    private val impactGenerator = UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium)
    private val notificationGenerator = UINotificationFeedbackGenerator()
    
    actual fun trigger(type: HapticType) {
        when (type) {
            HapticType.ERROR -> {
                notificationGenerator.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
            }
            HapticType.DRAG_START -> {
                impactGenerator.impactOccurred()
            }
        }
    }
}
