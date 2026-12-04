package com.creator.pai

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView

class CameraOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    private val poses = listOf(
        "Pose 1: V-Taper Front Stance",
        "Pose 2: Over-The-Shoulder Look",
        "Pose 3: Low-Angle Dynamic Lean",
        "Pose 4: Casual Streetwear Portrait"
    )
    private var currentPoseIndex = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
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

        btnClose?.setOnClickListener {
            stopSelf()
        }

        btnNext?.setOnClickListener {
            currentPoseIndex = (currentPoseIndex + 1) % poses.size
            tvTitle?.text = poses[currentPoseIndex]
        }

        btnPrev?.setOnClickListener {
            currentPoseIndex = if (currentPoseIndex - 1 < 0) poses.size - 1 else currentPoseIndex - 1
            tvTitle?.text = poses[currentPoseIndex]
        }

        windowManager?.addView(overlayView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (overlayView != null) {
            windowManager?.removeView(overlayView)
            overlayView = null
        }
    }
}
