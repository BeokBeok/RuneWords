package com.beok.runewords.combination.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.beok.runewords.combination.presentation.CombinationScreen
import com.beok.runewords.common.navigation.DeepLinkBaseUrl

fun NavController.navigateToCombination(
    rune: String,
    builder: (NavOptionsBuilder.() -> Unit)? = null
) {
    navigate(route = Combination(rune = rune)) {
        if (builder != null) builder()
        launchSingleTop = true
    }
}

fun NavGraphBuilder.combinationScreen(
    bannerAd: @Composable () -> Unit,
    onRuneInfoClick: (String) -> Unit,
    onRuneWordClick: (String) -> Unit
) {
    composable<Combination>(
        deepLinks = listOf(navDeepLink<Combination>(basePath = "$DeepLinkBaseUrl/rune"))
    ) {
        CombinationScreen(
            bannerAd = bannerAd,
            onRuneInfoClick = onRuneInfoClick,
            onRuneWordClick = onRuneWordClick
        )
    }
}
