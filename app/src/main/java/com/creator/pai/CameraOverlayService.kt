package com.creator.pai

import android.content.SharedPreferences
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraOverlayService : LifecycleService() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    private lateinit var poses: List<String>
    private var currentPoseIndex = 0

    private lateinit var cameraExecutor: ExecutorService
    private lateinit var poseDetector: PoseDetector

    override fun onCreate() {
        super.onCreate()
        
        // Inside onCreate() in CameraOverlayService.kt:
val prefs: SharedPreferences = getSharedPreferences("PAI_Prefs", MODE_PRIVATE)
val niche = prefs.getString("creator_niche", "Editorial")

poses = when (niche) {
    "Streetwear" -> listOf(
        "Pose 1: Boxy Fit Pocket Lean",
        "Pose 2: Wide-Leg Stance & Hand in Pocket",
        "Pose 3: Low-Angle Cargo Stride",
        "Pose 4: Over-The-Shoulder Street Gaze"
    )
    "Lifestyle" -> listOf(
        "Pose 1: Casual Coffee Cup Hold",
        "Pose 2: Natural Walking Motion",
        "Pose 3: Soft Window Light Lean",
        "Pose 4: Candid Laugh Profile"
    )
    "Fitness" -> listOf(
        "Pose 1: V-Taper Front Lat Spread",
        "Pose 2: Side Profile Cut Angle",
        "Pose 3: Low-Angle Power Stance",
        "Pose 4: Athletic Reach Extension"
    )
    else -> listOf( // Editorial
        "Pose 1: Contrapposto Asymmetric Lean",
        "Pose 2: Structured Chin Lift & Shadow",
        "Pose 3: High-Fashion Block Stance",
        "Pose 4: Dramatic Contour Profile"
    )
}

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Initialize ML Kit Pose Detector for live video streams
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        poseDetector = PoseDetection.getClient(options)

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutParamsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutParamsType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 100
        }

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_camera_view, null)

        val tvTitle = overlayView?.findViewById<TextView>(R.id.tvPoseTitle)
        val btnClose = overlayView?.findViewById<Button>(R.id.btnCloseOverlay)
        val btnNext = overlayView?.findViewById<Button>(R.id.btnNextPose)
        val btnPrev = overlayView?.findViewById<Button>(R.id.btnPrevPose)

        tvTitle?.text = poses[currentPoseIndex]

        btnClose?.setOnClickListener { stopSelf() }

        btnNext?.setOnClickListener {
            currentPoseIndex = (currentPoseIndex + 1) % poses.size
            tvTitle?.text = poses[currentPoseIndex]
        }

        btnPrev?.setOnClickListener {
            currentPoseIndex = if (currentPoseIndex - 1 < 0) poses.size - 1 else currentPoseIndex - 1
            tvTitle?.text = poses[currentPoseIndex]
        }

        windowManager?.addView(overlayView, params)

        val previewView = overlayView?.findViewById<PreviewView>(R.id.viewFinder)
        if (previewView != null) {
            startCamera(previewView)
        }
    }

    private fun startCamera(previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            
                            poseDetector.process(image)
                                .addOnSuccessListener { pose ->
                                    // Landmarks detected successfully
                                    val landmarks = pose.allPoseLandmarks
                                    if (landmarks.isNotEmpty()) {
                                        Log.d("PAI_AI", "Detected ${landmarks.size} body joints.")
                                    }
                                }
                                .addOnFailureListener { e ->
                                    Log.e("PAI_AI", "Pose detection failed", e)
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (exc: Exception) {
                exc.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        poseDetector.close()
        if (overlayView != null) {
            windowManager?.removeView(overlayView)
            overlayView = null
        }
    }
}
