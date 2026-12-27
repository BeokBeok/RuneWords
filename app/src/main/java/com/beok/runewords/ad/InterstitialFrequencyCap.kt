package com.beok.runewords.ad

import android.content.Context
import androidx.core.content.edit
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

/** 전면 광고 횟수를 Remote Config 값(상세 조회 수, 최소 간격, 하루 최대 횟수)으로 제한한다. */
internal class InterstitialFrequencyCap @Inject constructor(
    @ApplicationContext private val context: Context,
    private val remoteConfig: FirebaseRemoteConfig
) {
    private val preferences by lazy {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    /** 지금 보는 상세 화면까지 세어도 조회 수가 모자라면 이번에는 보여줄 수 없으므로 불러오지 않는다. */
    fun canPreload(): Boolean = !isDailyMaxReached() && isViewCountEnough(detailViews() + 1)

    fun canShow(): Boolean =
        !isDailyMaxReached() && isViewCountEnough(detailViews()) && !isTooSoon()

    fun recordDetailView() {
        preferences.edit { putLong(KEY_DETAIL_VIEWS, detailViews() + 1) }
    }

    fun recordShown() {
        val shownToday = shownToday() + 1
        preferences.edit {
            putLong(KEY_LAST_SHOWN_EPOCH_DAY, today())
            putLong(KEY_SHOWN_COUNT, shownToday)
            putLong(KEY_LAST_SHOWN_MILLIS, System.currentTimeMillis())
            putLong(KEY_DETAIL_VIEWS, 0L)
        }
    }

    private fun isDailyMaxReached(): Boolean =
        shownToday() >= remoteConfig.getLong(CONFIG_DAILY_MAX)

    private fun isViewCountEnough(views: Long): Boolean =
        views >= remoteConfig.getLong(CONFIG_DETAIL_VIEWS)

    /** 기기 시계를 과거로 돌려 경과 시간이 음수이면 간격 제한을 적용하지 않는다. */
    private fun isTooSoon(): Boolean {
        val elapsed = System.currentTimeMillis() - preferences.getLong(KEY_LAST_SHOWN_MILLIS, 0L)
        val interval = remoteConfig.getLong(CONFIG_MIN_INTERVAL_MINUTES).minutes.inWholeMilliseconds
        return elapsed in 0L until interval
    }

    /** 횟수를 저장하지 않던 버전에서 오늘 이미 보여줬으면 1회로 센다. */
    private fun shownToday(): Long =
        if (preferences.getLong(KEY_LAST_SHOWN_EPOCH_DAY, NEVER_SHOWN) == today()) {
            preferences.getLong(KEY_SHOWN_COUNT, 1L)
        } else {
            0L
        }

    /** 마지막 전면 광고 뒤로 본 상세 화면 수. */
    private fun detailViews(): Long = preferences.getLong(KEY_DETAIL_VIEWS, 0L)

    private fun today(): Long = LocalDate.now().toEpochDay()

    private companion object {
        private const val PREFERENCES_NAME = "interstitial_ad"
        private const val KEY_LAST_SHOWN_EPOCH_DAY = "last_shown_epoch_day"
        private const val KEY_SHOWN_COUNT = "shown_count"
        private const val KEY_LAST_SHOWN_MILLIS = "last_shown_millis"
        private const val KEY_DETAIL_VIEWS = "detail_views"
        private const val CONFIG_DETAIL_VIEWS = "key_interstitial_detail_views"
        private const val CONFIG_MIN_INTERVAL_MINUTES = "key_interstitial_min_interval_minutes"
        private const val CONFIG_DAILY_MAX = "key_interstitial_daily_max"
        private const val NEVER_SHOWN = -1L
    }
}
