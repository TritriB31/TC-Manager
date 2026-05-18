package com.tcmanager.settings

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.view.autofill.AutofillManager
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.tcmanager.R

class FillingAutoAppsActivity : AppCompatActivity() {
    private lateinit var switchAutofill: Switch
    private lateinit var btnActivateSettings: TextView
    private lateinit var sharedPreferences: SharedPreferences



    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filling_auto_apps)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.title = "Remplissage auto applications"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE)
        switchAutofill = findViewById(R.id.switch_autofill)
        btnActivateSettings = findViewById(R.id.param_activate_settings)

        val isAutofillEnabled = sharedPreferences.getBoolean("autofill_enabled", false)
        switchAutofill.isChecked = isAutofillEnabled

        btnActivateSettings.setOnClickListener{
            val autofillManager = getSystemService(AutofillManager::class.java)
            if (autofillManager != null && autofillManager.isAutofillSupported()) {
                if (!autofillManager.hasEnabledAutofillServices()) {
                    Toast.makeText(this, "Veuillez sélectionner TC Manager pour activer le service.", Toast.LENGTH_SHORT).show()
                    openAutofillServiceSelection()
                }
                else {
                    Toast.makeText(this, "TC Manager est déjà sélectionné.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Le remplissage automatique n'est pas supporté sur cet appareil.", Toast.LENGTH_SHORT).show()
            }
        }


        switchAutofill.setOnCheckedChangeListener { _, isChecked ->
            saveAutofillEnabledState(isChecked)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun openAutofillServiceSelection() {
        val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
        intent.data = Uri.parse("package:$packageName")
        startActivityForResult(intent, REQUEST_CODE_AUTOFILL)
    }

    private fun saveAutofillEnabledState(isEnabled: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("autofill_enabled", isEnabled)
        editor.apply()
    }



    companion object {
        private const val REQUEST_CODE_AUTOFILL = 1001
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