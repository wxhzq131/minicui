package com.nexa.demoapp.playground.osShaperHelperDemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.view.View

/**
 * ShapeBorderDemoView - 自定义视图
 *
 * 核心职责：
 * 1. 组合 OSShapeHelper 和 OSBorderHelper
 * 2. 展示两个 Helper 的协作流程
 * 3. 响应用户配置的变化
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

    // ==================== 配置属性 ====================
    // 当前形状类型
    private var currentShapeType = OSShapeHelper.ShapeType.RECTANGLE

    // 圆角半径
    private var CornerRadius = 20f

    // 自定义圆角
    private var topLeft = 30f
    private var topRight = 10f
    private var bottomLeft = 10f
    private var bottomRight = 30f

    // ==================== 初始化 ====================
    init {
        // 启用绘图缓存（提升性能）
        setWillNotDraw(false)
    }

    // ==================== 公开方法 - 配置形状 ====================

    /**
     * 设置形状类型
     */
    fun setShapeType(type: OSShapeHelper.ShapeType) {
        this.currentShapeType = type
        shapeHelper.setShapeType(type)

        // 请求重新绘制
        requestLayout()
        invalidate()
    }

    /**
     * 设置圆角半径（用于 ROUND_RECT）
     */
    fun setCornerRadius(radius: Float) {
        this.CornerRadius = radius
        shapeHelper.setCornerRadius(radius)

        // 请求重新绘制
        invalidate()
    }

    /**
     * 设置自定义圆角（用于 CUSTOM）
     */
    fun setCustomCorners(
        topLeft: Float,
        topRight: Float,
        bottomLeft: Float,
        bottomRight: Float
    ) {
        this.topLeft = topLeft
        this.topRight = topRight
        this.bottomLeft = bottomLeft
        this.bottomRight = bottomRight

        shapeHelper.setCustomCorners(topLeft, topRight, bottomLeft, bottomRight)

        // 请求重新绘制
        invalidate()
    }

    // ==================== 公开方法 - 配置边框 ====================

    /**
     * 设置边框颜色
     */
    fun setBorderColor(color: Int) {
        borderHelper.setBorderColor(color)
        invalidate()
    }

    /**
     * 设置边框宽度
     */
    fun setBorderWidth(width: Float) {
        borderHelper.setBorderWidth(width)
        invalidate()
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

        // 步骤1：生成形状路径
        // OSShapeHelper 根据当前的宽高和形状类型，生成对应的 Path
        shapeHelper.updatePath(w, h)

        // 步骤2：传递路径给边框助手
        // OSBorderHelper 接收 Path，用于后续绘制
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

        // 绘制边框
        // OSBorderHelper 内部会调用 canvas.drawPath(path, paint)
        borderHelper.draw(canvas)
    }

    // ==================== 调试信息 ====================

    /**
     * 获取当前配置的描述（用于在 UI 上显示）
     */
    fun getConfigDescription(): String {
        return buildString {
            append("形状: ${shapeHelper.getShapeDescription()}\n")
            append(borderHelper.getBorderDescription())
        }
    }
}
