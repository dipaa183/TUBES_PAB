package com.ikiloh.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

/** Teks biasa untuk bagian form-data. */
fun String.toTextBody(): RequestBody = this.toRequestBody("text/plain".toMediaType())

/** Ubah gambar pilihan pengguna (Uri) jadi bagian multipart, diperkecil agar < 2 MB. */
fun Context.uriToImagePart(fieldName: String, uri: Uri, maxSide: Int = 1280): MultipartBody.Part? {
    val original = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null

    val ratio = minOf(1f, maxSide.toFloat() / maxOf(original.width, original.height))
    val bitmap = if (ratio < 1f) {
        Bitmap.createScaledBitmap(original, (original.width * ratio).toInt(), (original.height * ratio).toInt(), true)
    } else original

    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)

    val body = out.toByteArray().toRequestBody("image/jpeg".toMediaType())
    return MultipartBody.Part.createFormData(fieldName, "upload.jpg", body)
}