package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

/** 1:1 with [SavedPostEntity]: the JSON `reactions` object, keyed by the owning post id. */
@Entity(
    tableName = "post_reactions",
    foreignKeys = [
        ForeignKey(
            entity = SavedPostEntity::class,
            parentColumns = ["id"],
            childColumns = ["post_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class PostReactionsEntity(
    @PrimaryKey @ColumnInfo(name = "post_id") val postId: Int,
    val likes: Int,
    val dislikes: Int,
)
