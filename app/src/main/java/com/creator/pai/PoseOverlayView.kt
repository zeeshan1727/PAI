package com.creator.pai

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class PoseOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var poseIndex: Int = 0
        set(value) {
            field = value
            invalidate() // Redraw silhouette when pose changes
        }

    private val strokePaint = Paint().apply {
        color = Color.parseColor("#00FFCC") // High-visibility cyan guide
        style = Paint.Style.STROKE
        strokeWidth = 8f
        isAntiAlias = true
        pathEffect = DashPathEffect(floatArrayOf(25f, 15f), 0f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f

        when (poseIndex % 4) {
            0 -> drawContrappostoPose(canvas, cx, h)
            1 -> drawStreetwearLean(canvas, cx, h)
            2 -> drawLowAnglePower(canvas, cx, h)
            3 -> drawOverShoulder(canvas, cx, h)
        }
    }

    private fun drawContrappostoPose(canvas: Canvas, cx: Float, h: Float) {
        // Head
        canvas.drawCircle(cx, h * 0.20f, 55f, strokePaint)
        // Angled Shoulders
        canvas.drawLine(cx - 140f, h * 0.30f, cx + 140f, h * 0.33f, strokePaint)
        // Spine tilt
        canvas.drawLine(cx, h * 0.31f, cx - 25f, h * 0.55f, strokePaint)
        // Left Arm (hand on hip)
        canvas.drawLine(cx - 140f, h * 0.30f, cx - 190f, h * 0.43f, strokePaint)
        canvas.drawLine(cx - 190f, h * 0.43f, cx - 85f, h * 0.55f, strokePaint)
        // Right Arm (relaxed)
        canvas.drawLine(cx + 140f, h * 0.33f, cx + 165f, h * 0.58f, strokePaint)
        // Hips & Legs
        canvas.drawLine(cx - 85f, h * 0.55f, cx + 65f, h * 0.56f, strokePaint)
        canvas.drawLine(cx - 85f, h * 0.55f, cx - 95f, h * 0.88f, strokePaint)
        canvas.drawLine(cx + 65f, h * 0.56f, cx + 115f, h * 0.88f, strokePaint)
    }

    private fun drawStreetwearLean(canvas: Canvas, cx: Float, h: Float) {
        // Slight head tilt
        canvas.drawCircle(cx + 20f, h * 0.22f, 55f, strokePaint)
        // Broad shoulders
        canvas.drawLine(cx - 150f, h * 0.32f, cx + 150f, h * 0.32f, strokePaint)
        // Torso
        canvas.drawLine(cx, h * 0.32f, cx, h * 0.56f, strokePaint)
        // Both hands in pockets
        canvas.drawLine(cx - 150f, h * 0.32f, cx - 170f, h * 0.46f, strokePaint)
        canvas.drawLine(cx - 170f, h * 0.46f, cx - 80f, h * 0.56f, strokePaint)
        canvas.drawLine(cx + 150f, h * 0.32f, cx + 170f, h * 0.46f, strokePaint)
        canvas.drawLine(cx + 170f, h * 0.46f, cx + 80f, h * 0.56f, strokePaint)
        // Wide stance legs
        canvas.drawLine(cx - 80f, h * 0.56f, cx - 140f, h * 0.88f, strokePaint)
        canvas.drawLine(cx + 80f, h * 0.56f, cx + 140f, h * 0.88f, strokePaint)
    }

    private fun drawLowAnglePower(canvas: Canvas, cx: Float, h: Float) {
        // Head higher in frame
        canvas.drawCircle(cx, h * 0.16f, 50f, strokePaint)
        // Wide perspective shoulders
        canvas.drawLine(cx - 170f, h * 0.27f, cx + 170f, h * 0.27f, strokePaint)
        // Torso
        canvas.drawLine(cx, h * 0.27f, cx, h * 0.52f, strokePaint)
        // Arms wide
        canvas.drawLine(cx - 170f, h * 0.27f, cx - 210f, h * 0.52f, strokePaint)
        canvas.drawLine(cx + 170f, h * 0.27f, cx + 210f, h * 0.52f, strokePaint)
        // Forward stride
        canvas.drawLine(cx - 80f, h * 0.52f, cx - 150f, h * 0.90f, strokePaint)
        canvas.drawLine(cx + 80f, h * 0.52f, cx + 110f, h * 0.85f, strokePaint)
    }

    private fun drawOverShoulder(canvas: Canvas, cx: Float, h: Float) {
        // Head turned back
        canvas.drawCircle(cx - 35f, h * 0.21f, 55f, strokePaint)
        // Profile shoulder angle
        canvas.drawLine(cx - 90f, h * 0.31f, cx + 110f, h * 0.34f, strokePaint)
        // Curved back line
        canvas.drawLine(cx + 10f, h * 0.32f, cx + 35f, h * 0.56f, strokePaint)
        // Arm across torso
        canvas.drawLine(cx + 110f, h * 0.34f, cx + 40f, h * 0.48f, strokePaint)
        canvas.drawLine(cx + 40f, h * 0.48f, cx - 60f, h * 0.45f, strokePaint)
        // Legs
        canvas.drawLine(cx - 50f, h * 0.56f, cx - 60f, h * 0.88f, strokePaint)
        canvas.drawLine(cx + 50f, h * 0.56f, cx + 80f, h * 0.88f, strokePaint)
    }
}
