package com.nexa.mcui.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSTarget

class OSButton : AppCompatButton, OSTarget {

    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int = 0
    ) : super(context, attrs, defStyle) {
        initAttrs(context, attrs, defStyle)
    }

    private val mAtomicLevelHelper = AtomicLevelHelper(this)

    private fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        mAtomicLevelHelper.initAttrs(context, attrs, defStyle)
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        return this.mAtomicLevelHelper
    }

}