package com.example.android_proyecto.qr.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@Composable
fun QrScannerCamera(
    onQrCodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    
    // Usamos una clave para forzar el reinicio si fuera necesario, 
    // pero lo principal es manejar bien el estado de escaneo.
    var isProcessing by remember { mutableStateOf(false) }
    var detectedValue by remember { mutableStateOf<String?>(null) }

    // Resetear estados cuando el componente se vuelve a mostrar (Composition)
    LaunchedEffect(Unit) {
        isProcessing = false
        detectedValue = null
    }

    LaunchedEffect(detectedValue) {
        if (detectedValue != null && !isProcessing) {
            delay(1000)
            if (detectedValue != null && !isProcessing) {
                isProcessing = true
                onQrCodeScanned(detectedValue!!)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val scanner = BarcodeScanning.getClient(
                    BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build()
                )

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                    val mediaImage = imageProxy.image
                    // Solo analizamos si NO estamos procesando ya un resultado
                    if (mediaImage != null && !isProcessing) {
                        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                if (barcodes.isNotEmpty()) {
                                    val firstValue = barcodes[0].rawValue?.trim()
                                    if (firstValue != null && firstValue.isNotEmpty()) {
                                        detectedValue = firstValue
                                    }
                                } else {
                                    detectedValue = null
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    val cameraProvider = cameraProviderFuture.get()
                    cameraProvider.unbindAll() // Limpiar antes de bindear
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    Log.e("QrScannerCamera", "Binding failed", e)
                }

                previewView
            },
            modifier = Modifier.fillMaxSize(),
            update = { 
                // Al actualizarse el view, nos aseguramos de que el estado permita volver a escanear
                // si el ViewModel ha vuelto a Idle
            }
        )

        ScannerOverlay()

        if (detectedValue != null && !isProcessing) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Detectado. Espera...",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ScannerOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val rectSize = width * 0.7f
        val left = (width - rectSize) / 2
        val top = (height - rectSize) / 2

        drawRect(color = Color.Black.copy(alpha = 0.5f))

        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(rectSize, rectSize),
            cornerRadius = CornerRadius(20f, 20f),
            blendMode = BlendMode.Clear
        )

        val lineLength = rectSize * 0.15f
        val strokeWidth = 8f
        val cornerColor = Color.White

        drawLine(cornerColor, Offset(left, top), Offset(left + lineLength, top), strokeWidth)
        drawLine(cornerColor, Offset(left, top), Offset(left, top + lineLength), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize, top), Offset(left + rectSize - lineLength, top), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize, top), Offset(left + rectSize, top + lineLength), strokeWidth)
        drawLine(cornerColor, Offset(left, top + rectSize), Offset(left + lineLength, top + rectSize), strokeWidth)
        drawLine(cornerColor, Offset(left, top + rectSize), Offset(left, top + rectSize - lineLength), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize, top + rectSize), Offset(left + rectSize - lineLength, top + rectSize), strokeWidth)
        drawLine(cornerColor, Offset(left + rectSize, top + rectSize), Offset(left + rectSize, top + rectSize - lineLength), strokeWidth)
    }
}
