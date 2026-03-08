package org.delcom.pam_p5_ifs23047.network.todos.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestAuthRegister (
    val name: String,
    val username: String,
    val password: String
)

@Serializable
data class RequestAuthLogin (
    val username: String,
    val password: String
)

// TAMBAHKAN INI: Untuk fitur Ubah Profil & Ubah Password
@Serializable
data class RequestAuthUpdate (
    val name: String? = null,
    val username: String? = null,
    val password: String? = null,     // Digunakan sebagai password lama saat ganti password
    val newPassword: String? = null,  // Untuk fitur ganti password
    val about: String? = null         // Fitur Baru: Informasi Tentang
)

@Serializable
data class RequestAuthLogout (
    val authToken: String
)

@Serializable
data class RequestAuthRefreshToken (
    val authToken: String,
    val refreshToken: String,
)