package git.artdeell.mojo.minx.managers

import android.content.Context
import android.net.Uri
import android.view.InputDevice
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import git.artdeell.mojo.minx.data.ControlButtonItem
import git.artdeell.mojo.minx.data.ControlLayout
import git.artdeell.mojo.minx.data.ControlPresetType
import java.util.UUID

object MinxControlsManager {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun defaultLayouts(): List<ControlLayout> = listOf(
        pvpLayout(),
        survivalLayout(),
        buildingLayout()
    )

    private fun pvpLayout(): ControlLayout = ControlLayout(
        id = "preset_pvp",
        name = "PvP Arena Pro",
        preset = ControlPresetType.PVP,
        buttons = listOf(
            ControlButtonItem("w", "W", "KEY_W", 0.14f, 0.56f, 54f, 0.75f),
            ControlButtonItem("a", "A", "KEY_A", 0.06f, 0.69f, 54f, 0.75f),
            ControlButtonItem("s", "S", "KEY_S", 0.14f, 0.80f, 54f, 0.75f),
            ControlButtonItem("d", "D", "KEY_D", 0.22f, 0.69f, 54f, 0.75f),
            ControlButtonItem("spr", "SPR", "KEY_LEFT_CONTROL", 0.14f, 0.42f, 46f, 0.72f, false),
            ControlButtonItem("atk", "ATK", "MOUSE_LEFT", 0.82f, 0.56f, 64f, 0.82f),
            ControlButtonItem("use", "USE", "MOUSE_RIGHT", 0.70f, 0.66f, 56f, 0.78f),
            ControlButtonItem("jmp", "JMP", "KEY_SPACE", 0.86f, 0.76f, 60f, 0.82f),
            ControlButtonItem("snk", "SNK", "KEY_LEFT_SHIFT", 0.74f, 0.82f, 48f, 0.72f),
            ControlButtonItem("inv", "INV", "KEY_E", 0.90f, 0.20f, 44f, 0.68f, false),
            ControlButtonItem("f5", "F5", "KEY_F5", 0.80f, 0.20f, 44f, 0.68f, false)
        )
    )

    private fun survivalLayout(): ControlLayout = ControlLayout(
        id = "preset_survival",
        name = "Survival Comfort",
        preset = ControlPresetType.SURVIVAL,
        buttons = listOf(
            ControlButtonItem("w", "W", "KEY_W", 0.15f, 0.58f, 56f, 0.68f),
            ControlButtonItem("a", "A", "KEY_A", 0.07f, 0.71f, 56f, 0.68f),
            ControlButtonItem("s", "S", "KEY_S", 0.15f, 0.82f, 56f, 0.68f),
            ControlButtonItem("d", "D", "KEY_D", 0.23f, 0.71f, 56f, 0.68f),
            ControlButtonItem("jmp", "JMP", "KEY_SPACE", 0.85f, 0.74f, 58f, 0.72f),
            ControlButtonItem("use", "USE", "MOUSE_RIGHT", 0.73f, 0.62f, 54f, 0.70f),
            ControlButtonItem("brk", "BRK", "MOUSE_LEFT", 0.85f, 0.52f, 54f, 0.70f),
            ControlButtonItem("inv", "INV", "KEY_E", 0.89f, 0.22f, 46f, 0.66f, false),
            ControlButtonItem("drp", "Q", "KEY_Q", 0.78f, 0.22f, 46f, 0.66f, false),
            ControlButtonItem("snk", "SNK", "KEY_LEFT_SHIFT", 0.72f, 0.80f, 50f, 0.68f)
        )
    )

