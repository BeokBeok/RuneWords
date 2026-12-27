package com.beok.runewords.ad

import android.annotation.SuppressLint
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.BuildConfig
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlinx.coroutines.flow.StateFlow
import com.beok.runewords.common.resource.R as ResourceR

/** 화면 하단 고정 배너. 광고 동의가 없거나 광고 단위 ID가 비어 있으면 자리도 차지하지 않는다. */
@Composable
internal fun BannerAd(canRequestAds: StateFlow<Boolean>, @StringRes adUnitResID: Int) {
    val isAllowed by canRequestAds.collectAsStateWithLifecycle()
    val adUnitId = stringResource(
        id = if (BuildConfig.DEBUG) ResourceR.string.test_admob_banner_app_key else adUnitResID
    )
    if (isAllowed && adUnitId.isNotEmpty()) AnchoredBanner(adUnitId = adUnitId)
}

@Composable
private fun AnchoredBanner(adUnitId: String) {
    val deviceCurrentWidth = LocalConfiguration.current.screenWidthDp
    val applicationContext = LocalContext.current.applicationContext
    val adSize = remember {
        AdSize.getLargeAnchoredAdaptiveBannerAdSize(applicationContext, deviceCurrentWidth)
    }
    val adView = remember {
        AdView(applicationContext).apply {
            setAdSize(adSize)
            this.adUnitId = adUnitId
            @SuppressLint("MissingPermission")
            loadAd(AdRequest.Builder().build())
        }
    }
    AndroidView(
        // 광고가 뜰 때 콘텐츠가 밀리지 않게 높이를 먼저 잡고, 누를 수 있는 목록과 간격을 둔다.
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .height(adSize.height.dp),
        factory = { adView },
        onRelease = AdView::destroy
    )
    LifecycleResumeEffect(adView) {
        adView.resume()
        onPauseOrDispose { adView.pause() }
    }
}
