package com.supplerhino.whichwatch.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.net.Uri
import androidx.core.graphics.createBitmap
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Base64

/**
 * Keeps original photos untouched in `watch-photos/` and derived square thumbnails in
 * `watch-thumbs/`. All names are flat file names validated by
 * [BackupCodec.PHOTO_NAME_PATTERN] so a stored name can never escape its folder.
 */
class PhotoStore(private val context: Context) {

    fun originalsDir(): File = File(context.filesDir, ORIGINALS_DIR)
    fun thumbsDir(): File = File(context.filesDir, THUMBS_DIR)

    fun fileFor(name: String?): File? {
        if (name.isNullOrBlank() || !NAME_PATTERN.matches(name)) return null
        val dir = if (name.startsWith(THUMB_PREFIX)) thumbsDir() else originalsDir()
        return File(dir, name)
    }

    fun listFiles(): Set<String> {
        val names = HashSet<String>()
        originalsDir().listFiles()?.forEach { if (it.isFile) names.add(it.name) }
        thumbsDir().listFiles()?.forEach { if (it.isFile) names.add(it.name) }
        return names
    }

    /** Copies the picked original into private storage and returns its file name. */
    fun importOriginal(uri: Uri, photoId: String): String {
        val ext = when (context.contentResolver.getType(uri)?.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val name = "photo_$photoId.$ext"
        val dir = originalsDir()
        ensureDir(dir)
        val temp = File(dir, "$name.tmp")
        val bytes = readUriBytes(uri)
        FileOutputStream(temp).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        moveReplacing(temp, File(dir, name))
        return name
    }

    /**
     * Renders [thumbnailName] (512x512 JPEG) from the stored original using the focal
     * point and zoom. Returns false when the original is missing or unreadable.
     */
    fun renderThumbnail(
        originalName: String,
        thumbnailName: String,
        focalX: Float,
        focalY: Float,
        zoom: Float,
    ): Boolean {
        val source = File(originalsDir(), originalName)
        if (!source.isFile) return false
        val bytes = if (source.length() <= MAX_IMPORT_BYTES) source.readBytes() else null
        if (bytes == null) return false
        val oriented = decodeOriented(bytes, maxDim = THUMB_DECODE_DIM) ?: return false
        try {
            val window = squareCrop(oriented.width, oriented.height, focalX, focalY, zoom)
            val output = createBitmap(THUMB_SIZE, THUMB_SIZE)
            try {
                val canvas = android.graphics.Canvas(output)
                val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                val src = android.graphics.Rect(
                    window.left.toInt(),
                    window.top.toInt(),
                    (window.left + window.side).toInt(),
                    (window.top + window.side).toInt(),
                )
                val dst = RectF(0f, 0f, THUMB_SIZE.toFloat(), THUMB_SIZE.toFloat())
                canvas.drawBitmap(oriented, src, dst, paint)
                val dir = thumbsDir()
                ensureDir(dir)
                val temp = File(dir, "$thumbnailName.tmp")
                FileOutputStream(temp).use { out ->
                    if (!output.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                        throw IOException("Couldn't encode thumbnail")
                    }
                    out.fd.sync()
                }
                moveReplacing(temp, File(dir, thumbnailName))
            } finally {
                output.recycle()
            }
            return true
        } finally {
            oriented.recycle()
        }
    }

    fun deleteFiles(names: Collection<String>) {
        names.forEach { name ->
            fileFor(name)?.takeIf { it.isFile }?.delete()
        }
    }

    /** Deletes photo and thumbnail files that no surviving photo record points at. */
    fun cleanupExcept(keep: Set<String>) {
        listFiles().forEach { name ->
            if (name !in keep) fileFor(name)?.takeIf { it.isFile }?.delete()
        }
    }

    fun readBase64(name: String): String? {
        val file = fileFor(name)?.takeIf { it.isFile } ?: return null
        if (file.length() > MAX_IMPORT_BYTES) return null
        return Base64.getEncoder().encodeToString(file.readBytes())
    }

    fun writeBase64(name: String, base64: String): Boolean {
        if (!NAME_PATTERN.matches(name)) return false
        val bytes = try {
            Base64.getDecoder().decode(base64)
        } catch (_: Exception) {
            return false
        }
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) return false
        val dir = if (name.startsWith(THUMB_PREFIX)) thumbsDir() else originalsDir()
        ensureDir(dir)
        val temp = File(dir, "$name.tmp")
        return try {
            FileOutputStream(temp).use { out ->
                out.write(bytes)
                out.fd.sync()
            }
            moveReplacing(temp, File(dir, name))
            true
        } catch (_: Exception) {
            runCatching { temp.delete() }
            false
        }
    }

