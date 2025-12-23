package com.example.smartpay.data

import android.content.Context
import android.net.Uri
import io.appwrite.ID
import io.appwrite.Permission // Wajib import ini
import io.appwrite.Role       // Wajib import ini
import io.appwrite.models.InputFile
import io.appwrite.models.User
import java.io.File
import java.io.FileOutputStream

class AuthRepository {

    suspend fun login(email: String, pass: String): Result<Boolean> {
        try {
            AppwriteClient.account.createEmailPasswordSession(email, pass)
            return Result.success(true)
        } catch (e: Exception) { return Result.failure(e) }
    }

    suspend fun registerUser(email: String, pass: String, name: String): Result<Boolean> {
        try {
            AppwriteClient.account.create(ID.unique(), email, pass, name)
            return login(email, pass)
        } catch (e: Exception) { return Result.failure(e) }
    }

    suspend fun getUser(): User<Map<String, Any>>? {
        try { return AppwriteClient.account.get() } catch (e: Exception) { return null }
    }

    suspend fun logout() {
        try { AppwriteClient.account.deleteSession("current") } catch (e: Exception) {}
    }

    // --- UPLOAD DENGAN PERMISSION YANG BENAR ---
    suspend fun uploadProfilePicture(context: Context, uri: Uri): Result<String> {
        return try {
            // 1. Ambil User ID dulu untuk permission Write
            val user = AppwriteClient.account.get()
            val userId = user.id

            // 2. Siapkan File Cache (.jpg)
            val fileName = "avatar_${System.currentTimeMillis()}.jpg"
            val file = File(context.cacheDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }

            // 3. SET PERMISSION (SOLUSI FINAL AGAR TIDAK HILANG SAAT LOGOUT)
            val permissionsList = listOf(
                // READ: Role.any() -> Siapapun boleh LIHAT (termasuk session baru setelah login ulang)
                Permission.read(Role.any()),

                // UPDATE/DELETE: Role.user(userId) -> Hanya USER INI yang boleh ganti/hapus
                Permission.update(Role.user(userId)),
                Permission.delete(Role.user(userId))
            )

            // 4. Upload ke Storage dengan Permission
            val uploadedFile = AppwriteClient.storage.createFile(
                bucketId = "avatar",
                fileId = ID.unique(),
                file = InputFile.fromFile(file),
                permissions = permissionsList // <--- INI KUNCINYA
            )
            file.delete()

            // 5. Update Preferences
            val fileId = uploadedFile.id
            val currentPrefs = AppwriteClient.account.getPrefs()
            val newPrefs = currentPrefs.data.toMutableMap()
            newPrefs["avatarId"] = fileId

            AppwriteClient.account.updatePrefs(prefs = newPrefs)

            Result.success(fileId)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // --- DOWNLOAD ---
    suspend fun downloadAvatar(context: Context, fileId: String): Result<File> {
        return try {
            val file = File(context.cacheDir, "avatar_$fileId.jpg")

            if (file.exists() && file.length() > 0) return Result.success(file)

            // Karena permission sudah Role.any(), download ini pasti berhasil
            // terlepas dari session mana yang dipakai.
            val bytes = AppwriteClient.storage.getFilePreview(
                bucketId = "avatar",
                fileId = fileId
            )

            file.writeBytes(bytes)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}