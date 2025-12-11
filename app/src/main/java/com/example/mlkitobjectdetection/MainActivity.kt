//package com.example.mlkitobjectdetection
//
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Bundle
//import android.util.Log
//import android.util.Size
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.compose.setContent
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.camera.core.*
//import androidx.camera.lifecycle.ProcessCameraProvider
//import androidx.camera.view.PreviewView
//import androidx.compose.foundation.Canvas
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.drawscope.Stroke
//import androidx.compose.ui.graphics.nativeCanvas
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalLifecycleOwner
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.core.content.ContextCompat
//import com.google.mlkit.vision.common.InputImage
//import com.google.mlkit.vision.objects.DetectedObject
//import com.google.mlkit.vision.objects.ObjectDetection
//// Imports for the Default (Bundled) Model
////import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
//// Imports for the Custom (TFLite) Model
//import com.google.mlkit.common.model.LocalModel
//import com.google.mlkit.vision.objects.custom.CustomObjectDetectorOptions
//import java.util.concurrent.Executors
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            ObjectDetectionScreen()
//        }
//    }
//}
//
//@Composable
//fun ObjectDetectionScreen() {
//    val context = LocalContext.current
//    var hasCameraPermission by remember {
//        mutableStateOf(
//            ContextCompat.checkSelfPermission(
//                context,
//                Manifest.permission.CAMERA
//            ) == PackageManager.PERMISSION_GRANTED
//        )
//    }
//
//    val launcher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestPermission(),
//        onResult = { granted -> hasCameraPermission = granted }
//    )
//
//    LaunchedEffect(Unit) {
//        if (!hasCameraPermission) {
//            launcher.launch(Manifest.permission.CAMERA)
//        }
//    }
//
//    if (hasCameraPermission) {
//        CameraWithOverlay()
//    } else {
//        Text("Camera permission needed")
//    }
//}
//
//@Composable
//fun CameraWithOverlay() {
//    val context = LocalContext.current
//    val lifecycleOwner = LocalLifecycleOwner.current
//
//    // State to hold detected objects to draw
//    var detectedObjects by remember { mutableStateOf<List<DetectedObject>>(emptyList()) }
//    // State to hold the size of the analysis image (to calculate scale)
//    var imageWidth by remember { mutableIntStateOf(0) }
//    var imageHeight by remember { mutableIntStateOf(0) }
//
//    Box(modifier = Modifier.fillMaxSize()) {
//        AndroidView(
//            modifier = Modifier.fillMaxSize(),
//            factory = { ctx ->
//                val previewView = PreviewView(ctx)
//                val executor = Executors.newSingleThreadExecutor()
//
//                // =========================================================================
//                // OPTION 1: OLD BUNDLED MODEL (Commented Out)
//                // =========================================================================
//                /*
//                val options = ObjectDetectorOptions.Builder()
//                    .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
//                    .enableMultipleObjects()
//                    .enableClassification()
//                    .build()
//                 */
//
//                // =========================================================================
//                // OPTION 2: NEW CUSTOM TFLITE MODEL (Active)
//                // =========================================================================
//                // 1. Point to your file in the assets folder
//                val localModel = LocalModel.Builder()
//                    .setAssetFilePath("ssd_mobile_net.tflite") // Matches filename in assets
//                    .build()
//
//                // 2. Configure the detector to use that file
//                val options = CustomObjectDetectorOptions.Builder(localModel)
//                    .setDetectorMode(CustomObjectDetectorOptions.STREAM_MODE)
//                    .enableMultipleObjects()
//                    .enableClassification() // This reads the labels (Chair, Cup, etc.)
//                    .setClassificationConfidenceThreshold(0.5f) // Only show if 50% sure
//                    .setMaxPerObjectLabelCount(1)
//                    .build()
//
//                // Initialize the client (Works for both Options)
//                val objectDetector = ObjectDetection.getClient(options)
//
//                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
//
//                cameraProviderFuture.addListener({
//                    val cameraProvider = cameraProviderFuture.get()
//
//                    val preview = Preview.Builder().build().also {
//                        it.setSurfaceProvider(previewView.surfaceProvider)
//                    }
//
//                    val imageAnalysis = ImageAnalysis.Builder()
//                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
//                        .setTargetResolution(Size(1280, 720))
//                        .build()
//
//                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
//                        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
//                        val mediaImage = imageProxy.image
//
//                        if (mediaImage != null) {
//                            val image = InputImage.fromMediaImage(mediaImage, rotationDegrees)
//
//                            objectDetector.process(image)
//                                .addOnSuccessListener { objects ->
//                                    imageWidth = image.width
//                                    imageHeight = image.height
//                                    detectedObjects = objects
//                                }
//                                .addOnCompleteListener {
//                                    imageProxy.close()
//                                }
//                        } else {
//                            imageProxy.close()
//                        }
//                    }
//
//                    try {
//                        cameraProvider.unbindAll()
//                        cameraProvider.bindToLifecycle(
//                            lifecycleOwner,
//                            CameraSelector.DEFAULT_BACK_CAMERA,
//                            preview,
//                            imageAnalysis
//                        )
//                    } catch (exc: Exception) {
//                        Log.e("CameraCompose", "Use case binding failed", exc)
//                    }
//                }, ContextCompat.getMainExecutor(ctx))
//
//                previewView
//            }
//        )
//
//        ObjectOverlay(detectedObjects, imageWidth, imageHeight)
//    }
//}
//
//@Composable
//fun ObjectOverlay(objects: List<DetectedObject>, imageWidth: Int, imageHeight: Int) {
//    val textPaint = remember {
//        android.graphics.Paint().apply {
//            color = android.graphics.Color.WHITE
//            textSize = 50f
//            typeface = android.graphics.Typeface.DEFAULT_BOLD
//            setShadowLayer(10f, 0f, 0f, android.graphics.Color.BLACK)
//        }
//    }
//
//    Canvas(modifier = Modifier.fillMaxSize()) {
//        if (imageWidth == 0 || imageHeight == 0) return@Canvas
//
//        val scaleX = size.width / imageHeight.toFloat()
//        val scaleY = size.height / imageWidth.toFloat()
//
//        for (obj in objects) {
//            val bounds = obj.boundingBox
//            val left = bounds.left * scaleX
//            val top = bounds.top * scaleY
//            val right = bounds.right * scaleX
//            val bottom = bounds.bottom * scaleY
//
//            drawRect(
//                color = Color.Red,
//                topLeft = Offset(left, top),
//                size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
//                style = Stroke(width = 8.dp.toPx())
//            )
//
//            if (obj.labels.isNotEmpty()) {
//                val firstLabel = obj.labels[0]
//                val text = "${firstLabel.text} ${(firstLabel.confidence * 100).toInt()}%"
//                drawContext.canvas.nativeCanvas.drawText(text, left, top - 10, textPaint)
//            } else {
//                drawContext.canvas.nativeCanvas.drawText("Object", left, top - 10, textPaint)
//            }
//        }
//    }
//}


