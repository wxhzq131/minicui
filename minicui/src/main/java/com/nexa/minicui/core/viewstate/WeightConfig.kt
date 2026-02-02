package com.nexa.minicui.core.viewstate


import android.content.Context
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper.Companion.HELPER_TYPE_TEXT
import com.nexa.minicui.core.AtomicLevelHelper.Companion.HELPER_TYPE_VIEW_STATE
import com.nexa.minicui.utils.ResourceUtils

object WeightConfig {
    /**
     * @description:
     * {
     *      HELPER_TYPE_VIEW_STATE: view_state_default_weight_array的资源ID
     *      ...
     *      HELPER_TYPE_COLOR: color_default_weight_array的资源ID
     * }
     * @author nexa1
     * @date 2026/1/30
    */
    private val HelperWeightMap = mapOf<Int, Int>(
        HELPER_TYPE_VIEW_STATE to R.array.view_state_default_weight_array,
        HELPER_TYPE_TEXT to R.array.text_default_weight_array
    )
    /**
     * @description:
     * {
     *      HELPER_TYPE_VIEW_STATE: [13,12,11,...,0]
     *      ...
     *      HELPER_TYPE_COLOR: [13,12,11...0]
     *
     * }
     * @author nexa1
     * @date 2026/1/30
    */
    private val helperWeightConfig = LinkedHashMap<Int, MutableList<Int>>()

    fun loadHelperWeightConfig(context: Context): LinkedHashMap<Int, MutableList<Int>> {
        if(helperWeightConfig.isEmpty()) {
            for ((key, resId) in HelperWeightMap) {
                ResourceUtils.loadIntArray(context, resId)?.let { intArray ->
                    helperWeightConfig[key] = intArray.toMutableList()
                }
            }
        }
        return helperWeightConfig
    }
}
