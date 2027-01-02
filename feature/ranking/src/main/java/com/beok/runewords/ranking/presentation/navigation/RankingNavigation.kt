package com.beok.runewords.ranking.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.beok.runewords.ranking.presentation.RankingScreen

fun NavController.navigateToRanking() {
    navigate(route = Ranking) {
        launchSingleTop = true
    }
}

fun NavGraphBuilder.rankingScreen(
    bannerAd: @Composable () -> Unit,
    onBackClick: () -> Unit,
    onRuneClick: (String) -> Unit,
    onRuneWordClick: (String) -> Unit
) {
    composable<Ranking> {
        RankingScreen(
            bannerAd = bannerAd,
            onBackClick = onBackClick,
            onRuneClick = onRuneClick,
            onRuneWordClick = onRuneWordClick
        )
    }
}
