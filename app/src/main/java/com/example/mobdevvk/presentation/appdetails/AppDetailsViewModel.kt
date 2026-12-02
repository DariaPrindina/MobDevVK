package com.example.mobdevvk.presentation.appdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.mobdevvk.domain.AppDetailsRepository
import com.example.mobdevvk.domain.GetRelatedAppsUseCase
import com.example.mobdevvk.presentation.navigation.AppDetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val appDetailsRepository: AppDetailsRepository,
    private val getRelatedApps: GetRelatedAppsUseCase,
) : ViewModel() {

    private val appId = savedStateHandle.toRoute<AppDetailsRoute>().appId

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state = _state.asStateFlow()

    private val _events = Channel<AppDetailsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var installJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadApp()
    }

    fun loadApp() {
        loadJob?.cancel()
        _state.value = AppDetailsState.Loading
        loadJob = viewModelScope.launch {
            launch { observeAppDetails() }
            launch { refreshAppDetails() }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            appDetailsRepository.toggleWishlist(appId)
        }
    }

    private suspend fun observeAppDetails() {
        val relatedApps = try {
            getRelatedApps(appId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.value = AppDetailsState.Error
            return
        }
        appDetailsRepository.observeAppDetails(appId)
            .catch { _state.value = AppDetailsState.Error }
            .collect { appDetails ->
                _state.update { current ->
                    if (current is AppDetailsState.Content) {
                        current.copy(
                            appDetails = appDetails,
                            isInWishlist = appDetails.isInWishlist,
                        )
                    } else {
                        AppDetailsState.Content(
                            appDetails = appDetails,
                            similarApps = relatedApps.similarApps,
                            showcaseApps = relatedApps.showcaseApps,
                            isInWishlist = appDetails.isInWishlist,
                        )
                    }
                }
            }
    }

    private suspend fun refreshAppDetails() {
        try {
            appDetailsRepository.loadAppDetails(appId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (_state.value !is AppDetailsState.Content) {
                _state.value = AppDetailsState.Error
            }
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        when (current.installState) {
            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null
                setInstallState(InstallState.NotInstalled)
            }

            is InstallState.NotInstalled -> {
                installJob = viewModelScope.launch { emulateInstall() }
            }

            is InstallState.Installed -> Unit
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 0..100 step INSTALL_STEP) {
            setInstallState(InstallState.Installing(progress))
            delay(INSTALL_STEP_DELAY_MS)
        }
        setInstallState(InstallState.Installed)
    }

    private fun setInstallState(installState: InstallState) {
        _state.update { current ->
            if (current is AppDetailsState.Content) {
                current.copy(installState = installState)
            } else {
                current
            }
        }
    }

    fun showUnderDevelopmentMessage() {
        viewModelScope.launch {
            _events.send(AppDetailsEvent.UnderDevelopment)
        }
    }

    fun collapseDescription() {
        _state.update { current ->
            if (current is AppDetailsState.Content) {
                current.copy(descriptionCollapsed = true)
            } else {
                current
            }
        }
    }

    private companion object {
        const val INSTALL_STEP = 5
        const val INSTALL_STEP_DELAY_MS = 150L
    }
}
