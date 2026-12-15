package com.controllermobile.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Menyimpan salinan gambar wallpaper di penyimpanan internal app, jadi
 * wallpaper tetap ada walau gambar aslinya dihapus dari galeri.
 */
class WallpaperStore(context: Context) {
    private val appContext = context.applicationContext
    private val file = File(appContext.filesDir, "wallpaper.jpg")

    /** Salin & perkecil gambar dari galeri. Mengembalikan false kalau gagal. */
    suspend fun import(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val source = ImageDecoder.createSource(appContext.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = max(info.size.width, info.size.height)
                if (longest > MAX_SIZE) {
                    val scale = MAX_SIZE.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).roundToInt().coerceAtLeast(1),
                        (info.size.height * scale).roundToInt().coerceAtLeast(1),
                    )
                }
            }
            val tmp = File(appContext.filesDir, "wallpaper.tmp")
            tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            bitmap.recycle()
            check(tmp.renameTo(file)) { "Gagal menyimpan wallpaper" }
        }.isSuccess
    }

    suspend fun load(): Bitmap? = withContext(Dispatchers.IO) {
        if (file.exists()) BitmapFactory.decodeFile(file.path) else null
    }

    fun delete() {
        file.delete()
    }

    private companion object {
        const val MAX_SIZE = 2400
    }
}
