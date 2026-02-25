package com.nexa.mcui.core.shape

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSBaseHelper

class OSShapeHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {
    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {

    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        debugLog("onSizeChanged $w $h $oldw $oldh")
    }

    override fun applyTheme() {
        TODO("Not yet implemented")
    }

    override fun draw(canvas: Canvas) {
        TODO("Not yet implemented")
    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {
        TODO("Not yet implemented")
    }

    override fun getHelperType(): Int {
        TODO("Not yet implemented")
    }

    companion object {
        private const val TAG = "OSShapeHelper"
        private fun debugLog(str: String) {
            Log.d(TAG, str)
        }
    }
}