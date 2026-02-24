package com.nexa.mcui.core.color

import com.nexa.mcui.R

object ColorsAlphasConfig {
    private val textColorArrayResList = mutableListOf<Int>(
        R.array.core_scheme_text_color_normal,
        R.array.core_scheme_text_color_brand
    )
    private val textAlphaArrayResList = mutableListOf<Int>(
        R.array.core_scheme_text_alpha_normal,
        R.array.core_scheme_text_alpha_brand
    )

    fun getTextColorArrayResList(): MutableList<Int> {
        return textColorArrayResList
    }

    fun getTextAlphaArrayResList(): MutableList<Int> {
        return textAlphaArrayResList
    }
}