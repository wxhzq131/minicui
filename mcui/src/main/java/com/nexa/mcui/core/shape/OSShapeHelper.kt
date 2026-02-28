package com.nexa.mcui.core.shape

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Path
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.view.ViewOutlineProvider
import androidx.core.graphics.toRectF
import com.nexa.mcui.R
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHAPE
import com.nexa.mcui.core.OSBaseHelper

class OSShapeHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {

    private var osShape: OSShape? = null
    private var targetBounds: Rect = Rect()

    private val path = Path()

    override fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        // 1. 先用 OSAttrsShapeType 获取外部 XML 的 os_shape_type 属性
        val osAttrsTypedArray = context.obtainStyledAttributes(
            attrs,
            R.styleable.OSAttrsShapeType,
            0,
            0
        )

        // 读取外部 XML 是否指定了 os_shape_type
        val osShapeTypeResId = osAttrsTypedArray.getResourceId(
            R.styleable.OSAttrsShapeType_os_shape_type, 0
        )
        osAttrsTypedArray.recycle()

        // 2. 确定最终使用的样式
        val finalStyleRes = if (osShapeTypeResId > 0) {
            osShapeTypeResId  // XML 中指定了，使用 XML 的
        } else {
            // XML 未指定，使用代码默认值
            if(defStyle <= 0) R.style.os_shape_type_default else defStyle
        }

        // 3. 从最终样式中读取 core_shape_type
        val coreAttrsTypedArray = context.obtainStyledAttributes(
            finalStyleRes,
            R.styleable.CoreAttrsShapeType
        )
        try {
            // 读取 core_shape_type（指向 @integer/shape_type_xxx）
            val shapeTypeIntResId = coreAttrsTypedArray.getResourceId(
                R.styleable.CoreAttrsShapeType_core_shape_type, 0
            )
            init(context, shapeTypeIntResId)
        } finally {
            coreAttrsTypedArray.recycle()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
//        debugLog("onSizeChanged $w $h $oldw $oldh")
        updatePath()
    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_SHAPE
    }

    private fun init(context:Context, shapeTypeIntResId: Int) {
        val coreAttrsShapeType = context.obtainStyledAttributes(shapeTypeIntResId, R.styleable.CoreAttrsShapeType)
        val shapeType = coreAttrsShapeType.getInt(R.styleable.CoreAttrsShapeType_core_shape_type, -1)
        try {
            osShape = when(shapeType) {
                TYPE_RECT -> {
                    OSShape.Rectangle
                }
                TYPE_OVAL -> {
                    OSShape.Oval
                }
                TYPE_ROUND_RECT -> {
                    val radius = coreAttrsShapeType.getDimension(R.styleable.CoreAttrsShapeType_core_corner_radius, 0f)
                    OSShape.RoundRect(radius)
                }
                TYPE_CUSTOM -> {
                    val topLeft = coreAttrsShapeType.getDimension(R.styleable.CoreAttrsShapeType_core_corner_top_left_radius, 0f)
                    val topRight = coreAttrsShapeType.getDimension(R.styleable.CoreAttrsShapeType_core_corner_top_right_radius, 0f)
                    val bottomLeft = coreAttrsShapeType.getDimension(R.styleable.CoreAttrsShapeType_core_corner_bottom_left_radius, 0f)
                    val bottomRight = coreAttrsShapeType.getDimension(R.styleable.CoreAttrsShapeType_core_corner_bottom_right_radius, 0f)
                    OSShape.Custom(topLeft, topRight, bottomLeft, bottomRight)
                }

                else -> {
                    null
                }
            }
        } finally {
            coreAttrsShapeType.recycle()
        }
        initTarget()

    }

    private fun initTarget() {
        (getTarget() as? View)?.let { view ->
            if (osShape == null) {
                view.outlineProvider = null
                view.clipToOutline = false
            } else {
                view.outlineProvider = object: ViewOutlineProvider() {
                    override fun getOutline(view: View?, outline: Outline?) {
                        onSizeChanged()
                        outline?.let(::applyOutline)
                    }
                }
                view.clipToOutline = true
            }
        }
    }

    private fun applyOutline(outline: Outline) {
        osShape?.let { shape ->
            when(shape) {
                OSShape.Rectangle -> {
                    outline.setRect(targetBounds)
                }
                OSShape.Oval -> {
                    outline.setOval(targetBounds)
                }
                is OSShape.RoundRect -> {
                    outline.setRoundRect(targetBounds, shape.radius)
                }
                is OSShape.Custom -> {
                    //TODO 基于android-31实现，canClip在android-33以上生效
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        outline.setPath(path)
                    }
                }
            }
        } ?: run {
            Log.w(TAG, "shape is null")
        }
    }

    private fun updatePath() {
        val shapeAble = getTarget()
        when(shapeAble) {
            is View -> {
                targetBounds.set(0, 0, shapeAble.width, shapeAble.height)
            }
            is Drawable -> {
                targetBounds = shapeAble.bounds
            }
        }
        path.reset()
        osShape?.updatePath(path, targetBounds) ?: run {
            OSShape.Rectangle.updatePath(path, targetBounds)
        }
    }

    override fun updateAttr(context: Context, newStyleId: Int) {
        super.updateAttr(context, newStyleId)
        initAttr(context, null, newStyleId)
        updatePath()
    }

    fun getShapePath() = path

    private sealed class OSShape {
        object Rectangle : OSShape() {
            override fun updatePath(path: Path, bounds: Rect) {
                super.updatePath(path, bounds)
                path.addRect(bounds.toRectF(), Path.Direction.CW)
            }
        }
        object Oval : OSShape() {
            override fun updatePath(path: Path, bounds: Rect) {
                super.updatePath(path, bounds)
                path.addOval(bounds.toRectF(), Path.Direction.CW)
            }
        }
        data class RoundRect(val radius: Float): OSShape() {
            override fun updatePath(path: Path, bounds: Rect) {
                path.addRoundRect(bounds.toRectF(), radius, radius, Path.Direction.CW)
            }
        }
        data class Custom(
            val topLeft: Float, val topRight: Float, val bottomLeft: Float, val bottomRight: Float
        ) : OSShape() {
            override fun updatePath(path: Path, bounds: Rect) {
                super.updatePath(path, bounds)
                path.addRoundRect(
                    bounds.toRectF(),
                    floatArrayOf(
                        topLeft, topLeft,
                        topRight, topRight,
                        bottomRight, bottomRight,
                        bottomLeft, bottomLeft
                    ),
                    Path.Direction.CW
                )
            }

        }
        open fun updatePath(path: Path, bounds: Rect) {
            path.reset()
        }
    }

    companion object {
        private const val TAG = "OSShapeHelper"

        private const val TYPE_RECT = 0
        private const val TYPE_OVAL = 1
        private const val TYPE_ROUND_RECT = 2
        private const val TYPE_CUSTOM = 3
        private fun debugLog(str: String) {
            Log.d(TAG, str)
        }
    }
}