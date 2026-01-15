package dev.panuszewski.endlesstodo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform