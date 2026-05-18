package com.tcmanager

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar

class CreatePinActivity : AppCompatActivity() {

    private val pinIndicators = arrayOfNulls<RadioButton>(4)
    private val pinBuilder = StringBuilder()
    private val pinConfirmBuilder = StringBuilder()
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
    private lateinit var btnBackspace: ImageView

    private lateinit var txtCreatePin: TextView

    private var pin: String = ""
    private var confirmPin: String = ""

    private var actualPin : String = "Pin"

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_pin)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.hide()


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
        pinIndicators[0] = findViewById(R.id.pin_1)
        pinIndicators[1] = findViewById(R.id.pin_2)
        pinIndicators[2] = findViewById(R.id.pin_3)
        pinIndicators[3] = findViewById(R.id.pin_4)
        txtCreatePin = findViewById(R.id.txt_create_pin)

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

        btnBackspace.setOnClickListener {
            removeLastDigit()
        }
    }

    private fun addDigit(digit: String) {
        if (actualPin == "Pin"){
            if (pinBuilder.length < 4) {
                pinBuilder.append(digit)
                pin = pinBuilder.toString()
                if (pin.length == 4) {
                    Handler(Looper.getMainLooper()).postDelayed({

                        actualPin = "Confirm Pin"
                        updatePinIndicators()
                    }, 300)

                    txtCreatePin.text = "Veuillez maintenant confirmer votre code PIN. Sachez qu'il ne sera JAMAIS stocké dans notre base de donnée."

                }

                updatePinIndicators()
            }
        }else if (actualPin == "Confirm Pin"){
            if (pinConfirmBuilder.length < 4) {
                pinConfirmBuilder.append(digit)
                confirmPin = pinConfirmBuilder.toString()
                if (confirmPin.length == 4) {
                    if (confirmPin == pin) {
                        createSuccess()
                    } else {
                        createError()
                    }
                }

                updatePinIndicators()
            }
        }

    }

    private fun removeLastDigit() {



        if (actualPin == "Pin" && pinBuilder.isNotEmpty()){
            pinBuilder.deleteCharAt(pinBuilder.length - 1)
            pin = pinBuilder.toString()
            updatePinIndicators()
        }else if (actualPin == "Confirm Pin" && pinConfirmBuilder.isNotEmpty()){
            pinConfirmBuilder.deleteCharAt(pinConfirmBuilder.length - 1)
            confirmPin = pinConfirmBuilder.toString()
            updatePinIndicators()
        }


    }

    private fun updatePinIndicators() {
        if (actualPin == "Pin"){
            pinIndicators.forEachIndexed { index, radioButton ->
                radioButton?.isChecked = index < pinBuilder.length
            }
        }else if (actualPin == "Confirm Pin"){
            pinIndicators.forEachIndexed { index, radioButton ->
                radioButton?.isChecked = index < pinConfirmBuilder.length
            }
        }

    }


    private fun createSuccess() {
        savePin(pin)
        showToast("Code PIN défini avec succès.")
        val i = Intent(this@CreatePinActivity, MainActivity::class.java)
        startActivity(i)
        overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)
        finish()
    }

    private fun createError() {
        pinIndicators.forEach { it?.buttonTintList = ContextCompat.getColorStateList(this, R.color.red_dark) }
        showSnackBar("Les codes PINs ne correspondent pas, veuillez réessayer.")
        Handler(Looper.getMainLooper()).postDelayed({
            pinBuilder.clear()
            pinConfirmBuilder.clear()
            pin = ""
            confirmPin = ""
            txtCreatePin.text = "Pour une meilleure sécurité, veuillez créer un code PIN à 4 chiffres."
            actualPin = "Pin"
            updatePinIndicators()

            pinIndicators.forEach { it?.buttonTintList = ContextCompat.getColorStateList(this, R.color.secondary) }
        }, 300)
    }

    private fun savePin(pin: String) {
        val sharedPref = getSharedPreferences("PinPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("isPinSet", true)
            putString("userPin", pin)
            apply()
        }
    }

    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }

    private fun showToast(message: String) {
        Toast.makeText(this@CreatePinActivity, message, Toast.LENGTH_LONG).show()
    }
}