package com.example.mlkitobjectdetection

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.Rot90Op
import org.tensorflow.lite.task.core.BaseOptions
import org.tensorflow.lite.task.vision.detector.Detection
import org.tensorflow.lite.task.vision.detector.ObjectDetector
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var isTtsReady = false
    private var lastSpokenWord: String = ""
    private var lastSpokenTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize Text To Speech
        tts = TextToSpeech(this, this)

        setContent {
            ObjectDetectionScreen(::smartSpeak)
        }
    }

    // 2. TTS Initialization Callback
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
            }
        }
    }

    // 3. Smart Speak Function (Prevents spamming)
    private fun smartSpeak(text: String) {
        if (!isTtsReady) return

        val currentTime = System.currentTimeMillis()
        // Speak if it's a NEW word OR if 3 seconds have passed since the last time
        if (text != lastSpokenWord || (currentTime - lastSpokenTime) > 3000) {
            lastSpokenWord = text
            lastSpokenTime = currentTime
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}

@Composable
fun ObjectDetectionScreen(onObjectDetected: (String) -> Unit) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission) {
        CameraWithOverlay(onObjectDetected)
    } else {
        Text("Camera permission needed")
    }
}

@Composable
fun CameraWithOverlay(onObjectDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var results by remember { mutableStateOf<List<Detection>>(emptyList()) }
    var imageWidth by remember { mutableIntStateOf(1) }
    var imageHeight by remember { mutableIntStateOf(1) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                previewView.scaleType = PreviewView.ScaleType.FILL_CENTER

                val executor = Executors.newSingleThreadExecutor()

                // DISABLE GPU to prevent crash
                val baseOptions = BaseOptions.builder().build()
                val options = ObjectDetector.ObjectDetectorOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setMaxResults(3) // Limit results to focus on main object
                    .setScoreThreshold(0.55f) // Slightly higher threshold for accuracy
                    .build()

                val detector = try {
                    ObjectDetector.createFromFileAndOptions(ctx, "ssd_mobile_net.tflite", options)
                } catch (e: Exception) {
                    Log.e("TFLite", "Error loading model", e)
                    null
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .setTargetResolution(Size(640, 480))
                        .build()

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        val bitmapBuffer = Bitmap.createBitmap(
                            imageProxy.width, imageProxy.height, Bitmap.Config.ARGB_8888
                        )
                        imageProxy.use { proxy ->
                            bitmapBuffer.copyPixelsFromBuffer(proxy.planes[0].buffer)

                            val rotationDegrees = proxy.imageInfo.rotationDegrees
                            val imageProcessor = ImageProcessor.Builder()
                                .add(Rot90Op(-rotationDegrees / 90))
                                .build()

                            val tensorImage = imageProcessor.process(TensorImage.fromBitmap(bitmapBuffer))

                            if (detector != null) {
                                val detectionResults = detector.detect(tensorImage)

                                // --- TRIGGER TTS ---
                                if (detectionResults.isNotEmpty()) {
                                    val topResult = detectionResults[0] // Get the most confident result
                                    if (topResult.categories.isNotEmpty()) {
                                        onObjectDetected(topResult.categories[0].label)
                                    }
                                }

                                imageWidth = tensorImage.width
                                imageHeight = tensorImage.height
                                results = detectionResults
                            }
                        }
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        Log.e("Camera", "Binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        ObjectOverlay(results, imageWidth, imageHeight)
    }
}

@Composable
fun ObjectOverlay(results: List<Detection>, imageWidth: Int, imageHeight: Int) {
    // VISUAL UPDATE: Use Red Paint
    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.RED // <-- CHANGED TO RED
            textSize = 45f // Slightly larger text
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            style = android.graphics.Paint.Style.FILL
            setShadowLayer(5f, 0f, 0f, android.graphics.Color.BLACK) // Add shadow for contrast
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = size.width / imageWidth.toFloat()
        val scaleY = size.height / imageHeight.toFloat()

        for (obj in results) {
            val box = obj.boundingBox
            val left = box.left * scaleX
            val top = box.top * scaleY
            val right = box.right * scaleX
            val bottom = box.bottom * scaleY

            // Draw Box
            drawRect(
                color = Color.Red, // <-- CHANGED TO RED
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                style = Stroke(width = 8.dp.toPx())
            )

            // Draw Text
            if (obj.categories.isNotEmpty()) {
                val category = obj.categories[0]
                val text = "${category.label} ${(category.score * 100).toInt()}%"

                drawContext.canvas.nativeCanvas.drawText(
                    text,
                    left,
                    top - 15, // Lift text up a bit more
                    textPaint
                )
            }
        }
    }
}