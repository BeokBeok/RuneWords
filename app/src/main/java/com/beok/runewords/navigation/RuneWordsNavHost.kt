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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.beok.runewords.ad.BannerAd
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
import com.beok.runewords.tracking.logScreenView
import kotlinx.coroutines.flow.StateFlow
import com.beok.runewords.common.resource.R as ResourceR

private const val TransitionDurationMillis = 300

private val replaceRuneInfo = navOptions { popUpTo<RuneInfo> { inclusive = true } }

@Composable
fun RuneWordsNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = Home,
    seasonNotificationRepository: SeasonNotificationRepository,
    canRequestAds: StateFlow<Boolean>,
    isPrivacyOptionsRequired: StateFlow<Boolean>,
    onPrivacyOptionsClick: () -> Unit,
    showReviewWriteForm: () -> Unit,
    onDetailEnter: () -> Unit,
    onDetailLeave: (isReturned: Boolean) -> Unit
) {
    val onRuneWordClick: (String) -> Unit = { runeWordName ->
        seasonNotificationRepository.recordDetailView()
        navController.navigateToDetail(runeWordName)
    }
    val bannerAd: @Composable (Int) -> Unit = { BannerAd(canRequestAds, adUnitResID = it) }
    HandleNewIntent(navController = navController)
    TrackScreenView(navController = navController)
    ObserveDetailVisit(navController, onDetailEnter, onDetailLeave)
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
        homeWithSuggestion(
            navController = navController,
            seasonNotificationRepository = seasonNotificationRepository,
            isPrivacyOptionsRequired = isPrivacyOptionsRequired,
            onPrivacyOptionsClick = onPrivacyOptionsClick
        )
        notificationScreen(onBackClick = { navController.popBackStack() })
        rankingScreen(
            bannerAd = { bannerAd(ResourceR.string.admob_banner_ranking_app_key) },
            onBackClick = { navController.popBackStack() },
            onRuneClick = navController::navigateToCombination,
            onRuneWordClick = onRuneWordClick
        )
        combinationScreen(
            bannerAd = { bannerAd(ResourceR.string.admob_banner_combination_app_key) },
            onRuneInfoClick = navController::navigateToRuneInfo,
            onRuneWordClick = onRuneWordClick
        )
        runeInfoScreen(
            bannerAd = { bannerAd(ResourceR.string.admob_banner_rune_info_app_key) },
            onBackClick = { navController.popBackStack() },
            // 룬 정보끼리 이동해도 뒤로가기 한 번에 조합 화면으로 돌아가게 한다.
            onRuneClick = { navController.navigateToRuneInfo(it, replaceRuneInfo) }
        )
        detailWithAds(navController, canRequestAds, showReviewWriteForm)
    }
}

private fun NavGraphBuilder.homeWithSuggestion(
    navController: NavHostController,
    seasonNotificationRepository: SeasonNotificationRepository,
    isPrivacyOptionsRequired: StateFlow<Boolean>,
    onPrivacyOptionsClick: () -> Unit
) {
    homeScreen(
        onRuneClick = navController::navigateToCombination,
        onRankingClick = navController::navigateToRanking,
        onNotificationClick = { navController.navigateToNotification() },
        onPrivacyOptionsClick = onPrivacyOptionsClick,
        isPrivacyOptionsVisible = { isPrivacyOptionsRequired.collectAsStateWithLifecycle().value },
        isSuggestionVisible = {
            seasonNotificationRepository.settings.collectAsStateWithLifecycle()
                .value.isSuggestionVisible
        },
        suggestionCard = {
            SeasonSuggestionCard(
                onAcceptClick = { navController.navigateToNotification(enable = true) },
                onDismissClick = seasonNotificationRepository::dismissSuggestion
            )
        }
    )
}

private fun NavGraphBuilder.detailWithAds(
    navController: NavHostController,
    canRequestAds: StateFlow<Boolean>,
    showReviewWriteForm: () -> Unit
) {
    detailScreen(
        bannerAd = { BannerAd(canRequestAds, ResourceR.string.admob_banner_app_key) },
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
private fun ObserveDetailVisit(
    navController: NavHostController,
    onDetailEnter: () -> Unit,
    onDetailLeave: (isReturned: Boolean) -> Unit
) {
    val currentOnDetailEnter by rememberUpdatedState(onDetailEnter)
    val currentOnDetailLeave by rememberUpdatedState(onDetailLeave)
    DisposableEffect(navController) {
        val listener = DetailVisitListener(
            onDetailEnter = { currentOnDetailEnter() },
            onDetailLeave = { currentOnDetailLeave(it) }
        )
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
}

/** 전면 광고에서 돌아오면 Firebase가 현재 화면을 Activity 이름으로 되돌리므로 resume마다 다시 보낸다. */
@Composable
private fun TrackScreenView(navController: NavHostController) {
    val tracking = LocalTracker.current
    val entry by navController.currentBackStackEntryAsState()
    LifecycleResumeEffect(entry) {
        entry?.destination?.route?.let { tracking.logScreenView(screenName(it)) }
        onPauseOrDispose { }
    }
}

/** 경로는 "패키지.Combination/{rune}", "패키지.Notification?enable={enable}" 형식이다. 클래스 이름만 남긴다. */
internal fun screenName(route: String): String =
    route.substringBefore('/').substringBefore('?').substringAfterLast('.')
