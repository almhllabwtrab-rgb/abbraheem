package com.lawfirm.manager.utils

import android.content.Context
import android.net.Uri
import com.lawfirm.manager.data.AppDatabase
import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptedBackupManager {
    private const val KEY_ALIAS = "LawFirm_Master_256Bit_Secret_Key!"

    private fun deriveKey(): SecretKeySpec {
        val keyBytes = KEY_ALIAS.toByteArray(Charsets.UTF_8).copyOf(32)
        return SecretKeySpec(keyBytes, "AES")
    }

    fun exportEncryptedDatabase(context: Context, destinationUri: Uri): Result<Unit> {
        return try {
            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            if (!dbFile.exists()) return Result.failure(IllegalStateException("لا توجد قاعدة بيانات حالياً"))

            val rawBytes = dbFile.readBytes()
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(), GCMParameterSpec(128, iv))
            val encryptedBytes = cipher.doFinal(rawBytes)

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(iv)
                out.write(encryptedBytes)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun importEncryptedDatabase(context: Context, sourceUri: Uri): Result<Unit> {
        return try {
            val allBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("تعذر قراءة الملف"))

            if (allBytes.size <= 12) return Result.failure(IllegalArgumentException("ملف نسخ احتياطي غير صالح"))

            val iv = allBytes.copyOfRange(0, 12)
            val cipherText = allBytes.copyOfRange(12, allBytes.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(), GCMParameterSpec(128, iv))
            val decryptedBytes = cipher.doFinal(cipherText)

            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            dbFile.parentFile?.mkdirs()
            File(dbFile.path).writeBytes(decryptedBytes)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
