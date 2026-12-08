package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved

import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostDetails
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost

/*
 * Conversions between the network model (Post), the Room rows and the domain model (SavedPost).
 * Kept as pure functions so they are covered by plain unit tests.
 */

/** API `userId` is stored as `author_id` since schema v3. */
internal fun Post.toSavedPostEntity(savedAt: Long) = SavedPostEntity(
    id = id,
    title = title,
    body = body,
    authorId = userId,
    savedAt = savedAt,
    views = views,
)

internal fun Post.toReactionsEntity() = PostReactionsEntity(
    postId = id,
    likes = reactions.likes,
    dislikes = reactions.dislikes,
)

/** The API may repeat a tag or send blank ones; the database keeps each name once. */
internal fun Post.toTagNames(): List<String> =
    tags.map(String::trim).filter(String::isNotEmpty).distinct()

/** A missing reactions row (it is optional in the 1:1 relation) counts as zero reactions. */
internal fun SavedPostDetails.toDomain() = SavedPost(
    id = post.id,
    title = post.title,
    body = post.body,
    userId = post.authorId,
    likes = reactions?.likes ?: 0,
    dislikes = reactions?.dislikes ?: 0,
    views = post.views,
    tags = tags.map { it.tag.name }.sorted(),
    savedAt = post.savedAt,
)

/** Direct conversion used where there is no database (the browser fallback). */
internal fun Post.toSavedPost(savedAt: Long) = SavedPost(
    id = id,
    title = title,
    body = body,
    userId = userId,
    likes = reactions.likes,
    dislikes = reactions.dislikes,
    views = views,
    tags = toTagNames().sorted(),
    savedAt = savedAt,
)
