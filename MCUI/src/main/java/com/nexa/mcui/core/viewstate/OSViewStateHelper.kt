package com.nexa.mcui.core.viewstate

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.core.OSTarget
import java.lang.ref.WeakReference

class OSViewStateHelper(helper: AtomicLevelHelper, private val target: WeakReference<OSTarget>): OSBaseHelper(helper) {
    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        TODO("Not yet implemented")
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
}