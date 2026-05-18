package com.tcmanager.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.tcmanager.R
import com.opencsv.CSVReader
import com.tcmanager.Password
import com.tcmanager.PasswordDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class PasswordEntry(
    val name: String,
    val url: String,
    val username: String,
    val password: String,
    val note: String?
)

class SettingsImportActivity : AppCompatActivity() {

    private lateinit var storageActivityResultLauncher: ActivityResultLauncher<Intent>
    private val PICK_CSV_FILE = 1
    private val STORAGE_PERMISSION_CODE = 100



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_import)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Importer des mots de passe"

        storageActivityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                openFileChooser()
            }
        }

        if (checkPermission()) {
            openFileChooser()
        } else {
            requestForStoragePermissions()
        }
    }

    private fun checkPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val readPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            val writePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            readPermission == PackageManager.PERMISSION_GRANTED && writePermission == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestForStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:$packageName")
                }
                storageActivityResultLauncher.launch(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                storageActivityResultLauncher.launch(intent)
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_CODE
            )
        }
    }

    private fun openFileChooser() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "text/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, PICK_CSV_FILE)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_CSV_FILE && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                importAndAddPasswords(uri)
            }
        }
    }

    private fun importPasswordsFromCSV(uri: Uri): List<PasswordEntry> {
        val entries = mutableListOf<PasswordEntry>()

        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                CSVReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readNext()
                    var row: Array<String>?
                    while (reader.readNext().also { row = it } != null) {
                        val name = row?.get(0) ?: ""
                        val url = row?.get(1) ?: ""
                        val username = row?.get(2) ?: ""
                        val password = row?.get(3) ?: ""
                        val note = row?.get(4)

                        entries.add(PasswordEntry(name, url, username, password, note))
                    }
                }
            }
        } catch (e: Exception) {
            showToast("Erreur lors de la lecture du fichier CSV.")
        }

        return entries
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun addPassword(entry: PasswordEntry) {
        val title = entry.name.replace(Regex("[.#$\\[\\]]"), "-")

        CoroutineScope(Dispatchers.IO).launch {
            val database = PasswordDatabase.getDatabase(this@SettingsImportActivity).passwordDao()

            val password = Password(
                name = entry.name,
                username = entry.username,
                password = entry.password,
                url = entry.url,
                date = getCurrentDate(),
                note = entry.note!!,
                favorite = false,
                application = ""
            )

            database.insertPassword(password)
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun importAndAddPasswords(uri: Uri) {
        val importedPasswords = importPasswordsFromCSV(uri)

        for (entry in importedPasswords) {
            addPassword(entry)
        }

        showToast("Importation réussie !")
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)
    }

    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showToast(message: String){
        Toast.makeText(this@SettingsImportActivity, message, Toast.LENGTH_SHORT).show()

    }

    override fun onBackPressed() {
        finish()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getCurrentDate(): String {
        val currentDate = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return currentDate.format(formatter)
    }
}
