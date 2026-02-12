package com.nexa.demoapp.playground

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.R
import com.nexa.demoapp.app.databinding.ActivityCustomWeightDemoBinding
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_ANIMATION
import com.nexa.mcui.core.AtomicLevelHelper.Companion.HELPER_TYPE_VIEW_STATE
import com.nexa.mcui.core.viewstate.OSViewStateHelper
import com.nexa.mcui.core.viewstate.OSViewStateHelper.Companion.HELPER_WEIGHT_LIST_MAP

class CustomWeightDemoActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityCustomWeightDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mAtomicLevelHelper = binding.btDefault.getTargetAtomicLevelHelper();
        val viewStateHelper = mAtomicLevelHelper!!.getHelper<OSViewStateHelper>(HELPER_TYPE_VIEW_STATE)
        Log.d("CustomWeightDemoActivity","默认anim权重"+HELPER_WEIGHT_LIST_MAP[HELPER_TYPE_ANIMATION].toString())
        viewStateHelper!!.updateHelperWeightListMap(this, HELPER_TYPE_ANIMATION, R.array.state_animation_weight_array_1)
        Log.d("CustomWeightDemoActivity","覆盖后anim权重"+HELPER_WEIGHT_LIST_MAP[HELPER_TYPE_ANIMATION].toString())
    }
}