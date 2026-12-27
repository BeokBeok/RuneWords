package com.beok.runewords.navigation

import android.os.Bundle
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
import com.beok.runewords.tracking.Tracking
import com.google.firebase.analytics.FirebaseAnalytics
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DestinationListenerTest {

    private val screenNames = mutableListOf<String?>()
    private var enterCount = 0
    private var returnCount = 0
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
            DestinationListener(
                tracking = object : Tracking {
                    override fun logEvent(name: String, bundle: Bundle?) {
                        assertEquals(FirebaseAnalytics.Event.SCREEN_VIEW, name)
                        screenNames += bundle?.getString(FirebaseAnalytics.Param.SCREEN_NAME)
                    }
                },
                onDetailEnter = { enterCount++ },
                onDetailReturn = { returnCount++ }
            )
        )
    }

    @Test
    fun `화면을 옮기면_인자를 뺀 화면 이름을 보낸다`() {
        navController.navigateToCombination("EL")
        navController.navigateToDetail("spirit")

        assertEquals(listOf("Home", "Combination", "Detail"), screenNames)
    }

    @Test
    fun `상세에서 뒤로 가면_돌아왔다고 한 번 알린다`() {
        navController.navigateToCombination("EL")
        navController.navigateToDetail("spirit")
        assertEquals(1, enterCount)
        assertEquals(0, returnCount)

        navController.popBackStack()
        navController.popBackStack()

        assertEquals(1, returnCount)
    }

    @Test
    fun `상세에서 룬을 눌러 다른 화면으로 가면_돌아왔다고 알리지 않는다`() {
        navController.navigateToCombination("EL")
        navController.navigateToDetail("spirit")

        navController.navigateToCombination("TAL") {
            popUpTo<Combination> { inclusive = true }
        }

        assertEquals(0, returnCount)
    }
}
