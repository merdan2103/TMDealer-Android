package com.tmdealer.android

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val QR_CAMERA_TAG = "TMDealerQrCamera"

@Composable
fun QrCameraScanner(
    modifier: Modifier = Modifier,
    onCodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnCodeDetected by rememberUpdatedState(onCodeDetected)

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted = it }

    if (!granted) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Для сканирования QR-кода требуется доступ к камере.")
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Разрешить доступ к камере")
            }
        }
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val scanner = BarcodeScanning.getClient()
        val disposed = AtomicBoolean(false)
        val delivered = AtomicBoolean(false)
        val frameInFlight = AtomicBoolean(false)

        var boundProvider: ProcessCameraProvider? = null
        var boundAnalysis: ImageAnalysis? = null

        val bindCamera = Runnable {
            if (disposed.get()) return@Runnable

            try {
                val cameraProvider = cameraProviderFuture.get()
                if (disposed.get()) return@Runnable

                val preview = Preview.Builder()
                    .build()
                    .also { it.surfaceProvider = previewView.surfaceProvider }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    if (
                        disposed.get() ||
                        delivered.get() ||
                        !frameInFlight.compareAndSet(false, true)
                    ) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {
                        val mediaImage = imageProxy.image
                        if (mediaImage == null) {
                            frameInFlight.set(false)
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        val inputImage = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )

                        scanner.process(inputImage)
                            .addOnSuccessListener(mainExecutor) { barcodes ->
                                if (disposed.get() || delivered.get()) return@addOnSuccessListener

                                val value = barcodes.firstOrNull()?.rawValue?.trim()
                                if (!value.isNullOrEmpty() &&
                                    delivered.compareAndSet(false, true)
                                ) {
                                    latestOnCodeDetected(value)
                                }
                            }
                            .addOnFailureListener(mainExecutor) { error ->
                                Log.w(QR_CAMERA_TAG, "ML Kit could not analyze a camera frame", error)
                            }
                            .addOnCompleteListener(mainExecutor) {
                                frameInFlight.set(false)
                                try {
                                    imageProxy.close()
                                } catch (error: Exception) {
                                    Log.w(QR_CAMERA_TAG, "Unable to close camera frame", error)
                                }
                            }
                    } catch (error: Exception) {
                        frameInFlight.set(false)
                        try {
                            imageProxy.close()
                        } catch (closeError: Exception) {
                            Log.w(QR_CAMERA_TAG, "Unable to close camera frame after analyzer error", closeError)
                        }
                        Log.e(QR_CAMERA_TAG, "Camera frame analysis failed", error)
                    }
                }

                if (disposed.get()) {
                    analysis.clearAnalyzer()
                    return@Runnable
                }

                boundProvider = cameraProvider
                boundAnalysis = analysis
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (error: Exception) {
                Log.e(QR_CAMERA_TAG, "Unable to start the QR camera", error)
            }
        }

        cameraProviderFuture.addListener(bindCamera, mainExecutor)

        onDispose {
            disposed.set(true)
            try {
                boundAnalysis?.clearAnalyzer()
                boundProvider?.unbindAll()
            } catch (error: Exception) {
                Log.w(QR_CAMERA_TAG, "Camera cleanup failed", error)
            }
            scanner.close()
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.height(260.dp)
    )
}
