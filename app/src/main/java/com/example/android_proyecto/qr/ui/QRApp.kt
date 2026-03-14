package com.example.android_proyecto.qr.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.android_proyecto.qr.ui.components.DashboardScreen
import com.example.android_proyecto.qr.ui.components.QrScannerCamera
import com.example.android_proyecto.qr.ui.components.TicketResultScreen
import com.example.android_proyecto.qr.viewmodel.EventViewModel
import com.example.android_proyecto.qr.viewmodel.UiState

@Composable
fun QRApp(viewModel: EventViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    if (uiState is UiState.ConfigMissing) {
        ConfigScreen(
            initialUrl = viewModel.getCurrentUrl(),
            onUrlSet = { url -> viewModel.setApiUrl(url) }
        )
    } else {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    onEnterEvent = { navController.navigate("scan/enter") },
                    onVerifyData = { navController.navigate("scan/verify") },
                    onViewDashboard = { navController.navigate("dashboard") },
                    onOpenSettings = { viewModel.openSettings() }
                )
            }
            composable("scan/{mode}") { backStackEntry ->
                val mode = backStackEntry.arguments?.getString("mode")
                val isVerifyOnly = mode == "verify"
                val modeLabel = if (isVerifyOnly) "Validación" else "Acceso"
                
                ScanScreen(
                    uiState = uiState,
                    modeLabel = modeLabel,
                    onQrScanned = { hash -> viewModel.processQrCode(hash, isVerifyOnly) },
                    onCloseResult = { viewModel.resetState() }, // Reset estado pero se queda en ScanScreen
                    onBackToHome = { 
                        viewModel.resetState()
                        navController.popBackStack() // Única forma de volver al menú
                    }
                )
            }
            composable("dashboard") {
                val baseUrl = viewModel.getCurrentUrl().removeSuffix("/")
                DashboardScreen(
                    url = "$baseUrl/dashboard.html",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun ConfigScreen(initialUrl: String, onUrlSet: (String) -> Unit) {
    var urlText by remember { mutableStateOf(initialUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configuración de API",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = urlText,
            onValueChange = { urlText = it },
            label = { Text("Base URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { if (urlText.isNotBlank()) onUrlSet(urlText) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Guardar y Continuar")
        }
    }
}

@Composable
fun HomeScreen(
    onEnterEvent: () -> Unit,
    onVerifyData: () -> Unit,
    onViewDashboard: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Configurar API",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onEnterEvent,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(90.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Acceder al evento", style = MaterialTheme.typography.headlineSmall)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onVerifyData,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(90.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Verificar datos", style = MaterialTheme.typography.headlineSmall)
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onViewDashboard,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(70.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("View Dashboard", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
fun ScanScreen(
    uiState: UiState,
    modeLabel: String,
    onQrScanned: (String) -> Unit,
    onCloseResult: () -> Unit,
    onBackToHome: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Cámara o Resultados
        when (uiState) {
            UiState.Idle -> {
                QrScannerCamera(onQrCodeScanned = onQrScanned)
            }
            UiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is UiState.Success -> {
                TicketResultScreen(ticket = uiState.ticket, isAlreadyUsed = false, isVerifyMode = false, onClose = onCloseResult)
            }
            is UiState.VerifySuccess -> {
                TicketResultScreen(ticket = uiState.ticket, isAlreadyUsed = false, isVerifyMode = true, onClose = onCloseResult)
            }
            is UiState.AlreadyUsed -> {
                TicketResultScreen(ticket = uiState.ticket, isAlreadyUsed = true, isVerifyMode = false, onClose = onCloseResult)
            }
            is UiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${uiState.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCloseResult) {
                        Text("Volver a intentar")
                    }
                }
            }
            else -> {}
        }

        // CABECERA SUPERIOR (Solo visible cuando se está escaneando o cargando)
        if (uiState is UiState.Idle || uiState is UiState.Loading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Inicio
                IconButton(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Ir a inicio",
                        tint = Color.White
                    )
                }

                // Label de Modo
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Modo: $modeLabel",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
