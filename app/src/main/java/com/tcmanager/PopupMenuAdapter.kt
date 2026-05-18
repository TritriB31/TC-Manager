
package com.tcmanager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

class PopupMenuAdapter(private val context: Context, private val items: List<String>) : BaseAdapter() {

    private val logoMap = initializeLogoMap()

    override fun getCount(): Int {
        return items.size
    }

    override fun getItem(position: Int): Any {
        return items[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.popup_item_layout, parent, false)
            holder = ViewHolder()
            holder.icon = view.findViewById(R.id.item_icon)
            holder.name = view.findViewById(R.id.item_name)
            holder.url = view.findViewById(R.id.item_url)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val item = items[position]
        holder.name.text = item
        holder.url.text = getServiceUrl(position)

        val serviceInfo = logoMap[item]

        if (serviceInfo != null) {
            holder.icon.setImageResource(serviceInfo.logoResId)
        } else {
            holder.icon.setImageResource(R.drawable.baseline_service_24)
        }

        return view
    }

    fun getServiceUrl(position: Int): String? {
        val item = items[position]
        return logoMap[item]?.url
    }

    fun getServiceLogo(position: Int): Int? {
        val item = items[position]
        val serviceInfo = logoMap[item]
        return serviceInfo?.logoResId ?: R.drawable.baseline_service_24
    }

    private class ViewHolder {
        lateinit var icon: ImageView
        lateinit var name: TextView
        lateinit var url: TextView
    }





