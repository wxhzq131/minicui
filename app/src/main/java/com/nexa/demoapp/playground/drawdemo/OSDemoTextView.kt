package com.nexa.demoapp.playground.drawdemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import androidx.core.graphics.withTranslation
import com.nexa.mcui.widget.OSTextView

class OSDemoTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : OSTextView(context, attrs, defStyleAttr) {

    private val paint = Paint()
    private val path = Path()
    private val bounds = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val currentCount = canvas.saveCount

        // 计算边框宽度的一半，用于内缩边界
        val borderWidth = 10f
        val inset = borderWidth / 2f + 4f // 额外加4px确保安全边距

        // 计算内缩后的实际绘制区域
        val insetLeft = (inset + paddingLeft).toInt()
        val insetTop = (inset + paddingTop).toInt()
        val insetRight = width - (inset + paddingRight).toInt()
        val insetBottom = height - (inset + paddingBottom).toInt()

        val actualWidth = insetRight - insetLeft
        val actualHeight = insetBottom - insetTop

        bounds.set(0f, 0f, actualWidth.toFloat(), actualHeight.toFloat())
//        path.addRect(bounds, Path.Direction.CW)
//        path.addOval(bounds, Path.Direction.CW)
        path.addRoundRect(bounds, 50f, 50f, Path.Direction.CW)

        paint.style = Paint.Style.STROKE  // 描边模式（不填充）
        paint.color = 0xFF2196F3.toInt()  // 默认蓝色
        paint.strokeWidth = borderWidth            // 默认边框宽度 8px
        paint.strokeCap = Paint.Cap.ROUND // 线条端点样式：圆形
        paint.strokeJoin = Paint.Join.ROUND // 线条连接处样式：圆角

        // 计算绘制偏移量
        val offsetX = inset + paddingLeft
        val offsetY = inset + paddingTop

        canvas.withTranslation(offsetX, offsetY) {
            canvas.drawPath(path, paint)
        }

        path.reset()
        canvas.restoreToCount(currentCount)
    }

}