package com.nexa.minicui.core.text

import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.OSBaseHelper


class OSTextViewHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {

    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {

    }

    fun onStageChange() {
        setTextColorWithState()
    }

    fun setTextColorWithState() {
        getTarget()?.let { target ->
            when(target) {
                is TextView -> {
                    target.setTextColor(target.context.getColor(R.color.color_normal))
                }
            }
        }
    }


}