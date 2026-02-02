package com.nexa.minicui.utils

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Color
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.color.OSColorHelper
import com.nexa.minicui.core.viewstate.OSViewStateHelper

object ColorUtils {
    fun loadColorArray(context: Context, resId:Int):IntArray? {
        if (resId <= 0) {  //过滤无效资源Id
            return null
        }
        val typedArray:TypedArray
        var mColors:IntArray? = null
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            mColors = IntArray(typedArray.length())
            for (i in 0 until typedArray.length()) {
                mColors[i] = typedArray.getColor(i, Color.WHITE)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }

        return mColors
    }
    fun loadColorArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) {  //过滤无效资源Id
            return map
        }
        val typedArray:TypedArray
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            for (i in 0 until typedArray.length()) {
                map[i]=typedArray.getColor(i, Color.WHITE)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }

        return map
    }


    /**
     * 从颜色槽位数组中获取颜色resId
     */
    fun loadColorResIDArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) {  //过滤无效资源Id
            return map
        }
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


}