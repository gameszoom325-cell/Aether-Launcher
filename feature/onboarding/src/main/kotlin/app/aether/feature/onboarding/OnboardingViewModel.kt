package app.aether.feature.onboarding

import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.BackupRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.domain.backup.BackupCodec
import app.aether.core.system.HomeRoleManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class OnboardingUiState(
    val step: Int = 1,
    val oneHandedMode: Boolean = true,
    val notificationDotsEnabled: Boolean = true,
    val isDefaultHome: Boolean = false,
    val statusMessage: String? = null,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val backupRepository: BackupRepository,
    private val homeRoleManager: HomeRoleManager,
) : ViewModel() {

    private val stepFlow = MutableStateFlow(1)
    private val defaultHomeFlow = MutableStateFlow(homeRoleManager.isDefaultHome())
    private val statusFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<OnboardingUiState> = combine(
        stepFlow,
        preferencesRepository.preferences,
        defaultHomeFlow,
        statusFlow,
    ) { step, prefs, isDefault, msg ->
        OnboardingUiState(
            step = step,
            oneHandedMode = prefs.oneHandedMode,
            notificationDotsEnabled = prefs.notificationDotsEnabled,
            isDefaultHome = isDefault,
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OnboardingUiState(isDefaultHome = homeRoleManager.isDefaultHome()),
    )

    fun refreshDefaultHome() {
        defaultHomeFlow.value = homeRoleManager.isDefaultHome()
    }

    fun requestHomeRoleIntent(): Intent? = homeRoleManager.createRequestHomeRoleIntent()

    fun setOneHandedMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setOneHandedMode(enabled) }
    }

    fun setNotificationDotsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationDotsEnabled(enabled) }
    }

    fun nextStep() {
        if (stepFlow.value < 3) stepFlow.value += 1
    }

    fun importBackupBytes(bytes: ByteArray, onRestored: () -> Unit) {
        viewModelScope.launch {
            when (val result = backupRepository.importJson(bytes)) {
                is BackupCodec.DecodeResult.Success -> {
                    preferencesRepository.setOnboardingCompleted(true)
                    statusFlow.value = "Backup restored."
                    onRestored()
                }
                is BackupCodec.DecodeResult.Error -> {
                    statusFlow.value = result.reason
                }
            }
        }
    }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            onDone()
        }
    }
}
