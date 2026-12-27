package com.beok.runewords.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.R
import com.beok.runewords.ad.AdConsentManager

/** 동의를 바꾸는 버튼. 동의가 필요한 지역의 사용자에게만 보인다. */
@Composable
internal fun AdPrivacyOptions(adConsentManager: AdConsentManager) {
    val isRequired by adConsentManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    if (!isRequired || activity == null) return
    TextButton(onClick = { adConsentManager.showPrivacyOptions(activity) }) {
        Text(text = stringResource(id = R.string.ad_privacy_options))
    }
}
