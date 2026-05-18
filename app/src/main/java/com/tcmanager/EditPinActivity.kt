package com.tcmanager

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

class EditPinActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_pin)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Modifier mon code PIN"

    }



    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)
    }

    override fun onBackPressed() {
        finish()
    }
}