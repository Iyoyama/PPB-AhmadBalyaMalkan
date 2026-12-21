package com.example.week11_material_studimarketplacesiswa.model

/** Data siswa + toko yang bisa diedit di Pengaturan Toko */
data class UserProfile(
    val fullName: String,
    val className: String,
    val storeName: String,
    val storeDescription: String,
    val phone: String
)