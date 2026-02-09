package com.nonthakorn.nonochanomapp.models

data class Product(
    val id: String,
    val nameEn: String,
    val nameTh: String,
    val price: Double,
    val descriptionEn: String,
    val descriptionTh: String,
    val imageResource: Int,
    val category: String = "drink",
    val isAvailable: Boolean = true
) {
    // Helper functions to get localized content
    fun getName(isEnglish: Boolean): String {
        return if (isEnglish) nameEn else nameTh
    }

    fun getDescription(isEnglish: Boolean): String {
        return if (isEnglish) descriptionEn else descriptionTh
    }
}