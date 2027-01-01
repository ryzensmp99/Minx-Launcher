package git.artdeell.mojo.minx

import android.content.Context
import com.google.gson.Gson

class MinxPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadSettings(defaultRamMb: Int): MinxSettings {
        val raw = prefs.getString(KEY_SETTINGS, null)
        if (raw.isNullOrBlank()) {
            return MinxSettings(ramMb = defaultRamMb)
        }
        return runCatching {
            gson.fromJson(raw, MinxSettings::class.java) ?: MinxSettings(ramMb = defaultRamMb)
        }.getOrElse {
            MinxSettings(ramMb = defaultRamMb)
        }
    }

    fun saveSettings(settings: MinxSettings) {
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()
    }

    fun loadAccount(): MinxAccount {
        val raw = prefs.getString(KEY_ACCOUNT, null)
        if (raw.isNullOrBlank()) return MinxAccount.offline("MinxPlayer")
        return runCatching {
            gson.fromJson(raw, MinxAccount::class.java) ?: MinxAccount.offline("MinxPlayer")
        }.getOrElse {
            MinxAccount.offline("MinxPlayer")
        }
    }

    fun saveAccount(account: MinxAccount) {
        prefs.edit().putString(KEY_ACCOUNT, gson.toJson(account)).apply()
    }

    fun loadCustomLayoutsJson(): String? = prefs.getString(KEY_CONTROL_LAYOUTS, null)

    fun saveCustomLayoutsJson(json: String) {
        prefs.edit().putString(KEY_CONTROL_LAYOUTS, json).apply()
    }

    fun loadGamepadBindingsJson(): String? = prefs.getString(KEY_GAMEPAD_BINDINGS, null)

    fun saveGamepadBindingsJson(json: String) {
        prefs.edit().putString(KEY_GAMEPAD_BINDINGS, json).apply()
    }

    companion object {
        private const val PREFS_NAME = "minx_edition_prefs"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_ACCOUNT = "account_json"
        private const val KEY_CONTROL_LAYOUTS = "control_layouts_json"
        private const val KEY_GAMEPAD_BINDINGS = "gamepad_bindings_json"
    }
}
