package dev.panuszewski.endless_todo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "endless_todo",
    ) {
        App()
    }
}