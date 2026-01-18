package dev.panuszewski.endlesstodo.infrastructure

import dev.panuszewski.endlesstodo.db.AppDatabase

expect fun createDatabase(): AppDatabase
