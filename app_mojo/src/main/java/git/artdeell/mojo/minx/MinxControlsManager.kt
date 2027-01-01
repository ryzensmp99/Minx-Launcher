package git.artdeell.mojo.minx

import android.content.Context
import android.net.Uri
import android.view.InputDevice
import android.view.KeyEvent
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

class MinxControlsManager(
    private val context: Context,
    private val prefs: MinxPreferences
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun loadLayouts(): List<MinxControlLayout> {
        val raw = prefs.loadCustomLayoutsJson()
        if (!raw.isNullOrBlank()) {
            val type = object : TypeToken<List<MinxControlLayout>>() {}.type
            val parsed = runCatching { gson.fromJson<List<MinxControlLayout>>(raw, type) }.getOrNull()
            if (!parsed.isNullOrEmpty()) return parsed
        }
        return defaultLayouts()
    }

    fun saveLayouts(layouts: List<MinxControlLayout>) {
        prefs.saveCustomLayoutsJson(gson.toJson(layouts))
    }

    fun exportLayoutJson(layout: MinxControlLayout): String = gson.toJson(layout)

    fun exportLayoutToUri(uri: Uri, layout: MinxControlLayout): Boolean {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(exportLayoutJson(layout).toByteArray(Charsets.UTF_8))
            } ?: return false
            true
        }.getOrDefault(false)
    }

    fun importLayoutFromUri(uri: Uri): MinxControlLayout? {
        return runCatching {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return null
            val parsed = gson.fromJson(json, MinxControlLayout::class.java) ?: return null
            if (parsed.buttons.isEmpty()) return null
            parsed.copy(
                id = "imported_${System.currentTimeMillis().toString().takeLast(5)}",
                name = parsed.name.ifBlank { "Imported Layout" }
            )
        }.getOrNull()
    }

    fun loadGamepadBindings(): List<MinxGamepadBinding> {
        val raw = prefs.loadGamepadBindingsJson()
        if (!raw.isNullOrBlank()) {
            val type = object : TypeToken<List<MinxGamepadBinding>>() {}.type
            val parsed = runCatching { gson.fromJson<List<MinxGamepadBinding>>(raw, type) }.getOrNull()
            if (!parsed.isNullOrEmpty()) return parsed
        }
        return defaultGamepadBindings()
    }

    fun saveGamepadBindings(bindings: List<MinxGamepadBinding>) {
        prefs.saveGamepadBindingsJson(gson.toJson(bindings))
    }

    fun detectConnectedGamepads(): List<String> {
        return InputDevice.getDeviceIds().mapNotNull { id ->
            val device = InputDevice.getDevice(id) ?: return@mapNotNull null
            val sources = device.sources
            val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            if (isGamepad && !device.name.isNullOrBlank()) device.name else null
        }
    }

    companion object {
        fun defaultLayouts(): List<MinxControlLayout> = listOf(
            MinxControlLayout(
                id = "pvp",
                name = "PvP",
                description = "Fast W-tap, sprint, hotbar & attack reach",
                buttons = listOf(
                    MinxTouchButton("p_w", "W", "W", 0.16f, 0.58f, 52f, 52f, 0.78f, true),
                    MinxTouchButton("p_a", "A", "A", 0.09f, 0.72f, 50f, 50f, 0.75f, true),
                    MinxTouchButton("p_s", "S", "S", 0.16f, 0.84f, 50f, 50f, 0.75f, true),
                    MinxTouchButton("p_d", "D", "D", 0.23f, 0.72f, 50f, 50f, 0.75f, true),
                    MinxTouchButton("p_sprint", "SPR", "LCTRL", 0.16f, 0.42f, 48f, 38f, 0.70f, false),
                    MinxTouchButton("p_atk", "ATK", "MOUSE_LEFT", 0.84f, 0.60f, 68f, 68f, 0.85f, true),
                    MinxTouchButton("p_use", "USE", "MOUSE_RIGHT", 0.74f, 0.72f, 58f, 58f, 0.78f, true),
                    MinxTouchButton("p_jmp", "JMP", "SPACE", 0.88f, 0.80f, 60f, 60f, 0.80f, true),
                    MinxTouchButton("p_inv", "INV", "E", 0.90f, 0.20f, 46f, 38f, 0.65f, false),
                    MinxTouchButton("p_f5", "F5", "F5", 0.80f, 0.20f, 44f, 38f, 0.65f, false)
                )
            ),
            MinxControlLayout(
                id = "survival",
                name = "Survival",
                description = "Balanced comfort layout for exploration",
                buttons = listOf(
                    MinxTouchButton("s_w", "W", "W", 0.15f, 0.60f, 54f, 54f, 0.72f, true),
                    MinxTouchButton("s_a", "A", "A", 0.08f, 0.73f, 52f, 52f, 0.72f, true),
                    MinxTouchButton("s_s", "S", "S", 0.15f, 0.85f, 52f, 52f, 0.72f, true),
                    MinxTouchButton("s_d", "D", "D", 0.22f, 0.73f, 52f, 52f, 0.72f, true),
                    MinxTouchButton("s_jmp", "JMP", "SPACE", 0.88f, 0.76f, 62f, 62f, 0.76f, true),
                    MinxTouchButton("s_snk", "SNK", "LSHIFT", 0.76f, 0.82f, 50f, 50f, 0.72f, true),
                    MinxTouchButton("s_mine", "BRK", "MOUSE_LEFT", 0.86f, 0.56f, 60f, 60f, 0.76f, true),
                    MinxTouchButton("s_use", "USE", "MOUSE_RIGHT", 0.75f, 0.62f, 56f, 56f, 0.74f, true),
                    MinxTouchButton("s_inv", "INV", "E", 0.90f, 0.22f, 46f, 38f, 0.65f, false)
                )
            ),
            MinxControlLayout(
                id = "building",
                name = "Building",
                description = "Easy crouch, fly, pick-block & fast place",
                buttons = listOf(
                    MinxTouchButton("b_w", "W", "W", 0.15f, 0.60f, 52f, 52f, 0.68f, true),
                    MinxTouchButton("b_a", "A", "A", 0.08f, 0.73f, 50f, 50f, 0.68f, true),
                    MinxTouchButton("b_s", "S", "S", 0.15f, 0.85f, 50f, 50f, 0.68f, true),
                    MinxTouchButton("b_d", "D", "D", 0.22f, 0.73f, 50f, 50f, 0.68f, true),
                    MinxTouchButton("b_place", "PLC", "MOUSE_RIGHT", 0.85f, 0.58f, 66f, 66f, 0.80f, true),
                    MinxTouchButton("b_pick", "PCK", "MOUSE_MIDDLE", 0.72f, 0.58f, 52f, 44f, 0.72f, false),
                    MinxTouchButton("b_brk", "BRK", "MOUSE_LEFT", 0.85f, 0.78f, 56f, 56f, 0.72f, true),
                    MinxTouchButton("b_up", "UP", "SPACE", 0.72f, 0.72f, 50f, 50f, 0.72f, true),
                    MinxTouchButton("b_dn", "DN", "LSHIFT", 0.72f, 0.86f, 50f, 50f, 0.72f, true)
                )
            )
        )

        fun defaultGamepadBindings(): List<MinxGamepadBinding> = listOf(
            MinxGamepadBinding("A / Cross", KeyEvent.KEYCODE_BUTTON_A, "Jump", "SPACE"),
            MinxGamepadBinding("B / Circle", KeyEvent.KEYCODE_BUTTON_B, "Sneak", "LSHIFT"),
            MinxGamepadBinding("X / Square", KeyEvent.KEYCODE_BUTTON_X, "Inventory", "E"),
            MinxGamepadBinding("Y / Triangle", KeyEvent.KEYCODE_BUTTON_Y, "Drop Item", "Q"),
            MinxGamepadBinding("LB / L1", KeyEvent.KEYCODE_BUTTON_L1, "Hotbar Prev", "SCROLL_UP"),
            MinxGamepadBinding("RB / R1", KeyEvent.KEYCODE_BUTTON_R1, "Hotbar Next", "SCROLL_DOWN"),
            MinxGamepadBinding("LT / L2", KeyEvent.KEYCODE_BUTTON_L2, "Use / Place", "MOUSE_RIGHT"),
            MinxGamepadBinding("RT / R2", KeyEvent.KEYCODE_BUTTON_R2, "Attack / Mine", "MOUSE_LEFT"),
            MinxGamepadBinding("D-Pad Up", KeyEvent.KEYCODE_DPAD_UP, "Perspective", "F5"),
            MinxGamepadBinding("Start", KeyEvent.KEYCODE_BUTTON_START, "Pause Menu", "ESC"),
            MinxGamepadBinding("Select", KeyEvent.KEYCODE_BUTTON_SELECT, "Player List", "TAB")
        )
    }
}
