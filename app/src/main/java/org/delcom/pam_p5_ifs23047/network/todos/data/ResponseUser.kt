package org.delcom.pam_p5_ifs23047.network.todos.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseUser (
    val user: ResponseUserData
)

@Serializable
data class ResponseUserData(
    val id: String,
    val name: String,
    val username: String,
    val photo: String? = null,
    val about: String? = null,
    // HAPUS baris urgency di sini
    val createdAt: String,
    val updatedAt: String
)