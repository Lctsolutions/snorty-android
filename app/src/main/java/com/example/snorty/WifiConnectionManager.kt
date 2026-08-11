package com.example.snorty

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import java.util.ArrayList

class WifiConnectionManager(private val context: Context) {

    /**
     * Connects to a specific Wi-Fi network using WifiNetworkSuggestion on Android 11+.
     * Displays a native Android bottom-sheet dialog for user consent.
     */
    @RequiresApi(Build.VERSION_CODES.R)
    fun connectToWifi(ssid: String, password: String) {
        val suggestion = WifiNetworkSuggestion.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password)
            .build()

        val suggestionList = ArrayList<WifiNetworkSuggestion>()
        suggestionList.add(suggestion)

        val intent = Intent(Settings.ACTION_WIFI_ADD_NETWORKS).apply {
            putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, suggestionList)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        
        context.startActivity(intent)
    }
}
