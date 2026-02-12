package com.nexa.mcui.core.viewstate

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.nexa.mcui.R
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_ANIMATION
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_BORDER
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_EDGE_EFFECT
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_FILLING
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHADOW
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_SHAPE
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_TEXT
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_VIEW_STATE
import com.nexa.mcui.core.AtomicLevelHelper.Companion.MODE_BLEND_PRIORITY_DISABLE
import com.nexa.mcui.core.AtomicLevelHelper.Companion.MODE_BLEND_PRIORITY_ONESELF
import com.nexa.mcui.core.AtomicLevelHelper.Companion.MODE_ONLY_DISABLE
import com.nexa.mcui.core.AtomicLevelHelper.Companion.MODE_ONLY_ONESELF
import com.nexa.mcui.core.OSBaseHelper
import com.nexa.mcui.core.OSTarget
import com.nexa.mcui.utils.LoadResUtils
import java.lang.ref.WeakReference
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator
import kotlin.collections.set
import kotlin.math.abs

class OSViewStateHelper(helper: AtomicLevelHelper, private val target: WeakReference<OSTarget>) :
    OSBaseHelper(helper) {

    /**
     * @description: 定制权重，通过mCustomizeStateWeightMap，修改HELPER_WEIGHT_LIST_MAP，达到覆盖或者新增的目的
     * {
     *      HELPER_TYPE_VIEW_STATE：[11,10,13,...,0]
     *      ...
     * }
     * @author nexa1
     * @date 2026/2/12
    */
    private var mCustomizeStateWeightMap: LinkedHashMap<Int, MutableList<Int>>? = null

    /**
     * @description: 状态缓存, key是helper类型，value是权重list
     * {
     *      HELPER_TYPE_VIEW_STATE：[13,12,11,...,0]的其中一个元素
     *      HELPER_TYPE_COLOR：[13,12,11,...,0]的其中一个元素
     *      ...
     * }
     * @author nexa1
     * @date 2026/2/12
    */
    private var mHelperPreViewState = LinkedHashMap<Int, Int>()

    private var downX = 0f
    private var downY = 0f
    private var isMoved = false

    override fun initAttr(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int
    ) {
        loadWeightConfig(context)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    fun onTouchEvent(
        event: MotionEvent,
        unit: (() -> Boolean)? = null,
        @AtomicLevelHelper.Mode blendMode: String?
    ): Boolean {
        return when (blendMode) {
            MODE_BLEND_PRIORITY_ONESELF -> {
                if (unit?.invoke() == true) true
                else handleDisableClick(event)
            }

            MODE_BLEND_PRIORITY_DISABLE -> {
                if (handleDisableClick(event)) true
                else unit?.invoke() ?: false
            }

            MODE_ONLY_ONESELF -> {
                unit?.invoke() ?: false
            }

            MODE_ONLY_DISABLE -> {
                handleDisableClick(event)
            }

            else -> false
        }
    }

    private fun handleDisableClick(event: MotionEvent): Boolean {
        val targetView = target.get()
        if (targetView !is View) return false

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                isMoved = false
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = abs(event.x - downX)
                val dy = abs(event.y - downY)
                if (dx > ViewConfiguration.get(targetView.context).scaledTouchSlop
                    || dy > ViewConfiguration.get(targetView.context).scaledTouchSlop
                ) {
                    isMoved = true
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (!targetView.isEnabled && targetView.isContextClickable && !isMoved) {
                    targetView.performClick()
                    return true
                }
            }
        }
        return false
    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_VIEW_STATE
    }

    /**
     * @description: 自定义权重更新到 [HELPER_WEIGHT_LIST_MAP],ctrl + 左键可以跳转至对应位置查看数据结构
     * @param helperType helper类型
     * @param weightArrayResID 权重数组的resID
     * @author nexa
     * @date 2026/2/12
     */
    fun updateHelperWeightListMap(context: Context, helperType: Int, weightArrayResID: Int) {
        if (!HELPER_WEIGHT_LIST_MAP.isEmpty()) {
            LoadResUtils.loadIntegerArray(context, weightArrayResID)?.let { stringArray ->
                HELPER_WEIGHT_LIST_MAP[helperType] = stringArray.toMutableList()
            }
        }

    }

    companion object {
        private const val TAG = "ViewStateHelper"

        // values/custom_view_states.xml中定义两个扩展状态,分别是DISABLED和LONG_CLICK
        private val DISABLE_ATTR_ID = R.attr.state_disabled
        private val LONG_CLICK_STATE_ATTR_ID = R.attr.state_long_click

        private const val BINARY_NORMAL = 0b000000000000
        private const val BINARY_SELECT = 0b010000000000
        private const val BINARY_FOCUS = 0b001000000000
        private const val BINARY_DISABLE = 0b000100000000
        private const val BINARY_PRESS = 0b000010000000
        private const val BINARY_ACTIVE = 0b000001000000
        private const val BINARY_ACCELERATE = 0b000000100000
        private const val BINARY_HOVER = 0b000000010000
        private const val BINARY_DRAG_CAN_ACCEPT = 0b000000001000
        private const val BINARY_DRAG_HOVERED = 0b000000000100
        private const val BINARY_LONG_CLICK = 0b000000000010
        private const val BINARY_CHECKED = 0b000000000001 // 2025-2-17新增checked状态
        private const val BINARY_PRESS_SELECT = 0b010010000000
        private const val BINARY_PRESS_ACTIVE = 0b000011000000
        private const val BINARY_SELECT_DISABLE = 0b010100000000
        private const val BINARY_CHECKED_DISABLE = 0b000100000001 // 2025-2-18新增checked&disable状态
        const val INDEX_VIEW_STATE_NORMAL = 0
        const val INDEX_VIEW_STATE_SELECT = 1
        const val INDEX_VIEW_STATE_FOCUS = 2
        const val INDEX_VIEW_STATE_DISABLE = 3
        const val INDEX_VIEW_STATE_PRESS = 4
        const val INDEX_VIEW_STATE_ACTIVE = 5
        const val INDEX_VIEW_STATE_ACCELERATE = 6
        const val INDEX_VIEW_STATE_HOVER = 7
        const val INDEX_VIEW_STATE_DRAG_CAN_ACCEPT = 8
        const val INDEX_VIEW_STATE_DRAG_HOVERED = 9
        const val INDEX_VIEW_STATE_LONG_CLICK = 10
        const val INDEX_VIEW_STATE_PRESS_SELECT = 11
        const val INDEX_VIEW_STATE_PRESS_ACTIVE = 12
        const val INDEX_VIEW_STATE_SELECT_DISABLE = 13
        const val INDEX_VIEW_STATE_CHECKED = 14 // 2025-2-17新增checked状态
        const val INDEX_VIEW_STATE_CHECKED_DISABLE = 15 // 2025-2-18新增checked&disable状态

        /**
         * @description: 对外提供索引映射到实际的二进制
         * @author nexa1
         * @date 2026/2/12
         */
        val VIEW_STATE_BINARY_MAP = mapOf(
            INDEX_VIEW_STATE_NORMAL to BINARY_NORMAL,
            INDEX_VIEW_STATE_SELECT to BINARY_SELECT,
            INDEX_VIEW_STATE_FOCUS to BINARY_FOCUS,
            INDEX_VIEW_STATE_DISABLE to BINARY_DISABLE,
            INDEX_VIEW_STATE_PRESS to BINARY_PRESS,
            INDEX_VIEW_STATE_ACTIVE to BINARY_ACTIVE,
            INDEX_VIEW_STATE_ACCELERATE to BINARY_ACCELERATE,
            INDEX_VIEW_STATE_HOVER to BINARY_HOVER,
            INDEX_VIEW_STATE_DRAG_CAN_ACCEPT to BINARY_DRAG_CAN_ACCEPT,
            INDEX_VIEW_STATE_DRAG_HOVERED to BINARY_DRAG_HOVERED,
            INDEX_VIEW_STATE_LONG_CLICK to BINARY_LONG_CLICK,
            INDEX_VIEW_STATE_PRESS_SELECT to BINARY_PRESS_SELECT,
            INDEX_VIEW_STATE_PRESS_ACTIVE to BINARY_PRESS_ACTIVE,
            INDEX_VIEW_STATE_SELECT_DISABLE to BINARY_SELECT_DISABLE,
            INDEX_VIEW_STATE_CHECKED to BINARY_CHECKED,
            INDEX_VIEW_STATE_CHECKED_DISABLE to BINARY_CHECKED_DISABLE,
        )

        /**
         * @description:
         * {
         *      HELPER_TYPE_VIEW_STATE(1): R.array.state_default_weight_array的资源ID,
         *      HELPER_TYPE_COLOR(2): R.array.state_default_weight_array的资源ID,
         *      ...
         * }
         * @author nexa1
         * @date 2026/2/12
         */
        val HELPER_WEIGHT_RES_ID_MAP = mapOf<Int, Int>(
            HELPER_TYPE_VIEW_STATE to R.array.state_default_weight_array,
            HELPER_TYPE_COLOR to R.array.state_default_weight_array,
            HELPER_TYPE_SHAPE to R.array.state_default_weight_array,
            HELPER_TYPE_BORDER to R.array.state_default_weight_array,
            HELPER_TYPE_FILLING to R.array.state_default_weight_array,
            HELPER_TYPE_SHADOW to R.array.state_default_weight_array,
            HELPER_TYPE_ANIMATION to R.array.state_animation_weight_array,
            HELPER_TYPE_TEXT to R.array.state_default_weight_array,
            HELPER_TYPE_EDGE_EFFECT to R.array.state_default_weight_array,
        )

        /**
         * @description: loadWeightConfig，将HELPER_WEIGHT_RES_ID_MAP转换成如下形式
         * {
         *      HELPER_TYPE_VIEW_STATE(1): [13,12,11,...,0]
         *      HELPER_TYPE_COLOR(2): [13,12,11,...,0]
         *      ...
         * }
         * @author nexa1
         * @date 2026/2/12
         */
        val HELPER_WEIGHT_LIST_MAP = LinkedHashMap<Int, MutableList<Int>>()

        fun loadWeightConfig(context: Context): LinkedHashMap<Int, MutableList<Int>> { //只会只初始化一次
            if (HELPER_WEIGHT_LIST_MAP.isEmpty()) {
                for ((helperType, weightArrayResID) in HELPER_WEIGHT_RES_ID_MAP) {
                    LoadResUtils.loadIntegerArray(context, weightArrayResID)?.let { stringArray ->
                        HELPER_WEIGHT_LIST_MAP[helperType] = stringArray.toMutableList()
                    }
                }
            }
            return HELPER_WEIGHT_LIST_MAP
        }
    }
}