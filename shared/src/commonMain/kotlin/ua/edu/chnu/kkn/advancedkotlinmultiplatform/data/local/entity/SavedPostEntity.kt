package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A post bookmarked from the DummyJSON feed.
 *
 * Schema v1 intentionally does not store the API's `views` counter: it will be added by a
 * migration in the next lab. `saved_at` is local-only and does not exist in the JSON.
 */
@Entity(tableName = "saved_posts")
internal data class SavedPostEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val body: String,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
)
