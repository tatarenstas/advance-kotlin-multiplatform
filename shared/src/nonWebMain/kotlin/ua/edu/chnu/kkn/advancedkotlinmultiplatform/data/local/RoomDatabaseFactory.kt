package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.migration.MIGRATION_3_4

/**
 * Finishes a platform builder with the shared driver, query dispatcher and manual migrations.
 * 1 -> 2 and 2 -> 3 are auto-migrations declared on [DaymarkDatabase].
 */
internal fun getRoomDatabase(builder: RoomDatabase.Builder<DaymarkDatabase>): DaymarkDatabase =
    builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
