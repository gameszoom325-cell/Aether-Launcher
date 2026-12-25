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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.system.notifications.NotificationBadgeStore

/**
 * Calm Stitch-accurate Onboarding flow (`onboarding` screen).
 * Handles ROLE_HOME default launcher request, optional notification explanation,
 * Skip setup, and SAF backup import without forcing unnecessary permissions.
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

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null) {
                viewModel.importBackupBytes(bytes, onFinished)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Lg),
    ) {
        // Progress indicator + Skip setup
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
                            .width(if (active) 24.dp else 10.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) AetherThemeTokens.colors.accent
                                else AetherThemeTokens.colors.divider,
                            ),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "0${state.step} / 03",
                    style = AetherThemeTokens.extraTypography.monoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Skip setup",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { viewModel.completeOnboarding(onFinished) }
                    .padding(horizontal = AetherSpacing.Sm, vertical = AetherSpacing.Xs),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Built for one-handed speed",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(AetherSpacing.Sm))
        Text(
            text = "Keep your home screen calm. Pin up to ten essential apps in the lower thumb zone and reach everything else via the alphabet rail.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(AetherSpacing.Lg))

        AetherCard {
            AetherSettingsRow(
                title = "One-handed reachability",
                subtitle = "Anchor clock status above, apps and search below.",
                trailingContent = {
                    AetherSwitch(
                        checked = state.oneHandedMode,
                        onCheckedChange = viewModel::setOneHandedMode,
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(AetherSpacing.SmMd))

        AetherCard(
            onClick = {
                context.startActivity(NotificationBadgeStore.createAccessSettingsIntent())
            },
        ) {
            AetherSettingsRow(
                title = "Notification dots",
                subtitle = "Optional. Uses Android NotificationListenerService in memory only.",
                trailingContent = {
                    AetherSwitch(
                        checked = state.notificationDotsEnabled,
                        onCheckedChange = viewModel::setNotificationDotsEnabled,
                    )
                },
            )
        }
        Spacer(modifier = Modifier.height(AetherSpacing.SmMd))

        AetherCard {
            AetherSettingsRow(
                title = "Default home app",
                subtitle = "Required for home button & swipe gestures.",
                trailingContent = {
                    Text(
                        text = if (state.isDefaultHome) "Active" else "Pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isDefaultHome) AetherThemeTokens.colors.success
                        else AetherThemeTokens.colors.accent,
                    )
                },
            )
        }

        state.statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(AetherSpacing.SmMd))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.weight(1.2f))

        AetherPrimaryButton(
            text = if (state.isDefaultHome) "Continue to Aether" else "Set as default launcher",
            onClick = {
                if (state.isDefaultHome) {
                    viewModel.completeOnboarding(onFinished)
                } else {
                    val intent = viewModel.requestHomeRoleIntent()
                    if (intent != null) {
                        roleLauncher.launch(intent)
                    } else {
                        viewModel.completeOnboarding(onFinished)
                    }
                }
            },
        )
        Spacer(modifier = Modifier.height(AetherSpacing.SmMd))
        AetherSecondaryButton(
            text = "Import layout from backup",
            onClick = {
                importLauncher.launch(arrayOf("application/json", "*/*"))
            },
        )
    }
}
