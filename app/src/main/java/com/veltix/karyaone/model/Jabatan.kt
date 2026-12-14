
package com.veltix.karyaone.model

data class Jabatan(
    val idJabatan: Long = 0,
    val namaJabatan: String,
    val gajiPokok: Double,
    val deskripsi: String? = null
)
