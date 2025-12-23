package com.example.smartpay.data

data class TransactionModel(
    val id: String = "",           // ID dokumen dari Appwrite
    val merchant_id: String,       //
    val amount: Int,               //
    val method: String,            //
    val status: String,            //
    val timestamp: String          //  Disimpan sebagai String ISO8601
)