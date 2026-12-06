package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.migration

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

/**
 * 2 -> 3: `saved_posts.user_id` is now `author_id`. Without this spec Room cannot tell a
 * rename from "drop user_id + add author_id" and stops with "AutoMigration Failure".
 */
@RenameColumn(tableName = "saved_posts", fromColumnName = "user_id", toColumnName = "author_id")
internal class Migration2To3 : AutoMigrationSpec
