package com.nexa.mcui.utils

import android.content.Context
import android.content.res.TypedArray

object LoadResUtils {
    fun loadIntegerArray(context: Context, resId:Int):IntArray? {
        if (resId <= 0) { //过滤无效资源Id
            return null
        }
        val typedArray: TypedArray
        var alphaArray:IntArray? = null
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            alphaArray = IntArray(typedArray.length())
            for (i in 0 until typedArray.length()) {
                alphaArray[i] = typedArray.getInteger(i, -1)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }
        return alphaArray
    }
}