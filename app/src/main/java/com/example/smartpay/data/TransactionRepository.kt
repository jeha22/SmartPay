package com.example.smartpay.data

import android.util.Log
import io.appwrite.ID
import io.appwrite.Query
import io.appwrite.exceptions.AppwriteException
import java.util.Date

class TransactionRepository {

    // Simpan transaksi baru ke Appwrite
    suspend fun createTransaction(
        merchantId: String,
        amount: Int,
        method: String = "QRIS"
    ): Result<Boolean> {
        return try {
            val data = mapOf(
                "merchant_id" to merchantId,
                "amount" to amount,
                "method" to method,
                "status" to "SUCCESS",
                "timestamp" to Date().toString() // Simpan waktu saat ini
            )

            AppwriteClient.databases.createDocument(
                databaseId = AppwriteClient.DATABASE_ID,
                collectionId = AppwriteClient.COLLECTION_ID,
                documentId = ID.unique(),
                data = data
            )
            Result.success(true)
        } catch (e: AppwriteException) {
            Log.e("TransRepo", "Create Error: ${e.message}")
            Result.failure(e)
        }
    }

    // Ambil riwayat transaksi KHUSUS MILIK USER TERTENTU
    suspend fun getTransactions(userId: String): List<TransactionModel> {
        return try {
            val response = AppwriteClient.databases.listDocuments(
                databaseId = AppwriteClient.DATABASE_ID,
                collectionId = AppwriteClient.COLLECTION_ID,
                queries = listOf(
                    Query.equal("merchant_id", userId), // <--- FILTER PENTING
                    Query.orderDesc("\$createdAt")      // Urutkan dari terbaru
                )
            )

            // Mapping dari Dokumen Appwrite ke Model Data kita
            response.documents.map { doc ->
                val data = doc.data
                TransactionModel(
                    id = doc.id,
                    merchant_id = data["merchant_id"] as? String ?: "",
                    amount = (data["amount"] as? Number)?.toInt() ?: 0,
                    method = data["method"] as? String ?: "QRIS",
                    status = data["status"] as? String ?: "PENDING",
                    timestamp = data["timestamp"] as? String ?: ""
                )
            }
        } catch (e: AppwriteException) {
            Log.e("TransRepo", "Get Error: ${e.message}")
            emptyList()
        }
    }
}