package com.nexa.mcui.core.viewstate

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.nexa.mcui.R
import android.R as AR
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
     * @description: 状态缓存, key是helper类型，value是权重list的其中一个
     * {
     *      HELPER_TYPE_VIEW_STATE：[13,12,11,...,0]的其中一个元素
     *      HELPER_TYPE_COLOR：[13,12,11,...,0]的其中一个元素
     *      ...
     * }
     * @author nexa1
     * @date 2026/2/12
    */
    private var helperPreViewStateMap = LinkedHashMap<Int, Int>()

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

    override fun getHelperType(): Int {
        return HELPER_TYPE_VIEW_STATE
    }

    fun drawableStateChanged(drawableState: IntArray) {
        mHelperContext.get()?.getHelperList()?.forEach { helper ->
            val helperType = helper.getHelperType()
            val weightList = HELPER_WEIGHT_LIST_MAP[helperType]
            val extendDrawableState = preHandleExt(drawableState)
            val stateBinary = getStateBinary(extendDrawableState)
            val helperPreviewState = helperPreViewStateMap[helperType]

            notifyStateExit(helperPreviewState, stateBinary, helper)

            dispatchStateEnter(weightList, stateBinary, helper)
        }
    }

    private fun notifyStateExit(helperPreviewState: Int?, stateBinary: Int, helper: OSBaseHelper) {
        helperPreviewState?.let {
            val preStateBinary = VIEW_STATE_BINARY_MAP[it]
            if (preStateBinary != null && (preStateBinary and stateBinary) != preStateBinary) {
                helper.onStateChange(it, 0)
            }
        }
    }

    /**
     * @description:
     * 权重列表示例
     *
     *   // [R.array.state_default_weight_array]
     *   [13, 12, 11, 10, 4, 0]
     *
     *   每个数字对应一个状态索引：
     *   13 → INDEX_VIEW_STATE_SELECT_DISABLE (选中+禁用)
     *   12 → INDEX_VIEW_STATE_PRESS_ACTIVE  (按压+激活)
     *   11 → INDEX_VIEW_STATE_PRESS_SELECT  (按压+选中)
     *   10 → INDEX_VIEW_STATE_LONG_CLICK    (长按)
     *   4  → INDEX_VIEW_STATE_PRESS        (按压)
     *   0  → INDEX_VIEW_STATE_NORMAL       (正常)
     *
     *   二进制映射 ([VIEW_STATE_BINARY_MAP])
     *
     *   13 → 0b010100000000 (SELECT + DISABLE)
     *   12 → 0b000011000000 (PRESS + ACTIVE)
     *   11 → 0b010010000000 (PRESS + SELECT)
     *   4  → 0b000010000000 (PRESS)
     *   0  → 0b000000000000 (NORMAL)
     * @param weightList 某一个helper类型对应的权重列表
     * @param stateBinary 当前状态二进制
     * @param helper
     */
    private fun dispatchStateEnter(weightList: MutableList<Int>?, stateBinary: Int, helper: OSBaseHelper) {
        // 遍历权重列表，找到第一个匹配的状态
        weightList?.forEach { weight ->
            val binary = VIEW_STATE_BINARY_MAP[weight]?: return@forEach
            if ((binary and stateBinary) == binary) {
                helper.onStateChange(weight, 1)
                return
            }
        }
        // 如果权重列表中的所有状态都不匹配，默认进入 NORMAL 状态
        helper.onStateChange(INDEX_VIEW_STATE_NORMAL, 1)
    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {
        Log.d(TAG, "$state  $inOrOutStatus")
    }

    /**
     * @description: 循环drawableState，产出最终的二进制
     * 例如：drawableState：[16842909, 16842910, 16842919, 16843547, 16843597]
     * 最终：对应上[x,x,R.attr.state_pressed,x,x]
     * @param drawableState
     * @return combineBinary
     * @author
     * @date 2026/2/13
     */
    private fun getStateBinary(drawableState: IntArray): Int {
        var combineBinary = BINARY_NORMAL
//        val stateResIds = StringBuilder().apply {
//            append("state_selected=${AR.attr.state_selected}, ")
//            append("state_focused=${AR.attr.state_focused}, ")
//            append("state_disabled=$DISABLE_ATTR_ID, ")
//            append("state_pressed=${AR.attr.state_pressed}, ")
//            append("state_activated=${AR.attr.state_activated}, ")
//            append("state_accelerated=${AR.attr.state_accelerated}, ")
//            append("state_hovered=${AR.attr.state_hovered}, ")
//            append("state_drag_can_accept=${AR.attr.state_drag_can_accept}, ")
//            append("state_drag_hovered=${AR.attr.state_drag_hovered}, ")
//            append("state_long_click=$LONG_CLICK_STATE_ATTR_ID, ")
//            append("state_checked=${AR.attr.state_checked}")
//        }
//        Log.d(TAG, "All state resource IDs: [$stateResIds]")
        drawableState.forEach { state ->
            when(state) {
                AR.attr.state_selected -> combineBinary = combineBinary or BINARY_SELECT
                AR.attr.state_focused -> combineBinary = combineBinary or BINARY_FOCUS
                DISABLE_ATTR_ID -> combineBinary = combineBinary or BINARY_DISABLE
                AR.attr.state_pressed -> combineBinary = combineBinary or BINARY_PRESS
                AR.attr.state_activated -> combineBinary = combineBinary or BINARY_ACTIVE
                AR.attr.state_accelerated -> combineBinary = combineBinary or BINARY_ACCELERATE
                AR.attr.state_hovered -> combineBinary = combineBinary or BINARY_HOVER
                AR.attr.state_drag_can_accept -> combineBinary = combineBinary or BINARY_DRAG_CAN_ACCEPT
                AR.attr.state_drag_hovered -> combineBinary = combineBinary or BINARY_DRAG_HOVERED
                LONG_CLICK_STATE_ATTR_ID -> combineBinary = combineBinary or BINARY_LONG_CLICK
                AR.attr.state_checked -> combineBinary = combineBinary or BINARY_CHECKED
            }
        }
        return combineBinary
    }
    
    /** 
     * @description: View原生disabled状态，如果没有enabled状态，就代表当前是disabled
     * @param: drawableState
     * @return: 
     * @author 
     * @date: 2026/2/13
     */ 
    private fun preHandleExt(drawableState: IntArray): IntArray {
        var isNeedDisable = true
        drawableState.forEach { state ->
            when {
                // TODO:  待实现isLongClickable 接口暴露
                // !isNeedLongClick && state == android.R.attr.state_pressed && configList?.contains(
                //     INDEX_LONG_CLICK
                // ) == true && false/*view.isLongClickable*/ -> {
                //     isNeedLongClick = true
                // }

                isNeedDisable && state == android.R.attr.state_enabled -> {
                    isNeedDisable = false
                }
            }
        }
        return buildState(drawableState, isNeedDisable)
    }

    private fun buildState(drawableState: IntArray, needDisable: Boolean): IntArray {

        val additionalStates = when {
//            needLongClick && needDisable -> listOf(
//                DISABLE_ATTR_ID,
//                LONG_CLICK_STATE_ATTR_ID
//            )
//            needLongClick -> listOf(LONG_CLICK_STATE_ATTR_ID)
            needDisable -> listOf<Int>(DISABLE_ATTR_ID)
            else -> emptyList()
        }
        val extendDrawableState = drawableState + additionalStates.toIntArray()
        return extendDrawableState
    }


    /**
     * @description:
     *  策略模式 + 责任链模式：
     *  blendMode 决定处理策略
     *       ↓
     *  unit (外部逻辑) ←→ handleDisableClick (内部逻辑)
     *       ↓
     *  根据模式决定谁先谁后，或者只用其一
     *       ↓
     *  这个设计非常适合需要禁用状态交互的自定义 View 组件库！
     * @param unit 外部逻辑
     * @return:
     * @author
     * @date: 2026/2/13
     */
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



    /**
     * @description: 自定义权重更新到 [HELPER_WEIGHT_LIST_MAP]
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

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    fun getViewStateIndex(viewStateType: Int): Int {
        return helperPreViewStateMap[viewStateType] ?: INDEX_VIEW_STATE_NORMAL
    }

    companion object {
        private const val TAG = "OSViewStateHelper"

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