package ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.auth.model.response.RefreshResponse
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.common.Result
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.requests.NewPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Posts
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.auth.AuthRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.onboarding.OnboardingRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.PostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

internal class FakeSavedPostRepository(initial: List<SavedPost> = emptyList()) : SavedPostRepository {
    val posts = MutableStateFlow(initial)
    val saveCalls = mutableListOf<Post>()
    val removeCalls = mutableListOf<Int>()

    override fun observeSavedPostIds(): Flow<Set<Int>> = posts.map { list -> list.map { it.id }.toSet() }
    override fun observeSavedPosts(): Flow<List<SavedPost>> = posts

    override suspend fun save(post: Post) {
        saveCalls += post
        posts.update { it + post.toSavedPost(savedAt = saveCalls.size.toLong()) }
    }

    override suspend fun remove(postId: Int) {
        removeCalls += postId
        posts.update { list -> list.filterNot { it.id == postId } }
    }
}

internal class FakePostRepository(
    var total: Int = 25,
    var pageFailure: String? = null,
    var allPostsResult: Result<Posts> = Result.Success(postsPage(limit = 3, skip = 0, total = 3)),
) : PostRepository {
    val pageRequests = mutableListOf<Pair<Int, Int>>()
    val updatedPosts = mutableListOf<Post>()
    val deletedIds = mutableListOf<Int>()
    val addedPosts = mutableListOf<NewPost>()

    override suspend fun getAllPosts(): Result<Posts> = allPostsResult

    override suspend fun getPosts(limit: Int, skip: Int): Result<Posts> {
        pageRequests += limit to skip
        pageFailure?.let { return Result.Failure(it) }
        return Result.Success(postsPage(limit = limit, skip = skip, total = total))
    }

    override suspend fun addPost(post: NewPost): Result<String> {
        addedPosts += post
        return Result.Success("created")
    }

    override suspend fun updatePost(post: Post): Result<String> {
        updatedPosts += post
        return Result.Success("updated ${post.id}")
    }

    override suspend fun deletePost(postId: Int): Result<String> {
        deletedIds += postId
        return Result.Success("deleted $postId")
    }
}

internal class FakeAuthRepository(
    var loginResult: Result<Unit> = Result.Success(Unit),
    var authenticated: Boolean = false,
) : AuthRepository {
    val loginCalls = mutableListOf<Pair<String, String>>()

    override suspend fun login(username: String, password: String): Result<Unit> {
        loginCalls += username to password
        return loginResult
    }

    override suspend fun refresh(refreshToken: String): Result<RefreshResponse> =
        Result.Failure("not used")

    override suspend fun isAuthenticated(): Boolean = authenticated
}

/** [gate] lets a test hold `completeOnboarding()` open to observe the in-progress state. */
internal class FakeOnboardingRepository(
    var completed: Boolean = false,
    var gate: CompletableDeferred<Unit>? = null,
) : OnboardingRepository {
    var completeCalls = 0
        private set

    override suspend fun hasCompletedOnboarding(): Boolean = completed

    override suspend fun completeOnboarding() {
        completeCalls++
        gate?.await()
        completed = true
    }
}
