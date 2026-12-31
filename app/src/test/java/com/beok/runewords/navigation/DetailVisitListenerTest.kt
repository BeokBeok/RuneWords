package com.beok.runewords.navigation

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.presentation.navigation.Combination
import com.beok.runewords.combination.presentation.navigation.navigateToCombination
import com.beok.runewords.detail.presentation.navigation.Detail
import com.beok.runewords.detail.presentation.navigation.navigateToDetail
import com.beok.runewords.home.presentation.navigation.Home
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DetailVisitListenerTest {

    private var enterCount = 0
    private val leaves = mutableListOf<Boolean>()
    private val lifecycleOwner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry(this)
    }
    private val navController = NavHostController(ApplicationProvider.getApplicationContext())

    @Before
    fun setUp() {
        lifecycleOwner.lifecycle.currentState = Lifecycle.State.RESUMED
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        navController.setLifecycleOwner(lifecycleOwner)
        navController.setViewModelStore(ViewModelStore())
        navController.graph = navController.createGraph(startDestination = Home) {
            composable<Home> {}
            composable<Combination> {}
            composable<Detail> {}
        }
        navController.addOnDestinationChangedListener(
            DetailVisitListener(
                onDetailEnter = { enterCount++ },
                onDetailLeave = { leaves += it }
            )
        )
    }

    @Test
    fun `상세에서 뒤로 가면_돌아왔다고 한 번 알린다`() {
        navController.navigateToCombination("EL")
        navController.navigateToDetail("spirit")
        assertEquals(1, enterCount)
        assertEquals(emptyList<Boolean>(), leaves)

        navController.popBackStack()
        navController.popBackStack()

        assertEquals(listOf(true), leaves)
    }

    @Test
    fun `상세에서 룬을 눌러 다른 화면으로 가면_돌아오지 않고 나갔다고 알린다`() {
        navController.navigateToCombination("EL")
        navController.navigateToDetail("spirit")

        navController.navigateToCombination("TAL") {
            popUpTo<Combination> { inclusive = true }
        }

        assertEquals(listOf(false), leaves)
    }
}
