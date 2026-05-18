package com.tcmanager

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import com.tcmanager.settings.FillingAutoAppsActivity
import com.tcmanager.settings.FillingAutoChromeActivity
import com.tcmanager.settings.SettingsAccessLoginActivity
import com.tcmanager.settings.SettingsAppearanceActivity
import com.tcmanager.settings.SettingsAuthActivity
import com.tcmanager.settings.SettingsContactUsActivity
import com.tcmanager.settings.SettingsErasureActivity
import com.tcmanager.settings.SettingsExportActivity
import com.tcmanager.settings.SettingsHelpCenterActivity
import com.tcmanager.settings.SettingsImportActivity
import com.tcmanager.settings.SettingsLangageActivity
import com.tcmanager.settings.SettingsNotifPasswordActivity
import com.tcmanager.settings.SettingsNotifSecurityActivity
import com.tcmanager.settings.SettingsPersonalInfoActivity
import com.tcmanager.settings.SettingsRemoteAccessActivity
import com.tcmanager.settings.SettingsReportBugActivity
import com.tcmanager.settings.SettingsRestoreActivity
import com.tcmanager.settings.SettingsSaveActivity
import com.tcmanager.settings.SettingsSecurityDataActivity
import com.tcmanager.settings.SettingsSyncAutoActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var btnAuthentification: TextView
    private lateinit var btnAccesLogin: TextView
    private lateinit var btnSecurityData: TextView
    private lateinit var btnPersonalInfo: TextView
    private lateinit var btnNotifSecurity: TextView
    private lateinit var btnNotifPassword: TextView
    private lateinit var btnSave: TextView
    private lateinit var btnRestore: TextView
    private lateinit var btnImport: TextView
    private lateinit var btnExport: TextView
    private lateinit var btnAppearance: TextView
    private lateinit var btnLangage: TextView
    private lateinit var btnSynchronisationAuto: TextView
    private lateinit var btnRemoteAcces: TextView
    private lateinit var btnErasure: TextView
    private lateinit var btnHelpCenter: TextView
    private lateinit var btnContactUs: TextView
    private lateinit var btnReportBug: TextView
    private lateinit var btnFillingApps: TextView
    private lateinit var btnFillingChrome: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.title = "Paramètres"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        btnAuthentification = findViewById(R.id.param_authentification)
        btnAccesLogin = findViewById(R.id.param_acces_login)
        btnSecurityData = findViewById(R.id.param_security_data)
        btnPersonalInfo = findViewById(R.id.param_personal_info)
        btnNotifSecurity = findViewById(R.id.param_notif_security)
        btnNotifPassword = findViewById(R.id.param_notif_pass)
        btnSave = findViewById(R.id.param_save)
        btnRestore = findViewById(R.id.param_restore)
        btnImport = findViewById(R.id.param_import)
        btnExport = findViewById(R.id.param_export)
        btnAppearance = findViewById(R.id.param_appearance)
        btnLangage = findViewById(R.id.param_langage)
        btnSynchronisationAuto = findViewById(R.id.param_sync_auto)
        btnRemoteAcces = findViewById(R.id.param_remote_acces)
        btnErasure = findViewById(R.id.param_erasure)
        btnHelpCenter = findViewById(R.id.param_help_center)
        btnContactUs = findViewById(R.id.param_contact_us)
        btnReportBug = findViewById(R.id.param_report_bug)
        btnFillingApps = findViewById(R.id.param_filling_auto_apps)
        btnFillingChrome = findViewById(R.id.param_filling_auto_chrome)




        setButtonListener(btnAuthentification, SettingsAuthActivity::class.java)
        setButtonListener(btnAccesLogin, SettingsAccessLoginActivity::class.java)
        setButtonListener(btnSecurityData, SettingsSecurityDataActivity::class.java)
        setButtonListener(btnPersonalInfo, SettingsPersonalInfoActivity::class.java)
        setButtonListener(btnNotifSecurity, SettingsNotifSecurityActivity::class.java)
        setButtonListener(btnNotifPassword, SettingsNotifPasswordActivity::class.java)
        setButtonListener(btnSave, SettingsSaveActivity::class.java)
        setButtonListener(btnRestore, SettingsRestoreActivity::class.java)
        setButtonListener(btnImport, SettingsImportActivity::class.java)
        setButtonListener(btnExport, SettingsExportActivity::class.java)
        setButtonListener(btnAppearance, SettingsAppearanceActivity::class.java)
        setButtonListener(btnLangage, SettingsLangageActivity::class.java)
        setButtonListener(btnSynchronisationAuto, SettingsSyncAutoActivity::class.java)
        setButtonListener(btnRemoteAcces, SettingsRemoteAccessActivity::class.java)
        setButtonListener(btnErasure, SettingsErasureActivity::class.java)
        setButtonListener(btnHelpCenter, SettingsHelpCenterActivity::class.java)
        setButtonListener(btnContactUs, SettingsContactUsActivity::class.java)
        setButtonListener(btnReportBug, SettingsReportBugActivity::class.java)
        setButtonListener(btnFillingApps, FillingAutoAppsActivity::class.java)
        setButtonListener(btnFillingChrome, FillingAutoChromeActivity::class.java)



    }

    private fun setButtonListener(button: TextView, activityClass: Class<*>) {
        button.setOnClickListener {
            val i = Intent(this@SettingsActivity, activityClass)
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