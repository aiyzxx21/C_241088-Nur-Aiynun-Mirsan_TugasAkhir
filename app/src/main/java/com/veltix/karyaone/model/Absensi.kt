
package com.veltix.karyaone.model

data class Absensi(
    val idAbsensi: Long = 0,
    val idKaryawan: Long,
    val tanggal: String,
    val jamMasuk: String? = null,
    val jamKeluar: String? = null,
    val status: String
)
