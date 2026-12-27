package com.beok.runewords.home.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.beok.runewords.home.presentation.HomeScreen

fun NavGraphBuilder.homeScreen(
    onRuneClick: (String) -> Unit,
    onRankingClick: () -> Unit,
    onNotificationClick: () -> Unit,
    isSuggestionVisible: @Composable () -> Boolean,
    suggestionCard: @Composable () -> Unit,
    privacyOptions: @Composable () -> Unit
) {
    composable<Home> {
        HomeScreen(
            onRuneClick = onRuneClick,
            onRankingClick = onRankingClick,
            onNotificationClick = onNotificationClick,
            isSuggestionVisible = isSuggestionVisible(),
            suggestionCard = suggestionCard,
            privacyOptions = privacyOptions
        )
    }
}
