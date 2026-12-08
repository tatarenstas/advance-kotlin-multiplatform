package ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes

import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Posts
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Reactions

internal fun testPost(
    id: Int,
    tags: List<String> = listOf("history", "love"),
    likes: Int = 10,
    dislikes: Int = 1,
    views: Int = 100,
) = Post(
    body = "Body $id",
    id = id,
    reactions = Reactions(dislikes = dislikes, likes = likes),
    tags = tags,
    title = "Title $id",
    userId = id * 10,
    views = views,
)

/** Fake DummyJSON backend with [total] posts numbered from 1. */
internal fun postsPage(limit: Int, skip: Int, total: Int): Posts {
    val ids = (skip + 1..minOf(skip + limit, total)).toList()
    return Posts(limit = limit, posts = ids.map { testPost(it) }, skip = skip, total = total)
}
