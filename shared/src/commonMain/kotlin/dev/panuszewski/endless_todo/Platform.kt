package dev.panuszewski.endless_todo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform