package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}

fun formatCompactNumber(value: Long): String {
    val absVal = abs(value)
    return when {
        absVal >= 1_000_000_000L -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
        absVal >= 1_000_000L -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
        absVal >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> DecimalFormat("#,###").format(value)
    }
}

fun formatDecimal(value: Double, decimals: Int = 2): String {
    if (!value.isFinite()) return "—"
    return String.format(Locale.US, "%.${decimals}f", value)
}

fun generateQrBitmap(
    content: String,
    sizePx: Int = 720,
    fgColor: Int = Color.BLACK,
    bgColor: Int = Color.WHITE,
): Bitmap? {
    if (content.isBlank()) return null
    return runCatching {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 2,
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(bitMatrix.width, bitMatrix.height, Bitmap.Config.ARGB_8888)
        for (x in 0 until bitMatrix.width) {
            for (y in 0 until bitMatrix.height) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) fgColor else bgColor)
            }
        }
        bitmap
    }.getOrNull()
}

data class LocalImageInfo(
    val bitmap: Bitmap,
    val width: Int,
    val height: Int,
    val byteSize: Long,
    val mimeType: String,
    val displayName: String,
    val avgBrightness: Float,
    val contrastSpread: Float,
)

fun loadLocalImageInfo(context: Context, uri: Uri): LocalImageInfo? = runCatching {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri) ?: "image/unknown"
    var byteSize = 0L
    var displayName = "image"
    resolver.query(uri, arrayOf(OpenableColumns.SIZE, OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) byteSize = cursor.getLong(sizeIdx)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) displayName = cursor.getString(nameIdx)
            }
        }

    val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
    if (byteSize <= 0L) byteSize = rawBytes.size.toLong()

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val origW = bounds.outWidth
    val origH = bounds.outHeight

    val maxSide = 1600
    var sample = 1
    while (origW / sample > maxSide || origH / sample > maxSide) {
        sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        ?: return@runCatching null

    // Sample brightness/contrast quickly
    var sumL = 0.0
    var minL = 255.0
    var maxL = 0.0
    var samples = 0
    val stepX = max(1, bitmap.width / 24)
    val stepY = max(1, bitmap.height / 24)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val px = bitmap.getPixel(x, y)
            val l = 0.299 * Color.red(px) + 0.587 * Color.green(px) + 0.114 * Color.blue(px)
            sumL += l
            minL = min(minL, l)
            maxL = max(maxL, l)
            samples++
            x += stepX
        }
        y += stepY
    }
    val avgL = if (samples > 0) (sumL / samples / 255.0).toFloat() else 0.5f
    val contrast = ((maxL - minL) / 255.0).toFloat()

    LocalImageInfo(
        bitmap = bitmap,
        width = origW,
        height = origH,
        byteSize = byteSize,
        mimeType = mimeType,
        displayName = displayName,
        avgBrightness = avgL,
        contrastSpread = contrast,
    )
}.getOrNull()

fun compressBitmapBytes(
    bitmap: Bitmap,
    format: Bitmap.CompressFormat,
    quality: Int,
): ByteArray {
    val stream = ByteArrayOutputStream()
    bitmap.compress(format, quality.coerceIn(10, 100), stream)
    return stream.toByteArray()
}

fun saveBytesToGallery(
    context: Context,
    bytes: ByteArray,
    fileName: String,
    mimeType: String,
): Result<Uri> = runCatching {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, mimeType)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/TOOLVERSE")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: error("Unable to create MediaStore entry")
    resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Unable to write image")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }
    uri
}

fun shareImageBytes(
    context: Context,
    bytes: ByteArray,
    fileName: String,
    mimeType: String,
): Result<Unit> = runCatching {
    val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
    val outFile = File(dir, fileName)
    FileOutputStream(outFile).use { it.write(bytes) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, fileName))
}

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun webpLossyFormat(): Bitmap.CompressFormat =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Bitmap.CompressFormat.WEBP_LOSSY
    } else {
        @Suppress("DEPRECATION")
        Bitmap.CompressFormat.WEBP
    }
