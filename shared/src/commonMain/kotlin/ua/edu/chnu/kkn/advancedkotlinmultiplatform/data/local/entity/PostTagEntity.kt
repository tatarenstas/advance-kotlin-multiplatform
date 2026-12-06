package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * 1:N with [SavedPostEntity]: one row per item of the JSON `tags` array.
 *
 * Up to v3 the row held the tag text in `name`; since v4 it points to [TagEntity] through
 * `tag_id` (see `MIGRATION_3_4`). Row ids are kept by the migration.
 */
@Entity(
    tableName = "post_tags",
    foreignKeys = [
        ForeignKey(
            entity = SavedPostEntity::class,
            parentColumns = ["id"],
            childColumns = ["post_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["post_id", "tag_id"], unique = true),
        Index(value = ["tag_id"]),
    ],
)
internal data class PostTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "post_id") val postId: Int,
    @ColumnInfo(name = "tag_id") val tagId: Long,
)
