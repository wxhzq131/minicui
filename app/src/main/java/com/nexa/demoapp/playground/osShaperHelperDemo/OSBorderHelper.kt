package com.nexa.demoapp.playground.osShaperHelperDemo

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import kotlin.text.format

/**
 * OSBorderHelper - 边框绘制器
 *
 * 核心职责：
 * 1. 接收来自 OSShapeHelper 的 Path
 * 2. 配置边框样式（颜色、宽度等）
 * 3. 在 Canvas 上绘制边框
 *
 * 使用场景：
 * - 为各种形状（矩形、椭圆、圆角矩形等）绘制边框
 * - 展示如何使用 Path 进行自定义绘制
 */
class OSBorderHelper {

    // ==================== 私有属性 ====================
    // 来自 OSShapeHelper 的形状路径
    private var shapePath: Path? = null

    // 边框绘制用的 Paint
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // ==================== 初始化 ====================
    init {
        // 设置默认边框样式
        borderPaint.style = Paint.Style.STROKE  // 描边模式（不填充）
        borderPaint.color = 0xFF2196F3.toInt()  // 默认蓝色
        borderPaint.strokeWidth = 8f            // 默认边框宽度 8px
        borderPaint.strokeCap = Paint.Cap.ROUND // 线条端点样式：圆形
        borderPaint.strokeJoin = Paint.Join.ROUND // 线条连接处样式：圆角
    }

    // ==================== 公开方法 ====================

    /**
     * 设置形状路径
     *
     * 这个方法接收来自 OSShapeHelper 的 Path
     * 通常在 onSizeChanged() 中调用
     *
     * @param path 从 OSShapeHelper.getShapePath() 获取的路径
     */
    fun setShapePath(path: Path?) {
        this.shapePath = path
    }

    /**
     * 设置边框颜色
     * @param color ARGB 颜色值（如 0xFFFF0000 表示红色）
     */
    fun setBorderColor(color: Int) {
        borderPaint.color = color
    }

    /**
     * 设置边框宽度
     * @param width 边框宽度（像素）
     */
    fun setBorderWidth(width: Float) {
        borderPaint.strokeWidth = width
    }

    /**
     * 绘制边框 - 核心方法
     *
     * 展示如何使用 Path 进行绘制：
     * canvas.drawPath(path, paint)
     *
     * @param canvas 画布对象（来自 onDraw() 方法）
     */
    fun draw(canvas: Canvas) {
        // 获取形状路径
        val path = shapePath ?: return

        // 使用 Path 绘制边框
        // 这会沿着 Path 的轮廓绘制线条
        canvas.drawPath(path, borderPaint)
    }

    /**
     * 获取边框宽度
     */
    fun getBorderWidth(): Float {
        return borderPaint.strokeWidth
    }

    /**
     * 获取边框颜色
     */
    fun getBorderColor(): Int {
        return borderPaint.color
    }

    /**
     * 获取边框描述（用于调试和显示）
     */
    fun getBorderDescription(): String {
        val width = borderPaint.strokeWidth.toInt()
        val color = String.format("#%06X", (0xFFFFFF and borderPaint.color))
        return "边框: ${width}px, 颜色: $color"
    }
}
