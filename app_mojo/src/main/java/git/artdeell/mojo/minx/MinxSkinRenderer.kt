package git.artdeell.mojo.minx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.LruCache
import java.io.File
import java.io.FileOutputStream

/**
 * Lightweight procedural 64x64 Minecraft skin generator and preview renderer.
 * Uses a small LRU cache that is purged before game launch to protect budget RAM.
 */
object MinxSkinRenderer {

    private val previewCache = LruCache<String, Bitmap>(28)

    fun clearCache() {
        previewCache.evictAll()
    }

    fun getPresetPreview(preset: MinxSkinPreset, backView: Boolean = false): Bitmap {
        val key = "${preset.id}_${if (backView) "back" else "front"}"
        previewCache.get(key)?.let { return it }
        val skin = generateSkinBitmap(preset)
        val preview = renderCharacterPreview(skin, preset.isSlim, backView)
        skin.recycle()
        previewCache.put(key, preview)
        return preview
    }

    fun getCustomSkinPreview(path: String, backView: Boolean = false): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val key = "custom_${path}_${file.lastModified()}_${if (backView) "back" else "front"}"
        previewCache.get(key)?.let { return it }
        val raw = runCatching { BitmapFactory.decodeFile(path) }.getOrNull() ?: return null
        val preview = renderCharacterPreview(raw, isSlim = false, backView = backView)
        raw.recycle()
        previewCache.put(key, preview)
        return preview
    }

    fun exportPresetSkinToPng(preset: MinxSkinPreset, targetFile: File): Boolean {
        return runCatching {
            targetFile.parentFile?.mkdirs()
            val skin = generateSkinBitmap(preset)
            FileOutputStream(targetFile).use { out ->
                skin.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            skin.recycle()
            true
        }.getOrDefault(false)
    }

    fun copyCustomSkinToActive(sourcePath: String, targetFile: File): Boolean {
        val src = File(sourcePath)
        if (!src.exists()) return false
        return runCatching {
            targetFile.parentFile?.mkdirs()
            src.copyTo(targetFile, overwrite = true)
            true
        }.getOrDefault(false)
    }

    fun generateSkinBitmap(preset: MinxSkinPreset): Bitmap {
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply { isAntiAlias = false }

        val skin = safeColor(preset.skinHex)
        val skinShade = darken(skin, 0.88f)
        val hair = safeColor(preset.hairHex)
        val hairLight = lighten(hair, 1.18f)
        val eye = safeColor(preset.eyeHex)
        val top = safeColor(preset.topHex)
        val topShade = darken(top, 0.84f)
        val accent = safeColor(preset.accentHex)
        val pants = safeColor(preset.pantsHex)
        val pantsShade = darken(pants, 0.85f)
        val shoes = safeColor(preset.shoesHex)

        fun rect(x: Int, y: Int, w: Int, h: Int, color: Int) {
            paint.color = color
            canvas.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), paint)
        }

        // Head base
        rect(0, 0, 32, 16, skin)
        rect(8, 8, 8, 8, skin)
        // Subtle chin shade
        rect(8, 15, 8, 1, skinShade)
        // Hair top/back/sides
        rect(8, 0, 8, 8, hair)
        rect(0, 8, 8, 5, hair)
        rect(16, 8, 8, 5, hair)
        rect(24, 8, 8, 8, hair)
        // Bangs & highlight
        rect(8, 8, 8, 2, hair)
        rect(8, 10, 1, 2, hair)
        rect(15, 10, 1, 2, hair)
        rect(9, 1, 3, 2, hairLight)
        // Eyes
        rect(9, 11, 2, 1, Color.WHITE)
        rect(10, 11, 1, 1, eye)
        rect(13, 11, 2, 1, Color.WHITE)
        rect(13, 11, 1, 1, eye)
        // Mouth
        rect(11, 13, 2, 1, skinShade)
        // Head overlay headband/glasses accent
        rect(40, 8, 8, 1, accent)
        rect(32, 8, 8, 1, accent)
        rect(48, 8, 8, 1, accent)
        rect(56, 8, 8, 1, accent)

        // Torso
        rect(16, 16, 24, 16, top)
        rect(20, 20, 8, 12, top)
        rect(20, 20, 8, 2, topShade)
        // Glowing chest emblem / stripe
        rect(22, 22, 4, 2, accent)
        rect(23, 24, 2, 6, accent)
        // Back emblem
        rect(34, 22, 4, 5, accent)

        // Right leg (front at 4,20)
        rect(0, 16, 16, 16, pants)
        rect(4, 20, 4, 10, pants)
        rect(4, 29, 4, 1, pantsShade)
        rect(4, 30, 4, 2, shoes)
        rect(4, 30, 4, 1, accent)

        // Left leg (front at 20,52)
        rect(16, 48, 16, 16, pants)
        rect(20, 52, 4, 10, pants)
        rect(20, 61, 4, 1, pantsShade)
        rect(20, 62, 4, 2, shoes)
        rect(20, 62, 4, 1, accent)

        val armW = if (preset.isSlim) 3 else 4
        // Right arm
        rect(40, 16, 16, 16, top)
        rect(44, 27, armW, 5, skin)
        rect(44, 26, armW, 1, accent)
        // Left arm
        rect(32, 48, 16, 16, top)
        rect(36, 59, armW, 5, skin)
        rect(36, 58, armW, 1, accent)

        return bmp
    }

    private fun renderCharacterPreview(skin: Bitmap, isSlim: Boolean, backView: Boolean): Bitmap {
        val armW = if (isSlim) 3 else 4
        val totalW = armW + 8 + armW
        val totalH = 32
        val mini = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(mini)
        val paint = Paint().apply {
            isAntiAlias = false
            isFilterBitmap = false
        }

        fun blit(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int) {
            if (sx + sw > skin.width || sy + sh > skin.height) return
            val part = Bitmap.createBitmap(skin, sx, sy, sw, sh)
            canvas.drawBitmap(part, dx.toFloat(), dy.toFloat(), paint)
            part.recycle()
        }

        val headX = armW
        if (!backView) {
            blit(8, 8, 8, 8, headX, 0)
            blit(40, 8, 8, 8, headX, 0)
            blit(20, 20, 8, 12, headX, 8)
            blit(44, 20, armW, 12, 0, 8)
            val leftArmX = if (skin.height >= 64) 36 else 44
            val leftArmY = if (skin.height >= 64) 52 else 20
            blit(leftArmX, leftArmY, armW, 12, headX + 8, 8)
            blit(4, 20, 4, 12, headX, 20)
            val leftLegX = if (skin.height >= 64) 20 else 4
            val leftLegY = if (skin.height >= 64) 52 else 20
            blit(leftLegX, leftLegY, 4, 12, headX + 4, 20)
        } else {
            blit(24, 8, 8, 8, headX, 0)
            blit(56, 8, 8, 8, headX, 0)
            blit(32, 20, 8, 12, headX, 8)
            blit(52, 20, armW, 12, headX + 8, 8)
            blit(44, 52, armW, 12, 0, 8)
            blit(12, 20, 4, 12, headX + 4, 20)
            blit(28, 52, 4, 12, headX, 20)
        }

        val scaled = Bitmap.createScaledBitmap(mini, totalW * 8, totalH * 8, false)
        mini.recycle()
        return scaled
    }

    private fun safeColor(hex: String): Int {
        return runCatching { Color.parseColor(hex) }.getOrDefault(Color.GRAY)
    }

    private fun darken(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun lighten(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
