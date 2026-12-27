package com.example.final_locationnotif.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.final_locationnotif.dashboard.repository.DashboardRepository
import com.example.final_locationnotif.location.engine.SmartLocationEngine
import com.example.final_locationnotif.location.models.LocationProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class DashboardViewModel(

    private val engine: SmartLocationEngine,

    private val repository: DashboardRepository

) : ViewModel() {

    private val _state =
        MutableStateFlow(DashboardState())

    val state: StateFlow<DashboardState> =
        _state.asStateFlow()

    init {

        repository.dashboardState

            .onEach { dashboardState ->

                _state.value =
                    dashboardState.copy(

                        loading = _state.value.loading,

                        error = _state.value.error

                    )

            }

            .launchIn(viewModelScope)

    }

    fun clearHistory() {

        viewModelScope.launch {

            repository.clearHistory()

        }

    }

    fun refreshLocation(

        profile: LocationProfile =
            LocationProfile.BALANCED

    ) {

        viewModelScope.launch {

            _state.value =

                _state.value.copy(

                    loading = true,

                    error = null

                )

            try {

                val location = engine.getLocation(profile)

                _state.value =

                    _state.value.copy(

                        loading = false,

                        error = if (location == null) "Unable to obtain location" else null

                    )

            } catch (e: Exception) {

                _state.value =

                    _state.value.copy(

                        loading = false,

                        error = e.message ?: "Unable to fetch location"

                    )

            }

        }

    }

}
