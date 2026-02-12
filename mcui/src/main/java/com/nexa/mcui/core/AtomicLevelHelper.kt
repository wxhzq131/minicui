package com.nexa.mcui.core

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import com.nexa.mcui.core.viewstate.OSViewStateHelper
import java.lang.ref.WeakReference
import androidx.annotation.StringDef

class AtomicLevelHelper(target: OSTarget) {
    internal val target = WeakReference(target)

    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        OSViewStateHelper(this, target).apply {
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

    fun getHelperList(): MutableList<OSBaseHelper> {
        return helperList
    }

    fun <T : OSBaseHelper> getHelper(type: Int): T? {
        return helperList.find {
            it.getHelperType() == type
        } as? T
    }

    companion object {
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
         * MODE_ONLY_ONESELF 只执行 unit,只用自定义控件自己的触摸处理
         * MODE_ONLY_DISABLE  只执行 handleDisableClick,只用框架的禁用状态处理
         * MODE_BLEND_PRIORITY_ONESELF  优先 unit，失败则 handleDisableClick,自定义优先，框架兜底
         * MODE_BLEND_PRIORITY_DISABLE  优先 handleDisableClick，失败则 unit,框架优先，自定义兜底
         * @author nexa1
         * @date 2026/2/12
        */
        const val MODE_ONLY_ONESELF = "only_oneself"
        const val MODE_ONLY_DISABLE = "only_disable"
        const val MODE_BLEND_PRIORITY_ONESELF = "blend_and_priority_oneself"
        const val MODE_BLEND_PRIORITY_DISABLE = "blend_and_priority_disable"
    }

    @Retention(AnnotationRetention.SOURCE)
    @StringDef(
        MODE_ONLY_DISABLE,
        MODE_ONLY_ONESELF,
        MODE_BLEND_PRIORITY_ONESELF,
        MODE_BLEND_PRIORITY_DISABLE
    )
    annotation class Mode
}