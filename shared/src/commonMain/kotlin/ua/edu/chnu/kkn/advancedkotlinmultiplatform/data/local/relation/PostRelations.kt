package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.TagEntity

/** 1:1 — a saved post with its (optional) reactions row. */
internal data class SavedPostWithReactions(
    @Embedded val post: SavedPostEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["post_id"])
    val reactions: PostReactionsEntity?,
)

/** One `post_tags` row together with the tag it points to. */
internal data class PostTagWithName(
    @Embedded val link: PostTagEntity,
    @Relation(parentColumns = ["tag_id"], entityColumns = ["id"])
    val tag: TagEntity,
)

/** 1:N — a saved post with all of its tags. */
internal data class SavedPostWithTags(
    @Embedded val post: SavedPostEntity,
    @Relation(entity = PostTagEntity::class, parentColumns = ["id"], entityColumns = ["post_id"])
    val tags: List<PostTagWithName>,
)

/** Both relations together; this is what the Saved tab renders. */
internal data class SavedPostDetails(
    @Embedded val post: SavedPostEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["post_id"])
    val reactions: PostReactionsEntity?,
    @Relation(entity = PostTagEntity::class, parentColumns = ["id"], entityColumns = ["post_id"])
    val tags: List<PostTagWithName>,
)
