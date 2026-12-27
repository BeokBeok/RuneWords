package com.beok.runewords.navigation

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.beok.runewords.ad.AdConsentManager
import com.beok.runewords.combination.presentation.navigation.Combination
import com.beok.runewords.combination.presentation.navigation.combinationScreen
import com.beok.runewords.combination.presentation.navigation.navigateToCombination
import com.beok.runewords.detail.presentation.navigation.detailScreen
import com.beok.runewords.detail.presentation.navigation.navigateToDetail
import com.beok.runewords.home.presentation.navigation.Home
import com.beok.runewords.home.presentation.navigation.homeScreen
import com.beok.runewords.info.presentation.navigation.RuneInfo
import com.beok.runewords.info.presentation.navigation.navigateToRuneInfo
import com.beok.runewords.info.presentation.navigation.runeInfoScreen
import com.beok.runewords.notification.domain.SeasonNotificationRepository
import com.beok.runewords.notification.presentation.SeasonSuggestionCard
import com.beok.runewords.notification.presentation.navigation.navigateToNotification
import com.beok.runewords.notification.presentation.navigation.notificationScreen
import com.beok.runewords.ranking.presentation.navigation.navigateToRanking
import com.beok.runewords.ranking.presentation.navigation.rankingScreen
import com.beok.runewords.tracking.LocalTracker

private const val TransitionDurationMillis = 300

private val replaceRuneInfo = navOptions { popUpTo<RuneInfo> { inclusive = true } }

@Composable
internal fun RuneWordsNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = Home,
    seasonNotificationRepository: SeasonNotificationRepository,
    showReviewWriteForm: () -> Unit,
    adConsentManager: AdConsentManager,
    onDetailEnter: () -> Unit,
    onDetailReturn: () -> Unit
) {
    val onRuneWordClick: (String) -> Unit = { runeWordName ->
        seasonNotificationRepository.recordDetailView()
        navController.navigateToDetail(runeWordName)
    }
    HandleNewIntent(navController = navController)
    ObserveDestination(
        navController = navController,
        onDetailEnter = onDetailEnter,
        onDetailReturn = onDetailReturn
    )
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(SlideDirection.Start, tween(TransitionDurationMillis))
        },
        exitTransition = {
            slideOutOfContainer(SlideDirection.Start, tween(TransitionDurationMillis))
        },
        popEnterTransition = {
            slideIntoContainer(SlideDirection.End, tween(TransitionDurationMillis))
        },
        popExitTransition = {
            slideOutOfContainer(SlideDirection.End, tween(TransitionDurationMillis))
        },
        // navigation 2.10부터 제스처 뒤로가기는 이 값을 쓰고, 기본값은 페이드+축소다.
        predictivePopEnterTransition = {
            slideIntoContainer(SlideDirection.End, tween(TransitionDurationMillis))
        },
        predictivePopExitTransition = {
            slideOutOfContainer(SlideDirection.End, tween(TransitionDurationMillis))
        }
    ) {
        homeWithSuggestion(navController, seasonNotificationRepository, adConsentManager)
        notificationScreen(onBackClick = { navController.popBackStack() })
        rankingScreen(
            onBackClick = { navController.popBackStack() },
            onRuneClick = navController::navigateToCombination,
            onRuneWordClick = onRuneWordClick
        )
        combinationScreen(
            onRuneInfoClick = navController::navigateToRuneInfo,
            onRuneWordClick = onRuneWordClick
        )
        runeInfoScreen(
            onBackClick = { navController.popBackStack() },
            // 룬 정보끼리 이동해도 뒤로가기 한 번에 조합 화면으로 돌아가게 한다.
            onRuneClick = {
                navController.navigateToRuneInfo(it, replaceRuneInfo)
            }
        )
        detailWithAds(navController, adConsentManager, showReviewWriteForm)
    }
}

private fun NavGraphBuilder.detailWithAds(
    navController: NavHostController,
    adConsentManager: AdConsentManager,
    showReviewWriteForm: () -> Unit
) {
    detailScreen(
        canRequestAds = {
            adConsentManager.canRequestAds.collectAsStateWithLifecycle().value
        },
        showReviewWriteForm = showReviewWriteForm,
        onBackClick = { navController.popBackStack() },
        onRuneClick = {
            navController.navigateToCombination(it) {
                popUpTo<Combination> {
                    inclusive = true
                }
            }
        }
    )
}

private fun NavGraphBuilder.homeWithSuggestion(
    navController: NavHostController,
    seasonNotificationRepository: SeasonNotificationRepository,
    adConsentManager: AdConsentManager
) {
    homeScreen(
        onRuneClick = navController::navigateToCombination,
        onRankingClick = navController::navigateToRanking,
        onNotificationClick = { navController.navigateToNotification() },
        isSuggestionVisible = {
            seasonNotificationRepository.settings.collectAsStateWithLifecycle()
                .value.isSuggestionVisible
        },
        suggestionCard = {
            SeasonSuggestionCard(
                onAcceptClick = { navController.navigateToNotification(enable = true) },
                onDismissClick = seasonNotificationRepository::dismissSuggestion
            )
        },
        privacyOptions = {
            AdPrivacyOptions(adConsentManager = adConsentManager)
        }
    )
}

/** Activity가 singleTop이라 앱이 켜져 있을 때 누른 App Links는 onNewIntent로 온다. */
@Composable
private fun HandleNewIntent(navController: NavHostController) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    DisposableEffect(activity, navController) {
        val listener = Consumer<Intent> { navController.handleDeepLink(it) }
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
}

@Composable
private fun ObserveDestination(
    navController: NavHostController,
    onDetailEnter: () -> Unit,
    onDetailReturn: () -> Unit
) {
    val tracking = LocalTracker.current
    val currentOnDetailEnter by rememberUpdatedState(onDetailEnter)
    val currentOnDetailReturn by rememberUpdatedState(onDetailReturn)
    DisposableEffect(navController, tracking) {
        val listener = DestinationListener(
            tracking = tracking,
            onDetailEnter = { currentOnDetailEnter() },
            onDetailReturn = { currentOnDetailReturn() }
        )
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
}
