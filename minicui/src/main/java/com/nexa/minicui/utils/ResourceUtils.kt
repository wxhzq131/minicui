package com.nexa.minicui.utils

import android.content.Context
import android.content.res.TypedArray

object ResourceUtils {
    fun loadIntArray(context: Context, resId: Int): IntArray? {
        if(resId <= 0) return null
        val typedArray: TypedArray
        var intArray: IntArray? = null
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            intArray = IntArray(typedArray.length())
            for (i in 0 until typedArray.length()) {
                intArray[i] = typedArray.getInt(i, -1)
            }
            typedArray.recycle()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return intArray

    }

    fun loadIntegerArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) { //过滤无效资源Id
            return map
        }
        val typedArray: TypedArray
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            for (i in 0 until typedArray.length()) {
                map[i]=typedArray.getInteger(i, -1)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }
        return map
    }
}