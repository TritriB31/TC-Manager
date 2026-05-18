package com.tcmanager

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var imgKey: ImageView
    private var loginMethode: String = "Nop"
    private var isPinSet: Boolean = false

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash_screen)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.hide()
        imgKey = findViewById(R.id.img_key)
        loginMethode = getLoginMethode()
        isPinSet = getIsPinSet()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        imgKey.alpha = 0.0f

        imgKey.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                imgKey.viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        })


        imgKey.animate().setDuration(500).alpha(1.0f).withEndAction {
            onTxtAnimationEnd()
        }

    }



    private fun onTxtAnimationEnd() {
        if (isPinSet) {
            val i = Intent(this@SplashScreenActivity, PinFingerprintActivity::class.java)
            i.putExtra("action", "showNormalPass")
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)
            finish()
            imgKey.alpha = 0.0f
        } else {
            val i = Intent(this@SplashScreenActivity, CreatePinActivity::class.java)
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)
            finish()
            imgKey.alpha = 0.0f
        }
    }

    private fun getLoginMethode(): String {
        val sharedPref = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("loginMethode", "Nop")!!
    }

    private fun getIsPinSet(): Boolean {
        val sharedPref = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE)
        return sharedPref.getBoolean("isPinSet", false)
    }
}
