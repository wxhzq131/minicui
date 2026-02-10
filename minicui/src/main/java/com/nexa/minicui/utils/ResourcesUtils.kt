package com.nexa.minicui.utils

import android.content.Context
import android.content.res.TypedArray
import androidx.core.content.ContextCompat

object ResourcesUtils {

    fun loadColorResIDArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) return map
        val typedArray:TypedArray
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            for (i in 0 until typedArray.length()) {
                map[i]=typedArray.getResourceId(i, 0)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }

        return map
    }

    fun loadSizeResIDArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) return map
        val typedArray:TypedArray
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            for (i in 0 until typedArray.length()) {
                map[i]=typedArray.getResourceId(i, 0)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }

        return map
    }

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