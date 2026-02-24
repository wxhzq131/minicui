package com.nexa.mcui.core.text

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.widget.TextView
import com.nexa.mcui.R
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_TEXT
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.core.color.OSColorHelper
import com.nexa.mcui.core.color.OSColorHelper.Companion.INVALID_COLOR
import com.nexa.mcui.core.color.OSColorHelper.Companion.INVALID_SCHEME_ID
import com.nexa.mcui.core.viewstate.OSViewStateHelper
import com.nexa.mcui.utils.LoadResUtils

class OSTextHelper(helper: AtomicLevelHelper): OSBaseHelper(helper) {


    private var textSizeArray: FloatArray? = null
    private var textColorSchemeResID:Int? = INVALID_SCHEME_ID
    private var textAlphaSchemeResID:Int? = INVALID_SCHEME_ID

    companion object {
        private const val TAG = "OSTextHelper"
        private val OS_STYLE_TEXT_VIEW_DEFAULT_RES_ID = R.style.os_style_text_view_default
    }


    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        val viewStateIndex = getTextViewStateIndex()
        val oSAttrsText = context.obtainStyledAttributes(
            attrs,
            R.styleable.OSAttrsText,
            0,
            if(defStyle <= 0) OS_STYLE_TEXT_VIEW_DEFAULT_RES_ID else defStyle)

        var coreAttrsText: TypedArray?
        try {
            // 字体大小
            val textSizeId = oSAttrsText.getResourceId(R.styleable.OSAttrsText_os_style_text_size, 0)
            if (textSizeId > 0) {
                coreAttrsText = context.obtainStyledAttributes(textSizeId, R.styleable.CoreAttrsText)
                coreAttrsText.getResourceId(R.styleable.CoreAttrsText_core_text_size, INVALID_SCHEME_ID).takeIf {
                    it != INVALID_SCHEME_ID
                }?.also {
                    loadSchemeTextSize(it)
                    setTextSizeWithState(viewStateIndex)
                }
                coreAttrsText.recycle()
            }

            //字体颜色
            val colorResId = oSAttrsText.getResourceId(R.styleable.OSAttrsText_os_style_text_color, 0)
            if (colorResId > 0) {
                coreAttrsText = context.obtainStyledAttributes(colorResId, R.styleable.CoreAttrsText)
                textColorSchemeResID = coreAttrsText.getResourceId(R.styleable.OSAttrsText_os_style_text_color, INVALID_SCHEME_ID)
                textAlphaSchemeResID = coreAttrsText.getResourceId(R.styleable.OSAttrsText_os_style_text_alpha, INVALID_SCHEME_ID)
                setTextColorWithState(viewStateIndex)
            }
        } finally {
            oSAttrsText.recycle()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {
        val statusStr = if (inOrOutStatus == 0) "EXIT" else "ENTER"
        Log.d(TAG, "========== onStateChange START ==========")
        Log.d(TAG, "state=$state, status=$statusStr")

        // inOrOutStatus: 0 = 退出状态, 1 = 进入状态
        if (inOrOutStatus == 0) {
            Log.d(TAG, "【EXIT】退出状态 $state")
            Log.d(TAG, "========== onStateChange END (EXIT) ==========")
            return
        }

        // 进入状态时直接更新属性
        setTextSizeWithState(state)
        setTextColorWithState(state)

        Log.d(TAG, "========== onStateChange END (SUCCESS) ==========")
    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_TEXT
    }

    private fun getTextViewStateIndex():Int{
        return mHelperContext.get()?.getHelper<OSViewStateHelper>(AtomicLevelHelper.HELPER_TYPE_VIEW_STATE)?.getViewStateIndex(HELPER_TYPE_TEXT)?: OSViewStateHelper.INDEX_VIEW_STATE_NORMAL
    }

    private fun loadSchemeTextSize(schemeTextSizeId: Int) {
        getTarget().let { target ->
            when (target) {
                is View -> {
                    textSizeArray = LoadResUtils.loadSizeArray(target.context, schemeTextSizeId)
                }
                // TODO is OsBaseDrawable -> {}
            }
        }
    }

    private fun setTextSizeWithState(viewStateIndex: Int, textSize: Float? = null) {
        textSizeArray?.let {dimens ->
            val finalTextSize = textSize ?: dimens.getOrElse(viewStateIndex) { dimens[0] }
            getTarget().let { target ->
                when (target) {
                    is TextView -> {
                        // 只有当值真正改变时才设置
                        if (target.textSize != finalTextSize) {
                            target.textSize = finalTextSize
                        }
                    }
                    // TODO is OsBaseDrawable -> target.getTextPaint()?.textSize=textSize
                    else -> {}
                }
            }
        }
    }
    private fun setTextColorWithState(viewStateIndex: Int, color: Int? = null) {
        if (textColorSchemeResID == INVALID_SCHEME_ID) return
        val finalColor = color ?: mHelperContext.get()?.getHelper<OSColorHelper>(HELPER_TYPE_COLOR)?.getColor(
            textColorSchemeResID,
            textAlphaSchemeResID,
            viewStateIndex
        )
        getTarget()?.let { target ->
            when (target) {
                is TextView -> finalColor?.takeIf { it != INVALID_COLOR }?.let {
                    target.setTextColor(it)
                }
            }
        }
    }
}