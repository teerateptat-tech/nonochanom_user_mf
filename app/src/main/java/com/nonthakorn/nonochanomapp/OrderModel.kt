package com.nonthakorn.nonochanomapp

import kotlinx.serialization.Serializable

class OrderModel {
    // ในโปรเจกต์ Ilovetiktok (ฝั่ง User)
    @Serializable
    data class OrderData(
        val userid: Int? = null,
        val menuid: Int,
        val cupsize: String,
        val topping: String,
        val detailtext: String? = "",
        val status: String = "pending"
    )
}