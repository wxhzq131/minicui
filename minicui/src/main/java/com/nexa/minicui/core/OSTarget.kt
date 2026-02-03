package com.nexa.minicui.core

/**
 * 目标接口，所有使用 Helper 系统的 View 都需要实现此接口
 */
interface OSTarget {
    fun getTargetAtomicLevelHelper(): AtomicLevelHelper?
}
