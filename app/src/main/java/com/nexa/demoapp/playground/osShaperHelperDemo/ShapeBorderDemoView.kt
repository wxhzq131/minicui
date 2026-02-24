package com.nexa.demoapp.playground.osShaperHelperDemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.withTranslation

/**
 * ShapeBorderDemoView - 自定义视图
 *
 * 核心职责：
 * 1. 组合 OSShapeHelper 和 OSBorderHelper
 * 2. 展示两个 Helper 的协作流程
 * 3. 绘制固定的圆角矩形和边框
 *
 * 协作流程：
 * onSizeChanged() → OSShapeHelper.updatePath() → OSBorderHelper.setShapePath()
 * onDraw() → OSBorderHelper.draw()
 */
class ShapeBorderDemoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ==================== Helper 实例 ====================
    // 形状生成器
    private val shapeHelper = OSShapeHelper()

    // 边框绘制器
    private val borderHelper = OSBorderHelper()

    // ==================== 初始化 ====================
    init {
        // 启用绘图
        setWillNotDraw(false)

        // 固定配置：圆角矩形，蓝色边框
        shapeHelper.setShapeType(OSShapeHelper.ShapeType.ROUND_RECT)
        shapeHelper.setCornerRadius(40f)
        borderHelper.setBorderWidth(8f)
        borderHelper.setBorderColor(Color.parseColor("#2196F3"))
    }

    // ==================== View 生命周期方法 ====================

    /**
     * 尺寸变化时的回调
     *
     * 关键流程：
     * 1. OSShapeHelper 根据新的尺寸生成 Path
     * 2. 将生成的 Path 传递给 OSBorderHelper
     *
     * 这是两个 Helper 协作的核心环节
     */
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        // 计算边框宽度的一半，用于内缩边界
        val borderWidth = borderHelper.getBorderWidth()
        val inset = borderWidth / 2f + 4f // 额外加4px确保安全边距

        // 计算内缩后的实际绘制区域
        val insetLeft = (inset + paddingLeft).toInt()
        val insetTop = (inset + paddingTop).toInt()
        val insetRight = w - (inset + paddingRight).toInt()
        val insetBottom = h - (inset + paddingBottom).toInt()

        val actualWidth = insetRight - insetLeft
        val actualHeight = insetBottom - insetTop

        // 步骤1：生成形状路径（使用内缩后的尺寸）
        shapeHelper.updatePath(actualWidth, actualHeight)

        // 步骤2：传递路径给边框助手
        borderHelper.setShapePath(shapeHelper.getShapePath())
    }

    /**
     * 绘制回调
     *
     * 关键流程：
     * OSBorderHelper 使用之前接收的 Path 在 Canvas 上绘制边框
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 计算绘制偏移量
        val borderWidth = borderHelper.getBorderWidth()
        val inset = borderWidth / 2f + 4f

        val offsetX = inset + paddingLeft
        val offsetY = inset + paddingTop

        // 保存画布状态
        canvas.withTranslation(offsetX, offsetY) {

            // 应用偏移量，确保边框完全在视图内
            // 绘制边框
            borderHelper.draw(canvas)

            // 恢复画布状态
        }
    }
}
