package com.nonthakorn.nonochanomapp

import kotlinx.serialization.Serializable // ตรวจสอบ Import ตัวนี้

@Serializable // ต้องมีบรรทัดนี้
data class Menu(
    val menuid: Int,
    val namemenu: String,
    val namemenu_en: String? = null, // ⭐ เพิ่มชื่อภาษาอังกฤษ
    val menupicture: String? = null,
    val pricestart: Double
)
