package com.tcmanager

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.ResultReceiver
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShowAllPasswords : AppCompatActivity(), PasswordClickListener {

    private var passwordList: MutableList<Password> = mutableListOf()
    private var passwordListFavorite: MutableList<Password> = mutableListOf()
    private lateinit var adapter: PasswordAdapter
    private lateinit var adapterFavorite: PasswordAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var recyclerViewFavorite: RecyclerView
    private var servicePackageName = ""
    private var serviceAppName = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_all_passwords)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)


        supportActionBar?.title = "Comptes"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        recyclerView = findViewById(R.id.recycler_view)
        recyclerViewFavorite = findViewById(R.id.recycler_view_favorite)

        recyclerView.isNestedScrollingEnabled = false
        recyclerViewFavorite.isNestedScrollingEnabled = false

        adapter = PasswordAdapter(passwordList, this, false)
        adapterFavorite = PasswordAdapter(passwordListFavorite, this, true)

        val layoutManager = LinearLayoutManager(this@ShowAllPasswords)
        val layoutManagerFavorite = LinearLayoutManager(this@ShowAllPasswords)

        recyclerView.layoutManager = layoutManager
        recyclerViewFavorite.layoutManager = layoutManagerFavorite

        recyclerView.adapter = adapter
        recyclerViewFavorite.adapter = adapterFavorite

        servicePackageName = intent.getStringExtra("servicePackageName").toString()
        serviceAppName = intent.getStringExtra("serviceAppName").toString()



        loadPasswords()


    }

    private fun loadPasswords() {
        passwordList.clear()

        val database = PasswordDatabase.getDatabase(this).passwordDao()

        CoroutineScope(Dispatchers.IO).launch {
            val passwords = database.getAllPasswords()

            withContext(Dispatchers.Main) {
                passwordList.addAll(passwords)
                passwordListFavorite.clear()
                passwordListFavorite.addAll(passwords.filter { it.favorite })

                adapter.notifyDataSetChanged()
                adapterFavorite.notifyDataSetChanged()
            }
        }
    }


    override fun onArticleClick(password: Password) {
        val alertDialog = AlertDialog.Builder(this)
            .setMessage("Voulez-vous vraiment associer ce mot de passe à $serviceAppName ?")
            .setPositiveButton("Oui") { _, _ ->

                CoroutineScope(Dispatchers.IO).launch {
                    val database = PasswordDatabase.getDatabase(this@ShowAllPasswords).passwordDao()

                    val updatedPassword = password.copy(application = servicePackageName)
                    database.insertPassword(updatedPassword)
                    finish()

                }

            }
            .setNegativeButton("Non") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        alertDialog.show()
    }



    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)
    }

    override fun onPause() {
        super.onPause()
        val sharedPreferences = getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("skipPinLaunch", true).apply()
    }

    override fun onBackPressed() {
        finish()
    }
}