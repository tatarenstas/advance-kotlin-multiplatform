package ua.edu.chnu.kkn.advancedkotlinmultiplatform.mappers

import androidx.paging.PagingSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsPageUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakePostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.paging.PostsLoadException
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.paging.PostsPagingSource

/** PostsPagingSource maps one API page (limit/skip/total) to a Paging LoadResult. */
class PostsPagingSourceTest {
    private val repository = FakePostRepository(total = 25)
    private val source = PostsPagingSource(ObtainPostsPageUseCase(repository))

    private suspend fun load(key: Int?, size: Int = 10) =
        source.load(PagingSource.LoadParams.Refresh(key = key, loadSize = size, placeholdersEnabled = false))

    @Test
    fun firstPage_startsAtSkipZeroAndPointsToNextOffset() = runTest {
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(load(key = null))

        assertEquals(listOf(10 to 0), repository.pageRequests)
        assertEquals(10, page.data.size)
        assertNull(page.prevKey)
        assertEquals(10, page.nextKey)
    }

    @Test
    fun middlePage_hasPreviousAndNextKeys() = runTest {
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(load(key = 10))

        assertEquals(0, page.prevKey)
        assertEquals(20, page.nextKey)
    }

    @Test
    fun lastPartialPage_endsPagination() = runTest {
        val page = assertIs<PagingSource.LoadResult.Page<Int, *>>(load(key = 20))

        assertEquals(5, page.data.size)
        assertNull(page.nextKey)
    }

    @Test
    fun apiFailure_becomesLoadError() = runTest {
        repository.pageFailure = "HTTP 500"

        val error = assertIs<PagingSource.LoadResult.Error<Int, *>>(load(key = null))
        assertIs<PostsLoadException>(error.throwable)
        assertEquals("HTTP 500", error.throwable.message)
    }
}
