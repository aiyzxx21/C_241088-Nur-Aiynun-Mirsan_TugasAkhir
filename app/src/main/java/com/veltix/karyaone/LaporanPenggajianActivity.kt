
package com.veltix.karyaone

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.graphics.Color
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.model.Penggajian
import java.text.NumberFormat
import java.util.Locale

class LaporanPenggajianActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private lateinit var spBulan: Spinner
    private lateinit var etTahun: EditText
    private lateinit var container: LinearLayout

    private lateinit var tvJumlahTransaksi: TextView
    private lateinit var tvTotalGajiPokok: TextView
    private lateinit var tvTotalTunjangan: TextView
    private lateinit var tvTotalPotongan: TextView
    private lateinit var tvTotalDibayarkan: TextView

    private var dataLaporanPDF = emptyList<Penggajian>()

    private val bulan = listOf(
        "Januari", "Februari", "Maret", "April",
        "Mei", "Juni", "Juli", "Agustus",
        "September", "Oktober", "November", "Desember"
    )

    private val rupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    // PEMILIH LOKASI PENYIMPANAN PDF
    private val buatDokumenPDF =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri: Uri? ->

            if (uri != null) {
                buatPDF(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan_penggajian)

        db = DatabaseHelper(this)

        spBulan = findViewById(R.id.spFilterBulan)
        etTahun = findViewById(R.id.etFilterTahun)
        container = findViewById(R.id.containerLaporan)

        tvJumlahTransaksi = findViewById(R.id.tvJumlahTransaksi)
        tvTotalGajiPokok = findViewById(R.id.tvTotalGajiPokok)
        tvTotalTunjangan = findViewById(R.id.tvTotalTunjangan)
        tvTotalPotongan = findViewById(R.id.tvTotalPotongan)
        tvTotalDibayarkan = findViewById(R.id.tvTotalDibayarkan)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            bulan
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spBulan.adapter = adapter

        etTahun.setText("2026")

        // TOMBOL FILTER LAPORAN
        findViewById<Button>(R.id.btnFilterLaporan)
            .setOnClickListener {
                tampilkanLaporan()
            }

        // TOMBOL EKSPOR PDF
        findViewById<Button>(R.id.btnExportPDF)
            .setOnClickListener {
                eksporLaporanPDF()
            }

        // TOMBOL KEMBALI
        findViewById<Button>(R.id.btnKembaliLaporan)
            .setOnClickListener {
                finish()
            }

        tampilkanLaporan()
    }

    // =====================================
    // MENAMPILKAN LAPORAN PENGGAJIAN
    // =====================================

    private fun tampilkanLaporan() {

        val tahun = etTahun.text.toString().toIntOrNull()

        if (tahun == null || tahun < 2000) {
            etTahun.error = "Masukkan tahun yang valid"
            return
        }

        val bulanDipilih = "%02d".format(
            spBulan.selectedItemPosition + 1
        )

        val semuaGaji = db.getAllPenggajian()

        val laporan = semuaGaji.filter {
            it.bulan == bulanDipilih &&
                    it.tahun == tahun
        }

        val totalPokok = laporan.sumOf { it.gajiPokok }
        val totalTunjangan = laporan.sumOf { it.tunjangan }
        val totalPotongan = laporan.sumOf { it.potongan }
        val totalDibayarkan = laporan.sumOf { it.totalGaji }

        tvJumlahTransaksi.text =
            "Jumlah Transaksi: ${laporan.size}"

        tvTotalGajiPokok.text =
            "Total Gaji Pokok: ${rupiah.format(totalPokok)}"

        tvTotalTunjangan.text =
            "Total Tunjangan: ${rupiah.format(totalTunjangan)}"

        tvTotalPotongan.text =
            "Total Potongan: ${rupiah.format(totalPotongan)}"

        tvTotalDibayarkan.text =
            "Total Gaji Dibayarkan: ${rupiah.format(totalDibayarkan)}"

        container.removeAllViews()

        if (laporan.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Tidak ada transaksi pada periode ini"
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(12, 24, 12, 24)
            }

            container.addView(kosong)
            return
        }

        val daftarKaryawan = db.getAllKaryawan()

        laporan.forEach { gaji ->

            val nama = daftarKaryawan.find {
                it.idKaryawan == gaji.idKaryawan
            }?.nama ?: "Karyawan tidak ditemukan"

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 16, 18, 16)
                setBackgroundColor(Color.WHITE)
                elevation = 3f
            }

            val detail = TextView(this).apply {
                text = """
                    $nama

                    Periode: ${gaji.bulan}/${gaji.tahun}
                    Gaji Pokok: ${rupiah.format(gaji.gajiPokok)}
                    Tunjangan: ${rupiah.format(gaji.tunjangan)}
                    Potongan: ${rupiah.format(gaji.potongan)}
                    Total Diterima: ${rupiah.format(gaji.totalGaji)}
                    Tanggal Bayar: ${gaji.tanggalBayar ?: "-"}
                """.trimIndent()

                textSize = 14f
                setTextColor(0xFF172554.toInt())
            }

            card.addView(detail)

            val parameter = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parameter.setMargins(0, 0, 0, 14)

            container.addView(card, parameter)
        }
    }

    // =====================================
    // MEMULAI EKSPOR PDF
    // =====================================

    private fun eksporLaporanPDF() {

        val tahun = etTahun.text.toString().toIntOrNull()

        if (tahun == null || tahun < 2000) {
            etTahun.error = "Masukkan tahun yang valid"
            return
        }

        val bulanDipilih = "%02d".format(
            spBulan.selectedItemPosition + 1
        )

        dataLaporanPDF = db.getAllPenggajian().filter {
            it.bulan == bulanDipilih &&
                    it.tahun == tahun
        }

        if (dataLaporanPDF.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada data penggajian untuk diekspor",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val namaBulan = bulan[spBulan.selectedItemPosition]

        buatDokumenPDF.launch(
            "Laporan_Penggajian_${namaBulan}_$tahun.pdf"
        )
    }

    // =====================================
    // MEMBUAT DOKUMEN PDF
    // =====================================

    private fun buatPDF(uri: Uri) {

        val pdfDocument = PdfDocument()

        val lebar = 595
        val tinggi = 842

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            isAntiAlias = true
        }

        val paintJudul = Paint().apply {
            color = Color.BLACK
            textSize = 19f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val paintSubjudul = Paint().apply {
            color = Color.DKGRAY
            textSize = 11f
            isAntiAlias = true
        }

        val paintGaris = Paint().apply {
            color = Color.GRAY
            strokeWidth = 1f
        }

        val daftarKaryawan = db.getAllKaryawan()

        val totalPokok = dataLaporanPDF.sumOf {
            it.gajiPokok
        }

        val totalTunjangan = dataLaporanPDF.sumOf {
            it.tunjangan
        }

        val totalPotongan = dataLaporanPDF.sumOf {
            it.potongan
        }

        val totalDibayarkan = dataLaporanPDF.sumOf {
            it.totalGaji
        }

        val namaBulan = bulan[spBulan.selectedItemPosition]
        val tahun = etTahun.text.toString()

        var nomorHalaman = 1
        var posisiData = 0

        try {

            while (posisiData < dataLaporanPDF.size) {

                val informasiHalaman =
                    PdfDocument.PageInfo.Builder(
                        lebar,
                        tinggi,
                        nomorHalaman
                    ).create()

                val halaman =
                    pdfDocument.startPage(informasiHalaman)

                val canvas: Canvas = halaman.canvas

                var y = 50f

                // HEADER LAPORAN
                canvas.drawText(
                    "KARYAONE",
                    40f,
                    y,
                    paintJudul
                )

                y += 28f

                canvas.drawText(
                    "LAPORAN PENGGAJIAN KARYAWAN",
                    40f,
                    y,
                    paintJudul
                )

                y += 25f

                canvas.drawText(
                    "Periode: $namaBulan $tahun",
                    40f,
                    y,
                    paintSubjudul
                )

                y += 20f

                canvas.drawLine(
                    40f,
                    y,
                    555f,
                    y,
                    paintGaris
                )

                y += 25f

                // RINGKASAN PADA HALAMAN PERTAMA
                if (nomorHalaman == 1) {

                    canvas.drawText(
                        "RINGKASAN PENGGAJIAN",
                        40f,
                        y,
                        paintJudul
                    )

                    y += 25f

                    canvas.drawText(
                        "Jumlah transaksi: ${dataLaporanPDF.size}",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Total gaji pokok: ${rupiah.format(totalPokok)}",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Total tunjangan: ${rupiah.format(totalTunjangan)}",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Total potongan: ${rupiah.format(totalPotongan)}",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Total dibayarkan: ${rupiah.format(totalDibayarkan)}",
                        40f,
                        y,
                        paint
                    )

                    y += 30f
                }

                // DETAIL TRANSAKSI
                canvas.drawText(
                    "DETAIL TRANSAKSI",
                    40f,
                    y,
                    paintJudul
                )

                y += 25f

                while (
                    posisiData < dataLaporanPDF.size &&
                    y < 770f
                ) {

                    val gaji = dataLaporanPDF[posisiData]

                    val nama = daftarKaryawan.find {
                        it.idKaryawan == gaji.idKaryawan
                    }?.nama ?: "Karyawan tidak ditemukan"

                    canvas.drawText(
                        "Karyawan: $nama",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Periode: ${gaji.bulan}/${gaji.tahun}",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Gaji pokok: ${rupiah.format(gaji.gajiPokok)}",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Tunjangan: ${rupiah.format(gaji.tunjangan)}",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Potongan: ${rupiah.format(gaji.potongan)}",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Total diterima: ${rupiah.format(gaji.totalGaji)}",
                        40f,
                        y,
                        paint
                    )

                    y += 17f

                    canvas.drawText(
                        "Tanggal bayar: ${gaji.tanggalBayar ?: "-"}",
                        40f,
                        y,
                        paint
                    )

                    y += 15f

                    canvas.drawLine(
                        40f,
                        y,
                        555f,
                        y,
                        paintGaris
                    )

                    y += 25f

                    posisiData++
                }

                // FOOTER
                canvas.drawText(
                    "KaryaOne - Laporan Penggajian",
                    40f,
                    815f,
                    paintSubjudul
                )

                canvas.drawText(
                    "Halaman $nomorHalaman",
                    480f,
                    815f,
                    paintSubjudul
                )

                pdfDocument.finishPage(halaman)

                nomorHalaman++
            }

            // SIMPAN FILE PDF
            contentResolver.openOutputStream(uri)?.use { output ->
                pdfDocument.writeTo(output)
            } ?: throw Exception(
                "Lokasi penyimpanan tidak tersedia"
            )

            Toast.makeText(
                this,
                "Laporan PDF berhasil disimpan",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Gagal membuat PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()

        } finally {
            pdfDocument.close()
        }
    }
}
