package com.example.permissionkmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.permissionkmp.location.LocationViewModel
import com.example.permissionkmp.permission.PermissionStatus
import dev.icerock.moko.geo.compose.BindLocationTrackerEffect
import dev.icerock.moko.permissions.compose.BindEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    MaterialTheme {
        val viewModel: LocationViewModel = koinViewModel()
        
        // MOKO Permissions BindEffect
        BindEffect(viewModel.controller)
        
        // MOKO Geo BindEffect - Necessário para Android
        BindLocationTrackerEffect(viewModel.locationTracker)

        val location by viewModel.locationState.collectAsState()
        val permissionStatus by viewModel.permissionStatus.collectAsState()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Dashboard de Geolocalização",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                when (permissionStatus) {
                    PermissionStatus.GRANTED -> {
                        LocationDisplay(
                            latitude = location?.latitude?.toString() ?: "Buscando...",
                            longitude = location?.longitude?.toString() ?: "Buscando..."
                        )
                    }
                    PermissionStatus.DENIED, PermissionStatus.NOT_DETERMINED -> {
                        Button(onClick = { viewModel.requestLocationPermission() }) {
                            Text("Solicitar Permissão de Localização")
                        }
                    }
                    PermissionStatus.DENIED_ALWAYS -> {
                        Text(
                            text = "A permissão foi negada permanentemente. Por favor, habilite nas configurações.",
                            color = Color.Red,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = { viewModel.openSettings() }) {
                            Text("Abrir Configurações")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocationDisplay(latitude: String, longitude: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = "Coordenadas Atuais:", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Latitude: $latitude")
            Text(text = "Longitude: $longitude")
        }
    }
}
