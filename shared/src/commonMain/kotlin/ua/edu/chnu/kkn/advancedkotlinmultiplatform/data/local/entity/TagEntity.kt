package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** v4: every distinct tag name is stored once and referenced from [PostTagEntity]. */
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)],
)
internal data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)
