package com.tcmanager

import android.app.PendingIntent
import android.app.assist.AssistStructure
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.util.Log
import android.view.WindowManager
import android.view.autofill.AutofillId
import android.view.autofill.AutofillManager
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import android.widget.Toast
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.O)
class MyAutofillService : AutofillService() {

    private var passwordList: MutableList<Password> = mutableListOf()
    private var usernameField: AutofillId? = null
    private var passwordField: AutofillId? = null


    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback
    ) {


        val sharedPreferences = getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
        val isAutofillEnabled = sharedPreferences.getBoolean("autofill_enabled", false)

        if (!isAutofillEnabled) {

            callback.onFailure("Le service de remplissage automatique est désactivé par l'utilisateur.")
            return
        }

        fun drawableToBitmap(drawable: Drawable): Bitmap {
            return if (drawable is BitmapDrawable) {
                drawable.bitmap
            } else if (drawable is AdaptiveIconDrawable) {
                val bitmap = Bitmap.createBitmap(
                    drawable.intrinsicWidth,
                    drawable.intrinsicHeight,
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            } else {
                throw IllegalArgumentException("Unsupported drawable type")
            }
        }

        val fillContexts = request.fillContexts
        val latestFillContext = fillContexts[fillContexts.size - 1]
        val rootViewNode = latestFillContext.structure.getWindowNodeAt(0).rootViewNode
        val packageNameService = latestFillContext.structure.activityComponent.packageName

        val packageManager = applicationContext.packageManager
        val appIconDrawable = packageManager.getApplicationIcon(packageNameService)
        val bitmap = drawableToBitmap(appIconDrawable)

        val myAppIconDrawable = packageManager.getApplicationIcon(packageName)

        val myAppBitmap = drawableToBitmap(myAppIconDrawable)




        loadPasswords(packageNameService) {


            fun traverseNode(node: AssistStructure.ViewNode) {
                if (node.className == "android.widget.EditText") {
                    when {
                        node.autofillHints?.joinToString()?.contains("email") == true ||
                                node.hint?.contains("user", true) == true ||
                                node.hint?.contains("email", true) == true -> {
                            usernameField = node.autofillId
                        }
                        node.autofillHints?.joinToString()?.contains("pass", true) == true ||
                                node.hint?.contains("pass", true) == true -> {
                            passwordField = node.autofillId
                        }
                    }
                }
                for (i in 0 until node.childCount) {
                    traverseNode(node.getChildAt(i))
                }
            }

            traverseNode(rootViewNode)

            if (usernameField != null && passwordField != null) {
                val datasets = mutableListOf<Dataset>()
                val fillResponseBuilder = FillResponse.Builder()

                for (account in passwordList) {
                    val username = account.username
                    val password = account.password
                    val combinedPresentation = RemoteViews(packageName, R.layout.autofill_item)
                    combinedPresentation.setTextViewText(R.id.username, username)
                    val maskedPassword = ".".repeat(password.length)
                    combinedPresentation.setTextViewText(R.id.password, maskedPassword)
                    combinedPresentation.setImageViewBitmap(R.id.logo, bitmap)

                    val datasetBuilder = Dataset.Builder()
                        .setValue(usernameField!!, AutofillValue.forText(username), combinedPresentation)
                        .setValue(passwordField!!, AutofillValue.forText(password), combinedPresentation)
                    datasets.add(datasetBuilder.build())
                }

                val sharedPreferences = getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putBoolean("skipPinLaunch", true).apply()
                val showAllPasswordsIntent = Intent()
                showAllPasswordsIntent.setClassName("com.tbrkl.tcmanager", "com.tbrkl.tcmanager.PinFingerprintActivity")
                showAllPasswordsIntent.putExtra("servicePackageName", packageNameService)
                showAllPasswordsIntent.putExtra("serviceAppName", getAppNameFromPackageName(packageNameService, this))
                showAllPasswordsIntent.putExtra("action", "showAllPass")

                val showAllPasswordsPendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    showAllPasswordsIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )


                val showAllPasswordsPresentation = RemoteViews(packageName, R.layout.autofill_item)
                showAllPasswordsPresentation.setTextViewText(R.id.username, "Tout afficher")
                showAllPasswordsPresentation.setTextViewText(R.id.password, "")
                showAllPasswordsPresentation.setImageViewBitmap(R.id.logo, myAppBitmap)

                val showAllPasswordsDataset = Dataset.Builder()
                    .setValue(usernameField!!, AutofillValue.forText(""), showAllPasswordsPresentation)
                    .setValue(passwordField!!, AutofillValue.forText(""), showAllPasswordsPresentation)
                    .setAuthentication(showAllPasswordsPendingIntent.intentSender)
                    .build()

                datasets.add(showAllPasswordsDataset)
                datasets.forEach { fillResponseBuilder.addDataset(it) }

                callback.onSuccess(fillResponseBuilder.build())

            } else {

                callback.onFailure("Champs de connexion non trouvés.")
            }
        }
    }


    private fun getAppNameFromPackageName(packageName: String, context: Context): String {
        return try {
            val packageManager = context.packageManager
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            val appName = packageManager.getApplicationLabel(applicationInfo).toString()
            appName
        } catch (e: PackageManager.NameNotFoundException) {
            packageName
        }
    }



    private fun loadPasswords(servicePackage: String, onComplete: () -> Unit) {
        passwordList.clear()
        val serviceName = getAppNameFromPackageName(servicePackage, this)

        CoroutineScope(Dispatchers.IO).launch {
            val database = PasswordDatabase.getDatabase(this@MyAutofillService).passwordDao()
            val passwords = database.getAllPasswords()

            for (password in passwords) {
                if (password.application == servicePackage || password.name.contains(serviceName, true)) {
                    passwordList.add(password)
                }
            }

            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }




    override fun onSaveRequest(
        request: SaveRequest,
        callback: SaveCallback
    ) {}


}