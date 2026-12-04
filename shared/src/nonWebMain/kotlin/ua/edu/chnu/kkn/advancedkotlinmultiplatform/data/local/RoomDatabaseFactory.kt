package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** Finishes a platform builder with the shared driver and query dispatcher. */
internal fun getRoomDatabase(builder: RoomDatabase.Builder<DaymarkDatabase>): DaymarkDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
