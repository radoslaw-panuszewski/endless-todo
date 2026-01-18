package dev.panuszewski.endlesstodo.infrastructure

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.panuszewski.endlesstodo.db.AppDatabase

actual fun createDatabase(): AppDatabase {
    val driver = NativeSqliteDriver(AppDatabase.Schema, "endlesstodo.db")
    return AppDatabase(driver)
}
