package com.example.final_locationnotif.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.final_locationnotif.location.engine.SmartLocationEngine
import com.example.final_locationnotif.location.models.LocationProfile
import com.example.final_locationnotif.location.models.SmartLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(

    private val locationEngine: SmartLocationEngine

) : ViewModel() {

    private val _currentLocation =
        MutableStateFlow<SmartLocation?>(null)

    val currentLocation: StateFlow<SmartLocation?> =
        _currentLocation

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _status =
        MutableStateFlow("Ready")

    val status: StateFlow<String> =
        _status

    fun fetchLocation(

        profile: LocationProfile =
            LocationProfile.HIGH_ACCURACY

    ) {

        viewModelScope.launch {

            _isLoading.value = true

            _status.value = "Fetching location..."

            val location =
                locationEngine.getLocation(profile) ?: locationEngine.getLastSavedLocation()

            if (location != null) {

                _currentLocation.value = location

                _status.value = "Location Updated"

            } else {

                _status.value = "Unable to obtain location"

            }

            _isLoading.value = false

        }

    }

    fun refreshCachedLocation() {

        viewModelScope.launch {

            val cached = locationEngine.getLastSavedLocation()

            if (cached != null) {

                _currentLocation.value = cached

                _status.value = "Last Known Location Loaded"

            }

        }

    }

}