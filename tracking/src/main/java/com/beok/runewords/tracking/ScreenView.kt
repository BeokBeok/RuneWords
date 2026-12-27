package com.beok.runewords.tracking

import androidx.core.os.bundleOf
import com.google.firebase.analytics.FirebaseAnalytics

/** GA4 기본 보고서는 화면 클래스로 나누므로 클래스에도 화면 이름을 넣는다. 넣지 않으면 모두 Activity 이름이 된다. */
fun Tracking.logScreenView(screenName: String) {
    logEvent(
        name = FirebaseAnalytics.Event.SCREEN_VIEW,
        bundle = bundleOf(
            FirebaseAnalytics.Param.SCREEN_NAME to screenName,
            FirebaseAnalytics.Param.SCREEN_CLASS to screenName
        )
    )
}
