package git.artdeell.mojo.minx

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

class MinxContentManager(private val context: Context) {

    val gameDir: File by lazy {
        val root = context.getExternalFilesDir(null) ?: context.filesDir
        File(root, ".minecraft").apply { mkdirs() }
    }

    val modsDir: File get() = File(gameDir, "mods").apply { mkdirs() }
    val shadersDir: File get() = File(gameDir, "shaderpacks").apply { mkdirs() }
    val resourcePacksDir: File get() = File(gameDir, "resourcepacks").apply { mkdirs() }
    val skinsDir: File get() = File(gameDir, "minx_skins").apply { mkdirs() }

    fun listMods(): List<ContentItem> {
        val files = modsDir.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && (it.name.endsWith(".jar", true) || it.name.endsWith(".jar.disabled", true)) }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                val enabled = file.name.endsWith(".jar", true)
                val cleanName = file.name
                    .removeSuffix(".disabled")
                    .removeSuffix(".jar")
                    .replace('-', ' ')
                    .replace('_', ' ')
                ContentItem(
                    name = cleanName,
                    fileName = file.name,
                    path = file.absolutePath,
                    sizeBytes = file.length(),
                    enabled = enabled
                )
            }
    }

    fun toggleMod(item: ContentItem): Boolean {
        val source = File(item.path)
        if (!source.exists()) return false
        val targetName = if (item.enabled) {
            "${source.name}.disabled"
        } else {
            source.name.removeSuffix(".disabled")
        }
        val target = File(modsDir, targetName)
        return source.renameTo(target)
    }

    fun importMod(uri: Uri): ContentItem? {
        val originalName = queryFileName(uri) ?: "mod_${System.currentTimeMillis()}.jar"
        val safeName = sanitizeFileName(originalName, ".jar")
        val dest = File(modsDir, safeName)
        return if (copyUriToFile(uri, dest)) {
            ContentItem(
                name = safeName.removeSuffix(".jar"),
                fileName = safeName,
                path = dest.absolutePath,
                sizeBytes = dest.length(),
                enabled = true
            )
        } else null
    }

    fun listShaders(activeShaderFile: String): List<ContentItem> {
        val files = shadersDir.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && it.name.endsWith(".zip", true) }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                val isActive = file.name == activeShaderFile
                ContentItem(
                    name = file.name.removeSuffix(".zip").replace('_', ' '),
                    fileName = file.name,
                    path = file.absolutePath,
                    sizeBytes = file.length(),
                    enabled = isActive,
                    isActiveShader = isActive
                )
            }
    }

    fun importShader(uri: Uri): ContentItem? {
        val originalName = queryFileName(uri) ?: "shader_${System.currentTimeMillis()}.zip"
        val safeName = sanitizeFileName(originalName, ".zip")
        val dest = File(shadersDir, safeName)
        return if (copyUriToFile(uri, dest)) {
            ContentItem(
                name = safeName.removeSuffix(".zip"),
                fileName = safeName,
                path = dest.absolutePath,
                sizeBytes = dest.length(),
                enabled = false
            )
        } else null
    }

    fun applyShaderConfig(activeShader: String, preset: ShaderPreset) {
        runCatching {
            val file = File(gameDir, "optionsshaders.txt")
            val content = buildString {
                appendLine("shaderPack=${if (activeShader.isBlank()) "OFF" else activeShader}")
                appendLine("antialiasingLevel=0")
                appendLine("normalMapEnabled=${preset != ShaderPreset.LITE}")
                appendLine("specularMapEnabled=${preset == ShaderPreset.HIGH}")
                appendLine("renderResMul=${preset.renderQuality}")
                appendLine("shadowResMul=${if (preset == ShaderPreset.LITE) 0.5f else if (preset == ShaderPreset.MEDIUM) 0.75f else 1.0f}")
                appendLine("shadowClipFrustrum=true")
                appendLine("shadowMapResolution=${preset.shadowMapRes}")
                appendLine("cloudSetting=${preset.cloudMode}")
            }
            file.writeText(content)
        }
    }

    fun listResourcePacks(): List<ContentItem> {
        val activeOrder = readActiveResourcePacks()
        val files = resourcePacksDir.listFiles() ?: return emptyList()
        val items = files
            .filter { it.isFile && it.name.endsWith(".zip", true) }
            .map { file ->
                val idx = activeOrder.indexOf(file.name)
                ContentItem(
                    name = file.name.removeSuffix(".zip").replace('_', ' '),
                    fileName = file.name,
                    path = file.absolutePath,
                    sizeBytes = file.length(),
                    enabled = idx >= 0,
                    priority = if (idx >= 0) idx else Int.MAX_VALUE
                )
            }
        return items.sortedWith(compareBy<ContentItem> { !it.enabled }.thenBy { it.priority }.thenBy { it.name.lowercase() })
    }

    fun importResourcePack(uri: Uri): ContentItem? {
        val originalName = queryFileName(uri) ?: "pack_${System.currentTimeMillis()}.zip"
        val safeName = sanitizeFileName(originalName, ".zip")
        val dest = File(resourcePacksDir, safeName)
        return if (copyUriToFile(uri, dest)) {
            ContentItem(
                name = safeName.removeSuffix(".zip"),
                fileName = safeName,
                path = dest.absolutePath,
                sizeBytes = dest.length(),
                enabled = false
            )
        } else null
    }

    fun saveResourcePackOrder(activeFileNames: List<String>) {
        runCatching {
            val optionsFile = File(gameDir, "options.txt")
            val lines = if (optionsFile.exists()) optionsFile.readLines().toMutableList() else mutableListOf()
            val formatted = activeFileNames.joinToString(",") { "\"file/$it\"" }
            val entry = "resourcePacks:[$formatted]"
            val existingIdx = lines.indexOfFirst { it.startsWith("resourcePacks:") }
            if (existingIdx >= 0) {
                lines[existingIdx] = entry
            } else {
                lines.add(entry)
            }
            optionsFile.writeText(lines.joinToString("\n") + "\n")
        }
    }

    private fun readActiveResourcePacks(): List<String> {
        val optionsFile = File(gameDir, "options.txt")
        if (!optionsFile.exists()) return emptyList()
        val line = runCatching {
            optionsFile.readLines().firstOrNull { it.startsWith("resourcePacks:") }
        }.getOrNull() ?: return emptyList()

        val regex = Regex("\"file/([^\"]+)\"")
        return regex.findAll(line).map { it.groupValues[1] }.toList()
    }

    fun deleteContentItem(item: ContentItem): Boolean {
        return runCatching { File(item.path).delete() }.getOrDefault(false)
    }

    fun importCustomSkin(uri: Uri): File? {
        val dest = File(skinsDir, "custom_skin_${System.currentTimeMillis()}.png")
        return if (copyUriToFile(uri, dest)) dest else null
    }

    fun getActiveSkinOutputFile(): File = File(gameDir, "minx_active_skin.png")

    private fun copyUriToFile(uri: Uri, dest: File): Boolean {
        return runCatching {
            dest.parentFile?.mkdirs()
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return false
            true
        }.getOrDefault(false)
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (col >= 0 && cursor.moveToFirst()) cursor.getString(col) else null
                }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun sanitizeFileName(raw: String, requiredExt: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").trim('_')
        val base = cleaned.ifEmpty { "item_${System.currentTimeMillis()}" }
        return if (base.endsWith(requiredExt, ignoreCase = true)) base else "$base$requiredExt"
    }
}
