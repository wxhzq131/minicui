package com.nexa.mcui.core.shadow

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.View
import com.nexa.mcui.R
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHADOW
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHAPE
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.core.color.OSColorHelper
import com.nexa.mcui.core.shape.OSShapeHelper
import com.nexa.mcui.utils.DrawableUtils

class OSShadowHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {
    // 阴影类型
    private var shadowTypeValue = INVALID_SHADOW_TYPE
    // 阴影颜色透明度
    private var shadowColorAlphaValue = INVALID_COLOR_VALUE

    private var shadowPath = Path()

    private var shadowPaint = Paint()

    private var shadowPaddingSize: Int = 0
    private var shadowDefaultRadius: Float = 0f

    private var lastDrawable: Drawable? = null

    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        // 1. 先用 OSAttrsShadow 获取外部 XML 的 os_shadow_style 属性
        val osAttrsTypedArray = context.obtainStyledAttributes(
            attrs,
            R.styleable.OSAttrsShadow,
            0,
            0
        )

        // 读取外部 XML 是否指定了 os_shadow_style
        val osShadowStyleResID = osAttrsTypedArray.getResourceId(
            R.styleable.OSAttrsShadow_os_shadow_style, 0
        )
        osAttrsTypedArray.recycle()
        // os_style_shadow不指定就不需要阴影了
        if (osShadowStyleResID <= 0) return


        // 3. 从最终样式读取阴影类型，颜色，透明度
        val coreAttrsTypedArray = context.obtainStyledAttributes(
            osShadowStyleResID,
            R.styleable.CoreAttrsShadow
        )
        try {
            // 读取 core_shadow_type（指向 @integer/shadow_type_*）
            val shadowTypeResID = coreAttrsTypedArray.getResourceId(
                R.styleable.CoreAttrsShadow_core_shadow_type, 0
            )
            // 读取core_shadow_color (指向 @array/core_scheme_shadow_color_*)
            val schemeColorArrayID = coreAttrsTypedArray.getResourceId(
                R.styleable.CoreAttrsShadow_core_shadow_color, 0
            )
            // 读取core_shadow_alpha (指向 @array/core_scheme_shadow_alpha_*)
            val schemeAlphaArrayID = coreAttrsTypedArray.getResourceId(
                R.styleable.CoreAttrsShadow_core_shadow_alpha, 0
            )

            init(context, shadowTypeResID, schemeColorArrayID, schemeAlphaArrayID)

        } finally {
            coreAttrsTypedArray.recycle()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        updatePath()
    }

    override fun applyTheme() {}

    override fun draw(canvas: Canvas) {}

    override fun onStateChange(state: Int, inOrOutStatus: Int) {}

    override fun getHelperType(): Int {
        return HELPER_TYPE_SHADOW
    }

    fun init(context: Context, shadowTypeResId: Int, schemeColorArrayID: Int, schemeAlphaArrayID: Int ) {
        if (shadowTypeResId <= 0) return
        shadowPaddingSize = context.resources.getDimensionPixelSize(R.dimen.dimen_12_dp)
        shadowDefaultRadius = context.resources.getDimension(R.dimen.dimen_8_dp)
        shadowTypeValue = context.resources.getInteger(shadowTypeResId)
        shadowColorAlphaValue = getShadowColor(schemeColorArrayID, schemeAlphaArrayID)

        // 初始化 shadowPaint
        shadowPaint.color = Color.TRANSPARENT
        shadowPaint.setShadowLayer(shadowDefaultRadius, 0f, 0f, shadowColorAlphaValue)

        applyDrawable()
    }

    private fun getShadowColor(schemeColorArrayID: Int, schemeAlphaArrayID: Int): Int {
        return mHelperContext.get()?.getHelper<OSColorHelper>(HELPER_TYPE_COLOR)
            ?.getColor(schemeColorArrayID, schemeAlphaArrayID, 0) ?: INVALID_COLOR_VALUE
    }

    private fun applyDrawable() {
        val newDrawable = OSShadowDrawable(shadowPath, shadowPaint, shadowPaddingSize)
        when(val target = getTarget()) {
            is View -> {
                DrawableUtils.updateViewBackground(target, newDrawable, lastDrawable)
            }
            is Drawable -> {
                DrawableUtils.updateDrawableLayer(target, newDrawable, lastDrawable)
            }
            else -> {
                Log.w(TAG, "applyDrawable -> unexpected target: $target")
            }
        }
        lastDrawable = newDrawable
    }

    private fun updatePath() {
        mHelperContext.get()?.getHelper<OSShapeHelper>(HELPER_TYPE_SHAPE)
            ?.getShapePath()?.let {
                shadowPath.rewind()
                shadowPath.addPath(it)
            }
    }

    companion object {
        private const val TAG = "OSShadowHelper"
        private fun debugLog(str: String) {
            Log.d(TAG, str)
        }

        private const val INVALID_SHADOW_TYPE = -1
        private const val INVALID_COLOR_VALUE = -999
    }
}