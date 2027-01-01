package git.artdeell.mojo.minx.controls

import android.content.Context
import java.io.File

object MinxControlsManager {
    fun exportLayout(context: Context, layoutName: String, jsonContent: String) {
        val dir = File(context.getExternalFilesDir(null), "controls")
        if (!dir.exists()) dir.mkdirs()
        File(dir, "$layoutName.json").writeText(jsonContent)
    }

    fun getAvailableLayouts(context: Context): List<String> {
        val dir = File(context.getExternalFilesDir(null), "controls")
        return dir.listFiles()?.map { it.nameWithoutExtension } ?: listOf("Default", "PvP", "Survival")
    }
}