package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.Res
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.back_to_list
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.likes
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.post_author
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.post_details
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.post_tags
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.posts_subtitle
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.posts_title
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.posts_load_error
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.refresh
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.retry
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.select_post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.views

@Composable
internal fun PostsHomeScreen(
    viewModel: PostsViewModel = koinViewModel(),
) {
    val posts = viewModel.posts.collectAsLazyPagingItems()
    var selectedPost by remember { mutableStateOf<Post?>(null) }

    if (isTwoPaneLayout()) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            PostsListPane(
                posts = posts,
                onSelect = { selectedPost = it },
                modifier = Modifier.weight(0.46f).fillMaxSize(),
            )
            Spacer(Modifier.width(24.dp))
            PostDetailPane(
                post = selectedPost,
                modifier = Modifier.weight(0.54f).fillMaxSize(),
            )
        }
    } else if (selectedPost == null) {
        PostsListPane(
            posts = posts,
            onSelect = { selectedPost = it },
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        PostDetailPane(
            post = selectedPost,
            onBack = { selectedPost = null },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PostsListPane(
    posts: LazyPagingItems<Post>,
    onSelect: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(24.dp),
    ) {
        Text(stringResource(Res.string.posts_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(Res.string.posts_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = posts::refresh, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.refresh))
        }
        Spacer(Modifier.height(14.dp))
        PostsList(posts = posts, onSelect = onSelect, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PostsList(
    posts: LazyPagingItems<Post>,
    onSelect: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        when (val refresh = posts.loadState.refresh) {
            is LoadState.Loading -> item(key = "refresh_loading") { CenteredLoader() }
            is LoadState.Error -> item(key = "refresh_error") {
                LoadError(refresh.error.message, onRetry = posts::retry)
            }
            is LoadState.NotLoading -> Unit
        }

        items(
            count = posts.itemCount,
            key = posts.itemKey { post -> post.id },
        ) { index ->
            posts[index]?.let { post ->
                PostListItem(post = post, onClick = { onSelect(post) })
                Spacer(Modifier.height(10.dp))
            }
        }

        when (val append = posts.loadState.append) {
            is LoadState.Loading -> item(key = "append_loading") { CenteredLoader() }
            is LoadState.Error -> item(key = "append_error") {
                LoadError(append.error.message, onRetry = posts::retry)
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun PostListItem(post: Post, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("#${post.id}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(4.dp))
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                post.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PostDetailPane(
    post: Post?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (onBack != null) {
            Button(onClick = onBack) { Text(stringResource(Res.string.back_to_list)) }
            Spacer(Modifier.height(24.dp))
        }
        if (post == null) {
            Text(
                stringResource(Res.string.select_post),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
            )
        } else {
            Text(stringResource(Res.string.post_details), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(12.dp))
            Text(post.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Text(post.body, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text(stringResource(Res.string.post_author, post.userId), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(Res.string.likes, post.reactions.likes), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(Res.string.views, post.views), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(Res.string.post_tags), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Text(post.tags.joinToString(separator = "  ") { "#$it" }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CenteredLoader() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun LoadError(message: String?, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            message ?: stringResource(Res.string.posts_load_error),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(10.dp))
        Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
    }
}
