package com.tcmanager

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.SearchView
import android.widget.TextView
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import android.graphics.Paint
import android.view.WindowManager
import android.widget.CheckBox
import android.widget.Spinner
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.codec.digest.DigestUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException


class MainActivity : AppCompatActivity(), PasswordClickListener {

    private var passwordList: MutableList<Password> = mutableListOf()
    private var passwordListLow: MutableList<Password> = mutableListOf()
    private var passwordListCompromised: MutableList<Password> = mutableListOf()
    private var passwordListReused: MutableList<Password> = mutableListOf()
    private var passwordListFull: MutableList<Password> = mutableListOf()

    private lateinit var adapter: PasswordAdapter
    private lateinit var adapterLow: PasswordAdapter
    private lateinit var adapterReused: PasswordAdapter
    private lateinit var adapterCompromised: PasswordAdapter


    private lateinit var btnAdd: Button
    private lateinit var txtNothing: TextView


    private lateinit var progressCharge: ProgressBar

    private lateinit var searchView: SearchView
    private lateinit var bar: View

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar

    private lateinit var analysisLayout: RelativeLayout
    private lateinit var baseLayout: RelativeLayout



    private lateinit var recyclerView: RecyclerView
    private lateinit var recyclerViewLow: RecyclerView
    private lateinit var recyclerViewReused: RecyclerView
    private lateinit var recyclerViewCompromised: RecyclerView

    private lateinit var relativeLow: RelativeLayout
    private lateinit var relativeReused: RelativeLayout
    private lateinit var relativeCompromised: RelativeLayout

    private lateinit var txtLow: TextView
    private lateinit var txtReused: TextView
    private lateinit var txtCompromised: TextView

    private lateinit var layoutChargeAnalysis: RelativeLayout
    private lateinit var progressChargeAnalysis: ProgressBar
    private lateinit var txtChargeAnalysis: TextView

    private var lowShowing = true
    private var reusedShowing = true
    private var compromisedShowing = true

    private lateinit var txtCheck: TextView
    private var passCount = passwordList.size


    private lateinit var bottomNavigation: BottomNavigationView
    private var selectedItemId: Int = R.id.navigation_passwords


    private var isFiltered = false
    private var isOnlyFavorite = false
    private var isInAnalysis = false
    private var isAnalysed = false





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        //window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        recyclerView = findViewById(R.id.recycler_view)
        recyclerViewLow = findViewById(R.id.recycler_view_low)
        recyclerViewReused = findViewById(R.id.recycler_view_reused)
        recyclerViewCompromised = findViewById(R.id.recycler_view_compromised)

        recyclerViewLow.isNestedScrollingEnabled = false
        recyclerViewReused.isNestedScrollingEnabled = false
        recyclerViewCompromised.isNestedScrollingEnabled = false


        searchView = findViewById(R.id.search_bar)
        bar = findViewById(R.id.bar)
        btnAdd = findViewById(R.id.btn_add)
        txtNothing = findViewById(R.id.txt_nothing)
        progressCharge = findViewById(R.id.progress_charge)
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        analysisLayout = findViewById(R.id.layout_analysis)
        baseLayout = findViewById(R.id.layout_base)


