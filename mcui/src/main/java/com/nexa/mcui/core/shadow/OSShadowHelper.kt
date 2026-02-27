package com.nexa.mcui.core.shadow

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHADOW
import com.nexa.mcui.core.OSBaseHelper

class OSShadowHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {
    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {

    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        when(val target = getTarget()) {
            is View -> {

            }
        }
    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_SHADOW
    }
}