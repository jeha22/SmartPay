package com.example.smartpay.data

import android.content.Context
import io.appwrite.Client
import io.appwrite.services.Account
import io.appwrite.services.Databases
import io.appwrite.services.Storage // <-- Tambah ini

object AppwriteClient {
    // GANTI DENGAN PROJECT ID ANDA
    const val PROJECT_ID = "69476d85001fc2570e62"
    const val ENDPOINT = "https://nyc.cloud.appwrite.io/v1"
    const val DATABASE_ID = "69476da70020c7dd6653"
    const val COLLECTION_ID = "transactions"

    private lateinit var client: Client
    lateinit var account: Account
    lateinit var databases: Databases
    lateinit var storage: Storage // <-- Tambah variable ini

    fun init(context: Context) {
        client = Client(context)
            .setEndpoint(ENDPOINT)
            .setProject(PROJECT_ID)
            .setSelfSigned(true)

        account = Account(client)
        databases = Databases(client)
        storage = Storage(client) // <-- Inisialisasi Storage
    }
}