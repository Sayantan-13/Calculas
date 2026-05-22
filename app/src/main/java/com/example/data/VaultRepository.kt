package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class VaultRepository(
    private val context: Context,
    private val dao: VaultDao
) {
    val allPhotos: Flow<List<SavedPhoto>> = dao.getAllPhotos()

    suspend fun getPasscode(): String? = withContext(Dispatchers.IO) {
        dao.getSetting("passcode")?.value
    }

    suspend fun setPasscode(passcode: String) = withContext(Dispatchers.IO) {
        dao.saveSetting(VaultSetting("passcode", passcode))
    }

    suspend fun addPhotoFromStream(inputStream: InputStream, title: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // Ensure directory exists
            val vaultDir = File(context.filesDir, "hidden_vault")
            if (!vaultDir.exists()) {
                vaultDir.mkdirs()
            }

            // Create unique file name
            val fileName = "img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.vault"
            val targetFile = File(vaultDir, fileName)

            // Copy stream
            FileOutputStream(targetFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }

            // Insert into DB
            val savedPhoto = SavedPhoto(
                filePath = targetFile.absolutePath,
                title = title.ifEmpty { "Secret Photo" }
            )
            dao.insertPhoto(savedPhoto)
            true
        } catch (e: Exception) {
            Log.e("VaultRepository", "Failed to transfer photo", e)
            false
        }
    }

    suspend fun deletePhoto(photo: SavedPhoto): Boolean = withContext(Dispatchers.IO) {
        try {
            // Delete actual file
            val file = File(photo.filePath)
            if (file.exists()) {
                file.delete()
            }
            // Delete DB record
            dao.deletePhotoById(photo.id)
            true
        } catch (e: Exception) {
            Log.e("VaultRepository", "Failed to delete photo", e)
            false
        }
    }
}
