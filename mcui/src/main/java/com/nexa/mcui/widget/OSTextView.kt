package com.nexa.mcui.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatTextView
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSTarget

open class OSTextView : AppCompatTextView, OSTarget  {

    private val mAtomicLevelHelper = AtomicLevelHelper(this)

    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int = 0
    ) : super(context, attrs, defStyle) {
        initAttrs(context, attrs, defStyle)
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        return mAtomicLevelHelper
    }

    private fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        mAtomicLevelHelper.initAttrs(context, attrs, defStyle)
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        mAtomicLevelHelper?.drawableStateChanged(drawableState) ?: post {
            mAtomicLevelHelper?.drawableStateChanged(drawableState)
        }
    }

}