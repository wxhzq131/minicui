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

    /**
     * @description color和alpha都是同理
     * 传入一个R.array.core_scheme_text_color_normal的资源ID 经过转换
     * {
     *      0: 颜色值ID,
     *      1: 颜色值ID,
     *      2: 颜色值ID,
     *      ...
     * }
     */
    fun loadResIDArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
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

    /**
     * @description color和alpha都是同理
     * 传入一个R.array.core_scheme_text_alpha_normal的资源ID 经过转换
     * {
     *      0: 透明度ID,
     *      1: 透明度ID,
     *      2: 透明度ID,
     *      ...
     * }
     */
    fun loadIntegerArrayToMap(context: Context, resId:Int,map:LinkedHashMap<Int,Int>):LinkedHashMap<Int,Int> {
        if (resId <= 0) { //过滤无效资源Id
            return map
        }
        val typedArray: TypedArray
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            for (i in 0 until typedArray.length()) {
                map[i]=typedArray.getResourceId(i, -1)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }
        return map
    }

    fun loadSizeArray(context: Context, resId:Int):FloatArray? {
        val typedArray: TypedArray
        var mTextDimens:FloatArray? = null
        try {
            typedArray = context.resources.obtainTypedArray(resId)
            mTextDimens = FloatArray(typedArray.length())
            for (i in 0 until typedArray.length()) {
                mTextDimens[i] = typedArray.getDimension(i, 20.0f)
            }
            typedArray.recycle()
        } catch (e:Exception) {
            e.printStackTrace()
        }
        return mTextDimens
    }
}