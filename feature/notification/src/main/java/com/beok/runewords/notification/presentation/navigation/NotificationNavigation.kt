package com.beok.runewords.notification.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.beok.runewords.notification.presentation.NotificationRoute

fun NavController.navigateToNotification(enable: Boolean = false) {
    navigate(route = Notification(enable = enable)) {
        launchSingleTop = true
    }
}

fun NavGraphBuilder.notificationScreen(onBackClick: () -> Unit) {
    composable<Notification> {
        NotificationRoute(onBackClick = onBackClick)
    }
}