    private fun initializeLogoMap(): Map<String, ServiceInfo> {
        return mapOf(
            "Facebook" to ServiceInfo(R.drawable.facebook, "https://www.facebook.com"),
            "Twitter" to ServiceInfo(R.drawable.twitter, "https://www.x.com"),
            "Instagram" to ServiceInfo(R.drawable.instagram, "https://www.instagram.com"),
            "LinkedIn" to ServiceInfo(R.drawable.linkedin, "https://www.linkedin.com"),
            "Snapchat" to ServiceInfo(R.drawable.snapchat, "https://www.snapchat.com"),
            "WhatsApp" to ServiceInfo(R.drawable.whatsapp, "https://www.whatsapp.com"),
            "Telegram" to ServiceInfo(R.drawable.telegram, "https://telegram.org"),
            "WeChat" to ServiceInfo(R.drawable.wechat, "https://www.wechat.com"),
            "TikTok" to ServiceInfo(R.drawable.tiktok, "https://www.tiktok.com"),
            "Reddit" to ServiceInfo(R.drawable.reddit, "https://www.reddit.com"),
            "Pinterest" to ServiceInfo(R.drawable.pinterest, "https://www.pinterest.com"),
            "Tumblr" to ServiceInfo(R.drawable.tumblr, "https://www.tumblr.com"),
            "Discord" to ServiceInfo(R.drawable.discord, "https://discord.com"),
            "Skype" to ServiceInfo(R.drawable.skype, "https://www.skype.com"),
            "Zoom" to ServiceInfo(R.drawable.zoom, "https://zoom.us"),
             "Netflix" to ServiceInfo(R.drawable.netflix, "https://www.netflix.com"),
            "Hulu" to ServiceInfo(R.drawable.hulu, "https://www.hulu.com"),
            "Disney+" to ServiceInfo(R.drawable.disneyplus, "https://www.disneyplus.com")/*,
            "Amazon Prime Video" to ServiceInfo(R.drawable.amazon_prime_video, "https://www.amazon.com/primevideo"),
            "HBO Max" to ServiceInfo(R.drawable.hbo_max, "https://www.hbomax.com"),
            "YouTube" to ServiceInfo(R.drawable.youtube, "https://www.youtube.com"),
            "Spotify" to ServiceInfo(R.drawable.spotify, "https://www.spotify.com"),
            "Apple Music" to ServiceInfo(R.drawable.apple_music, "https://music.apple.com"),
            "Deezer" to ServiceInfo(R.drawable.deezer, "https://www.deezer.com"),
            "Tidal" to ServiceInfo(R.drawable.tidal, "https://www.tidal.com"),
            "SoundCloud" to ServiceInfo(R.drawable.soundcloud, "https://soundcloud.com"),
            "Pandora" to ServiceInfo(R.drawable.pandora, "https://www.pandora.com"),
            "Google Drive" to ServiceInfo(R.drawable.google_drive, "https://drive.google.com"),
            "Dropbox" to ServiceInfo(R.drawable.dropbox, "https://www.dropbox.com"),
            "OneDrive" to ServiceInfo(R.drawable.onedrive, "https://onedrive.live.com"),
            "iCloud" to ServiceInfo(R.drawable.icloud, "https://www.icloud.com"),
            "Box" to ServiceInfo(R.drawable.box, "https://www.box.com"),
            "Mega" to ServiceInfo(R.drawable.mega, "https://mega.nz"),
            "pCloud" to ServiceInfo(R.drawable.pcloud, "https://www.pcloud.com"),
            "PayPal" to ServiceInfo(R.drawable.paypal, "https://www.paypal.com"),
            "Stripe" to ServiceInfo(R.drawable.stripe, "https://www.stripe.com"),
            "Square" to ServiceInfo(R.drawable.square, "https://squareup.com"),
            "Venmo" to ServiceInfo(R.drawable.venmo, "https://venmo.com"),
            "Cash App" to ServiceInfo(R.drawable.cash_app, "https://cash.app"),
            "TransferWise" to ServiceInfo(R.drawable.transferwise, "https://wise.com"),
            "Revolut" to ServiceInfo(R.drawable.revolut, "https://www.revolut.com"),
            "N26" to ServiceInfo(R.drawable.n26, "https://n26.com"),
            "Monzo" to ServiceInfo(R.drawable.monzo, "https://monzo.com"),
            "Chime" to ServiceInfo(R.drawable.chime, "https://www.chime.com"),
            "Robinhood" to ServiceInfo(R.drawable.robinhood, "https://www.robinhood.com"),
            "E*TRADE" to ServiceInfo(R.drawable.etrade, "https://www.etrade.com"),
            "Amazon" to ServiceInfo(R.drawable.amazon, "https://www.amazon.com"),
            "eBay" to ServiceInfo(R.drawable.ebay, "https://www.ebay.com"),
            "Alibaba" to ServiceInfo(R.drawable.alibaba, "https://www.alibaba.com"),
            "Etsy" to ServiceInfo(R.drawable.etsy, "https://www.etsy.com"),
            "Shopify" to ServiceInfo(R.drawable.shopify, "https://www.shopify.com"),
            "Walmart" to ServiceInfo(R.drawable.walmart, "https://www.walmart.com"),
            "Target" to ServiceInfo(R.drawable.target, "https://www.target.com"),
            "Best Buy" to ServiceInfo(R.drawable.best_buy, "https://www.bestbuy.com"),
            "Rakuten" to ServiceInfo(R.drawable.rakuten, "https://www.rakuten.com"),
            "Flipkart" to ServiceInfo(R.drawable.flipkart, "https://www.flipkart.com"),
            "Coursera" to ServiceInfo(R.drawable.coursera, "https://www.coursera.org"),
            "Udemy" to ServiceInfo(R.drawable.udemy, "https://www.udemy.com"),
            "Khan Academy" to ServiceInfo(R.drawable.khan_academy, "https://www.khanacademy.org"),
            "edX" to ServiceInfo(R.drawable.edx, "https://www.edx.org"),
            "Skillshare" to ServiceInfo(R.drawable.skillshare, "https://www.skillshare.com"),
            "Duolingo" to ServiceInfo(R.drawable.duolingo, "https://www.duolingo.com"),
            "Rosetta Stone" to ServiceInfo(R.drawable.rosetta_stone, "https://www.rosettastone.com"),
            "LinkedIn Learning" to ServiceInfo(R.drawable.linkedin_learning, "https://www.linkedin.com/learning"),
            "Steam" to ServiceInfo(R.drawable.steam, "https://store.steampowered.com"),
            "Epic Games Store" to ServiceInfo(R.drawable.epic_games_store, "https://www.epicgames.com/store/en-US/"),
            "PlayStation Network" to ServiceInfo(R.drawable.playstation_network, "https://www.playstation.com"),
            "Xbox Live" to ServiceInfo(R.drawable.xbox_live, "https://www.xbox.com"),
            "Nintendo eShop" to ServiceInfo(R.drawable.nintendo_eshop, "https://www.nintendo.com/eshop"),
            "Origin" to ServiceInfo(R.drawable.origin, "https://www.origin.com"),
            "Blizzard Battle.net" to ServiceInfo(R.drawable.blizzard_battle_net, "https://www.battle.net"),
            "GOG" to ServiceInfo(R.drawable.gog, "https://www.gog.com"),
            "itch.io" to ServiceInfo(R.drawable.itch_io, "https://itch.io"),
            "Riot Games" to ServiceInfo(R.drawable.riot_games, "https://www.riotgames.com"),
            "Ubisoft Connect" to ServiceInfo(R.drawable.ubisoft_connect, "https://ubisoftconnect.com"),
            "Microsoft Office 365" to ServiceInfo(R.drawable.microsoft_office_365, "https://www.office.com"),
            "Google Workspace" to ServiceInfo(R.drawable.google_workspace, "https://workspace.google.com"),
            "Trello" to ServiceInfo(R.drawable.trello, "https://trello.com"),
            "Asana" to ServiceInfo(R.drawable.asana, "https://asana.com"),
            "Slack" to ServiceInfo(R.drawable.slack, "https://slack.com"),
            "Notion" to ServiceInfo(R.drawable.notion, "https://www.notion.so"),
            "Evernote" to ServiceInfo(R.drawable.evernote, "https://evernote.com"),
            "Todoist" to ServiceInfo(R.drawable.todoist, "https://todoist.com"),
            "Monday.com" to ServiceInfo(R.drawable.monday_com, "https://monday.com"),
            "Basecamp" to ServiceInfo(R.drawable.basecamp, "https://basecamp.com"),
            "Uber" to ServiceInfo(R.drawable.uber, "https://www.uber.com"),
            "Lyft" to ServiceInfo(R.drawable.lyft, "https://www.lyft.com"),
            "Airbnb" to ServiceInfo(R.drawable.airbnb, "https://www.airbnb.com"),
            "Booking.com" to ServiceInfo(R.drawable.booking_com, "https://www.booking.com"),
            "Expedia" to ServiceInfo(R.drawable.expedia, "https://www.expedia.com"),
            "TripAdvisor" to ServiceInfo(R.drawable.tripadvisor, "https://www.tripadvisor.com"),
            "Kayak" to ServiceInfo(R.drawable.kayak, "https://www.kayak.com"),
            "Skyscanner" to ServiceInfo(R.drawable.skyscanner, "https://www.skyscanner.com"),
            "Trainline" to ServiceInfo(R.drawable.trainline, "https://www.thetrainline.com"),
            "BlaBlaCar" to ServiceInfo(R.drawable.blablacar, "https://www.blablacar.com"),
            "MyFitnessPal" to ServiceInfo(R.drawable.myfitnesspal, "https://www.myfitnesspal.com"),
            "Fitbit" to ServiceInfo(R.drawable.fitbit, "https://www.fitbit.com"),
            "Strava" to ServiceInfo(R.drawable.strava, "https://www.strava.com"),
            "Nike Training Club" to ServiceInfo(R.drawable.nike_training_club, "https://www.nike.com/ntc-app"),
            "Headspace" to ServiceInfo(R.drawable.headspace, "https://www.headspace.com"),
            "Calm" to ServiceInfo(R.drawable.calm, "https://www.calm.com"),
            "Peloton" to ServiceInfo(R.drawable.peloton, "https://www.onepeloton.com"),
            "The New York Times" to ServiceInfo(R.drawable.the_new_york_times, "https://www.nytimes.com"),
            "BBC" to ServiceInfo(R.drawable.bbc, "https://www.bbc.com"),
            "CNN" to ServiceInfo(R.drawable.cnn, "https://www.cnn.com"),
            "The Guardian" to ServiceInfo(R.drawable.the_guardian, "https://www.theguardian.com"),
            "Reuters" to ServiceInfo(R.drawable.reuters, "https://www.reuters.com"),
            "Bloomberg" to ServiceInfo(R.drawable.bloomberg, "https://www.bloomberg.com"),
            "Al Jazeera" to ServiceInfo(R.drawable.al_jazeera, "https://www.aljazeera.com"),
            "Fox News" to ServiceInfo(R.drawable.fox_news, "https://www.foxnews.com"),
            "NPR" to ServiceInfo(R.drawable.npr, "https://www.npr.org"),
            "Stack Overflow" to ServiceInfo(R.drawable.stack_overflow, "https://stackoverflow.com"),
            "GitHub" to ServiceInfo(R.drawable.github, "https://github.com"),
            "GitLab" to ServiceInfo(R.drawable.gitlab, "https://gitlab.com"),
            "Bitbucket" to ServiceInfo(R.drawable.bitbucket, "https://bitbucket.org"),
            "Quora" to ServiceInfo(R.drawable.quora, "https://www.quora.com"),
            "Medium" to ServiceInfo(R.drawable.medium, "https://medium.com"),
            "Canva" to ServiceInfo(R.drawable.canva, "https://www.canva.com"),
            "Adobe Creative Cloud" to ServiceInfo(R.drawable.adobe_creative_cloud, "https://www.adobe.com/creativecloud.html"),
            "Hootsuite" to ServiceInfo(R.drawable.hootsuite, "https://hootsuite.com"),
            "Buffer" to ServiceInfo(R.drawable.buffer, "https://buffer.com"),
            "Mailchimp" to ServiceInfo(R.drawable.mailchimp, "https://mailchimp.com"),
            "SurveyMonkey" to ServiceInfo(R.drawable.surveymonkey, "https://www.surveymonkey.com")*/
        )
    }


}
