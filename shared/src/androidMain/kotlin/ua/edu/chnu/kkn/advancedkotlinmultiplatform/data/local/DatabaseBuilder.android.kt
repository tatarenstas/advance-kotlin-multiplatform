package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

internal fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<DaymarkDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath(DATABASE_FILE_NAME)
    return Room.databaseBuilder<DaymarkDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
