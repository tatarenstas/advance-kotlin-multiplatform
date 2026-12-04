package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

/** Stored in `~/.daymark/daymark.db` so saved posts survive restarts of the desktop app. */
internal fun getDatabaseBuilder(): RoomDatabase.Builder<DaymarkDatabase> {
    val directory = File(System.getProperty("user.home"), ".daymark").apply { mkdirs() }
    val dbFile = File(directory, DATABASE_FILE_NAME)
    return Room.databaseBuilder<DaymarkDatabase>(name = dbFile.absolutePath)
}
