package com.tcmanager
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import java.util.concurrent.Executor

class PinFingerprintActivity : AppCompatActivity() {

    private val MAX_ATTEMPTS = 5
    private val LOCKOUT_DURATION = 60000L
    private var failedAttempts = 0
    private var lockoutEndTime = 0L

    private lateinit var biometricManager: BiometricManager
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo
    private lateinit var enrollBiometricRequestLauncher: ActivityResultLauncher<Intent>
    private val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
    private val pinIndicators = arrayOfNulls<RadioButton>(4)
    private val pinBuilder = StringBuilder()
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var btn4: Button
    private lateinit var btn5: Button
    private lateinit var btn6: Button
    private lateinit var btn7: Button
    private lateinit var btn8: Button
    private lateinit var btn9: Button
    private lateinit var btn0: Button
    private lateinit var btnBackspace: Button
    private lateinit var btnFingerprint: ImageView

    private var pin: String = ""
    private var userPin: String = ""
    private var action = "showNormalPass"
    private var servicePackageName = ""
    private var serviceAppName = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pin_fingerprint)
        //window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)


        supportActionBar?.hide()

        action = intent.getStringExtra("action").toString()
        servicePackageName = intent.getStringExtra("servicePackageName").toString()
        serviceAppName = intent.getStringExtra("serviceAppName").toString()


        biometricManager = BiometricManager.from(this)
        executor = ContextCompat.getMainExecutor(this)


        btn1 = findViewById(R.id.btn_1)
        btn2 = findViewById(R.id.btn_2)
        btn3 = findViewById(R.id.btn_3)
        btn4 = findViewById(R.id.btn_4)
        btn5 = findViewById(R.id.btn_5)
        btn6 = findViewById(R.id.btn_6)
        btn7 = findViewById(R.id.btn_7)
        btn8 = findViewById(R.id.btn_8)
        btn9 = findViewById(R.id.btn_9)
        btn0 = findViewById(R.id.btn_0)
        btnBackspace = findViewById(R.id.btn_backspace)
        btnFingerprint = findViewById(R.id.btn_fingerprint)
        pinIndicators[0] = findViewById(R.id.pin_1)
        pinIndicators[1] = findViewById(R.id.pin_2)
        pinIndicators[2] = findViewById(R.id.pin_3)
        pinIndicators[3] = findViewById(R.id.pin_4)

        val buttonIds = intArrayOf(
            R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8,
            R.id.btn_9, R.id.btn_0
        )

        buttonIds.forEachIndexed { index, buttonId ->
            findViewById<Button>(buttonId).setOnClickListener {
                val digit = if (index < 9) (index + 1).toString() else "0"
                addDigit(digit)
            }
        }

        userPin = getUserPin()
        loadLockoutState()

        btnBackspace.setOnClickListener {
            removeLastDigit()
        }

        btnFingerprint.setOnClickListener {
            tryAuthenticateBiometric()
        }


        biometricPrompt = BiometricPrompt(
            this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode == 13) {
                        showSnackBar("Appuyez sur l'empreinte pour vous authentifier avec la biométrie.")
                    }
                }

                override fun onAuthenticationFailed() {
                    showSnackBar("Échec de l'authentification. Veuillez réessayer.")
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    fillPinIndicators()
                    authSuccess()
                }
            }
        )

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Confirmez votre identité")
            .setSubtitle("Veuillez vous authentifier.")
            .setNegativeButtonText("Annuler")
            .setAllowedAuthenticators(authenticators)
            .build()

        enrollBiometricRequestLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                tryAuthenticateBiometric()
            } else {
                showSnackBar("Une erreur est survenue")
            }
        }

        tryAuthenticateBiometric()
    }

    private fun addDigit(digit: String) {
        if (isLockedOut()) {
            showLockoutMessage()
            return
        }

        if (pinBuilder.length < 4) {
            pinBuilder.append(digit)
            pin = pinBuilder.toString()
            if (pin.length == 4) {
                if (pin == userPin) {
                    authSuccess()
                } else {
                    failedAttempts++
                    if (failedAttempts >= MAX_ATTEMPTS) {
                        lockoutEndTime = SystemClock.elapsedRealtime() + LOCKOUT_DURATION
                        saveLockoutState()
                        showLockoutMessage()
                        authError()
                    } else {
                        saveLockoutState()
                        authError()
                    }
                }
            }

            updatePinIndicators()
        }
    }

    private fun removeLastDigit() {
        if (pinBuilder.isNotEmpty()) {
            pinBuilder.deleteCharAt(pinBuilder.length - 1)
            pin = pinBuilder.toString()
            updatePinIndicators()
        }
    }

    private fun updatePinIndicators() {
        pinIndicators.forEachIndexed { index, radioButton ->
            radioButton?.isChecked = index < pinBuilder.length
        }
    }

    private fun fillPinIndicators() {
        pinBuilder.clear().append("1234")
        pinIndicators.forEach { it?.isChecked = true }
    }

    private fun tryAuthenticateBiometric() {
        checkDeviceCapability {
            biometricPrompt.authenticate(promptInfo)
        }
    }

    private fun checkDeviceCapability(onSuccess: () -> Unit) {
        when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS, BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> {
                btnFingerprint.visibility = View.VISIBLE
                onSuccess()
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE,
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> {
                btnFingerprint.visibility = View.INVISIBLE
            }
            else -> {
                showSnackBar("Une erreur est survenue au niveau de la biométrie")
            }
        }
    }

    private fun authSuccess() {

        failedAttempts = 0
        lockoutEndTime = 0L
        saveLockoutState()

        pinIndicators.forEach { it?.buttonTintList = ContextCompat.getColorStateList(this, R.color.primary) }

        Handler(Looper.getMainLooper()).postDelayed({
            if (action == "showNormalPass"){
                val i = Intent(this@PinFingerprintActivity, MainActivity::class.java)
                startActivity(i)
                finish()
                overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)

            }else if (action == "showAllPass"){
                val i = Intent(this@PinFingerprintActivity, ShowAllPasswords::class.java)
                i.putExtra("servicePackageName", servicePackageName)
                i.putExtra("serviceAppName", serviceAppName)
                startActivity(i)
                finish()
                overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)

            }else if (action == "unlock"){
                finish()
                overridePendingTransition(R.anim.animate_slide_in_bottom, R.anim.animate_slide_out_bottom)

            }

        }, 300)


    }

    private fun authError() {
        pinIndicators.forEach { it?.buttonTintList = ContextCompat.getColorStateList(this, R.color.red_dark) }

        Handler(Looper.getMainLooper()).postDelayed({
            pinBuilder.clear()
            pin = ""
            updatePinIndicators()

            pinIndicators.forEach { it?.buttonTintList = ContextCompat.getColorStateList(this, R.color.secondary) }
        }, 300)
    }

    private fun loadLockoutState() {
        val sharedPref = getSharedPreferences("LockoutPrefs", Context.MODE_PRIVATE)
        failedAttempts = sharedPref.getInt("failedAttempts", 0)
        lockoutEndTime = sharedPref.getLong("lockoutEndTime", 0L)
    }

    private fun saveLockoutState() {
        val sharedPref = getSharedPreferences("LockoutPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putInt("failedAttempts", failedAttempts)
            putLong("lockoutEndTime", lockoutEndTime)
            apply()
        }
    }

    private fun isLockedOut(): Boolean {
        return SystemClock.elapsedRealtime() < lockoutEndTime
    }

    private fun showLockoutMessage() {
        val remainingTime = (lockoutEndTime - SystemClock.elapsedRealtime()) / 1000
        if (remainingTime.toInt() == 60){
            showSnackBar("Verrouillé. Réessayez dans 1 minute.")
        }else{
            if (remainingTime.toInt() <= 1){
                showSnackBar("Verrouillé. Réessayez dans $remainingTime seconde.")
            }
            else{
                showSnackBar("Verrouillé. Réessayez dans $remainingTime secondes.")
            }
        }

    }

    private fun getUserPin(): String {
        val sharedPref = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("userPin", "")!!
    }

    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }
    override fun onBackPressed() {
        moveTaskToBack(true)
        finish()
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)
    }




}
