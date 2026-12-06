package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * 3 -> 4: the tag text moves from `post_tags.name` into its own `tags` table.
 *
 * SQLite cannot change a column's meaning in place, so `post_tags` is rebuilt:
 * create the new tables (SQL copied from `schemas/.../4.json`), copy the data with the
 * text -> id conversion, drop the old table, rename the new one and recreate its indices.
 * `post_tags.id` and `post_tags.post_id` are copied unchanged, so row ids and the link to
 * `saved_posts` are preserved.
 */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // 1. Dictionary table, filled with every distinct tag name.
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `tags` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)",
        )
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_name` ON `tags` (`name`)")
        connection.execSQL("INSERT INTO `tags` (`name`) SELECT DISTINCT `name` FROM `post_tags` ORDER BY `name`")

        // 2. New shape of post_tags.
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `post_tags_new` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`post_id` INTEGER NOT NULL, " +
                "`tag_id` INTEGER NOT NULL, " +
                "FOREIGN KEY(`post_id`) REFERENCES `saved_posts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`tag_id`) REFERENCES `tags`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )

        // 3. Copy with the transformation: tag text -> tag id. Ids stay the same.
        connection.execSQL(
            "INSERT INTO `post_tags_new` (`id`, `post_id`, `tag_id`) " +
                "SELECT pt.`id`, pt.`post_id`, t.`id` FROM `post_tags` AS pt " +
                "INNER JOIN `tags` AS t ON t.`name` = pt.`name`",
        )

        // 4. Swap the tables and recreate the indices from 4.json.
        connection.execSQL("DROP TABLE `post_tags`")
        connection.execSQL("ALTER TABLE `post_tags_new` RENAME TO `post_tags`")
        connection.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_post_tags_post_id_tag_id` " +
                "ON `post_tags` (`post_id`, `tag_id`)",
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_post_tags_tag_id` ON `post_tags` (`tag_id`)")
    }
}
