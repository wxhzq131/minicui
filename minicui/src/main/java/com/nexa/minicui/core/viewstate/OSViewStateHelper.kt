package com.nexa.minicui.core.viewstate

import android.content.Context
import android.util.AttributeSet
//noinspection SuspiciousImport
import android.R
import android.util.Log
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.AtomicLevelHelper.Companion.HELPER_TYPE_VIEW_STATE
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.core.OSTarget
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_ACCELERATE
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_ACTIVE
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_DRAG_CAN_ACCEPT
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_DRAG_HOVERED
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_FOCUS
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_HOVER
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_NORMAL
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_PRESS
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.BINARY_SELECT
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap.INDEX_NORMAL
import java.lang.ref.WeakReference

class OSViewStateHelper(atomicLevelHelper: AtomicLevelHelper, target: WeakReference<OSTarget>): OSBaseHelper(atomicLevelHelper) {

    var viewContext: Context? = null

    override fun initAttr(context: Context, attr: AttributeSet?, defStyle: Int) {
        viewContext = context
    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_VIEW_STATE
    }

    override fun drawableStateChanged(drawableState: IntArray) {
        Log.d(TAG, drawableState.size.toString())
        atomicHelperContext.get()?.getAllHelpers()?.forEach { helper ->
            val helpType = helper.getHelperType()
            val helperWeightConfig = WeightConfig.loadHelperWeightConfig(viewContext as Context)
            val stateBinary = getBinary(drawableState)

            dispatchNewStateEnter(helperWeightConfig[helpType] as MutableList, stateBinary, helper)
        }
    }

    override fun onStateChange(weight: Int, inOrOutState: Int) {
        return
    }

    private fun dispatchNewStateEnter(
        weightArray: MutableList<Int>,
        stateBinary: Int,
        helper: OSBaseHelper) {
        weightArray.forEach { weight ->
            val binary = ViewStateBinaryMap.get().let {
                it[weight]
            } ?: return@forEach
            if ((binary and stateBinary) == binary) {
                helper.onStateChange(weight, 1)
            }
        }
    }

    private fun getBinary(drawableState: IntArray): Int {
        var stateBinary = BINARY_NORMAL
        drawableState.forEach { state ->
            when (state) {
                R.attr.state_selected -> stateBinary = stateBinary or BINARY_SELECT
                R.attr.state_focused -> stateBinary = stateBinary or BINARY_FOCUS
//                DISABLE_ATTR_ID -> stateBinary = stateBinary or BINARY_DISABLE
                R.attr.state_pressed -> stateBinary = stateBinary or BINARY_PRESS
                R.attr.state_activated -> stateBinary = stateBinary or BINARY_ACTIVE
                R.attr.state_accelerated -> stateBinary = stateBinary or BINARY_ACCELERATE
                R.attr.state_hovered -> stateBinary = stateBinary or BINARY_HOVER
                R.attr.state_drag_can_accept -> stateBinary = stateBinary or BINARY_DRAG_CAN_ACCEPT
                R.attr.state_drag_hovered -> stateBinary = stateBinary or BINARY_DRAG_HOVERED
//                LONG_CLICK_STATE_ATTR_ID -> stateBinary = stateBinary or BINARY_LONG_CLICK
//                R.attr.state_checked -> stateBinary = stateBinary or BINARY_CHECKED
            }

        }

        return stateBinary
    }

    companion object {
        private const val TAG = "OSViewStateHelper"

    }

    fun getViewStateIndex(viewStateType: Int): Int {
        return ViewStateBinaryMap.get()[viewStateType] ?: INDEX_NORMAL
    }
}
