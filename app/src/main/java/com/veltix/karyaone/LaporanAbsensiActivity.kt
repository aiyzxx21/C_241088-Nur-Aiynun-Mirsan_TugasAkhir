
package com.veltix.karyaone

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.model.Absensi

class LaporanAbsensiActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private lateinit var spBulan: Spinner
    private lateinit var etTahun: EditText
    private lateinit var container: LinearLayout

    private lateinit var tvTotal: TextView
    private lateinit var tvHadir: TextView
    private lateinit var tvIzin: TextView
    private lateinit var tvSakit: TextView
    private lateinit var tvAlpa: TextView

    private var dataLaporanPDF = emptyList<Absensi>()

    private var jumlahHadirPDF = 0
    private var jumlahIzinPDF = 0
    private var jumlahSakitPDF = 0
    private var jumlahAlpaPDF = 0

    private val bulan = listOf(
        "Januari", "Februari", "Maret", "April",
        "Mei", "Juni", "Juli", "Agustus",
        "September", "Oktober", "November", "Desember"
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
        setContentView(R.layout.activity_laporan_absensi)

        db = DatabaseHelper(this)

        spBulan = findViewById(R.id.spBulanAbsensi)
        etTahun = findViewById(R.id.etTahunAbsensi)
        container = findViewById(R.id.containerLaporanAbsensi)

        tvTotal = findViewById(R.id.tvTotalAbsensiLaporan)
        tvHadir = findViewById(R.id.tvJumlahHadir)
        tvIzin = findViewById(R.id.tvJumlahIzin)
        tvSakit = findViewById(R.id.tvJumlahSakit)
        tvAlpa = findViewById(R.id.tvJumlahAlpa)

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

        // TOMBOL FILTER
        findViewById<Button>(R.id.btnFilterAbsensi)
            .setOnClickListener {
                tampilkanLaporan()
            }

        // TOMBOL EKSPOR PDF
        findViewById<Button>(R.id.btnExportAbsensiPDF)
            .setOnClickListener {
                eksporLaporanPDF()
            }

        // TOMBOL KEMBALI
        findViewById<Button>(R.id.btnKembaliLaporanAbsensi)
            .setOnClickListener {
                finish()
            }

        tampilkanLaporan()
    }

    // =====================================
    // MENAMPILKAN LAPORAN ABSENSI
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

        val periode = "$tahun-$bulanDipilih"

        val laporan = db.getAllAbsensi().filter {
            it.tanggal.startsWith(periode)
        }

        jumlahHadirPDF = laporan.count {
            it.status.equals("Hadir", ignoreCase = true)
        }

        jumlahIzinPDF = laporan.count {
            it.status.equals("Izin", ignoreCase = true)
        }

        jumlahSakitPDF = laporan.count {
            it.status.equals("Sakit", ignoreCase = true)
        }

        jumlahAlpaPDF = laporan.count {
            it.status.equals("Alpa", ignoreCase = true)
        }

        tvTotal.text = "Total Absensi: ${laporan.size}"
        tvHadir.text = "Hadir: $jumlahHadirPDF"
        tvIzin.text = "Izin: $jumlahIzinPDF"
        tvSakit.text = "Sakit: $jumlahSakitPDF"
        tvAlpa.text = "Alpa: $jumlahAlpaPDF"

        container.removeAllViews()

        if (laporan.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Tidak ada data absensi pada periode ini"
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(12, 24, 12, 24)
            }

            container.addView(kosong)
            return
        }

        val daftarKaryawan = db.getAllKaryawan()

        laporan.forEach { absensi ->

            val nama = daftarKaryawan.find {
                it.idKaryawan == absensi.idKaryawan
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

                    Tanggal: ${absensi.tanggal}
                    Jam Masuk: ${absensi.jamMasuk ?: "-"}
                    Jam Keluar: ${absensi.jamKeluar ?: "-"}
                    Status: ${absensi.status}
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

        val periode = "$tahun-$bulanDipilih"

        dataLaporanPDF = db.getAllAbsensi().filter {
            it.tanggal.startsWith(periode)
        }

        if (dataLaporanPDF.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada data absensi untuk diekspor",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        jumlahHadirPDF = dataLaporanPDF.count {
            it.status.equals("Hadir", ignoreCase = true)
        }

        jumlahIzinPDF = dataLaporanPDF.count {
            it.status.equals("Izin", ignoreCase = true)
        }

        jumlahSakitPDF = dataLaporanPDF.count {
            it.status.equals("Sakit", ignoreCase = true)
        }

        jumlahAlpaPDF = dataLaporanPDF.count {
            it.status.equals("Alpa", ignoreCase = true)
        }

        val namaBulan = bulan[spBulan.selectedItemPosition]

        buatDokumenPDF.launch(
            "Laporan_Absensi_${namaBulan}_$tahun.pdf"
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

                // HEADER
                canvas.drawText(
                    "KARYAONE",
                    40f,
                    y,
                    paintJudul
                )

                y += 28f

                canvas.drawText(
                    "LAPORAN ABSENSI KARYAWAN",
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

                // RINGKASAN HALAMAN PERTAMA
                if (nomorHalaman == 1) {

                    canvas.drawText(
                        "RINGKASAN ABSENSI",
                        40f,
                        y,
                        paintJudul
                    )

                    y += 25f

                    canvas.drawText(
                        "Total Absensi: ${dataLaporanPDF.size}",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Hadir: $jumlahHadirPDF",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Izin: $jumlahIzinPDF",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Sakit: $jumlahSakitPDF",
                        40f,
                        y,
                        paint
                    )

                    y += 20f

                    canvas.drawText(
                        "Alpa: $jumlahAlpaPDF",
                        40f,
                        y,
                        paint
                    )

                    y += 30f
                }

                // DETAIL ABSENSI
                canvas.drawText(
                    "DETAIL ABSENSI KARYAWAN",
                    40f,
                    y,
                    paintJudul
                )

                y += 25f

                while (
                    posisiData < dataLaporanPDF.size &&
                    y < 770f
                ) {

                    val absensi = dataLaporanPDF[posisiData]

                    val nama = daftarKaryawan.find {
                        it.idKaryawan == absensi.idKaryawan
                    }?.nama ?: "Karyawan tidak ditemukan"

                    canvas.drawText(
                        "Karyawan: $nama",
                        40f,
                        y,
                        paint
                    )

                    y += 18f

                    canvas.drawText(
                        "Tanggal: ${absensi.tanggal}",
                        40f,
                        y,
                        paint
                    )

                    y += 18f

                    canvas.drawText(
                        "Jam Masuk: ${absensi.jamMasuk ?: "-"}",
                        40f,
                        y,
                        paint
                    )

                    y += 18f

                    canvas.drawText(
                        "Jam Keluar: ${absensi.jamKeluar ?: "-"}",
                        40f,
                        y,
                        paint
                    )

                    y += 18f

                    canvas.drawText(
                        "Status: ${absensi.status}",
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
                    "KaryaOne - Laporan Absensi",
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

            // SIMPAN FILE
            contentResolver.openOutputStream(uri)?.use { output ->
                pdfDocument.writeTo(output)
            } ?: throw Exception(
                "Lokasi penyimpanan tidak tersedia"
            )

            Toast.makeText(
                this,
                "Laporan absensi PDF berhasil disimpan",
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
