package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.View

/**
 * 视图状态管理 Helper
 * 负责将 Android 的 drawableState 转换为状态索引 (0-13)
 */
class OSViewStateHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {

    private var mViewState: IntArray = intArrayOf()

    override fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        updateViewState()
    }

    /**
     * 更新当前视图状态
     */
    fun updateViewState() {
        (getTarget() as? View)?.let { view ->
            mViewState = view.drawableState
        }
    }

    /**
     * 根据类型获取状态索引
     * @param helperType Helper 类型
     * @return 状态索引 (0-13)
     */
    fun getViewStateIndex(helperType: Int): Int {
        return when (helperType) {
            HELPER_TYPE_TEXT -> calculateStateIndex()
            else -> 0
        }
    }

    /**
     * 计算状态索引
     * 优先级：disabled > activated > selected > pressed > focused > normal
     */
    private fun calculateStateIndex(): Int {
        return when {
            isDisabled() -> INDEX_DISABLE
            isActivated() -> INDEX_ACTIVE
            isSelected() -> INDEX_SELECTED
            isPressed() -> INDEX_PRESS
            isFocused() -> INDEX_FOCUS
            else -> INDEX_NORMAL
        }
    }

    /**
     * 检查是否处于 disabled 状态
     * 注意：drawableState 中没有 state_disabled，而是缺少 state_enabled
     */
    private fun isDisabled(): Boolean {
        // 方法 1: 直接检查 View 的 enabled 属性
        return (getTarget() as? View)?.isEnabled == false

        // 方法 2: 检查 drawableState 中是否不包含 state_enabled
        // return !mViewState.contains(android.R.attr.state_enabled)
    }

    /**
     * 检查是否处于 activated 状态
     */
    private fun isActivated(): Boolean =
        mViewState.contains(android.R.attr.state_activated)

    /**
     * 检查是否处于 selected 状态
     */
    private fun isSelected(): Boolean =
        mViewState.contains(android.R.attr.state_selected)

    /**
     * 检查是否处于 pressed 状态
     */
    private fun isPressed(): Boolean =
        mViewState.contains(android.R.attr.state_pressed)

    /**
     * 检查是否处于 focused 状态
     */
    private fun isFocused(): Boolean =
        mViewState.contains(android.R.attr.state_focused)

    companion object {
        const val INDEX_NORMAL = 0
        const val INDEX_SELECTED = 1
        const val INDEX_FOCUS = 2
        const val INDEX_DISABLE = 3
        const val INDEX_PRESS = 4
        const val INDEX_ACTIVE = 5
        const val INDEX_ACCELERATED = 6
        const val INDEX_HOVERED = 7
        const val INDEX_DRAG_CAN_ACCEPT = 8
        const val INDEX_DRAG_HOVERED = 9
        const val INDEX_LONG_CLICK = 10
        const val INDEX_SELECT_PRESS = 11
        const val INDEX_ACTIVE_PRESS = 12
        const val INDEX_SELECT_DISABLE = 13

        const val HELPER_TYPE_VIEW_STATE = 0
        const val HELPER_TYPE_TEXT = 2
    }
}
