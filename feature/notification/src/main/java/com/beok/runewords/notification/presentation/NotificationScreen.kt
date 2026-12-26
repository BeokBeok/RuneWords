package com.beok.runewords.notification.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beok.runewords.notification.R
import com.beok.runewords.notification.presentation.NotificationContract.Effect
import com.beok.runewords.notification.presentation.NotificationContract.Notice
import kotlinx.coroutines.launch

@Composable
internal fun NotificationRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val snackbarHostState = remember { SnackbarHostState() }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onPermissionResult(
            isGranted = isGranted,
            canAskAgain = activity?.shouldShowRequestPermissionRationale(
                Manifest.permission.POST_NOTIFICATIONS
            ) == true
        )
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                Effect.RequestPermission ->
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)

                is Effect.ShowMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    launch { snackbarHostState.showSnackbar(context.getString(effect.textResID)) }
                }
            }
        }
    }
    NotificationScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onSwitchChange = viewModel::onSwitchChange,
        onOpenSettingsClick = { notice -> context.openNotificationSettings(notice) },
        modifier = modifier
    )
}

private fun Context.openNotificationSettings(notice: Notice) {
    val action = if (notice == Notice.ChannelBlocked) {
        Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS
    } else {
        Settings.ACTION_APP_NOTIFICATION_SETTINGS
    }
    startActivity(
        Intent(action)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, getString(R.string.notification_channel_id))
    )
}

@Composable
internal fun NotificationScreen(
    state: NotificationContract.State,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onSwitchChange: (Boolean) -> Unit,
    onOpenSettingsClick: (Notice) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { NotificationTopBar(onBackClick = onBackClick) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
        ) {
            if (state.notice == Notice.AppBlocked || state.notice == Notice.ChannelBlocked) {
                BlockedNotice(
                    text = stringResource(
                        id = if (state.notice == Notice.AppBlocked) {
                            R.string.notification_app_blocked
                        } else {
                            R.string.notification_channel_blocked
                        }
                    ),
                    onOpenSettingsClick = { onOpenSettingsClick(state.notice) }
                )
            }
            SeasonSwitch(state = state, onSwitchChange = onSwitchChange)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.notification_title)) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = stringResource(id = R.string.notification_back)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun BlockedNotice(text: String, onOpenSettingsClick: () -> Unit) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(size = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = text)
            Button(onClick = onOpenSettingsClick) {
                Text(text = stringResource(id = R.string.notification_open_settings))
            }
        }
    }
}

@Composable
private fun SeasonSwitch(state: NotificationContract.State, onSwitchChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = state.isEnabled,
                role = Role.Switch,
                onValueChange = onSwitchChange
            )
            .padding(all = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.notification_season),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(id = R.string.notification_season_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.notice == Notice.PermissionDenied) {
                Text(
                    text = stringResource(id = R.string.notification_permission_denied),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Switch(checked = state.isEnabled, onCheckedChange = null)
    }
}
