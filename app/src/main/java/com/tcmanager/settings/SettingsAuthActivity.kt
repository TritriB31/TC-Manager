package com.tcmanager.settings

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.tcmanager.EditPinActivity
import com.tcmanager.R

class SettingsAuthActivity : AppCompatActivity() {
    private lateinit var btnChangePin: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_auth)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Authentification"

        btnChangePin = findViewById(R.id.param_change_pin)

        btnChangePin.setOnClickListener {
            val i = Intent(this@SettingsAuthActivity, EditPinActivity::class.java)
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_left, R.anim.animate_slide_out_left)
        }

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