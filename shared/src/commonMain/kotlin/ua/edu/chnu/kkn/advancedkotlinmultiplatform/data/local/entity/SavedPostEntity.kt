package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A post bookmarked from the DummyJSON feed.
 *
 * v1 did not store the API's `views` counter; v2 adds it with a default so existing rows
 * migrate automatically. `saved_at` is local-only and does not exist in the JSON.
 */
@Entity(tableName = "saved_posts")
internal data class SavedPostEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val body: String,
    @ColumnInfo(name = "author_id") val authorId: Int,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
    @ColumnInfo(defaultValue = "0") val views: Int = 0,
)
