package com.nexa.mcui.widget

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.widget.LinearLayout
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSTarget

class OSLinearLayout: LinearLayout, OSTarget {

    private val atomicLevelHelper = AtomicLevelHelper(this)

    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int = 0
    ) : super(context, attrs, defStyle) {
        initAttrs(context, attrs, defStyle)
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        debugLog("onSizeChanged")
        atomicLevelHelper.onSizeChanged(w, h, oldw, oldh)

    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper {
        return atomicLevelHelper
    }

    private fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        atomicLevelHelper.initAttrs(context, attrs, defStyle)
    }

    companion object {
        private const val TAG = "OSLinearLayout"
        private fun debugLog(str: String) {
            Log.d(TAG, str)
        }
    }
}