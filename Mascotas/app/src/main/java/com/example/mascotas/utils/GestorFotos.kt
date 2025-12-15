package com.example.mascotas.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

object GestorFotos {
    fun crearMultipartDesdUri(contexto: Context, uri: Uri, nombreCampo: String = "photo"): MultipartBody.Part? {
        try {
            val inputStream = contexto.contentResolver.openInputStream(uri) ?: return null

            val archivo = File(contexto.cacheDir, "foto_temporal_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(archivo)

            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            val requestBody = archivo.asRequestBody("image/*".toMediaTypeOrNull())

            return MultipartBody.Part.createFormData(nombreCampo, archivo.name, requestBody)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}