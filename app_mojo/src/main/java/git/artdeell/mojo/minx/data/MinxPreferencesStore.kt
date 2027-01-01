package git.artdeell.mojo.minx.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import git.artdeell.mojo.minx.MinxBranding

class MinxPreferencesStore(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(MinxBranding.PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadSettings(): MinxSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return MinxSettings()
        return runCatching { gson.fromJson(raw, MinxSettings::class.java) }
            .getOrNull() ?: MinxSettings()
    }

    fun saveSettings(settings: MinxSettings) {
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()
    }

    fun loadAccounts(): List<MinxAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS, null)
        if (raw.isNullOrBlank()) {
            return listOf(MinxAccount())
        }
        val type = object : TypeToken<List<MinxAccount>>() {}.type
        val list = runCatching { gson.fromJson<List<MinxAccount>>(raw, type) }.getOrNull()
        return if (list.isNullOrEmpty()) listOf(MinxAccount()) else list
    }

    fun saveAccounts(accounts: List<MinxAccount>) {
        prefs.edit().putString(KEY_ACCOUNTS, gson.toJson(accounts)).apply()
    }

    fun loadActiveAccountUsername(): String {
        return prefs.getString(KEY_ACTIVE_ACCOUNT, null) ?: loadAccounts().first().username
    }

    fun saveActiveAccountUsername(username: String) {
        prefs.edit().putString(KEY_ACTIVE_ACCOUNT, username).apply()
    }

    fun loadCustomSkins(): List<MinxSkinItem> {
        val raw = prefs.getString(KEY_CUSTOM_SKINS, null) ?: return emptyList()
        val type = object : TypeToken<List<MinxSkinItem>>() {}.type
        return runCatching { gson.fromJson<List<MinxSkinItem>>(raw, type) }.getOrNull().orEmpty()
    }

    fun saveCustomSkins(skins: List<MinxSkinItem>) {
        prefs.edit().putString(KEY_CUSTOM_SKINS, gson.toJson(skins)).apply()
    }

    fun loadControlLayouts(): List<ControlLayout> {
        val raw = prefs.getString(KEY_CONTROL_LAYOUTS, null) ?: return emptyList()
        val type = object : TypeToken<List<ControlLayout>>() {}.type
        return runCatching { gson.fromJson<List<ControlLayout>>(raw, type) }.getOrNull().orEmpty()
    }

    fun saveControlLayouts(layouts: List<ControlLayout>) {
        prefs.edit().putString(KEY_CONTROL_LAYOUTS, gson.toJson(layouts)).apply()
    }

    fun loadActiveLayoutId(): String? = prefs.getString(KEY_ACTIVE_LAYOUT_ID, null)

    fun saveActiveLayoutId(id: String) {
        prefs.edit().putString(KEY_ACTIVE_LAYOUT_ID, id).apply()
    }

    fun loadGamepadMappings(): List<GamepadMapping> {
        val raw = prefs.getString(KEY_GAMEPAD_MAPPINGS, null) ?: return defaultGamepadMappings()
        val type = object : TypeToken<List<GamepadMapping>>() {}.type
        val parsed = runCatching { gson.fromJson<List<GamepadMapping>>(raw, type) }.getOrNull()
        return if (parsed.isNullOrEmpty()) defaultGamepadMappings() else parsed
    }

    fun saveGamepadMappings(mappings: List<GamepadMapping>) {
        prefs.edit().putString(KEY_GAMEPAD_MAPPINGS, gson.toJson(mappings)).apply()
    }

    fun defaultGamepadMappings(): List<GamepadMapping> = listOf(
        GamepadMapping("Jump", "BUTTON_A", "KEY_SPACE"),
        GamepadMapping("Sneak / Crouch", "BUTTON_B", "KEY_LEFT_SHIFT"),
        GamepadMapping("Inventory", "BUTTON_Y", "KEY_E"),
        GamepadMapping("Drop Item", "BUTTON_X", "KEY_Q"),
        GamepadMapping("Attack / Break", "TRIGGER_R2", "MOUSE_LEFT"),
        GamepadMapping("Use / Place", "TRIGGER_L2", "MOUSE_RIGHT"),
        GamepadMapping("Hotbar Prev", "BUTTON_L1", "SCROLL_UP"),
        GamepadMapping("Hotbar Next", "BUTTON_R1", "SCROLL_DOWN"),
        GamepadMapping("Sprint", "BUTTON_L3", "KEY_LEFT_CONTROL"),
        GamepadMapping("Perspective", "BUTTON_SELECT", "KEY_F5"),
        GamepadMapping("Pause Menu", "BUTTON_START", "KEY_ESCAPE")
    )

    private companion object {
        const val KEY_SETTINGS = "minx_settings_v1"
        const val KEY_ACCOUNTS = "minx_accounts_v1"
        const val KEY_ACTIVE_ACCOUNT = "minx_active_account_v1"
        const val KEY_CUSTOM_SKINS = "minx_custom_skins_v1"
        const val KEY_CONTROL_LAYOUTS = "minx_control_layouts_v1"
        const val KEY_ACTIVE_LAYOUT_ID = "minx_active_layout_id_v1"
        const val KEY_GAMEPAD_MAPPINGS = "minx_gamepad_mappings_v1"
    }
}
