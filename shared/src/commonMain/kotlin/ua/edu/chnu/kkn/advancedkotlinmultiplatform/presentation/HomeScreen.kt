package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.ui.AppIcons
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.Res
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.tab_feed
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.tab_saved

internal enum class HomeTab(val label: StringResource, val icon: () -> ImageVector) {
    /** Network result from the previous lab (paged DummyJSON posts). */
    Feed(Res.string.tab_feed, { AppIcons.Feed }),

    /** Result of the SQL query against the local Room database. */
    Saved(Res.string.tab_saved, { AppIcons.Bookmark }),
}

@Composable
internal fun HomeScreen() {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Feed) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon(), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            when (selectedTab) {
                HomeTab.Feed -> PostsHomeScreen()
                HomeTab.Saved -> SavedPostsScreen()
            }
        }
    }
}
