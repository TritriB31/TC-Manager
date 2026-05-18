package com.tcmanager

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.nulabinc.zxcvbn.Zxcvbn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random


class AddPasswordActivity : AppCompatActivity() {

    private lateinit var edtName: EditText
    private lateinit var edtUsername: EditText
    private lateinit var edtUrl: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtNote: EditText
    private lateinit var edtApplication: EditText
    private lateinit var serviceLogo : ImageView
    private lateinit var btnGeneratePassword: ImageView

    private lateinit var btnShowPass: ImageView
    private lateinit var btnHidePass: ImageView

    private lateinit var txtStrength : TextView
    private lateinit var passwordStrengthGauge: ProgressBar

    private var id = 0;
    private var isInEdit : Boolean = false




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_password)
        //window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        supportActionBar?.title = "Ajouter un mot de passe"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)



        val name = intent.getStringExtra("name")
        val password = intent.getStringExtra("password")
        val url = intent.getStringExtra("url")
        val username = intent.getStringExtra("username")
        val note = intent.getStringExtra("note")
        val application = intent.getStringExtra("application")
        id = intent.getIntExtra("id", -1)


        edtName = findViewById(R.id.edt_name)
        edtUsername = findViewById(R.id.edt_username)
        edtUrl = findViewById(R.id.edt_url)
        edtPassword = findViewById(R.id.edt_password)
        edtNote = findViewById(R.id.edt_note)
        serviceLogo = findViewById(R.id.logo_service)
        edtApplication = findViewById(R.id.edt_app)
        btnGeneratePassword = findViewById(R.id.btn_generate_password)

        btnHidePass = findViewById(R.id.visibility_off)
        btnShowPass = findViewById(R.id.visibility)


        txtStrength = findViewById(R.id.txt_strength)
        passwordStrengthGauge = findViewById(R.id.password_strength_gauge)

        btnShowPass.visibility = View.VISIBLE
        btnHidePass.visibility = View.INVISIBLE


        if (id != -1){
            isInEdit = true
            edtName.setText(name)
            edtPassword.setText(password)
            edtApplication.setText(application)
            edtUrl.setText(url)
            edtNote.setText(note)
            edtUsername.setText(username)
        }

        updateResistanceDuration(edtPassword.text.toString())


        edtPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable) {
                updateResistanceDuration(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
        })

        serviceLogo.setOnClickListener {
            showPopupMenuPicture(serviceLogo)
        }
        btnGeneratePassword.setOnClickListener{
            showPopupGeneratePassword()
        }

        btnHidePass.setOnClickListener {
            hideAndShowPass()
        }
        btnShowPass.setOnClickListener {
            showPass()
        }



    }

    private fun updateResistanceDuration(password: String){
        val resistanceDuration = estimatePasswordStrength(password)
        txtStrength.text = resistanceDuration
    }

    private fun estimatePasswordStrength(password: String): String {
        fun formatTime(seconds: Double): Pair<String, Int> {
            val years = seconds / (3600 * 24 * 365)
            val months = seconds / (3600 * 24 * 30.5)
            val weeks = seconds / (3600 * 24 * 7)
            val days = seconds / (3600 * 24)
            val hours = seconds / 3600
            val minutes = seconds / 60

            return when {
                years >= 100 -> "plusieurs siècles" to 4
                years >= 10 -> "${years.roundToInt()} ans" to 4
                years >= 1 -> "${years.roundToInt()} ans" to 3
                months >= 1 -> "${months.roundToInt()} mois" to 3
                weeks >= 1 -> "${weeks.roundToInt()} semaines" to 2
                days >= 1 -> "${days.roundToInt()} jours" to 1
                hours >= 1 -> "${hours.roundToInt()} heures" to 1
                minutes >= 1 -> "${minutes.roundToInt()} minutes" to 0
                seconds >= 1 -> "${seconds.roundToInt()} secondes" to 0
                else -> "moins d'une seconde" to 0
            }
        }

        val zxcvbn = Zxcvbn()
        val result = zxcvbn.measure(password)


        val crackTime = result.crackTimeSeconds.offlineSlowHashing1e4perSecond
        val (time, score) = formatTime(crackTime)

        val percentageScore = score + 1

        val progressPercentage = (percentageScore * 20)
        passwordStrengthGauge.progress = progressPercentage

        val colorResId = when (score) {
            0 -> R.color.red
            1 -> R.color.orange
            2 -> R.color.yellow
            3 -> R.color.light_green
            4 -> R.color.primary
            else -> R.color.primary
        }
        val color = ContextCompat.getColor(this, colorResId)
        passwordStrengthGauge.progressDrawable.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN)


        return "Temps estimé pour craquer : $time"
    }


    private fun addOrUpdatePassword() {
        val name = edtName.text.toString()
        val date = getCurrentDate()
        val password = edtPassword.text.toString()
        val url = edtUrl.text.toString()
        val note = edtNote.text.toString()
        val username = edtUsername.text.toString()
        val application = edtApplication.text.toString()

        val database = PasswordDatabase.getDatabase(this).passwordDao()

        CoroutineScope(Dispatchers.IO).launch {

            if (isInEdit) {
                val existingPassword = database.getPasswordById(id)
                if (existingPassword != null) {
                    val updatedPassword = existingPassword.copy(
                        name = name,
                        date = date,
                        username = username,
                        password = password,
                        url = url,
                        note = note,
                        application = application
                    )
                    database.updatePassword(updatedPassword)
                }
            } else {
                val newPassword = Password(
                    name = name,
                    date = date,
                    username = username,
                    password = password,
                    url = url,
                    note = note,
                    favorite = false,
                    application = application
                )


                database.insertPassword(newPassword)
            }

            withContext(Dispatchers.Main) {
                finish()
            }


        }
    }


    private fun showPopupMenuPicture(logo: ImageView) {
        val options = listOf(
            "Depuis le site web",
            "Depuis la galerie",
            "Depuis les icons d'applications"
        )

        val popupMenu = PopupMenu(this, logo)

        options.forEachIndexed { index, option ->
            popupMenu.menu.add(0, index, 0, option)
        }

        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                0 -> {
                    showSnackBar("Option 1")
                    true
                }
                1 -> {
                    showSnackBar("Option 2")
                    true
                }
                2 -> {
                    showSnackBar("Option 3")
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }

    private fun showPopupGeneratePassword() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_generate_password, null)

        val edtPasswordGenerate = dialogView.findViewById<EditText>(R.id.edt_password)
        val strengthGauge = dialogView.findViewById<ProgressBar>(R.id.password_strength_gauge)
        val txtStrength = dialogView.findViewById<TextView>(R.id.txt_strength)
        val txtLength = dialogView.findViewById<TextView>(R.id.txt_length)
        val barLength = dialogView.findViewById<SeekBar>(R.id.bar_length)
        val boxLetters = dialogView.findViewById<CheckBox>(R.id.checkbox_letters)
        val boxNumbers = dialogView.findViewById<CheckBox>(R.id.checkbox_numbers)
        val boxSymbols = dialogView.findViewById<CheckBox>(R.id.checkbox_symbols)

        var passwordLength = 12
        txtLength.text = "Longueur: $passwordLength"
        barLength.progress = passwordLength - 8

        fun generatePassword(): String {
            val letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
            val numbers = "0123456789"
            val symbols = "!@#$%&*()-_=+[]{}"

            var charPool = ""
            if (boxLetters.isChecked) charPool += letters
            if (boxNumbers.isChecked) charPool += numbers
            if (boxSymbols.isChecked) charPool += symbols

            if (charPool.isEmpty()) return "Veuillez sélectionner au moins une option."

            return (1..passwordLength)
                .map { charPool[Random.nextInt(charPool.length)] }
                .joinToString("")
        }

        fun estimatePasswordStrength(password: String): String {
            fun formatTime(seconds: Double): Pair<String, Int> {
                val years = seconds / (3600 * 24 * 365)
                val months = seconds / (3600 * 24 * 30.5)
                val weeks = seconds / (3600 * 24 * 7)
                val days = seconds / (3600 * 24)
                val hours = seconds / 3600
                val minutes = seconds / 60

                return when {
                    years >= 100 -> "plusieurs siècles" to 4
                    years >= 10 -> "${years.roundToInt()} ans" to 4
                    years >= 1 -> "${years.roundToInt()} ans" to 3
                    months >= 1 -> "${months.roundToInt()} mois" to 3
                    weeks >= 1 -> "${weeks.roundToInt()} semaines" to 2
                    days >= 1 -> "${days.roundToInt()} jours" to 1
                    hours >= 1 -> "${hours.roundToInt()} heures" to 1
                    minutes >= 1 -> "${minutes.roundToInt()} minutes" to 0
                    seconds >= 1 -> "${seconds.roundToInt()} secondes" to 0
                    else -> "moins d'une seconde" to 0
                }
            }

            val zxcvbn = Zxcvbn()
            val result = zxcvbn.measure(password)


            val crackTime = result.crackTimeSeconds.offlineSlowHashing1e4perSecond
            val (time, score) = formatTime(crackTime)

            val percentageScore = score + 1

            val progressPercentage = (percentageScore * 20)
            strengthGauge.progress = progressPercentage

            val colorResId = when (score) {
                0 -> R.color.red
                1 -> R.color.orange
                2 -> R.color.yellow
                3 -> R.color.light_green
                4 -> R.color.primary
                else -> R.color.primary
            }
            val color = ContextCompat.getColor(this, colorResId)
            strengthGauge.progressDrawable.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN)


            return "Temps estimé pour craquer : $time"
        }

        fun updatePassword() {
            val newPassword = generatePassword()
            edtPasswordGenerate.setText(newPassword)

            val resistanceDuration = estimatePasswordStrength(newPassword)
            txtStrength.text = resistanceDuration
        }

        edtPasswordGenerate.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable) {
                val resistanceDuration = estimatePasswordStrength(s.toString())
                txtStrength.text = resistanceDuration
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
        })

        barLength.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                passwordLength = progress + 8
                txtLength.text = "Longueur: $passwordLength"
                updatePassword()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        boxLetters.setOnCheckedChangeListener { _, _ -> updatePassword() }
        boxNumbers.setOnCheckedChangeListener { _, _ -> updatePassword() }
        boxSymbols.setOnCheckedChangeListener { _, _ -> updatePassword() }

        updatePassword()

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Générer un mot de passe")
            .setPositiveButton("Ok") { _, _ -> }
            .setNegativeButton("Retour") { _, _ -> }

        val dialog = builder.create()
        dialog.show()

        val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

        positiveButton.setTextColor(ContextCompat.getColor(this, R.color.primary))
        negativeButton.setTextColor(ContextCompat.getColor(this, R.color.primary))

        positiveButton.setOnClickListener {
            edtPassword.setText(edtPasswordGenerate.text.toString())
            edtPassword.setSelection(edtPassword.text.length)
            dialog.dismiss()
        }
        negativeButton.setOnClickListener {
            dialog.cancel()
        }
    }



    private fun hideAndShowPass() {
        edtPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        btnShowPass.visibility = View.VISIBLE
        btnHidePass.visibility = View.INVISIBLE
        edtPassword.setSelection(edtPassword.text.length)
    }

    private fun showPass() {
        edtPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        btnShowPass.visibility = View.INVISIBLE
        btnHidePass.visibility = View.VISIBLE
        edtPassword.setSelection(edtPassword.text.length)
    }




    fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }

    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_password, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_validate -> {
                if (!(edtName.text.isNullOrBlank() || edtPassword.text.isNullOrBlank() || edtUsername.text.isNullOrBlank())) {
                    addOrUpdatePassword()
                } else {
                    showSnackBar("Veuillez remplir les champs nécessaires.")
                }
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }


    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.animate_slide_in_bottom, R.anim.animate_slide_out_bottom)
    }

    override fun onBackPressed() {
        if (edtName.text.isNotBlank() || edtPassword.text.isNotBlank() || edtUsername.text.isNotBlank() || edtUrl.text.isNotBlank() || edtNote.text.isNotBlank() || edtApplication.text.isNotBlank()) {
            AlertDialog.Builder(this)
                .setTitle("Quitter l'édition")
                .setMessage("Vous avez des informations non sauvegardées. Voulez-vous vraiment quitter sans enregistrer ?")
                .setPositiveButton("Oui") { _, _ ->
                    finish()
                }
                .setNegativeButton("Non", null)
                .show()
        } else {
            finish()
        }
    }



}