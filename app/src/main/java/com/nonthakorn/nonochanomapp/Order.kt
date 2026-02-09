package com.nonthakorn.nonochanomapp.models

import kotlinx.serialization.Serializable

// Model สำหรับบันทึกลง Supabase
@Serializable
data class OrderRequest(
    val userid: Int,
    val menuid: Int,
    val cupsize: String, // "medium" หรือ "large"
    val topping: String, // "none", "pearl", "jelly"
    val status: String = "pending",
    val detailtext: String? = null
)

// Model สำหรับแสดงผลในแอป
data class Order(
    val id: String,
    val dateTime: String,
    val statusEn: String,
    val statusTh: String,
    val statusColor: Int,
    val menuEn: String,
    val menuTh: String,
    val menuSizeEn: String,
    val menuSizeTh: String,
    val toppingsEn: String,
    val toppingsTh: String,
    val imageResource: Int,
    val price: Double = 0.0,
    val customerNote: String? = null  // ⭐ เพิ่มบรรทัดนี้
) {
    fun getStatus(isEnglish: Boolean): String {
        return if (isEnglish) statusEn else statusTh
    }

    fun getMenu(isEnglish: Boolean): String {
        return if (isEnglish) menuEn else menuTh
    }

    fun getMenuSize(isEnglish: Boolean): String {
        return if (isEnglish) menuSizeEn else menuSizeTh
    }

    fun getToppings(isEnglish: Boolean): String {
        return if (isEnglish) toppingsEn else toppingsTh
    }
}