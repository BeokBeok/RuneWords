package com.beok.runewords.detail.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.beok.runewords.common.navigation.DeepLinkBaseUrl
import com.beok.runewords.detail.presentation.DetailRoute
import com.beok.runewords.detail.presentation.SimulatorRoute

fun NavController.navigateToDetail(runeWordName: String) {
    navigate(route = Detail(runeWordName = runeWordName.removeSuffix(suffix = "_"))) {
        launchSingleTop = true
    }
}

fun NavController.navigateToSimulator(runeWordName: String) {
    navigate(route = Simulator(runeWordName = runeWordName.removeSuffix(suffix = "_"))) {
        launchSingleTop = true
    }
}

fun NavGraphBuilder.detailScreen(
    showReviewWriteForm: () -> Unit,
    onRuneClick: (String) -> Unit,
    onSimulatorClick: (String) -> Unit
) {
    composable<Detail>(
        deepLinks = listOf(navDeepLink<Detail>(basePath = "$DeepLinkBaseUrl/runewords"))
    ) {
        DetailRoute(
            showReviewWriteForm = showReviewWriteForm,
            onRuneClick = onRuneClick,
            onSimulatorClick = onSimulatorClick
        )
    }
}

fun NavGraphBuilder.simulatorScreen() {
    composable<Simulator> {
        SimulatorRoute()
    }
}
