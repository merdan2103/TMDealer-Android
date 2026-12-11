package com.tmdealer.android

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
    var fileBusy by remember { mutableStateOf(false) }
    var fileError by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            fileBusy = true
            fileError = null
            try {
                val image = InputImage.fromFilePath(context, uri)
                val imageScanner = BarcodeScanning.getClient()
                imageScanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        val value = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.trim()
                        if (!value.isNullOrBlank()) {
                            latestOnCodeDetected(value)
                        } else {
                            fileError = "В выбранном файле QR-код не найден."
                        }
                    }
                    .addOnFailureListener { error ->
                        Log.e(QR_CAMERA_TAG, "QR image decoding failed", error)
                        fileError = "Не удалось прочитать QR-код из файла."
                    }
                    .addOnCompleteListener {
                        fileBusy = false
                        runCatching { imageScanner.close() }
                    }
            } catch (error: Exception) {
                Log.e(QR_CAMERA_TAG, "Unable to open QR image", error)
                fileBusy = false
                fileError = "Не удалось открыть изображение. Выберите JPG, PNG или другое изображение."
            }
        }
    }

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
            OutlinedButton(onClick = { filePicker.launch(arrayOf("image/*")) }) {
                Text("Выбрать изображение или файл")
            }
            fileError?.let { Text(it) }
        }
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FIT_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, context, previewView) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val scanner = BarcodeScanning.getClient()
        val disposed = AtomicBoolean(false)
        val delivered = AtomicBoolean(false)
        val frameInFlight = AtomicBoolean(false)
        val scannerClosed = AtomicBoolean(false)

        var provider: ProcessCameraProvider? = null
        var analysisUseCase: ImageAnalysis? = null

        fun closeScannerWhenSafe() {
            if (disposed.get() && !frameInFlight.get() &&
                scannerClosed.compareAndSet(false, true)
            ) {
                runCatching { scanner.close() }
                    .onFailure { Log.w(QR_CAMERA_TAG, "Scanner close failed", it) }
            }
        }

        val bindTask = Runnable {
            if (disposed.get()) return@Runnable
            try {
                val cameraProvider = providerFuture.get()
                if (disposed.get()) return@Runnable

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(cameraExecutor) { proxy ->
                    if (disposed.get() || delivered.get() ||
                        !frameInFlight.compareAndSet(false, true)
                    ) {
                        proxy.close()
                        return@setAnalyzer
                    }

                    val mediaImage = proxy.image
                    if (mediaImage == null) {
                        frameInFlight.set(false)
                        proxy.close()
                        closeScannerWhenSafe()
                        return@setAnalyzer
                    }

                    try {
                        val input = InputImage.fromMediaImage(
                            mediaImage,
                            proxy.imageInfo.rotationDegrees
                        )
                        scanner.process(input)
                            .addOnSuccessListener(mainExecutor) { barcodes ->
                                if (disposed.get() || delivered.get()) return@addOnSuccessListener
                                val value = barcodes.firstOrNull()?.rawValue?.trim()
                                if (!value.isNullOrEmpty() &&
                                    delivered.compareAndSet(false, true)
                                ) {
                                    // Stop accepting camera frames immediately after the first
                                    // successful decode. Keeping ImageAnalysis active while the
                                    // UI processes the API response can trigger repeated analyzer
                                    // callbacks on some devices (notably Xiaomi/HyperOS).
                                    try {
                                        analysisUseCase?.clearAnalyzer()
                                        latestOnCodeDetected(value)
                                    } catch (callbackError: Exception) {
                                        Log.e(QR_CAMERA_TAG, "QR callback failed", callbackError)
                                    }
                                }
                            }
                            .addOnFailureListener(mainExecutor) { error ->
                                Log.e(QR_CAMERA_TAG, "QR recognition failed", error)
                            }
                            .addOnCompleteListener(mainExecutor) {
                                try {
                                    proxy.close()
                                } catch (closeError: Exception) {
                                    Log.w(QR_CAMERA_TAG, "ImageProxy close failed", closeError)
                                } finally {
                                    frameInFlight.set(false)
                                    if (delivered.get()) {
                                        // The current ImageProxy is now closed; it is safe to
                                        // release the camera session after a successful scan.
                                        runCatching { provider?.unbindAll() }
                                            .onFailure { Log.w(QR_CAMERA_TAG, "Camera unbind after scan failed", it) }
                                    }
                                    closeScannerWhenSafe()
                                }
                            }
                    } catch (error: Exception) {
                        try {
                            proxy.close()
                        } catch (closeError: Exception) {
                            Log.w(QR_CAMERA_TAG, "ImageProxy close after failure failed", closeError)
                        } finally {
                            frameInFlight.set(false)
                            closeScannerWhenSafe()
                        }
                        Log.e(QR_CAMERA_TAG, "Unable to process camera frame", error)
                    }
                }

                if (disposed.get()) {
                    analysis.clearAnalyzer()
                    return@Runnable
                }

                provider = cameraProvider
                analysisUseCase = analysis
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (error: Exception) {
                Log.e(QR_CAMERA_TAG, "Unable to bind QR camera", error)
            }
        }

        providerFuture.addListener(bindTask, mainExecutor)

        onDispose {
            disposed.set(true)
            try {
                analysisUseCase?.clearAnalyzer()
                provider?.unbindAll()
            } catch (error: Exception) {
                Log.w(QR_CAMERA_TAG, "Camera cleanup failed", error)
            }
            cameraExecutor.shutdown()
            closeScannerWhenSafe()
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxWidth().height(260.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { filePicker.launch(arrayOf("image/*")) },
                enabled = !fileBusy,
                modifier = Modifier.weight(1f)
            ) {
                Text("Выбрать QR из файла")
            }
            if (fileBusy) {
                CircularProgressIndicator(modifier = Modifier.height(22.dp), strokeWidth = 2.dp)
            }
        }
        fileError?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
    }
}
