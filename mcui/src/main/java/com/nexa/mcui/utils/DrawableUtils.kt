package com.nexa.mcui.utils

import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.util.Log
import android.view.View

internal object DrawableUtils {

    private const val TAG = "OSDrawableUtils"

    fun updateViewBackground(target: View, newDrawable: Drawable, lastDrawable: Drawable? = null) {
        Log.d(TAG, "updateViewBackground target: $target")
        updateViewFilling(target.background, newDrawable, lastDrawable) {
            target.background = it
        }
    }

    fun updateViewForeground(target: View, newDrawable: Drawable, lastDrawable: Drawable? = null) {
        Log.d(TAG, "updateViewForeground target: $target")
        updateViewFilling(target.foreground, newDrawable, lastDrawable) {
            target.foreground = it
        }
    }

    private inline fun updateViewFilling(
        target: Drawable?,
        newDrawable: Drawable,
        lastDrawable: Drawable? = null,
        fn: (Drawable) -> Unit
    ) {
        Log.d(TAG, "updateViewFilling start ->  target: $target")
        when(target) {
            null, lastDrawable -> fn(newDrawable)
//            is OsBaseDrawable,
            is LayerDrawable -> {
                updateDrawableLayer(target, newDrawable, lastDrawable)
            }
            else -> {
                fn(LayerDrawable(arrayOf(target, newDrawable)))
            }
        }
        Log.d(TAG, "updateViewFilling end")
    }

    fun updateDrawableLayer(target: Drawable, newDrawable: Drawable, lastDrawable: Drawable? = null) {
        when(target) {
            is LayerDrawable -> {
                target.addOrReplaceDrawable(newDrawable, lastDrawable)
            }
//            is OsBaseDrawable -> {
//                target.addOrReplaceDrawable(newDrawable, lastDrawable)
//            }
            else -> {
                Log.w(TAG, "unexpected target: $target")
            }
        }
    }

    private fun LayerDrawable.addOrReplaceDrawable(newDrawable: Drawable, lastDrawable: Drawable?) {
        for (i in 0 until numberOfLayers) {
            val drawable = getDrawable(i)
            if (drawable == lastDrawable) {
                setDrawable(i, newDrawable)
                return
            }
            if (drawable == newDrawable) {
                return
            }
        }
        addLayer(newDrawable)
    }

}

