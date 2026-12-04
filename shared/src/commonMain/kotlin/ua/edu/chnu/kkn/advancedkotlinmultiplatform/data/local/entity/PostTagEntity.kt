package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** 1:N with [SavedPostEntity]: one row per item of the JSON `tags` array. */
@Entity(
    tableName = "post_tags",
    foreignKeys = [
        ForeignKey(
            entity = SavedPostEntity::class,
            parentColumns = ["id"],
            childColumns = ["post_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["post_id", "name"], unique = true)],
)
internal data class PostTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "post_id") val postId: Int,
    val name: String,
)
