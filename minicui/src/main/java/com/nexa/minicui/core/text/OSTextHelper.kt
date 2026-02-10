package com.nexa.minicui.core.text

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_COLOR
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_TEXT
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.core.color.OSColorHelper
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.INDEX_NORMAL
import com.nexa.minicui.utils.ResourcesUtils
import kotlin.collections.MutableList
import kotlin.collections.set

class OSTextHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {

    private var colorSchemeID: Int? = -1
    private var alphaSchemeID: Int? = -1
    private var textSizeSchemeID: Int = -1
    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        loadSizeConfig(context)
//        val viewStateIndex = INDEX_NORMAL
        val coreTextAttrsTypeArray =
            context.obtainStyledAttributes(attrs, R.styleable.core_attrs_text, 0, defStyle)
        var coreTextAttr: TypedArray? = null
        try {
            //字体大小
            val sizeResId =
                coreTextAttrsTypeArray.getResourceId(R.styleable.core_attrs_text_core_text_size, 0)
            if (sizeResId > 0) {
                coreTextAttr = context.obtainStyledAttributes(sizeResId, R.styleable.core_attrs_text)
                textSizeSchemeID = coreTextAttr.getResourceId(R.styleable.core_attrs_text_core_text_size, 0).takeIf { it != 0 } ?: -1
                setTextSizeWithState(textSizeSchemeID, 0)
                coreTextAttr.recycle()
            }

            val colorResId =
                coreTextAttrsTypeArray.getResourceId(R.styleable.core_attrs_text_core_text_color, 0)
            if (colorResId > 0) {
                coreTextAttr =
                    context.obtainStyledAttributes(colorResId, R.styleable.core_attrs_text)
                //字体颜色
                alphaSchemeID =
                    coreTextAttr.getResourceId(R.styleable.core_attrs_text_core_text_alpha, -1)
                        .takeIf { it != -1 }
                colorSchemeID =
                    coreTextAttr.getResourceId(R.styleable.core_attrs_text_core_text_color, -1)
                        .takeIf { it != -1 }
                setTextColorWithState(colorSchemeID, alphaSchemeID, 0)
                coreTextAttr.recycle()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            coreTextAttrsTypeArray.recycle()
        }


    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {
        setTextColorWithState(colorSchemeID, alphaSchemeID, state)
        setTextSizeWithState(textSizeSchemeID,state)
    }

    private fun setTextSizeWithState(textSizeSchemeID: Int, viewStateIndex: Int) {
        val textSize = getTextSize(textSizeSchemeID, viewStateIndex)
        when (val target = getTarget()) {
            is TextView -> target.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, textSize)
        }
    }

    private fun getTextSize(textSizeSchemeID: Int, viewStateIndex: Int): Float {
        if (textSizeSchemeID == -1) return 20f  // 默认20sp

        val context = when (val target = getTarget()) {
            is View -> target.context
            else -> return 20f  // 默认20sp
        }

        // 使用 textSizeSchemeID (array资源ID) 作为 key 获取对应的状态-尺寸映射
        val stateSizeMap = SCHEMEID_TEXTSIZERESIDARRAY_MAP[textSizeSchemeID]
        val defaultSize = stateSizeMap?.get(0)?.let { getTextSizeFromResID(context, it) } ?: 20f
        val textSize = stateSizeMap?.get(viewStateIndex)?.let { getTextSizeFromResID(context, it) } ?: defaultSize

        return textSize
    }

    private fun getTextSizeFromResID(context: Context?, resID: Int?): Float {
        return context?.let {
            if (resID != null && resID != 0) {
                try {
                    // getDimension 返回的是像素值
                    it.resources.getDimension(resID)
                } catch (e: Exception) {
                    e.printStackTrace()
                    20f * it.resources.displayMetrics.scaledDensity  // 默认14sp转换为像素
                }
            } else {
                20f * it.resources.displayMetrics.scaledDensity  // 默认14sp转换为像素
            }
        } ?: 20f  // 默认14sp
    }

    private fun setTextColorWithState(
        colorSchemeID: Int?,
        alphaSchemeID: Int?,
        viewStateIndex: Int
    ) {
        val colorWithAlpha: Int =
            getColorHelper()!!.getColor(colorSchemeID, alphaSchemeID, viewStateIndex)

        when (val target = getTarget()) {
            is TextView -> target.setTextColor(colorWithAlpha)
        }
    }

    private fun getColorHelper(): OSColorHelper? {
        return mHelperContext.get()?.getHelper(HELPER_TYPE_COLOR)
    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_TEXT
    }

    companion object {
        val SCHEMEID_TEXTSIZERESIDARRAY_MAP = LinkedHashMap<Int, Map<Int,Int>>()
        val TEXT_RES_ID_ARRAY: MutableList<Int> = mutableListOf(
            R.array.core_scheme_text_size_heading,
            R.array.core_scheme_text_size_plaintext,
        )

        fun loadSizeConfig(context: Context) {
            SCHEMEID_TEXTSIZERESIDARRAY_MAP.takeIf { it.isEmpty() }?.apply {
                TEXT_RES_ID_ARRAY.forEach { resId ->
                    this[resId] = ResourcesUtils.loadSizeResIDArrayToMap(context, resId, LinkedHashMap())
                }
            }
        }
    }
}