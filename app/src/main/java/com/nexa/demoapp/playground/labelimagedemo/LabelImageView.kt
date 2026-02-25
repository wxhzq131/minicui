package com.nexa.demoapp.playground.labelimagedemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import androidx.appcompat.widget.AppCompatImageView

class LabelImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet?,
    defStyle: Int = 0
): AppCompatImageView(context, attrs, defStyle) {
    // 梯形距离左上角的长度
    private val LABEL_LENGTH = 100
    /**
     * 梯形斜边的长度
     */
    private val LABEL_HYPOTENUSE_LENGTH = 100

    private val textPaint = Paint()
    private val backgroundPaint = Paint()
    private val pathText = Path()
    private val pathBackground = Path()
    private val pathText1 = Path()
    private val pathBackground1 = Path()

    init {
        initPaints()
    }

    fun initPaints() {
        textPaint.textSize = 16f
        textPaint.isFakeBoldText = true
        textPaint.color = Color.WHITE

        backgroundPaint.color = Color.RED
        backgroundPaint.style = Paint.Style.FILL
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // 只在尺寸变化时计算路径
//        calculatePath(w, h)
    }

    /**
     * 计算路径              x1   x2
     * ................................    distance（标签离右上角的垂直距离）
     * .                      .    .  .
     * .                        .    .. y1
     * .                          .   .
     * .                            . .
     * .                              . y2    height(标签垂直高度)
     * .                              .
     * ................................
     */
    fun calculatePath(measuredWidth: Int, measuredHeight: Int) {
        // 获取图片实际绘制的矩形区域
        val drawable = drawable
        val matrix = imageMatrix
        val rect = RectF()

        if (drawable != null) {
            // 获取drawable的边界
            val dBounds = drawable.bounds
            rect.set(0f, 0f, dBounds.width().toFloat(), dBounds.height().toFloat())
            // 应用imageMatrix变换（考虑scaleType等）
            matrix.mapRect(rect)
        } else {
            // 如果没有图片，使用整个View
            rect.set(0f, 0f, measuredWidth.toFloat(), measuredHeight.toFloat())
        }

        // 基于图片实际绘制区域的右上角计算标签位置
        val top = rect.top
        val right = rect.right
        val left = rect.left

        val x1 = right - LABEL_LENGTH - LABEL_HYPOTENUSE_LENGTH
        val x2 = right - LABEL_HYPOTENUSE_LENGTH
        val y1 = top + LABEL_LENGTH
        val y2 = top + LABEL_LENGTH + LABEL_HYPOTENUSE_LENGTH

        val x3 = left + LABEL_LENGTH
        val x4 = x3 + LABEL_HYPOTENUSE_LENGTH
        val y3 = top + LABEL_LENGTH
        val y4 = y3 + LABEL_HYPOTENUSE_LENGTH

        // 右上角标签（用于 onDraw）
        pathText.reset()
        pathText.moveTo(x1, top)
        pathText.lineTo(right, y2)
//        pathText.close()

        pathBackground.reset()
        pathBackground.moveTo(x1, top)
        pathBackground.lineTo(x2, top)
        pathBackground.lineTo(right, y1)
        pathBackground.lineTo(right, y2)
        pathBackground.close()

        // 左上角标签（用于 onDrawForeground）
        pathText1.reset()
        pathText1.moveTo(left, y4)
        pathText1.lineTo(x4, top)
//        pathText1.close()

        pathBackground1.reset()
        pathBackground1.moveTo(x4, top)
        pathBackground1.lineTo(x3, top)
        pathBackground1.lineTo(left, y3)
        pathBackground1.lineTo(left, y4)
        pathBackground1.close()
    }

    /**
     * 计算文字在路径上居中的偏移量
     * @param text 要绘制的文字
     * @param path 路径
     * @param paint 画笔
     * @return hOffset (水平偏移), vOffset (垂直偏移)
     */
    private fun calculateCenteredTextOffset(text: String, path: Path, paint: Paint): Pair<Float, Float> {
        // 获取路径长度
        val pathLength = PathMeasure(path, false).length

        // 测量文字宽度
        val textWidth = paint.measureText(text)

        // 计算居中偏移：(路径长度 - 文字宽度) / 2
        val hOffset = (pathLength - textWidth) / 2f

        // 垂直偏移：负值让文字向路径上方偏移（视觉上更居中）
        val vOffset = -paint.textSize / 2

        Log.d("LabelImageView", "$pathLength $textWidth $hOffset $vOffset")

        return Pair(hOffset, vOffset)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        calculatePath(measuredWidth, measuredHeight)
        // 绘制右上角标签（onDraw）
        canvas.drawPath(pathBackground, backgroundPaint)
        val (hOffset1, vOffset1) = calculateCenteredTextOffset("onDraw", pathText, textPaint)

        canvas.drawTextOnPath("onDraw", pathText, hOffset1, -30f, textPaint)


    }

    override fun onDrawForeground(canvas: Canvas) {
        super.onDrawForeground(canvas)
        // 绘制左上角标签（onDrawForeground）
        canvas.drawPath(pathBackground1, backgroundPaint)
        val (hOffset2, vOffset2) = calculateCenteredTextOffset("onDrawForeground", pathText1, textPaint)
        canvas.drawTextOnPath("onDrawForeground", pathText1, hOffset2, -30f, textPaint)
    }
}