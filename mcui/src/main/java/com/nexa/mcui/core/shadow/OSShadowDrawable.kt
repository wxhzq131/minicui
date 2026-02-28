package com.nexa.mcui.core.shadow

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RenderNode
import android.graphics.drawable.Drawable


class OSShadowDrawable(val path: Path, val paint: Paint, val shadowPaddingSize: Int): Drawable() {
    private val renderNode by lazy {
        RenderNode("OSShadowDrawable")
    }

    override fun draw(canvas: Canvas) {
        renderNode.let {
            val recordingCanvas = it.beginRecording(bounds.width() + shadowPaddingSize * 2, bounds.height() + shadowPaddingSize * 2)
            recordingCanvas.translate(0f, 0f)
            drawShadow(recordingCanvas)
            it.endRecording()
            it.setPosition(-shadowPaddingSize, -shadowPaddingSize, bounds.width() + shadowPaddingSize * 2, bounds.height() + shadowPaddingSize * 2)
            canvas.drawRenderNode(it)
        }
    }

    override fun getOpacity() = PixelFormat.TRANSLUCENT

    override fun setAlpha(alpha: Int) {

    }

    override fun setColorFilter(colorFilter: ColorFilter?) {

    }

    private fun drawShadow(canvas: Canvas) {
        canvas.save()
        canvas.translate(shadowPaddingSize.toFloat(), shadowPaddingSize.toFloat())
        canvas.clipOutPath(path)
        canvas.drawPath(path, paint)
        canvas.restore()
    }
}