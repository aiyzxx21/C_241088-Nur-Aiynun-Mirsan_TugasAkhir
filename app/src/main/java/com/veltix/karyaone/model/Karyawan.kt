
package com.veltix.karyaone.model

data class Karyawan(
    val idKaryawan: Long = 0,
    val idJabatan: Long,
    val nama: String,
    val jenisKelamin: String? = null,
    val alamat: String? = null,
    val noHp: String? = null,
    val tanggalMasuk: String? = null
)
