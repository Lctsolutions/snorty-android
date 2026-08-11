package com.example.snorty

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

enum class MatchType { EXACT, STARTS_WITH }
enum class PasswordAction { STATIC, MAC_SSID_HYBRID, SEQUENCE_123 }

data class KnownSmellRule(
    val id: String = UUID.randomUUID().toString(),
    val matchType: MatchType,
    val ssidModifier: String,
    val passwordAction: PasswordAction,
    val staticPassword: String = ""
)

class KnownSmellRepository(context: Context) {
    private val prefs = context.getSharedPreferences("known_smells_v2", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getRules(): List<KnownSmellRule> {
        val json = prefs.getString("rules", null)
        if (json.isNullOrEmpty()) {
            val defaults = listOf(
                KnownSmellRule(
                    id = "default-gnxs",
                    matchType = MatchType.STARTS_WITH,
                    ssidModifier = "GNXS",
                    passwordAction = PasswordAction.MAC_SSID_HYBRID
                ),
                KnownSmellRule(
                    id = "default-kfon",
                    matchType = MatchType.EXACT,
                    ssidModifier = "KFON",
                    passwordAction = PasswordAction.STATIC,
                    staticPassword = "KFON@123"
                )
            )
            saveRules(defaults)
            return defaults
        }
        val type = object : TypeToken<List<KnownSmellRule>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveRules(rules: List<KnownSmellRule>) {
        prefs.edit().putString("rules", gson.toJson(rules)).apply()
    }
}
