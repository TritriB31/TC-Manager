package com.tcmanager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.apache.commons.lang3.ObjectUtils.Null

class ViewPasswordActivity : AppCompatActivity() {
    private lateinit var txtPassword : TextView
    private lateinit var txtName : TextView
    private lateinit var txtDate : TextView
    private lateinit var imgLogo: ImageView
    private lateinit var txtUrl: TextView
    private lateinit var txtUsername: TextView
    private lateinit var txtNote: TextView

    private lateinit var relativePassword: RelativeLayout
    private lateinit var relativeUsername: RelativeLayout
    private lateinit var relativeUrl: RelativeLayout
    private lateinit var relativeNote: RelativeLayout

    private lateinit var btnShowPass: ImageView
    private lateinit var btnHidePass: ImageView

    private lateinit var btnEditPassword: RelativeLayout
    private lateinit var btnEditPassword2: Button

    private val logoMap = initializeLogoMap()

    private var originalPass: String = ""

    private var isFavorite = false
    private var id = 0
    private var isEnterEdit = false





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_password)
        //window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        txtPassword = findViewById(R.id.txt_password)
        txtName = findViewById(R.id.txt_name)
        txtUsername = findViewById(R.id.txt_username)
        txtNote = findViewById(R.id.txt_note)
        txtUrl = findViewById(R.id.txt_url)
        txtDate = findViewById(R.id.txt_date)
        imgLogo = findViewById(R.id.img_logo)

        relativePassword = findViewById(R.id.relative_password)
        relativeNote = findViewById(R.id.relative_note)
        relativeUsername = findViewById(R.id.relative_username)
        relativeUrl = findViewById(R.id.relative_url)

        btnHidePass = findViewById(R.id.visibility_off)
        btnShowPass = findViewById(R.id.visibility)

        btnEditPassword = findViewById(R.id.relative_edit)
        btnEditPassword2 = findViewById(R.id.btn_edit)

        btnShowPass.visibility = View.VISIBLE
        btnHidePass.visibility = View.GONE

        val name = intent.getStringExtra("name")
        val password = intent.getStringExtra("password")
        val url = intent.getStringExtra("url")
        val date = intent.getStringExtra("date")
        val username = intent.getStringExtra("username")
        val note = intent.getStringExtra("note")
        val application = intent.getStringExtra("application")
        id = intent.getIntExtra("id", 0)
        isFavorite = intent.getBooleanExtra("favorite", false)

        if (url.isNullOrBlank()){
            relativeUrl.visibility = View.GONE
        }

        if (note.isNullOrBlank()){
            relativeNote.visibility = View.GONE
        }

        originalPass = password!!

        hideAndShowPass(password)
        txtName.text = name
        txtUrl.text = url
        txtUsername.text = username
        txtNote.text = note
        txtDate.text = "Crée le $date"
        supportActionBar?.title = name

        val logoUrl = logoMap[name]


        if (logoUrl != null) {
            Glide.with(this@ViewPasswordActivity)
                .load(logoUrl)
                .placeholder(R.drawable.baseline_service_24)
                .error(R.drawable.baseline_service_24)
                .into(imgLogo)
        } else {
            imgLogo.setImageResource(R.drawable.baseline_service_24)
        }

        btnEditPassword.setOnClickListener {
            isEnterEdit = true
            val i = Intent(this@ViewPasswordActivity, AddPasswordActivity::class.java)
            i.putExtra("name", name)
            i.putExtra("password", password)
            i.putExtra("url", url)
            i.putExtra("username", username)
            i.putExtra("note", note)
            i.putExtra("application", application)
            i.putExtra("id", id)
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_top, R.anim.animate_slide_out_top)
            finish()
        }

        btnEditPassword2.setOnClickListener {
            isEnterEdit = true
            val i = Intent(this@ViewPasswordActivity, AddPasswordActivity::class.java)
            i.putExtra("name", name)
            i.putExtra("password", password)
            i.putExtra("url", url)
            i.putExtra("username", username)
            i.putExtra("note", note)
            i.putExtra("application", application)
            i.putExtra("id", id)
            startActivity(i)
            overridePendingTransition(R.anim.animate_slide_in_top, R.anim.animate_slide_out_top)
            finish()
        }

        setupCopyToClipboardListener(relativePassword, "password", password, "Mot de passe copié dans le presse-papier")
        setupCopyToClipboardListener(relativeUsername, "username", username ?: "", "Identifiant copié dans le presse-papier")
        setupCopyToClipboardListener(relativeNote, "note", note ?: "", "Notes copiées dans le presse-papier")
        setupCopyToClipboardListener(relativeUrl, "url", url ?: "", "Site web copié dans le presse-papier")



        btnHidePass.setOnClickListener {
            hideAndShowPass(password)
        }
        btnShowPass.setOnClickListener {
            showPass()
        }


    }

    private fun setupCopyToClipboardListener(view: View, label: String, text: String, message: String) {
        view.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard.setPrimaryClip(clip)

            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                showSnackBar(message)
            }
        }
    }

    private fun hideAndShowPass(pass: String) {
        btnShowPass.visibility = View.VISIBLE
        btnHidePass.visibility = View.GONE
        txtPassword.text = "*".repeat(pass.length)
    }

    private fun showPass() {
        btnShowPass.visibility = View.GONE
        btnHidePass.visibility = View.VISIBLE
        txtPassword.text = originalPass
    }

    private fun initializeLogoMap(): Map<String, String> {
        return mapOf(
            "Facebook" to generateLogoUrl("facebook.com"),
            "Twitter" to generateLogoUrl("twitter.com"),
            "Instagram" to generateLogoUrl("instagram.com"),
            "LinkedIn" to generateLogoUrl("linkedin.com"),
            "Snapchat" to generateLogoUrl("snapchat.com"),
            "WhatsApp" to generateLogoUrl("whatsapp.com"),
            "WeChat" to generateLogoUrl("wechat.com"),
            "TikTok" to generateLogoUrl("tiktok.com"),
            "Reddit" to generateLogoUrl("reddit.com"),
            "Pinterest" to generateLogoUrl("pinterest.com"),
            "Tumblr" to generateLogoUrl("tumblr.com"),
            "Discord" to generateLogoUrl("discord.com"),
            "Skype" to generateLogoUrl("skype.com"),
            "Zoom" to generateLogoUrl("zoom.us"),
            "Netflix" to generateLogoUrl("netflix.com"),
            "Hulu" to generateLogoUrl("hulu.com"),
            "Disney+" to generateLogoUrl("disneyplus.com"),
            "YouTube" to generateLogoUrl("youtube.com"),
            "Spotify" to generateLogoUrl("spotify.com"),
            "Apple Music" to generateLogoUrl("music.apple.com"),
            "Deezer" to generateLogoUrl("deezer.com"),
            "Tidal" to generateLogoUrl("tidal.com"),
            "SoundCloud" to generateLogoUrl("soundcloud.com"),
            "Pandora" to generateLogoUrl("pandora.com"),
            "Google Drive" to generateLogoUrl("drive.google.com"),
            "Dropbox" to generateLogoUrl("dropbox.com"),
            "OneDrive" to generateLogoUrl("onedrive.live.com"),
            "iCloud" to generateLogoUrl("icloud.com"),
            "Box" to generateLogoUrl("box.com"),
            "Mega" to generateLogoUrl("mega.nz"),
            "pCloud" to generateLogoUrl("pcloud.com"),
            "PayPal" to generateLogoUrl("paypal.com"),
            "Stripe" to generateLogoUrl("stripe.com"),
            "Square" to generateLogoUrl("squareup.com"),
            "Venmo" to generateLogoUrl("venmo.com"),
            "Cash App" to generateLogoUrl("cash.app"),
            "TransferWise" to generateLogoUrl("wise.com"),
            "Revolut" to generateLogoUrl("revolut.com"),
            "N26" to generateLogoUrl("n26.com"),
            "Monzo" to generateLogoUrl("monzo.com"),
            "Chime" to generateLogoUrl("chime.com"),
            "Robinhood" to generateLogoUrl("robinhood.com"),
            "E*TRADE" to generateLogoUrl("etrade.com"),
            "Amazon" to generateLogoUrl("amazon.com"),
            "eBay" to generateLogoUrl("ebay.com"),
            "Alibaba" to generateLogoUrl("alibaba.com"),
            "Etsy" to generateLogoUrl("etsy.com"),
            "Shopify" to generateLogoUrl("shopify.com"),
            "Walmart" to generateLogoUrl("walmart.com"),
            "Target" to generateLogoUrl("target.com"),
            "Best Buy" to generateLogoUrl("bestbuy.com"),
            "Rakuten" to generateLogoUrl("rakuten.com"),
            "Flipkart" to generateLogoUrl("flipkart.com"),
            "Coursera" to generateLogoUrl("coursera.org"),
            "Udemy" to generateLogoUrl("udemy.com"),
            "Khan Academy" to generateLogoUrl("khanacademy.org"),
            "edX" to generateLogoUrl("edx.org"),
            "Skillshare" to generateLogoUrl("skillshare.com"),
            "Duolingo" to generateLogoUrl("duolingo.com"),
            "Rosetta Stone" to generateLogoUrl("rosettastone.com"),
            "LinkedIn Learning" to generateLogoUrl("linkedin.com/learning"),
            "Steam" to generateLogoUrl("store.steampowered.com"),
            "Epic Games Store" to generateLogoUrl("epicgames.com"),
            "PlayStation Network" to generateLogoUrl("playstation.com"),
            "Xbox Live" to generateLogoUrl("xbox.com"),
            "Nintendo eShop" to generateLogoUrl("nintendo.com/eshop"),
            "Origin" to generateLogoUrl("origin.com"),
            "Blizzard Battle.net" to generateLogoUrl("battle.net"),
            "GOG" to generateLogoUrl("gog.com"),
            "itch.io" to generateLogoUrl("itch.io"),
            "Riot Games" to generateLogoUrl("riotgames.com"),
            "Ubisoft Connect" to generateLogoUrl("ubisoft.com"),
            "Microsoft Office 365" to generateLogoUrl("office.com"),
            "Google Workspace" to generateLogoUrl("workspace.google.com"),
            "Trello" to generateLogoUrl("trello.com"),
            "Asana" to generateLogoUrl("asana.com"),
            "Slack" to generateLogoUrl("slack.com"),
            "Notion" to generateLogoUrl("notion.so"),
            "Evernote" to generateLogoUrl("evernote.com"),
            "Todoist" to generateLogoUrl("todoist.com"),
            "Monday.com" to generateLogoUrl("monday.com"),
            "Basecamp" to generateLogoUrl("basecamp.com"),
            "Uber" to generateLogoUrl("uber.com"),
            "Lyft" to generateLogoUrl("lyft.com"),
            "Airbnb" to generateLogoUrl("airbnb.com"),
            "Booking.com" to generateLogoUrl("booking.com"),
            "Expedia" to generateLogoUrl("expedia.com"),
            "TripAdvisor" to generateLogoUrl("tripadvisor.com"),
            "Kayak" to generateLogoUrl("kayak.com"),
            "Skyscanner" to generateLogoUrl("skyscanner.net"),
            "Trainline" to generateLogoUrl("trainline.com"),
            "BlaBlaCar" to generateLogoUrl("blablacar.com"),
            "MyFitnessPal" to generateLogoUrl("myfitnesspal.com"),
            "Fitbit" to generateLogoUrl("fitbit.com"),
            "Strava" to generateLogoUrl("strava.com"),
            "Nike Training Club" to generateLogoUrl("nike.com"),
            "Headspace" to generateLogoUrl("headspace.com"),
            "Calm" to generateLogoUrl("calm.com"),
            "Peloton" to generateLogoUrl("onepeloton.com"),
            "The New York Times" to generateLogoUrl("nytimes.com"),
            "BBC" to generateLogoUrl("bbc.com"),
            "CNN" to generateLogoUrl("cnn.com"),
            "The Guardian" to generateLogoUrl("theguardian.com"),
            "Reuters" to generateLogoUrl("reuters.com"),
            "Bloomberg" to generateLogoUrl("bloomberg.com"),
            "Al Jazeera" to generateLogoUrl("aljazeera.com"),
            "Fox News" to generateLogoUrl("foxnews.com"),
            "NPR" to generateLogoUrl("npr.org"),
            "Stack Overflow" to generateLogoUrl("stackoverflow.com"),
            "GitHub" to generateLogoUrl("github.com"),
            "GitLab" to generateLogoUrl("gitlab.com"),
            "Bitbucket" to generateLogoUrl("bitbucket.org"),
            "Quora" to generateLogoUrl("quora.com"),
            "Medium" to generateLogoUrl("medium.com"),
            "Canva" to generateLogoUrl("canva.com"),
            "Adobe Creative Cloud" to generateLogoUrl("adobe.com/creativecloud"),
            "Hootsuite" to generateLogoUrl("hootsuite.com"),
            "Buffer" to generateLogoUrl("buffer.com"),
            "Mailchimp" to generateLogoUrl("mailchimp.com"),
            "SurveyMonkey" to generateLogoUrl("surveymonkey.com")
        )
    }

    private fun generateLogoUrl(serviceDomain: String): String {
        val token = "pk_INA8X4DETWuZwNW9N1fjdA"
        return "https://img.logo.dev/$serviceDomain?token=$token&size=200&format=png"
    }


    private fun showSnackBar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.view_pass_menu, menu)

        val iconStar = if (isFavorite) R.drawable.baseline_star_24 else R.drawable.baseline_star_border_24
        val menuItem = menu?.findItem(R.id.favorites)
        menuItem?.icon = ContextCompat.getDrawable(this, iconStar)

        return true
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.favorites -> {

                val passName = txtName.text.toString()
                GlobalScope.launch {
                    val passwordDao = PasswordDatabase.getDatabase(this@ViewPasswordActivity).passwordDao()
                    val passwordItem = passwordDao.getPasswordById(id)

                    if (passwordItem != null) {
                        passwordItem.favorite = !passwordItem.favorite
                        passwordDao.updatePassword(passwordItem)
                        runOnUiThread {
                            if (passwordItem.favorite) {
                                item.setIcon(R.drawable.baseline_star_24)
                                showSnackBar("$passName a été ajouté aux favoris")
                            } else {
                                item.setIcon(R.drawable.baseline_star_border_24)
                                showSnackBar("$passName a été retiré des favoris")
                            }
                        }
                    }
                }



                return true

            }
            R.id.share -> {
                showSnackBar("Identité partagée")
                return true
            }
            R.id.delete -> {
                showSnackBar("Identité supprimée")
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun finish() {
        super.finish()
        if (!isEnterEdit){
            overridePendingTransition(R.anim.animate_slide_in_right, R.anim.animate_slide_out_right)

        }
    }

    override fun onBackPressed() {
        finish()
    }


}