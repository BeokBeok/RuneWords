package com.beok.runewords.detail.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.beok.runewords.common.navigation.DeepLinkBaseUrl
import com.beok.runewords.detail.presentation.DetailScreen

fun NavController.navigateToDetail(runeWordName: String) {
    navigate(route = Detail(runeWordName = runeWordName.removeSuffix(suffix = "_"))) {
        launchSingleTop = true
    }
}

fun NavGraphBuilder.detailScreen(
    bannerAd: @Composable () -> Unit,
    showReviewWriteForm: () -> Unit,
    onBackClick: () -> Unit,
    onRuneClick: (String) -> Unit
) {
    composable<Detail>(
        deepLinks = listOf(navDeepLink<Detail>(basePath = "$DeepLinkBaseUrl/runewords"))
    ) {
        DetailScreen(
            bannerAd = bannerAd,
            showReviewWriteForm = showReviewWriteForm,
            onBackClick = onBackClick,
            onRuneClick = onRuneClick
        )
    }
}
