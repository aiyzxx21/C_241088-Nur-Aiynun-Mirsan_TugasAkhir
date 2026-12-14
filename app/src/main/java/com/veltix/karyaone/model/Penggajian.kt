
package com.veltix.karyaone.model

data class Penggajian(
    val idPenggajian: Long = 0,
    val idKaryawan: Long,
    val bulan: String,
    val tahun: Int,
    val gajiPokok: Double,
    val tunjangan: Double,
    val potongan: Double,
    val totalGaji: Double,
    val tanggalBayar: String?
)
