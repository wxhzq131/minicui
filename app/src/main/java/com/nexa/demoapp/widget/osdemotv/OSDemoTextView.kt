package com.nexa.demoapp.widget.osdemotv

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import com.nexa.mcui.widget.OSTextView

class OSDemoTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : OSTextView(context, attrs) {

    var shapePath: Path? = null
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 设置默认边框样式
        borderPaint.style = Paint.Style.STROKE  // 描边模式（不填充）
        borderPaint.color = 0xFF2196F3.toInt()  // 默认蓝色
        borderPaint.strokeWidth = 8f            // 默认边框宽度 8px
        borderPaint.strokeCap = Paint.Cap.ROUND // 线条端点样式：圆形
        borderPaint.strokeJoin = Paint.Join.ROUND // 线条连接处样式：圆角


//        canvas.drawPath(shapePath, borderPaint)
    }

}