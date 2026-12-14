package com.veltix.karyaone.model

data class User(
    val idUser: Long = 0,
    val nama: String,
    val email: String,
    val password: String,
    val role: String = "admin"
)