    fun loadThumbnail(name: String?): Bitmap? {
        val file = fileFor(name)?.takeIf { it.isFile } ?: return null
        return decodeOriented(file.readBytes(), maxDim = THUMB_SIZE)
    }

    /** Loads the cached thumbnail, regenerating it from the original if it is missing. */
    fun ensureThumbnail(photo: Photo): Bitmap? {
        val thumb = photo.thumbnailName.ifBlank { thumbnailFileName(photo.id) }
        if (fileFor(thumb)?.isFile != true) {
            if (fileFor(photo.originalName)?.isFile != true) return null
            if (!renderThumbnail(photo.originalName, thumb, photo.focalX, photo.focalY, photo.zoom)) return null
        }
        return loadThumbnail(thumb)
    }

    fun loadOrientedFile(name: String, maxDim: Int = PREVIEW_DECODE_DIM): Bitmap? {
        val file = fileFor(name)?.takeIf { it.isFile } ?: return null
        if (file.length() > MAX_IMPORT_BYTES) return null
        return decodeOriented(file.readBytes(), maxDim = maxDim)
    }

    fun loadOrientedUri(uri: Uri, maxDim: Int = PREVIEW_DECODE_DIM): Bitmap? {
        val bytes = try {
            readUriBytes(uri)
        } catch (_: Exception) {
            return null
        }
        return decodeOriented(bytes, maxDim = maxDim)
    }

    private fun readUriBytes(uri: Uri): ByteArray {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("The chosen photo couldn't be opened.")
        input.use { stream ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(32 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buffer)
                if (read == -1) break
                total += read
                if (total > MAX_IMPORT_BYTES) throw IOException("That photo is too large.")
                out.write(buffer, 0, read)
            }
            if (total == 0) throw IOException("That photo is empty.")
            return out.toByteArray()
        }
    }

    private fun decodeOriented(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        var longest = maxOf(bounds.outWidth, bounds.outHeight)
        while (longest / (sample * 2) >= maxDim) sample *= 2

        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            },
        ) ?: return null

        val orientation = try {
            ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
            else -> return decoded
        }
        val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (transformed !== decoded) decoded.recycle()
        return transformed
    }

    private fun ensureDir(dir: File) {
        if (!dir.exists() && !dir.mkdirs()) throw IOException("The photo folder is unavailable.")
    }

    private fun moveReplacing(temp: File, target: File) {
        try {
            java.nio.file.Files.move(
                temp.toPath(),
                target.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
            )
        } catch (error: Exception) {
            runCatching { temp.delete() }
            throw error
        }
    }

    companion object {
        const val ORIGINALS_DIR = "watch-photos"
        const val THUMBS_DIR = "watch-thumbs"
        const val THUMB_PREFIX = "thumb_"
        const val THUMB_SIZE = 512
        private const val THUMB_DECODE_DIM = 1600
        private const val PREVIEW_DECODE_DIM = 1600
        private const val MAX_IMPORT_BYTES = 40 * 1024 * 1024
        val NAME_PATTERN = Regex("^[A-Za-z0-9_-]{1,80}\\.(jpg|jpeg|png|webp)$")

        fun originalFileName(photoId: String, extension: String = "jpg"): String = "photo_$photoId.$extension"
        fun thumbnailFileName(photoId: String): String = "${THUMB_PREFIX}$photoId.jpg"
    }
}
