package com.veltix.karyaone.model

data class KaryawanDenganJabatan(
    val idKaryawan: Long,
    val idJabatan: Long,
    val nama: String,
    val jenisKelamin: String?,
    val alamat: String?,
    val noHp: String?,
    val tanggalMasuk: String?,
    val namaJabatan: String
)