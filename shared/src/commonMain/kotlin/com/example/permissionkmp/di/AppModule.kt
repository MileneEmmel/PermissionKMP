package com.example.permissionkmp.di

import com.example.permissionkmp.location.ILocationService
import com.example.permissionkmp.location.LocationService
import com.example.permissionkmp.location.LocationViewModel
import com.example.permissionkmp.permission.IPermissionManager
import com.example.permissionkmp.permission.PermissionFactory
import com.example.permissionkmp.permission.PermissionManager
import dev.icerock.moko.geo.LocationTracker
import org.koin.compose.viewmodel.dsl.viewModel
import org.koin.dsl.module

val locationModule = module {
    single<LocationTracker> {
        val permissionManager = get<IPermissionManager>()
        LocationTracker(permissionsController = permissionManager.controller)
    }
    single<ILocationService> { LocationService(get()) }
    viewModel { LocationViewModel(get(), get()) }
}

val permissionModule = module {
    single<IPermissionManager> {
        PermissionManager(
            controller = PermissionFactory()
                .getPermissionFactory()
                .createPermissionsController()
        )
    }
}
val appModules = listOf(permissionModule, locationModule)