    private fun buildingLayout(): ControlLayout = ControlLayout(
        id = "preset_building",
        name = "Creative & Building",
        preset = ControlPresetType.BUILDING,
        buttons = listOf(
            ControlButtonItem("w", "W", "KEY_W", 0.14f, 0.58f, 54f, 0.65f),
            ControlButtonItem("a", "A", "KEY_A", 0.06f, 0.71f, 54f, 0.65f),
            ControlButtonItem("s", "S", "KEY_S", 0.14f, 0.82f, 54f, 0.65f),
            ControlButtonItem("d", "D", "KEY_D", 0.22f, 0.71f, 54f, 0.65f),
            ControlButtonItem("plc", "PLC", "MOUSE_RIGHT", 0.84f, 0.58f, 62f, 0.76f),
            ControlButtonItem("brk", "BRK", "MOUSE_LEFT", 0.72f, 0.62f, 54f, 0.72f),
            ControlButtonItem("up", "UP", "KEY_SPACE", 0.86f, 0.77f, 58f, 0.76f),
            ControlButtonItem("dn", "DN", "KEY_LEFT_SHIFT", 0.73f, 0.80f, 52f, 0.72f),
            ControlButtonItem("pick", "MID", "MOUSE_MIDDLE", 0.88f, 0.36f, 48f, 0.72f, false),
            ControlButtonItem("inv", "INV", "KEY_E", 0.88f, 0.20f, 46f, 0.66f, false)
        )
    )

    fun exportLayoutJson(context: Context, uri: Uri, layout: ControlLayout): Result<Unit> {
        return runCatching {
            val json = gson.toJson(layout)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open output stream")
        }
    }

    /**
     * Supports both native Minx-Launcher JSON layouts and external Pojav/Mojo JSON layouts.
     */
    fun importLayoutJson(context: Context, uri: Uri): Result<ControlLayout> {
        return runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader().readText()
            } ?: error("Unable to read JSON file")

            val root = JsonParser.parseString(text).asJsonObject
            if (root.has("buttons")) {
                val parsed = gson.fromJson(root, ControlLayout::class.java)
                parsed.copy(id = "import_${UUID.randomUUID().toString().take(8)}")
            } else {
                parseExternalPojavLayout(root)
            }
        }
    }

    private fun parseExternalPojavLayout(root: JsonObject): ControlLayout {
        val buttons = mutableListOf<ControlButtonItem>()
        val arr = root.getAsJsonArray("mControlDataList") ?: root.getAsJsonArray("controlDataList")
            ?: error("JSON file does not contain a recognized buttons list")
        arr.forEachIndexed { idx, el ->
            val obj = el.asJsonObject
            val label = obj.get("name")?.asString?.take(6) ?: "B$idx"
            val x = obj.get("dynamicX")?.asString?.toFloatOrNull() ?: obj.get("x")?.asFloat ?: 0.5f
            val y = obj.get("dynamicY")?.asString?.toFloatOrNull() ?: obj.get("y")?.asFloat ?: 0.5f
            val width = obj.get("width")?.asFloat ?: 54f
            val opacity = obj.get("opacity")?.asFloat ?: 0.72f
            val keycode = obj.getAsJsonArray("keycodes")?.firstOrNull()?.asString ?: "KEY_SPACE"
            buttons.add(
                ControlButtonItem(
                    id = "imp_$idx",
                    label = label,
                    keycode = keycode,
                    xPercent = x.coerceIn(0.05f, 0.95f),
                    yPercent = y.coerceIn(0.08f, 0.92f),
                    sizeDp = width.coerceIn(36f, 84f),
                    opacity = opacity.coerceIn(0.2f, 1.0f),
                    isCircle = (obj.get("cornerRadius")?.asFloat ?: 50f) >= 40f
                )
            )
        }
        return ControlLayout(
            id = "import_${UUID.randomUUID().toString().take(8)}",
            name = "Imported Layout",
            preset = ControlPresetType.CUSTOM,
            buttons = buttons
        )
    }

    fun listConnectedGamepads(): List<String> {
        val devices = mutableListOf<String>()
        for (deviceId in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(deviceId) ?: continue
            val sources = device.sources
            val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
            val isJoystick = (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            if ((isGamepad || isJoystick) && !device.isVirtual) {
                devices.add(device.name ?: "External Controller")
            }
        }
        return devices.distinct()
    }
}
