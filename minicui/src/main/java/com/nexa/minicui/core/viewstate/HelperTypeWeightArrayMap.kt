package com.nexa.minicui.core.viewstate

import android.content.Context
import com.nexa.minicui.R
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_COLOR
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_TEXT
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_VIEW_STATE
import com.nexa.minicui.utils.ResourcesUtils
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator
import kotlin.collections.set


object HelperTypeWeightArrayMap {
    private val helperTypeWeightArrayMap = LinkedHashMap<Int, MutableList<Int>>() //[key：viewStateType  value ：权重集合]
    private val helperTypeWeightResIdMap = mapOf(
        HELPER_TYPE_VIEW_STATE to R.array.core_scheme_helper_default,
        HELPER_TYPE_COLOR to R.array.core_scheme_helper_default,
        HELPER_TYPE_TEXT to R.array.core_scheme_helper_default,
    )
    /**
     * @description:
     * helperTypeWeightResIdMap: {
     *      HELPER_TYPE_VIEW_STATE : R.array.core_scheme_helper_default的资源ID
     *      。。。
     * }
     *
     * 通过loadHelperTypeWeightArrayMap可以返回下面类型的数据
     * helperTypeWeightArrayMap: {
     *      HELPER_TYPE_VIEW_STATE : [13,12,11,...,0]
     *      。。。
     * }
     * @author nexa1
     * @date 2026/2/4
     */
    fun loadHelperTypeWeightArrayMap(context: Context): LinkedHashMap<Int, MutableList<Int>> {
        if (helperTypeWeightArrayMap.isEmpty()) {
            for ((key, value) in helperTypeWeightResIdMap) {
                ResourcesUtils.loadIntegerArray(context, value)?.let { stringArray ->
                    helperTypeWeightArrayMap[key] = stringArray.toMutableList()
                }
            }
        }
        return helperTypeWeightArrayMap
    }
}