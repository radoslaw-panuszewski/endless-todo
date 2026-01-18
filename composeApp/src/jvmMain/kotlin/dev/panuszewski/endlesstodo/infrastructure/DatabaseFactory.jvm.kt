package dev.panuszewski.endlesstodo.infrastructure

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.panuszewski.endlesstodo.db.AppDatabase
import java.io.File

actual fun createDatabase(): AppDatabase {
    val userHome = System.getProperty("user.home")
    val appDir = File(userHome, ".endlesstodo")
    if (!appDir.exists()) {
        appDir.mkdirs()
    }
    val dbFile = File(appDir, "endlesstodo.db")
    val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
    if (!dbFile.exists()) {
        AppDatabase.Schema.create(driver)
    }
    return AppDatabase(driver)
}
