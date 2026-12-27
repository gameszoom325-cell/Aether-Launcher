package app.aether.feature.onboarding

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.component.AetherDialog
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.system.notifications.NotificationBadgeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Handcrafted Swiss OLED Onboarding:
 * scrollable on compact devices/large font scales, refreshes default-home role on resume,
 * and shows a prominent disclosure before requesting optional Notification Access.
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var showNotifDisclosure by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDefaultHome()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDefaultHome()
        if (viewModel.uiState.value.isDefaultHome) {
            viewModel.completeOnboarding(onFinished)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    }.getOrNull()
                }
                if (bytes != null) {
                    viewModel.importBackupBytes(bytes, onFinished)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            // Minimal top progress bar + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (1..3).forEach { idx ->
                        val active = idx == state.step
                        Box(
                            modifier = Modifier
                                .height(3.dp)
                                .width(if (active) 24.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) AetherThemeTokens.colors.accent
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                        )
                    }
                }

                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { viewModel.completeOnboarding(onFinished) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            // Scrollable body ensures buttons remain reachable on compact screens & large font scales
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "01 / Welcome",
                    style = AetherThemeTokens.extraTypography.monoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your phone,\nquieter.",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 38.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.2).sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Aether replaces cluttered grids with thumb-reachable lists, clean typography, custom wallpapers, and zero visual noise.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(28.dp))
                AetherHairlineDivider()

                AetherSettingsRow(
                    title = "One-handed reachability",
                    subtitle = "Keep clock high, favorites and actions in your thumb zone.",
                    trailingContent = {
                        AetherSwitch(
                            checked = state.oneHandedMode,
                            onCheckedChange = viewModel::setOneHandedMode,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Notification dots",
                    subtitle = "Optional unread count dots, kept in memory only.",
                    onClick = { showNotifDisclosure = true },
                    trailingContent = {
                        AetherSwitch(
                            checked = state.notificationDotsEnabled,
                            onCheckedChange = viewModel::setNotificationDotsEnabled,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Default home app",
                    subtitle = "Required for home button and edge-safe gestures.",
                    trailingContent = {
                        Text(
                            text = if (state.isDefaultHome) "Active" else "Pending",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = if (state.isDefaultHome) AetherThemeTokens.colors.success
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                AetherHairlineDivider()

                state.statusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherThemeTokens.colors.accent,
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AetherSecondaryButton(
                    text = "Restore",
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.weight(0.55f),
                )
                AetherPrimaryButton(
                    text = if (state.isDefaultHome) "Continue" else "Set default",
                    onClick = {
                        if (state.isDefaultHome) {
                            viewModel.completeOnboarding(onFinished)
                        } else {
                            val intent = viewModel.requestHomeRoleIntent()
                            if (intent != null) roleLauncher.launch(intent)
                            else viewModel.completeOnboarding(onFinished)
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showNotifDisclosure) {
        AetherDialog(
            title = "Notification access",
            body = "Notification dots are completely optional. If enabled, Aether reads only the count of active notifications per app to draw a dot on Home. Message text is never read, saved to disk, or sent off your device.",
            confirmText = "Open settings",
            dismissText = "Not now",
            onConfirm = {
                showNotifDisclosure = false
                runCatching { context.startActivity(NotificationBadgeStore.createAccessSettingsIntent()) }
            },
            onDismiss = { showNotifDisclosure = false },
        )
    }
}