        supportActionBar?.title = "Mes mots de passe"
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_menu_24)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        layoutChargeAnalysis = findViewById(R.id.layout_charge_analysis)
        progressChargeAnalysis = findViewById(R.id.progress_charge_analysis)
        txtChargeAnalysis = findViewById(R.id.txt_loading_analysis)

        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        bottomNavigation = findViewById(R.id.navigation)


        txtLow = findViewById(R.id.txt_low)
        txtCompromised = findViewById(R.id.txt_compromised)
        txtReused = findViewById(R.id.txt_reused)

        relativeLow = findViewById(R.id.relative_low)
        relativeReused = findViewById(R.id.relative_reused)
        relativeCompromised = findViewById(R.id.relative_compromised)

        adapter = PasswordAdapter(passwordList, this, false)
        adapterLow = PasswordAdapter(passwordListLow, this, false)
        adapterReused = PasswordAdapter(passwordListReused, this, false)
        adapterCompromised = PasswordAdapter(passwordListCompromised, this, false)

        txtCheck = findViewById(R.id.txt_check)

        verifEmpty()



        val layoutManager = LinearLayoutManager(this@MainActivity)
        val layoutManagerLow = LinearLayoutManager(this@MainActivity)
        val layoutManagerCompromised = LinearLayoutManager(this@MainActivity)
        val layoutManagerReused = LinearLayoutManager(this@MainActivity)


        recyclerView.layoutManager = layoutManager
        recyclerViewCompromised.layoutManager = layoutManagerCompromised
        recyclerViewLow.layoutManager = layoutManagerLow
        recyclerViewReused.layoutManager = layoutManagerReused

        recyclerViewCompromised.adapter = adapterCompromised
        recyclerViewLow.adapter = adapterLow
        recyclerViewReused.adapter = adapterReused

        recyclerView.adapter = adapter


        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            private val paint = Paint()
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (direction == ItemTouchHelper.LEFT) {
                    favoriteItem(position)
                } else if (direction == ItemTouchHelper.RIGHT) {

                    deleteItem(position)
                }
            }


            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)

                val itemView = viewHolder.itemView
                val paint = Paint().apply { color = Color.WHITE }
                val iconWidth = 100
                val iconHeight = 100

                val deleteIcon = ContextCompat.getDrawable(viewHolder.itemView.context, R.drawable.baseline_delete_forever_24)?.apply {
                    setBounds(0, 0, iconWidth, iconHeight)
                }
                deleteIcon?.setTint(resources.getColor(R.color.white))
                val archiveIcon = ContextCompat.getDrawable(viewHolder.itemView.context, R.drawable.baseline_star_border_white_24)?.apply {
                    setBounds(0, 0, iconWidth, iconHeight)
                }

                if (dX > 0) {
                    paint.color = ContextCompat.getColor(viewHolder.itemView.context, R.color.red_dark)
                    c.drawRect(
                        itemView.left.toFloat(),
                        itemView.top.toFloat(),
                        itemView.left + dX,
                        itemView.bottom.toFloat(),
                        paint
                    )
                    deleteIcon?.let {
                        it.setBounds(
                            itemView.left + iconWidth,
                            itemView.top + (itemView.height - iconHeight) / 2,
                            itemView.left + iconWidth * 2,
                            itemView.bottom - (itemView.height - iconHeight) / 2
                        )
                        it.draw(c)
                    }
                } else if (dX < 0) {
                    paint.color = ContextCompat.getColor(viewHolder.itemView.context, R.color.yellow)
                    c.drawRect(
                        itemView.right + dX,
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        itemView.bottom.toFloat(),
                        paint
                    )
                    archiveIcon?.let {
                        it.setBounds(
                            itemView.right - iconWidth * 2,
                            itemView.top + (itemView.height - iconHeight) / 2,
                            itemView.right - iconWidth,
                            itemView.bottom - (itemView.height - iconHeight) / 2
                        )
                        it.draw(c)
                    }
                }
            }

        }



        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)


        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, R.string.navigation_drawer_close, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_passwords -> {
                    bottomNavigation.menu.findItem(R.id.navigation_passwords).isChecked = true
                    showAll()
                    verifEmpty()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_favorites -> {
                    bottomNavigation.menu.findItem(R.id.navigation_favorites).isChecked = true
                    showFavorites()
                    verifEmpty()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.navigation_analysis -> {
                    bottomNavigation.menu.findItem(R.id.navigation_analysis).isChecked = true
                    showAnalysis()
                    verifEmpty()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_settings -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    val intent = Intent(this@MainActivity, SettingsActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(R.anim.animate_slide_in_left, R.anim.animate_slide_out_left)
                    true
                }
                else -> false
            }
        }

        bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_passwords -> {
                    showAll()
                    verifEmpty()
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.navigation_favorites -> {
                    showFavorites()
                    verifEmpty()
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.navigation_analysis -> {
                    showAnalysis()
                    verifEmpty()
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.navigation_settings -> {
                    val i = Intent(this@MainActivity, SettingsActivity::class.java)
                    startActivity(i)
                    overridePendingTransition(R.anim.animate_slide_in_left, R.anim.animate_slide_out_left)
                    bottomNavigation.menu.findItem(selectedItemId).isChecked = true
                    return@setOnNavigationItemSelectedListener false
                }


            }
            false
        }


        btnAdd.setOnClickListener {
            val i = Intent(this@MainActivity, AddPasswordActivity::class.java)
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_top, R.anim.animate_slide_out_top)
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterPasswords(newText ?: "", "search")
                return true
            }
        })

        txtReused.setOnClickListener {
            toggleVisibility(reusedShowing, recyclerViewReused, txtReused)

            reusedShowing = !compromisedShowing

        }

        txtCompromised.setOnClickListener {
            toggleVisibility(compromisedShowing, recyclerViewCompromised, txtCompromised)
            compromisedShowing = !compromisedShowing
        }

        txtLow.setOnClickListener {
            toggleVisibility(lowShowing, recyclerViewLow, txtLow)
            lowShowing = !lowShowing
        }


    }


    private fun loadPasswords() {
        startLoading()
        passwordList.clear()

        val database = PasswordDatabase.getDatabase(this).passwordDao()

        CoroutineScope(Dispatchers.IO).launch {
            val passwords = database.getAllPasswords()

            withContext(Dispatchers.Main) {
                passwordList.addAll(passwords)
                passwordListFull.clear()
                passwordListFull.addAll(passwordList)

                if (isFiltered) {
                    sortFavoritesFirst()
                } else {
                    cancelSort()
                }
                if (isOnlyFavorite) {
                    showFavorites()
                } else if (isInAnalysis) {
                    showAnalysis()
                }

                verifEmpty()
                stopLoading()
                passCount = passwordList.size
            }
        }
    }



    private fun filterPasswords(query: String, action: String) {
        val favorites = passwordListFull.filter { it.favorite }.sortedBy { it.name }
        val filteredList = if (query.isEmpty()) {
            if (isOnlyFavorite){
                favorites
            }
            else{
                passwordListFull
            }
        } else {
            if (isOnlyFavorite){
                favorites.filter {
                    it.name.contains(query, ignoreCase = true)
                }.toMutableList()
            }
            else{
                passwordListFull.filter {
                    it.name.contains(query, ignoreCase = true)
                }.toMutableList()
            }

        }


        passwordList.clear()
        passwordList.addAll(filteredList)

        if (action != "search"){
            verifEmpty()
        }

        adapter.notifyDataSetChanged()

    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun deleteItem(position: Int) {
        val deletedItem = passwordList[position]
        val passName = deletedItem.name

        // Construire une boîte de dialogue de confirmation
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Supprimer $passName")
            .setMessage("Êtes-vous sûr de vouloir supprimer les informations de connexion pour $passName ?")
            .setPositiveButton("Oui") { _, _ ->

                GlobalScope.launch {
                    val passwordDao = PasswordDatabase.getDatabase(this@MainActivity).passwordDao()
                    passwordDao.deletePassword(deletedItem)

                    runOnUiThread {
                        showSnackBar("$passName a été supprimé", 500)
                        passwordList.removeAt(position)
                        adapter.notifyItemRemoved(position)
                    }
                }

            }
            .setNegativeButton("Non") { dialog, _ ->
                adapter.notifyItemChanged(position)
                dialog.dismiss()
            }
            .setOnCancelListener {
                adapter.notifyItemChanged(position)
            }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val backgroundColor = ContextCompat.getColor(this, R.color.third)
            dialog.window?.decorView?.setBackgroundColor(backgroundColor)
        }
        dialog.show()
    }


    private fun favoriteItem(position: Int) {
        val favoriteItem = passwordList[position]
        val passName = favoriteItem.name

        favoriteItem.favorite = !favoriteItem.favorite

        GlobalScope.launch {
            val passwordDao = PasswordDatabase.getDatabase(this@MainActivity).passwordDao()
            passwordDao.updatePassword(favoriteItem)
        }

        if (favoriteItem.favorite) {
            showSnackBar("$passName a été ajouté aux favoris", 500)
        } else {
            showSnackBar("$passName a été retiré des favoris", 500)
        }

        adapter.notifyItemChanged(position)

        if (isFiltered) {
            sortFavoritesFirst()
        }
        if (isOnlyFavorite) {
            showFavorites()
        }
    }


    override fun onArticleClick(password: Password) {
        val i = Intent(this@MainActivity, ViewPasswordActivity::class.java)
        i.putExtra("name", password.name)
        i.putExtra("password", password.password)
        i.putExtra("url", password.url)
        i.putExtra("date", password.date)
        i.putExtra("username", password.username)
        i.putExtra("note", password.note)
        i.putExtra("favorite", password.favorite)
        i.putExtra("id", password.id)
        i.putExtra("application", password.application)

        startActivity(i)
        overridePendingTransition(R.anim.animate_slide_in_left, R.anim.animate_slide_out_left)
    }

    private fun sortFavoritesFirst() {
        val favorites = passwordList.filter { it.favorite }.sortedBy { it.name }
        val nonFavorites = passwordList.filterNot { it.favorite }.sortedBy { it.name }

        passwordList.clear()
        passwordList.addAll(favorites + nonFavorites)
        verifEmpty()
        adapter.notifyDataSetChanged()
    }

    private fun showAnalysis() {

        showLayout(analysisLayout, baseLayout)
        supportActionBar?.title = "Analyse"
        txtCheck.text = if (passCount <= 1) "Votre mot de passe a été vérifié" else "Vos $passCount mots de passe ont été vérifiés"
        selectedItemId = R.id.navigation_analysis
        isOnlyFavorite = false
        isInAnalysis = true

        if (!isAnalysed) {
            isAnalysed = true
            startLoadingAnalysis()
            lifecycleScope.launch {
                processPasswords()
                stopLoadingAnalysis()

            }
        }
    }



    private fun showLayout(new: RelativeLayout, old : RelativeLayout){
        new.visibility = View.VISIBLE
        old.visibility = View.GONE
    }

    private fun showFavorites() {
        showLayout(baseLayout, analysisLayout)
        supportActionBar?.title = "Mes favoris"
        selectedItemId = R.id.navigation_favorites
        isOnlyFavorite = true
        isInAnalysis = false
        val favorites = passwordListFull.filter { it.favorite }.sortedBy { it.name }
        passwordList.clear()
        passwordList.addAll(favorites)
        verifEmpty()
        adapter.notifyDataSetChanged()
    }

    private fun showAll() {
        showLayout(baseLayout, analysisLayout)
        supportActionBar?.title = "Mes mots de passe"
        isOnlyFavorite = false
        isInAnalysis = false
        selectedItemId = R.id.navigation_passwords
        val all = passwordListFull.sortedBy { it.name }
        passwordList.clear()
        passwordList.addAll(all)
        adapter.notifyDataSetChanged()
    }


    private fun cancelSort() {
        passwordList.sortBy { it.name }
        verifEmpty()
        adapter.notifyDataSetChanged()
    }

    private fun verifEmpty(){
        if (passwordList.isNotEmpty()) {
            txtNothing.visibility = View.GONE
            searchView.visibility = View.VISIBLE
            bar.visibility = View.VISIBLE
        } else {
            txtNothing.visibility = View.VISIBLE
            searchView.visibility = View.GONE
            bar.visibility = View.GONE
        }

    }

    suspend fun isPasswordCompromised(password: String): Boolean {
        val sha1Hash = DigestUtils.sha1Hex(password).toUpperCase()
        val prefix = sha1Hash.substring(0, 5)
        val suffix = sha1Hash.substring(5)
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("https://api.pwnedpasswords.com/range/$prefix")
            .build()

        return withContext(Dispatchers.IO) {
            try {
                val response = client.newCall(request).execute()
                val body = response.body?.string() ?: ""
                body.lines().any { line ->
                    val parts = line.split(":")
                    parts[0] == suffix
                }
            } catch (e: IOException) {
                showSnackBar("Erreur lors de la vérification du mot de passe: ${e.message}", Snackbar.LENGTH_SHORT)
                false
            }
        }
    }

    suspend fun processPasswords() {
        val passwordReuseCount = mutableMapOf<String, Int>()
        var crtCount = 1
        val passwordsCopy = ArrayList(passwordList)
        passwordsCopy.forEach { pass ->
            txtChargeAnalysis.text = "Vérification des mots de passe ($crtCount / $passCount)"
            val isCompromised = isPasswordCompromised(pass.password)

            val currentCount = passwordReuseCount.getOrDefault(pass.password, 0)
            passwordReuseCount[pass.password] = currentCount + 1

            val isWeak = isPasswordWeak(pass.password)

            if (isCompromised) {
                passwordListCompromised.add(pass)
            }

            if (currentCount + 1 > 1) {
                passwordListReused.add(pass)
            }

            if (isWeak) {
                passwordListLow.add(pass)
            }
            crtCount++
        }

        updateUI()
    }

    fun updateUI() {
        if (passwordListCompromised.isEmpty()) {
            relativeCompromised.visibility = View.GONE
        } else {
            txtCompromised.text = "${txtCompromised.text} (${passwordListCompromised.count()})"
            relativeCompromised.visibility = View.VISIBLE
        }
        adapterCompromised.notifyDataSetChanged()

        if (passwordListReused.isEmpty()) {
            relativeReused.visibility = View.GONE
        } else {
            txtReused.text = "${txtReused.text} (${passwordListReused.count()})"
            relativeReused.visibility = View.VISIBLE
        }
        adapterReused.notifyDataSetChanged()

        if (passwordListLow.isEmpty()) {
            relativeLow.visibility = View.GONE
        } else {
            txtLow.text = "${txtLow.text} (${passwordListLow.count()})"
            relativeLow.visibility = View.VISIBLE
        }
        adapterLow.notifyDataSetChanged()
    }

    private fun isPasswordWeak(password: String): Boolean {
        if (password.length < 8) return true
        if (!password.any { it.isDigit() }) return true
        if (!password.any { it.isUpperCase() }) return true
        if (!password.any { it.isLowerCase() }) return true
        if (!password.any { "!@#\$%^&*()_+".contains(it) }) return true

        return false
    }




    private fun showFilterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_filters, null)

        val passwordSortSpinner = dialogView.findViewById<Spinner>(R.id.password_sort_spinner)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.spinner_category)

        val low = dialogView.findViewById<CheckBox>(R.id.checkbox_low)
        val reused = dialogView.findViewById<CheckBox>(R.id.checkbox_reused)
        val compromised = dialogView.findViewById<CheckBox>(R.id.checkbox_compromised)
        val securised = dialogView.findViewById<CheckBox>(R.id.checkbox_securised)

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Options d'affichage")
            .setPositiveButton("Trier") { dialog, _ ->
                val selectedPasswordSort = passwordSortSpinner.selectedItem.toString()
                val selectedCategory = categorySpinner.selectedItem.toString()
                val isLowChecked = low.isChecked
                val isReusedChecked = reused.isChecked
                val isCompromisedChecked = compromised.isChecked
                val isSecurisedChecked = securised.isChecked



                dialog.dismiss()
            }
            .setNegativeButton("Retour") { dialog, _ ->
                dialog.cancel()
            }

        val dialog = builder.create()
        dialog.show()
    }

    private fun toggleVisibility(isShowing: Boolean, recyclerView: RecyclerView, txtView: TextView){
        recyclerView.visibility = if (isShowing) View.GONE else View.VISIBLE
        val drawableLeft = txtView.compoundDrawables[0]
        val arrowRight = ContextCompat.getDrawable(this, R.drawable.baseline_keyboard_arrow_right_24)
        val arrowDown = ContextCompat.getDrawable(this, R.drawable.baseline_keyboard_arrow_down_24)
        txtView.setCompoundDrawablesWithIntrinsicBounds(drawableLeft, null, if (isShowing) arrowRight else arrowDown, null)
    }


    private fun showSnackBar(message: String, duration: Int) {
        Snackbar.make(findViewById(android.R.id.content), message, duration).show()
    }

    private fun startLoading() {
        progressCharge.isIndeterminate = true
        progressCharge.visibility = View.VISIBLE
    }

    private fun stopLoading() {
        progressCharge.isIndeterminate = false
        progressCharge.visibility = View.GONE
    }

    private fun startLoadingAnalysis() {
        layoutChargeAnalysis.visibility = View.VISIBLE
        progressChargeAnalysis.isIndeterminate = true
        progressChargeAnalysis.visibility = View.VISIBLE
    }

    private fun stopLoadingAnalysis() {
        layoutChargeAnalysis.visibility = View.GONE
        progressChargeAnalysis.isIndeterminate = false
        progressChargeAnalysis.visibility = View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.settings_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.filter -> {
                showFilterDialog()
                return true
            }
            R.id.settings -> {
                val i = Intent(this@MainActivity, SettingsActivity::class.java)
                startActivity(i)
                overridePendingTransition(R.anim.animate_slide_in_left , R.anim.animate_slide_out_left)
                return true
            }
            android.R.id.home -> {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    drawerLayout.openDrawer(GravityCompat.START)
                }
                return true
            }

            else -> return super.onOptionsItemSelected(item)
        }
    }




    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }


    override fun onResume() {
        super.onResume()
        loadPasswords()
    }
}
