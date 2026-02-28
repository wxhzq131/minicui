package com.nexa.mcui.core.color

import com.nexa.mcui.R

object ColorsAlphasConfig {
    private val colorArrayResList = mutableListOf<Int>(
        R.array.core_scheme_text_color_normal,
        R.array.core_scheme_text_color_brand,
        R.array.core_scheme_shadow_color_default
    )
    private val alphaArrayResList = mutableListOf<Int>(
        R.array.core_scheme_text_alpha_normal,
        R.array.core_scheme_text_alpha_brand,
        R.array.core_scheme_shadow_alpha_6,
        R.array.core_scheme_shadow_alpha_12,
    )

    fun getColorArrayResList(): MutableList<Int> {
        return colorArrayResList
    }

    fun getAlphaArrayResList(): MutableList<Int> {
        return alphaArrayResList
    }
}