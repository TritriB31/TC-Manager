package com.tcmanager

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

interface PasswordClickListener {
    fun onArticleClick(password: Password)
}

class PasswordAdapter(
    private val passwordList: MutableList<Password>,
    private val itemClickListener: PasswordClickListener,
    private val hideFavorite: Boolean
) : RecyclerView.Adapter<PasswordAdapter.ViewHolder>() {
    private val logoMap = initializeLogoMap()
    var selectedItemPosition = RecyclerView.NO_POSITION
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val serviceName: TextView = itemView.findViewById(R.id.service_name)
        val serviceInfo: TextView = itemView.findViewById(R.id.service_info)
        val serviceLogo: ImageView = itemView.findViewById(R.id.service_logo)
        val favoriteLogo: ImageView = itemView.findViewById(R.id.favorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.password_layout, parent, false)
        return ViewHolder(view).apply {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    selectedItemPosition = position
                    itemClickListener.onArticleClick(passwordList[position])
                }
            }
        }
    }


    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentPassword = passwordList[position]



        holder.serviceName.text = currentPassword.name
        holder.serviceInfo.text = currentPassword.username

        val title = currentPassword.name.replace(Regex("[.#$\\[\\]]"), "-")
        val socialMediaName = socialMediaNames.find { title.contains(it, ignoreCase = true) }
        val finalName = socialMediaName ?: currentPassword.name

        val logoUrl = logoMap[finalName]

        if (logoUrl != null) {
            Glide.with(holder.itemView.context)
                .load(logoUrl)
                .placeholder(R.drawable.baseline_service_24)
                .error(R.drawable.baseline_service_24)
                .into(holder.serviceLogo)
        } else {
            holder.serviceLogo.setImageResource(R.drawable.baseline_service_24)
        }

        if (currentPassword.favorite){
            if (hideFavorite) {
                holder.favoriteLogo.visibility = View.GONE
            } else {
                holder.favoriteLogo.visibility = if (currentPassword.favorite) View.VISIBLE else View.GONE
            }
        }else{
            holder.favoriteLogo.visibility = View.GONE
        }


    }

    override fun getItemCount(): Int {
        return passwordList.size
    }

    private val socialMediaNames = listOf(
        "Facebook",
        "Twitter",
        "Instagram",
        "LinkedIn",
        "Snapchat",
        "WhatsApp",
        "Telegram",
        "WeChat",
        "TikTok",
        "Reddit",
        "Pinterest",
        "Tumblr",
        "Discord",
        "Skype",
        "Zoom",
        "Netflix",
        "Hulu",
        "Disney+",
        "HBO Max",
        "YouTube",
        "Spotify",
        "Apple Music",
        "Deezer",
        "Tidal",
        "SoundCloud",
        "Pandora",
        "Google Drive",
        "Dropbox",
        "OneDrive",
        "iCloud",
        "Box",
        "Mega",
        "pCloud",
        "PayPal",
        "Stripe",
        "Square",
        "Venmo",
        "Cash App",
        "TransferWise",
        "Revolut",
        "N26",
        "Monzo",
        "Chime",
        "Robinhood",
        "E*TRADE",
        "Amazon",
        "eBay",
        "Alibaba",
        "Etsy",
        "Shopify",
        "Walmart",
        "Target",
        "Best Buy",
        "Rakuten",
        "Flipkart",
        "Coursera",
        "Udemy",
        "Khan Academy",
        "edX",
        "Skillshare",
        "Duolingo",
        "Rosetta Stone",
        "LinkedIn Learning",
        "Steam",
        "Epic Games Store",
        "PlayStation Network",
        "Xbox Live",
        "Nintendo eShop",
        "Origin",
        "Blizzard Battle.net",
        "GOG",
        "itch.io",
        "Riot Games",
        "Ubisoft Connect",
        "Microsoft Office 365",
        "Google Workspace",
        "Trello",
        "Asana",
        "Slack",
        "Notion",
        "Evernote",
        "Todoist",
        "Monday.com",
        "Basecamp",
        "Uber",
        "Lyft",
        "Airbnb",
        "Booking.com",
        "Expedia",
        "TripAdvisor",
        "Kayak",
        "Skyscanner",
        "Trainline",
        "BlaBlaCar",
        "MyFitnessPal",
        "Fitbit",
        "Strava",
        "Nike Training Club",
        "Headspace",
        "Calm",
        "Peloton",
        "The New York Times",
        "BBC",
        "CNN",
        "The Guardian",
        "Reuters",
        "Bloomberg",
        "Al Jazeera",
        "Fox News",
        "NPR",
        "Stack Overflow",
        "GitHub",
        "GitLab",
        "Bitbucket",
        "Quora",
        "Medium",
        "Canva",
        "Adobe Creative Cloud",
        "Hootsuite",
        "Buffer",
        "Mailchimp",
        "SurveyMonkey",
        "Shopopop"
    )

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
            "SurveyMonkey" to generateLogoUrl("surveymonkey.com"),
            "Shopopop" to generateLogoUrl("shopopop.com")
        )
    }


    private fun generateLogoUrl(serviceDomain: String): String {
        val token = "pk_INA8X4DETWuZwNW9N1fjdA"
        return "https://img.logo.dev/$serviceDomain?token=$token&size=200&format=png"
    }
}
