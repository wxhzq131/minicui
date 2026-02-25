package com.nexa.demoapp.playground.customweightdemo

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.R
import com.nexa.demoapp.app.databinding.ActivityCustomWeightDemoBinding
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.viewstate.OSViewStateHelper

class CustomWeightDemoActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityCustomWeightDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mAtomicLevelHelper = binding.btDefault.getTargetAtomicLevelHelper();
        val viewStateHelper = mAtomicLevelHelper!!.getHelper<OSViewStateHelper>(AtomicLevelHelper.Companion.HELPER_TYPE_VIEW_STATE)
        Log.d("CustomWeightDemoActivity","默认anim权重"+ OSViewStateHelper.Companion.HELPER_WEIGHT_LIST_MAP[AtomicLevelHelper.Companion.HELPER_TYPE_ANIMATION].toString())
        viewStateHelper!!.updateHelperWeightListMap(this,
            AtomicLevelHelper.Companion.HELPER_TYPE_ANIMATION, R.array.state_animation_weight_array_1)
        Log.d("CustomWeightDemoActivity","覆盖后anim权重"+ OSViewStateHelper.Companion.HELPER_WEIGHT_LIST_MAP[AtomicLevelHelper.Companion.HELPER_TYPE_ANIMATION].toString())
    }
}