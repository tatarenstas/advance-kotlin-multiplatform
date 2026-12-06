package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao.PostReactionsDao
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao.PostTagDao
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao.SavedPostDao
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.TagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.migration.Migration2To3

internal const val DATABASE_FILE_NAME = "daymark.db"

@Database(
    entities = [
        SavedPostEntity::class,
        PostReactionsEntity::class,
        PostTagEntity::class,
        TagEntity::class,
    ],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        // 1 -> 2: new NOT NULL column `saved_posts.views` with DEFAULT 0.
        AutoMigration(from = 1, to = 2),
        // 2 -> 3: rename saved_posts.user_id to author_id.
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
        // 3 -> 4 is a manual migration (data transformation): see MIGRATION_3_4.
    ],
)
@ConstructedBy(DaymarkDatabaseConstructor::class)
internal abstract class DaymarkDatabase : RoomDatabase() {
    abstract fun savedPostDao(): SavedPostDao
    abstract fun postReactionsDao(): PostReactionsDao
    abstract fun postTagDao(): PostTagDao
}

// The Room compiler generates the `actual` implementations for every target.
@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect object DaymarkDatabaseConstructor : RoomDatabaseConstructor<DaymarkDatabase> {
    override fun initialize(): DaymarkDatabase
}
