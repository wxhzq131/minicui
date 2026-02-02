package com.nexa.minicui.app

import android.os.Bundle
import android.view.View
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nexa.minicui.app.databinding.ActivityMainBinding
import com.nexa.minicui.app.views.OSTextViewActivity


class MainActivity : AppCompatActivity(), View.OnClickListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //
//        viewBinding.gotoOstextviewactivity.setOnClickListener(this)
        viewBinding.gotoOstextviewactivity.setOnClickListener{
            startActivity(Intent(this, SimpleColorClickActivity::class.java))
        }
    }

    override fun onClick(v: View?) {
//        when(v?.id) {
//            R.id.goto_ostextviewactivity -> {
//                startActivity(Intent(this, OSTextViewActivity::class.java))
//            }
//        }
    }



}