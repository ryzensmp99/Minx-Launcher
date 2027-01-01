package git.artdeell.mojo.minx.managers

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import git.artdeell.mojo.minx.data.MinxModItem
import git.artdeell.mojo.minx.data.MinxResourcePackItem
import git.artdeell.mojo.minx.data.MinxShaderItem
import git.artdeell.mojo.minx.data.ShaderPreset
import java.io.File
import java.io.FileOutputStream

class MinxContentManager(private val context: Context) {

    fun resolveGameDir(customOverride: String = ""): File {
        val dir = if (customOverride.isNotBlank()) {
            File(customOverride)
        } else {
            val ext = context.getExternalFilesDir(null)
            File(ext ?: context.filesDir, ".minecraft")
        }
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun modsDir(gameDir: File): File = File(gameDir, "mods").apply { mkdirs() }
    private fun shadersDir(gameDir: File): File = File(gameDir, "shaderpacks").apply { mkdirs() }
    private fun resourcePacksDir(gameDir: File): File = File(gameDir, "resourcepacks").apply { mkdirs() }

    fun listMods(gameDir: File): List<MinxModItem> {
        val files = modsDir(gameDir).listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && (it.name.endsWith(".jar", true) || it.name.endsWith(".jar.disabled", true)) }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                val enabled = file.name.endsWith(".jar", true)
                val cleanName = file.name
                    .removeSuffix(".disabled")
                    .removeSuffix(".jar")
                    .replace('_', ' ')
                    .replace('-', ' ')
                MinxModItem(
                    fileName = file.name,
                    displayName = cleanName,
                    filePath = file.absolutePath,
                    sizeBytes = file.length(),
                    enabled = enabled
                )
            }
    }

    fun importMod(gameDir: File, uri: Uri): Result<String> = importFileToDir(uri, modsDir(gameDir), ".jar")

    fun toggleMod(mod: MinxModItem): Boolean {
        val file = File(mod.filePath)
        if (!file.exists()) return false
        val target = if (mod.enabled) {
            File(file.parentFile, "${file.name}.disabled")
        } else {
            File(file.parentFile, file.name.removeSuffix(".disabled"))
        }
        return file.renameTo(target)
    }

    fun deleteFile(path: String): Boolean = runCatching { File(path).delete() }.getOrDefault(false)

    fun listShaders(gameDir: File): List<MinxShaderItem> {
        val activeName = readActiveShader(gameDir)
        val files = shadersDir(gameDir).listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && it.name.endsWith(".zip", true) }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                MinxShaderItem(
                    fileName = file.name,
                    displayName = file.name.removeSuffix(".zip").replace('_', ' '),
                    filePath = file.absolutePath,
                    sizeBytes = file.length(),
                    active = file.name == activeName
                )
            }
    }

    fun importShader(gameDir: File, uri: Uri): Result<String> = importFileToDir(uri, shadersDir(gameDir), ".zip")

    fun setActiveShader(gameDir: File, shaderFileName: String?): Boolean {
        return runCatching {
            val optifineFile = File(gameDir, "optionsshaders.txt")
            writeKeyValueFile(
                optifineFile,
                mapOf("shaderPack" to (shaderFileName ?: "OFF"))
            )
            val irisDir = File(gameDir, "config").apply { mkdirs() }
            val irisFile = File(irisDir, "iris.properties")
            writeKeyValueFile(
                irisFile,
                mapOf(
                    "shaderPack" to (shaderFileName ?: ""),
                    "enableShaders" to (shaderFileName != null).toString()
                )
            )
            true
        }.getOrDefault(false)
    }

    fun applyShaderPreset(gameDir: File, preset: ShaderPreset): Boolean {
        return runCatching {
            val optifineFile = File(gameDir, "optionsshaders.txt")
            writeKeyValueFile(
                optifineFile,
                mapOf(
                    "shadowResMul" to when (preset) {
                        ShaderPreset.LITE -> "0.5"
                        ShaderPreset.MEDIUM -> "0.75"
                        ShaderPreset.HIGH -> "1.0"
                    },
                    "renderResMul" to "%.2f".format(preset.renderQuality),
                    "oldLighting" to (!preset.bloomEnabled).toString(),
                    "antialiasingLevel" to "0"
                )
            )
            val irisDir = File(gameDir, "config").apply { mkdirs() }
            val irisFile = File(irisDir, "iris.properties")
            writeKeyValueFile(
                irisFile,
                mapOf(
                    "maxShadowRenderDistance" to when (preset) {
                        ShaderPreset.LITE -> "6"
                        ShaderPreset.MEDIUM -> "12"
                        ShaderPreset.HIGH -> "20"
                    },
                    "minxShaderPreset" to preset.name
                )
            )
            true
        }.getOrDefault(false)
    }

    private fun readActiveShader(gameDir: File): String? {
        val file = File(gameDir, "optionsshaders.txt")
        if (!file.exists()) return null
        val line = file.readLines().firstOrNull { it.startsWith("shaderPack=") } ?: return null
        val value = line.substringAfter("shaderPack=").trim()
        return if (value.isBlank() || value.equals("OFF", ignoreCase = true)) null else value
    }

    fun listResourcePacks(gameDir: File): List<MinxResourcePackItem> {
        val activeOrder = readActiveResourcePacks(gameDir)
        val files = resourcePacksDir(gameDir).listFiles() ?: return emptyList()
        val allFiles = files.filter { it.isFile && it.name.endsWith(".zip", true) }

        val sorted = allFiles.sortedWith(
            compareBy<File> {
                val idx = activeOrder.indexOf(it.name)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.name.lowercase() }
        )

        return sorted.mapIndexed { index, file ->
            MinxResourcePackItem(
                fileName = file.name,
                displayName = file.name.removeSuffix(".zip").replace('_', ' '),
                filePath = file.absolutePath,
                sizeBytes = file.length(),
                enabled = activeOrder.contains(file.name),
                priorityIndex = index
            )
        }
    }

    fun importResourcePack(gameDir: File, uri: Uri): Result<String> = importFileToDir(uri, resourcePacksDir(gameDir), ".zip")

    fun applyResourcePacksOrder(gameDir: File, enabledPacksInOrder: List<String>): Boolean {
        return runCatching {
            val optionsFile = File(gameDir, "options.txt")
            val map = linkedMapOf<String, String>()
            if (optionsFile.exists()) {
                optionsFile.readLines().forEach { line ->
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        map[line.substring(0, idx).trim()] = line.substring(idx + 1).trim()
                    }
                }
            }
            val formatted = enabledPacksInOrder.joinToString(",") { "\"file/$it\"" }
            map["resourcePacks"] = "[$formatted]"
            optionsFile.writeText(map.entries.joinToString("\n") { "${it.key}:${it.value}" } + "\n")
            true
        }.getOrDefault(false)
    }

    private fun readActiveResourcePacks(gameDir: File): List<String> {
        val optionsFile = File(gameDir, "options.txt")
        if (!optionsFile.exists()) return emptyList()
        val line = optionsFile.readLines().firstOrNull { it.startsWith("resourcePacks:") } ?: return emptyList()
        val inside = line.substringAfter('[').substringBeforeLast(']', "")
        if (inside.isBlank()) return emptyList()
        return inside.split(',')
            .map { it.trim().trim('"').removePrefix("file/") }
            .filter { it.isNotBlank() && it != "vanilla" }
    }

    private fun writeKeyValueFile(file: File, updates: Map<String, String>) {
        val map = linkedMapOf<String, String>()
        if (file.exists()) {
            file.readLines().forEach { line ->
                val idx = line.indexOf('=')
                if (idx > 0) {
                    map[line.substring(0, idx).trim()] = line.substring(idx + 1).trim()
                }
            }
        }
        map.putAll(updates)
        file.writeText(map.entries.joinToString("\n") { "${it.key}=${it.value}" } + "\n")
    }

    private fun importFileToDir(uri: Uri, targetDir: File, expectedExt: String): Result<String> {
        return runCatching {
            val displayName = queryDisplayName(uri) ?: "imported_${System.currentTimeMillis()}$expectedExt"
            val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_").let {
                if (it.endsWith(expectedExt, true)) it else "$it$expectedExt"
            }
            val dest = File(targetDir, safeName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: error("Could not open selected file")
            safeName
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }
}
