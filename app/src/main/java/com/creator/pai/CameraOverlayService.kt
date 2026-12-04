package com.creator.pai

import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView

class CameraOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    private lateinit var poses: List<String>
    private var currentPoseIndex = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        val prefs: SharedPreferences = getSharedPreferences("PAI_Prefs", MODE_PRIVATE)
        val niche = prefs.getString("creator_niche", "Editorial")

        poses = when (niche) {
            "Streetwear" -> listOf(
                "Pose 1: Boxy Fit Pocket Lean",
                "Pose 2: Wide-Leg Stance & Pocket",
                "Pose 3: Low-Angle Cargo Stride",
                "Pose 4: Over-The-Shoulder Gaze"
            )
            "Lifestyle" -> listOf(
                "Pose 1: Casual Coffee Hold",
                "Pose 2: Natural Walking Motion",
                "Pose 3: Soft Window Light Lean",
                "Pose 4: Candid Laugh Profile"
            )
            "Fitness" -> listOf(
                "Pose 1: V-Taper Front Stance",
                "Pose 2: Side Profile Cut Angle",
                "Pose 3: Low-Angle Power Lean",
                "Pose 4: Athletic Reach Extension"
            )
            else -> listOf(
                "Pose 1: Contrapposto Lean",
                "Pose 2: Streetwear Pocket Stance",
                "Pose 3: Low-Angle Power Frame",
                "Pose 4: Over-Shoulder Editorial"
            )
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutParamsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutParamsType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 140
        }

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_camera_view, null)

        val tvTitle = overlayView?.findViewById<TextView>(R.id.tvPoseTitle)
        val poseCanvas = overlayView?.findViewById<PoseOverlayView>(R.id.poseOverlayView)
        val btnClose = overlayView?.findViewById<Button>(R.id.btnCloseOverlay)
        val btnNext = overlayView?.findViewById<Button>(R.id.btnNextPose)
        val btnPrev = overlayView?.findViewById<Button>(R.id.btnPrevPose)
        val seekBarOpacity = overlayView?.findViewById<SeekBar>(R.id.seekBarOpacity)
        val headerLayout = overlayView?.findViewById<View>(R.id.headerLayout)

        tvTitle?.text = poses[currentPoseIndex]
        poseCanvas?.poseIndex = currentPoseIndex

        btnClose?.setOnClickListener { stopSelf() }

        btnNext?.setOnClickListener {
            currentPoseIndex = (currentPoseIndex + 1) % poses.size
            tvTitle?.text = poses[currentPoseIndex]
            poseCanvas?.poseIndex = currentPoseIndex
        }

        btnPrev?.setOnClickListener {
            currentPoseIndex = if (currentPoseIndex - 1 < 0) poses.size - 1 else currentPoseIndex - 1
            tvTitle?.text = poses[currentPoseIndex]
            poseCanvas?.poseIndex = currentPoseIndex
        }

        // Opacity Slider Adjuster
        seekBarOpacity?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val alphaValue = maxOf(0.2f, progress / 100f)
                overlayView?.alpha = alphaValue
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Touch Drag Listener to move the overlay window around the screen
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        headerLayout?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(overlayView, params)
                    true
                }
                else -> false
            }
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
