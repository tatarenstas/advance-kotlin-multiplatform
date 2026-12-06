package ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved

/** A post as it is stored locally. */
internal data class SavedPost(
    val id: Int,
    val title: String,
    val body: String,
    val userId: Int,
    val likes: Int,
    val dislikes: Int,
    val views: Int,
    val tags: List<String>,
    val savedAt: Long,
)
