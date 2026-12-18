package com.beok.runewords.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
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
import com.beok.runewords.ranking.presentation.navigation.navigateToRanking
import com.beok.runewords.ranking.presentation.navigation.rankingScreen

private const val TransitionDurationMillis = 300

private val replaceRuneInfo = navOptions { popUpTo<RuneInfo> { inclusive = true } }

@Composable
fun RuneWordsNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = Home,
    showReviewWriteForm: () -> Unit,
    showInterstitial: (onFinished: () -> Unit) -> Unit
) {
    val onRuneWordClick: (String) -> Unit = { runeWordName ->
        showInterstitial { navController.navigateToDetail(runeWordName) }
    }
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
        homeScreen(
            onRuneClick = navController::navigateToCombination,
            onRankingClick = navController::navigateToRanking
        )
        rankingScreen(
            onBackClick = { navController.popBackStack() },
            onRuneClick = navController::navigateToCombination,
            onRuneWordClick = onRuneWordClick
        )
        combinationScreen(
            onRuneInfoClick = navController::navigateToRuneInfo,
            onRuneWordClick = onRuneWordClick,
            showInterstitial = showInterstitial
        )
        runeInfoScreen(
            onBackClick = { navController.popBackStack() },
            // 룬 정보끼리 이동해도 뒤로가기 한 번에 조합 화면으로 돌아가게 한다.
            onRuneClick = {
                navController.navigateToRuneInfo(it, replaceRuneInfo)
            }
        )
        detailScreen(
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
}
