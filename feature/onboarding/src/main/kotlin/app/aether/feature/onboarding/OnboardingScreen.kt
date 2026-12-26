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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.WallpaperPresets
import app.aether.core.system.notifications.NotificationBadgeStore
import kotlinx.coroutines.launch

/**
 * Redesigned Aurora Onboarding flow — open, full-bleed atmospheric nebula canvas,
 * luminous gradient step indicator, and zero repetitive card boxes.
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDefaultHome()
        if (viewModel.uiState.value.isDefaultHome) {
            viewModel.completeOnboarding(onFinished)
        }
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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

    Box(modifier = modifier.fillMaxSize()) {
        WallpaperLayer(
            config = WallpaperLayerConfig(
                wallpaperId = WallpaperPresets.AURORA_NEBULA,
                scrimAlpha = 0.28f,
                gradientVignetteEnabled = true,
            ),
            isDarkTheme = true,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
        ) {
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
                                .height(4.dp)
                                .width(if (active) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .then(
                                    if (active) Modifier.background(AetherThemeTokens.colors.accentBrush)
                                    else Modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.20f)),
                                ),
                        )
                    }
                }

                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.lavender,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { viewModel.completeOnboarding(onFinished) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "AETHER",
                style = AetherThemeTokens.extraTypography.monoSmall.copy(
                    letterSpacing = 3.2.sp,
                    fontSize = 11.sp,
                ),
                color = AetherThemeTokens.colors.cyan,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Fluid speed.\nVibrant calm.",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "One-handed favorites, Google & Fontshare typography, separate Home & Drawer wallpapers, and instant offline search.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(28.dp))
            AetherHairlineDivider()

            AetherSettingsRow(
                title = "One-handed reachability",
                subtitle = "Keep clock high, favorites and search in the thumb zone.",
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
                subtitle = "Optional glowing unread indicators, in-memory only.",
                onClick = { context.startActivity(NotificationBadgeStore.createAccessSettingsIntent()) },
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
                subtitle = "Needed for home button and swipe gestures.",
                trailingContent = {
                    Text(
                        text = if (state.isDefaultHome) "Active" else "Pending",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (state.isDefaultHome) AetherThemeTokens.colors.success
                        else AetherThemeTokens.colors.cyan,
                    )
                },
            )

            state.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.lavender,
                )
            }

            Spacer(modifier = Modifier.weight(1.1f))

            AetherPrimaryButton(
                text = if (state.isDefaultHome) "Enter Aether" else "Set as default launcher",
                onClick = {
                    if (state.isDefaultHome) {
                        viewModel.completeOnboarding(onFinished)
                    } else {
                        val intent = viewModel.requestHomeRoleIntent()
                        if (intent != null) roleLauncher.launch(intent)
                        else viewModel.completeOnboarding(onFinished)
                    }
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            AetherSecondaryButton(
                text = "Import backup JSON",
                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            )
        }
    }
}
