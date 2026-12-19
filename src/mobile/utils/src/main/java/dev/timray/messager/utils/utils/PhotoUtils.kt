package dev.timray.messager.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.io.encoding.Base64
import kotlin.random.Random

private val chars = ('a'..'z') + ('A'..'Z') + ('0'..'9') + '_' + "-"

fun createImageTempFile(context: Context): File {
    val random =
        (1..16)
            .map { Random.nextInt(0, chars.size).let { chars[it] } }
            .joinToString("")

    return File.createTempFile("JPG_$random", ".jpg")
}

fun createImageUrl(
    file: File,
    context: Context,
    applicationId: String,
): Uri =
    FileProvider.getUriForFile(
        context,
        applicationId,
        file,
    )

fun fileToBitmap(file: File): Bitmap = BitmapFactory.decodeFile(file.path)

fun base64EncodeFile(file: File): String {
    val bytes = file.readBytes()
    return Base64.encode(bytes)
}

context(context: Context)
fun uriToBitmap(uri: Uri): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(inputStream)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun bitmapToBase64(bitmap: Bitmap): String {
    val byteArrayOutputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
    val byteArray = byteArrayOutputStream.toByteArray()
    return Base64.encode(byteArray)
}

context(context: Context)
fun uriToBase64(uri: Uri): String? {
    return try {
        val bitmap = with(context) { uriToBitmap(uri) } ?: return null
        return bitmapToBase64(bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
