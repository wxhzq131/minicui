package com.nexa.mcui.core.color

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.core.OSTarget
import java.lang.ref.WeakReference

class OSColorHelper(helper: AtomicLevelHelper, private val target: WeakReference<OSTarget>) : OSBaseHelper(helper) {

    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {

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
        return HELPER_TYPE_COLOR
    }

}