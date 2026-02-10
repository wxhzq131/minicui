package com.nexa.minicui.core.viewstate

import android.R
import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_VIEW_STATE
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.core.OSTarget
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_ACCELERATE
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_ACTIVE
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_DISABLE
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_DRAG_CAN_ACCEPT
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_DRAG_HOVERED
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_FOCUS
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_HOVER
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_NORMAL
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_PRESS
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_SELECT
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.INDEX_NORMAL
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.viewStateBinaryMap
import java.lang.ref.WeakReference
import kotlin.collections.set

class OSViewStateHelper(helper: AtomicLevelHelper,  private val target: WeakReference<OSTarget>): OSBaseHelper(helper) {

    private var helperTypeWeightArrayMap: LinkedHashMap<Int, MutableList<Int>> = LinkedHashMap()

    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        helperTypeWeightArrayMap = HelperTypeWeightArrayMap.loadHelperTypeWeightArrayMap(context)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_VIEW_STATE
    }

    fun drawableStateChanged(drawableState: IntArray) {
        mHelperContext.get()?.getAllHelpers()?.forEach { helper ->
            val helperType = helper.getHelperType()
            val helperTypeWeightArray = helperTypeWeightArrayMap[helperType]
            val exDrawableState = preHandleExt(drawableState, helperTypeWeightArray)
            val stateBinary = getStateBinary(exDrawableState)

            dispatchStateEnter(helperTypeWeightArray, stateBinary, helper)
        }
    }

    private fun dispatchStateEnter(helperTypeWeightArray: MutableList<Int>?,stateBinary: Int, helper: OSBaseHelper ) {
        // 新状态进入
        helperTypeWeightArray?.forEach { weight ->
            val binary = viewStateBinaryMap[weight] ?: return@forEach
            if ((binary and stateBinary) == binary) {
                helper.onStateChange(weight, 1)
                return
            }
        }
        helper.onStateChange(INDEX_NORMAL, 1)
    }

    private fun preHandleExt(drawableState: IntArray, configList: MutableList<Int>?): IntArray {
        var isNeedLongClick = false
        var isNeedDisable = true
        drawableState.forEach { state ->
            when {
                // TODO:  待实现isLongClickable 接口暴露
                false/*view.isLongClickable*/ -> {
                    isNeedLongClick = true
                }

                isNeedDisable && state == R.attr.state_enabled -> {
                    isNeedDisable = false
                }
            }
        }
        return buildState(drawableState, isNeedLongClick, isNeedDisable)
    }

    //增加长按扩展字段
    private fun buildState(
        drawableState: IntArray,
        needLongClick: Boolean,
        needDisable: Boolean
    ): IntArray {

        val additionalStates = when {
            needLongClick && needDisable -> listOf(DISABLE_ATTR_ID, )
            needLongClick -> listOf(LONG_CLICK_STATE_ATTR_ID)
            needDisable -> listOf(DISABLE_ATTR_ID)
            else -> emptyList()
        }
        val realDrawableState = drawableState + additionalStates.toIntArray()
//        Log.d(TAG, "buildState needLongClick: $needLongClick  needDisable :$needDisable")
        return realDrawableState
    }

    private fun getStateBinary(drawableState: IntArray): Int {
        var stateBinary = BINARY_NORMAL // 12位二进制初始值

        drawableState.forEach { state ->
            when (state) {
                R.attr.state_selected -> stateBinary = stateBinary or BINARY_SELECT
                R.attr.state_focused -> stateBinary = stateBinary or BINARY_FOCUS
                DISABLE_ATTR_ID -> stateBinary = stateBinary or BINARY_DISABLE
                R.attr.state_pressed -> stateBinary = stateBinary or BINARY_PRESS
                R.attr.state_activated -> stateBinary = stateBinary or BINARY_ACTIVE
                R.attr.state_accelerated -> stateBinary = stateBinary or BINARY_ACCELERATE
                R.attr.state_hovered -> stateBinary = stateBinary or BINARY_HOVER
                R.attr.state_drag_can_accept -> stateBinary = stateBinary or BINARY_DRAG_CAN_ACCEPT
                R.attr.state_drag_hovered -> stateBinary = stateBinary or BINARY_DRAG_HOVERED
            }
        }
        return stateBinary
    }

    companion object {
        private const val DISABLE_ATTR_ID = R.attr.content
        private const val LONG_CLICK_STATE_ATTR_ID = R.attr.contentAgeHint
    }
}