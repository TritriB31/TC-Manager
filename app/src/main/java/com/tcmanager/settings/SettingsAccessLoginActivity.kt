package com.tcmanager.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.tcmanager.LoginActivity
import com.tcmanager.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsAccessLoginActivity : AppCompatActivity() {



    private lateinit var btnLogOut: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_access_login)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.title = "Accès et connexion"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        btnLogOut = findViewById(R.id.param_logout)

        btnLogOut.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Déconnexion")
                .setMessage("Êtes-vous sûr de vouloir vous déconnecter?")
                .setPositiveButton("Oui") { _, _ ->
                    GlobalScope.launch {
                        try {
                            //signOut
                            withContext(Dispatchers.Main) {
                                signOutPrefs()
                                val i = Intent(this@SettingsAccessLoginActivity, LoginActivity::class.java)
                                startActivity(i)
                                overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)
                                finish()
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                showSnackBar("Échec de la déconnexion")
                            }
                        }
                    }
                }
                .setNegativeButton("Non") { dialog, _ ->
                    dialog.dismiss()
                }

            val dialog = builder.create()
            dialog.setOnShowListener {
                val backgroundColor = ContextCompat.getColor(this, R.color.third)
                dialog.window?.decorView?.setBackgroundColor(backgroundColor)
            }
            dialog.show()



        }
    }

    private fun signOutPrefs() {
        val sharedPrefLogin = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE)
        with(sharedPrefLogin.edit()) {
            putString("loginMethode", "Nop")
            apply()
        }

        val sharedPrefPin = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE)
        with(sharedPrefPin.edit()) {
            putBoolean("isPinSet", false)
            putString("userPin", "0000")
            apply()
        }
    }

    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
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