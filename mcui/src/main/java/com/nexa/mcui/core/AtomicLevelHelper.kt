package com.nexa.mcui.core

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import com.nexa.mcui.core.viewstate.OSViewStateHelper
import java.lang.ref.WeakReference
import androidx.annotation.StringDef
import com.nexa.mcui.core.color.OSColorHelper
import com.nexa.mcui.core.shadow.OSShadowHelper
import com.nexa.mcui.core.shape.OSShapeHelper
import com.nexa.mcui.core.text.OSTextHelper

class AtomicLevelHelper(target: OSTarget) {
    internal val target = WeakReference(target)

    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        OSViewStateHelper(this, target).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSColorHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSShapeHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSShadowHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSTextHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }

    }

    fun onTouchEvent(
        event: MotionEvent,
        unit: (() -> Boolean)? = null,
        @Mode blendMode: String? = MODE_BLEND_PRIORITY_ONESELF
    ): Boolean {
        return getHelper<OSViewStateHelper>(HELPER_TYPE_VIEW_STATE)?.onTouchEvent(event, unit, blendMode) ?: false
    }

    fun drawableStateChanged(drawableState: IntArray) {
        getHelper<OSViewStateHelper>(HELPER_TYPE_VIEW_STATE)?.drawableStateChanged(
            drawableState
        )
    }

    fun getHelperList(): MutableList<OSBaseHelper> {
        return helperList
    }

    fun <T : OSBaseHelper> getHelper(type: Int): T? {
        return helperList.find {
            it.getHelperType() == type
        } as? T
    }

    fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        debugLog("onSizeChanged")
        helperList.forEach { helper ->
            helper.onSizeChanged(w, h, oldw, oldh)
        }
    }

    companion object {

        private const val TAG = "AtomicLevelHelper"
        private fun debugLog(str: String) {
            Log.d(TAG, str)
        }

        /**
         * @description: 提供HELPER类型的索引，
         * OSViewStateHelper可以用于helper类型-权重数组资源id映射, [OSViewStateHelper.HELPER_WEIGHT_RES_ID_MAP]
         * @author nexa1
         * @date 2026/2/12
        */
        const val HELPER_TYPE_VIEW_STATE = 1
        const val HELPER_TYPE_COLOR = 2
        const val HELPER_TYPE_SHAPE = 3
        const val HELPER_TYPE_BORDER = 4
        const val HELPER_TYPE_FILLING = 5
        const val HELPER_TYPE_SHADOW = 6
        const val HELPER_TYPE_ANIMATION = 7
        const val HELPER_TYPE_TEXT = 8
        const val HELPER_TYPE_EDGE_EFFECT = 9

        /**
         * @description:
         * MODE_ONLY_ONESELF 逻辑：完全忽略禁用状态处理，只执行外部逻辑
         * MODE_ONLY_DISABLE  逻辑：只处理禁用状态，忽略外部逻辑
         * MODE_BLEND_PRIORITY_ONESELF  逻辑：外部处理优先，失败时才处理禁用状态
         * MODE_BLEND_PRIORITY_DISABLE  逻辑：禁用状态优先处理，处理不了才交给外部
         * @author nexa1
         * @date 2026/2/12
        */
        const val MODE_ONLY_ONESELF = "only_oneself"
        const val MODE_ONLY_DISABLE = "only_disable"
        const val MODE_BLEND_PRIORITY_ONESELF = "blend_and_priority_oneself"
        const val MODE_BLEND_PRIORITY_DISABLE = "blend_and_priority_disable"
    }

    /**
     * @description: 模式类型检查
     * @author nexa1
     * @date 2026/2/13
    */
    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
        MODE_ONLY_DISABLE,
        MODE_ONLY_ONESELF,
        MODE_BLEND_PRIORITY_ONESELF,
        MODE_BLEND_PRIORITY_DISABLE
    )
    annotation class Mode
}