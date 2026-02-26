package com.nexa.mcui.core.color

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.utils.LoadResUtils

class OSColorHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {



    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        loadColorAlphaConfigs(context)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {}

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_COLOR
    }
    
    /** 
     * @description TODO
     * @param schemeColorArrayID 例如core_scheme_text_color_normal的资源ID，alpha同理
     * @param schemeAlphaArrayID
     * @param viewStateIndex 状态索引 例如INDEX_VIEW_STATE_NORMAL
     * @return rgbaColorValue rgba颜色值
     */ 
    fun getColor(schemeColorArrayID: Int?, schemeAlphaArrayID: Int?, viewStateIndex: Int): Int {
        if (schemeColorArrayID == INVALID_SCHEME_ID) return INVALID_COLOR
        var colorResIDMap = COLOR_CONFIG_MAP[schemeColorArrayID]
        var alphaResIDMap = ALPHA_CONFIG_MAP[schemeAlphaArrayID]
        var context: Context? = null

        // 指定主题
        if (false) {
            // TODO 指定主题
        } else {
            context = when(val target = getTarget()) {
                is View -> target.context
                // TODO is OSBaseDraw -> target.getContextWeakReference()?.get()
                else -> null
            }
        }

        // 从外部获取获取色系和透明度
        // colorResIDMap为空，说明COLOR_CONFIG_MAP[schemeColorArrayID]中没有与schemeColorArrayID对应的value
        // 但是schemeColorArrayID不为空，说明是来自于外部的其他色系
        // alpha同理
        if (colorResIDMap == null && schemeColorArrayID != null) {
            colorResIDMap = context?.let {
                LoadResUtils.loadResIDArrayToMap(context, schemeColorArrayID,
                    LinkedHashMap())
            }
        }
        if (alphaResIDMap == null && schemeAlphaArrayID != null) {
            alphaResIDMap = context?.let {
                LoadResUtils.loadResIDArrayToMap(context, schemeAlphaArrayID,
                    LinkedHashMap())
            }
        }


        // 设置默认透明度和颜色
        val defaultAlpha = getAlphaValueFromResID(context, alphaResIDMap?.get(0) ?: DEFAULT_ALPHA)
        val defaultColor = getColorValueFromResID(context,colorResIDMap?.get(0)?:INVALID_COLOR)

        val alphaValue = (alphaResIDMap?.get(viewStateIndex)?.let {
            getAlphaValueFromResID(context, it)
        } ?: defaultAlpha).coerceIn(0, 100) * 255 / 100
        val colorValue = colorResIDMap?.get(viewStateIndex)?.let { getColorValueFromResID(context, it)} ?: defaultColor

        var rgbaColorValue = INVALID_COLOR
        if (colorValue != INVALID_COLOR) {
            rgbaColorValue = (alphaValue shl 24) or (colorValue and 0x00FFFFFF)
        }
        return rgbaColorValue

    }

    /**
     * @description: 通过资源ID获取颜色值
     * @param context 上下文
     * @return 颜色值
     */
    fun getColorValueFromResID(context: Context?, colorResID: Int): Int {
        if (colorResID != INVALID_COLOR_RES_ID) {
            val colorVal = ContextCompat.getColor(context!!, colorResID)
            return colorVal
        } else {
            return INVALID_COLOR
        }
//        return context?.let {
//            if (colorResID != INVALID_COLOR_RES_ID) ContextCompat.getColor(it, colorResID) else INVALID_COLOR
//        } ?: INVALID_COLOR
    }

    fun getAlphaValueFromResID(context: Context?, alphaResID: Int): Int {
        return context?.let {
            if (alphaResID != INVALID_ALPHA_RES_ID) it.resources.getInteger(alphaResID) else DEFAULT_ALPHA
        } ?: DEFAULT_ALPHA
    }

    companion object {
        private const val TAG = "OSColorHelper"

        const val INVALID_COLOR = -999           // 无效的颜色值，颜色值范围：0x00000000 到 0xFFFFFFFF
        const val INVALID_COLOR_RES_ID = 0       // 无效的颜色资源ID
        const val INVALID_ALPHA_RES_ID = 0       // 无效的颜色资源ID
        const val INVALID_SCHEME_ID = -1            // 无效的属性ID
        const val DEFAULT_ALPHA = 100              // 默认的透明度

        /**
         * @description color和alpha都是同理
         * 当viewState进来的时候，使用数组资源id能获取到一个map，map\[viewStateIndex\]就能获取颜色值
         * {
         *      R.array.core_scheme_text_color_normal的resID: {
         *          0: 颜色值ID
         *          1：颜色值ID
         *          2：颜色值ID
         *          ...
         *      },
         *      R.array.core_scheme_text_color_brand的resID: {
         *          0: 颜色值ID
         *          1：颜色值ID
         *          2：颜色值ID
         *          ...
         *      },
         *      ...
         * },
         */
        val COLOR_CONFIG_MAP = LinkedHashMap<Int, Map<Int,Int>>()
        val ALPHA_CONFIG_MAP = LinkedHashMap<Int, Map<Int,Int>>()

        @Volatile
        private var initialized = false

        private fun loadColorAlphaConfigs(context: Context) {
            if (initialized) return

            synchronized(this) {
                if (initialized) return

                // 使用 ApplicationContext 避免 Activity 泄漏
                val appContext = context.applicationContext

                ColorsAlphasConfig.getTextColorArrayResList().forEach { colorArrayResID ->
                    COLOR_CONFIG_MAP[colorArrayResID] = LoadResUtils.loadResIDArrayToMap(
                        appContext,
                        colorArrayResID,
                        LinkedHashMap()
                    )
                }

                ColorsAlphasConfig.getTextAlphaArrayResList().forEach { alphaArrayResID ->
                    ALPHA_CONFIG_MAP[alphaArrayResID] = LoadResUtils.loadResIDArrayToMap(
                        appContext,
                        alphaArrayResID,
                        LinkedHashMap()
                    )
                }

                initialized = true
            }
        }
    }

}