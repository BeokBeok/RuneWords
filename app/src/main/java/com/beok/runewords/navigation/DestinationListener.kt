package com.beok.runewords.navigation

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.beok.runewords.detail.presentation.navigation.Detail
import com.beok.runewords.tracking.Tracking
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * 화면마다 `screen_view`를 보내고, 상세 화면에 들어올 때와 뒤로 나갈 때를 알린다.
 *
 * 상세 화면에서 룬을 눌러 다른 화면으로 가면 [onDetailReturn]을 부르지 않는다.
 * 사용자가 새 화면을 열려고 누른 직후에 전면 광고를 띄우면 Google Play 정책을 어긴다.
 */
internal class DestinationListener(
    private val tracking: Tracking,
    private val onDetailEnter: () -> Unit,
    private val onDetailReturn: () -> Unit
) : NavController.OnDestinationChangedListener {

    /** 상세 화면이 떠 있는 동안, 그 바로 아래 화면의 ID. */
    private var entryIdBelowDetail: String? = null

    override fun onDestinationChanged(
        controller: NavController,
        destination: NavDestination,
        arguments: Bundle?
    ) {
        logScreenView(destination)
        val previousEntryIdBelowDetail = entryIdBelowDetail
        if (destination.hasRoute<Detail>()) {
            entryIdBelowDetail = controller.previousBackStackEntry?.id
            onDetailEnter()
            return
        }
        entryIdBelowDetail = null
        val isReturned = previousEntryIdBelowDetail != null &&
            controller.currentBackStackEntry?.id == previousEntryIdBelowDetail
        if (isReturned) onDetailReturn()
    }

    private fun logScreenView(destination: NavDestination) {
        // route는 "패키지.Detail/{runeWordName}" 모양이다. 클래스 이름만 남긴다.
        val screenName = destination.route
            ?.substringBefore('/')
            ?.substringBefore('?')
            ?.substringAfterLast('.')
            ?: return
        tracking.logEvent(
            name = FirebaseAnalytics.Event.SCREEN_VIEW,
            bundle = bundleOf(
                FirebaseAnalytics.Param.SCREEN_NAME to screenName,
                FirebaseAnalytics.Param.SCREEN_CLASS to screenName
            )
        )
    }
}
