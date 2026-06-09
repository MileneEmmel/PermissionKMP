package com.example.permissionkmp.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.permissionkmp.permission.AppPermission
import com.example.permissionkmp.permission.IPermissionManager
import com.example.permissionkmp.permission.PermissionStatus
import dev.icerock.moko.geo.LatLng
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.location.LOCATION
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationViewModel(
    private val permissionManager: IPermissionManager,
    private val locationService: ILocationService
) : ViewModel() {

    val controller = permissionManager.controller
    val locationTracker = locationService.tracker

    private val _locationState = MutableStateFlow<LatLng?>(null)
    val locationState: StateFlow<LatLng?> = _locationState.asStateFlow()

    private val _permissionStatus = MutableStateFlow(PermissionStatus.NOT_DETERMINED)
    val permissionStatus: StateFlow<PermissionStatus> = _permissionStatus.asStateFlow()

    init {
        checkPermissionStatus()
        observeLocations()
    }

    private fun observeLocations() {
        viewModelScope.launch {
            locationService.locations.collect { latLng ->
                _locationState.value = latLng
            }
        }
    }

    private fun checkPermissionStatus() {
        viewModelScope.launch {
            try {
                val status = controller.getPermissionState(Permission.LOCATION)
                updatePermissionStatus(status.toPermissionStatus())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun PermissionState.toPermissionStatus(): PermissionStatus = when (this) {
        PermissionState.Granted -> PermissionStatus.GRANTED
        PermissionState.DeniedAlways -> PermissionStatus.DENIED_ALWAYS
        else -> PermissionStatus.NOT_DETERMINED
    }

    private fun updatePermissionStatus(status: PermissionStatus) {
        _permissionStatus.value = status
        if (status == PermissionStatus.GRANTED) {
            startTracking()
        }
    }

    fun requestLocationPermission() {
        viewModelScope.launch {
            permissionManager.request(
                AppPermission.LOCATION,
                blockDenied = {
                    updatePermissionStatus(PermissionStatus.DENIED)
                },
                blockDeniedAlways = {
                    updatePermissionStatus(PermissionStatus.DENIED_ALWAYS)
                },
                blockSuccess = { statuses ->
                    val status = statuses[AppPermission.LOCATION] ?: PermissionStatus.DENIED
                    updatePermissionStatus(status)
                }
            )
        }
    }

    fun openSettings() {
        permissionManager.openSettings()
    }

    private fun startTracking() {
        viewModelScope.launch {
            try {
                locationService.startTracking()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        locationService.stopTracking()
    }
}
