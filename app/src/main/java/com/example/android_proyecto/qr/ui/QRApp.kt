package com.jrlsoftware.de3tac.qr.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jrlsoftware.de3tac.qr.ui.components.DashboardScreen
import com.jrlsoftware.de3tac.qr.ui.components.QrScannerCamera
import com.jrlsoftware.de3tac.qr.ui.components.TicketResultScreen
import com.jrlsoftware.de3tac.qr.viewmodel.EventViewModel
import com.jrlsoftware.de3tac.qr.viewmodel.UiState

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
                val modeLabel = if (isVerifyOnly) "Validació" else "Accés"
                
                ScanScreen(
                    uiState = uiState,
                    modeLabel = modeLabel,
                    onQrScanned = { hash -> viewModel.processQrCode(hash, isVerifyOnly) },
                    onCloseResult = { viewModel.resetState() },
                    onBackToHome = { 
                        viewModel.resetState()
                        navController.popBackStack()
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
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configuració de l'API",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = urlText,
            onValueChange = { urlText = it },
            label = { Text("URL Base") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { if (urlText.isNotBlank()) onUrlSet(urlText) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Desar i Continuar")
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
    val context = LocalContext.current
    val blueColor = Color(0xFF2196F3) // Un blau bonic
    
    val logoBitmap = remember {
        try {
            context.assets.open("resources/logo_transparent.png").use { inputStream ->
                BitmapFactory.decodeStream(inputStream).asImageBitmap()
            }
        } catch (e: Exception) {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // CAPÇALERA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (logoBitmap != null) {
                Image(
                    bitmap = logoBitmap,
                    contentDescription = "Logo",
                    modifier = Modifier.size(50.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            
            Text(
                text = "DE3TAC - Entrades",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Configurar l'API",
                    tint = Color.Gray
                )
            }
        }

        // CONTINGUT CENTRAL
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onEnterEvent,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(100.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = blueColor)
            ) {
                Text(
                    text = "Accedir a l'esdeveniment", 
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onVerifyData,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(100.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = blueColor)
            ) {
                Text(
                    text = "Verificar dades", 
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = onViewDashboard,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(80.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Veure Dashboard", style = MaterialTheme.typography.titleLarge, color = Color.Black)
            }
        }
        
        // COPYRIGHT PEU DE PÀGINA (Més pujat per evitar la barra del sistema)
        Text(
            text = "JRL Software - 2026",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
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
                    modifier = Modifier.fillMaxSize().padding(16.dp).background(Color.White),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${uiState.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onCloseResult) {
                        Text("Tornar a intentar")
                    }
                }
            }
            else -> {}
        }

        if (uiState is UiState.Idle || uiState is UiState.Loading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToHome,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Anar a l'inici",
                        tint = Color.White
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Mode: $modeLabel",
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
