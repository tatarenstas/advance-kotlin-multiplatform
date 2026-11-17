package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/**
 * Uses Material 3's cross-platform window information instead of a fixed pixel size.
 * Medium and expanded windows have enough horizontal room for two independent panes.
 */
@Composable
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun isTwoPaneLayout(): Boolean =
    currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
