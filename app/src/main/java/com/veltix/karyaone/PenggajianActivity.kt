
package com.veltix.karyaone

import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.model.Penggajian
import com.veltix.karyaone.model.Karyawan
import com.veltix.karyaone.model.Jabatan
import java.text.NumberFormat
import java.util.Locale

class PenggajianActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private lateinit var spKaryawan: Spinner
    private lateinit var spBulan: Spinner
    private lateinit var etTahun: EditText
    private lateinit var etTunjangan: EditText
    private lateinit var etTanggalBayar: EditText

    private lateinit var tvGajiPokok: TextView
    private lateinit var tvJumlahAlpa: TextView
    private lateinit var tvPotongan: TextView
    private lateinit var tvTotalGaji: TextView
    private lateinit var container: LinearLayout

    private val daftarKaryawan = ArrayList<Karyawan>()
    private val daftarJabatan = ArrayList<Jabatan>()

    private var gajiPokok = 0.0
    private var jumlahAlpa = 0
    private var potongan = 0.0
    private var totalGaji = 0.0

    private val namaBulan = listOf(
        "Januari", "Februari", "Maret", "April",
        "Mei", "Juni", "Juli", "Agustus",
        "September", "Oktober", "November", "Desember"
    )

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_penggajian)

        db = DatabaseHelper(this)

        spKaryawan = findViewById(R.id.spKaryawanGaji)
        spBulan = findViewById(R.id.spBulanGaji)
        etTahun = findViewById(R.id.etTahunGaji)
        etTunjangan = findViewById(R.id.etTunjanganGaji)
        etTanggalBayar = findViewById(R.id.etTanggalBayar)

        tvGajiPokok = findViewById(R.id.tvGajiPokok)
        tvJumlahAlpa = findViewById(R.id.tvJumlahAlpa)
        tvPotongan = findViewById(R.id.tvPotonganGaji)
        tvTotalGaji = findViewById(R.id.tvTotalGaji)
        container = findViewById(R.id.containerPenggajian)

        etTahun.setText("2026")

        setupBulan()
        muatKaryawan()

        spKaryawan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    ambilGajiPokok()
                    tampilkanHasil(0, 0.0, 0.0)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        spBulan.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    tampilkanHasil(0, 0.0, 0.0)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        findViewById<Button>(R.id.btnHitungGaji).setOnClickListener {
            hitungGaji()
        }

        findViewById<Button>(R.id.btnSimpanGaji).setOnClickListener {
            simpanGaji()
        }

        findViewById<Button>(R.id.btnKembaliGaji).setOnClickListener {
            finish()
        }

        tampilkanRiwayat()
    }

    // =====================================
    // PENGATURAN BULAN
    // =====================================

    private fun setupBulan() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            namaBulan
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spBulan.adapter = adapter
    }

    // =====================================
    // MEMUAT DATA KARYAWAN
    // =====================================

    private fun muatKaryawan() {

        daftarKaryawan.clear()
        daftarKaryawan.addAll(db.getAllKaryawan())

        val nama = daftarKaryawan.map { it.nama }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            nama
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spKaryawan.adapter = adapter

        daftarJabatan.clear()
        daftarJabatan.addAll(db.getAllJabatan())

        if (daftarKaryawan.isEmpty()) {
            Toast.makeText(
                this,
                "Tambahkan data karyawan terlebih dahulu",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =====================================
    // MENGAMBIL GAJI POKOK DARI JABATAN
    // =====================================

    private fun ambilGajiPokok() {

        if (daftarKaryawan.isEmpty()) {
            gajiPokok = 0.0
            tvGajiPokok.text = formatRupiah.format(0)
            return
        }

        val posisi = spKaryawan.selectedItemPosition

        if (posisi !in daftarKaryawan.indices) return

        val karyawan = daftarKaryawan[posisi]

        val jabatan = daftarJabatan.find {
            it.idJabatan == karyawan.idJabatan
        }

        gajiPokok = jabatan?.gajiPokok ?: 0.0

        tvGajiPokok.text = formatRupiah.format(gajiPokok)
    }

    // =====================================
    // MENGHITUNG GAJI OTOMATIS
    // =====================================

    private fun hitungGaji(): Boolean {

        if (daftarKaryawan.isEmpty()) {
            Toast.makeText(
                this,
                "Belum ada data karyawan",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        val tahun = etTahun.text.toString().toIntOrNull()

        if (tahun == null || tahun < 2000) {
            etTahun.error = "Masukkan tahun yang valid"
            return false
        }

        val tunjangan = etTunjangan.text.toString()
            .toDoubleOrNull() ?: 0.0

        if (tunjangan < 0) {
            etTunjangan.error = "Tunjangan tidak boleh negatif"
            return false
        }

        ambilGajiPokok()

        val posisi = spKaryawan.selectedItemPosition

        if (posisi !in daftarKaryawan.indices) return false

        val karyawan = daftarKaryawan[posisi]

        val bulanAngka = spBulan.selectedItemPosition + 1

        val periode = "%04d-%02d".format(tahun, bulanAngka)

        // Menghitung jumlah Alpa berdasarkan periode
        jumlahAlpa = db.getAllAbsensi().count {

            it.idKaryawan == karyawan.idKaryawan &&
                    it.status.equals("Alpa", ignoreCase = true) &&
                    it.tanggal.startsWith(periode)
        }

        // Gaji harian = gaji pokok / 26 hari
        val gajiHarian = gajiPokok / 26.0

        // Potongan otomatis berdasarkan jumlah Alpa
        potongan = jumlahAlpa * gajiHarian

        // Menghitung total gaji
        totalGaji = gajiPokok + tunjangan - potongan

        tampilkanHasil(jumlahAlpa, potongan, totalGaji)

        return true
    }

    // =====================================
    // MENAMPILKAN HASIL PERHITUNGAN
    // =====================================

    private fun tampilkanHasil(
        alpa: Int,
        potonganOtomatis: Double,
        total: Double
    ) {

        tvJumlahAlpa.text = "$alpa hari"
        tvPotongan.text = formatRupiah.format(potonganOtomatis)
        tvTotalGaji.text = formatRupiah.format(total)
    }

    // =====================================
    // MENYIMPAN DATA PENGGAJIAN
    // =====================================

    private fun simpanGaji() {

        if (daftarKaryawan.isEmpty()) return

        if (!hitungGaji()) return

        val tanggalBayar = etTanggalBayar.text.toString().trim()

        if (!tanggalBayar.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            etTanggalBayar.error = "Gunakan format YYYY-MM-DD"
            return
        }

        val posisi = spKaryawan.selectedItemPosition

        if (posisi !in daftarKaryawan.indices) return

        val karyawan = daftarKaryawan[posisi]

        val bulanAngka = spBulan.selectedItemPosition + 1

        val data = Penggajian(
            idKaryawan = karyawan.idKaryawan,
            bulan = "%02d".format(bulanAngka),
            tahun = etTahun.text.toString().toInt(),
            gajiPokok = gajiPokok,
            tunjangan = etTunjangan.text.toString().toDoubleOrNull() ?: 0.0,
            potongan = potongan,
            totalGaji = totalGaji,
            tanggalBayar = tanggalBayar
        )

        val hasil = db.tambahPenggajian(data)

        if (hasil != -1L) {

            Toast.makeText(
                this,
                "Data penggajian berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()

            tampilkanRiwayat()

        } else {

            Toast.makeText(
                this,
                "Penggajian untuk karyawan dan periode tersebut sudah ada",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =====================================
    // MENAMPILKAN RIWAYAT PENGGAJIAN
    // =====================================

    private fun tampilkanRiwayat() {

        container.removeAllViews()

        val semuaGaji = db.getAllPenggajian()

        if (semuaGaji.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Belum ada riwayat penggajian"
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(12, 24, 12, 24)
            }

            container.addView(kosong)
            return
        }

        semuaGaji.forEach { gaji ->

            val namaKaryawan = daftarKaryawan.find {
                it.idKaryawan == gaji.idKaryawan
            }?.nama ?: "Karyawan tidak ditemukan"

            // KARTU RIWAYAT PENGGAJIAN
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 16, 20, 16)
                setBackgroundColor(0xFFFFFFFF.toInt())
                elevation = 4f
            }

            // INFORMASI PENGGAJIAN
            val informasi = TextView(this).apply {

                text = """
                    $namaKaryawan

                    Periode: ${gaji.bulan}/${gaji.tahun}
                    Gaji pokok: ${formatRupiah.format(gaji.gajiPokok)}
                    Tunjangan: ${formatRupiah.format(gaji.tunjangan)}
                    Potongan: ${formatRupiah.format(gaji.potongan)}
                    Total diterima: ${formatRupiah.format(gaji.totalGaji)}
                    Tanggal bayar: ${gaji.tanggalBayar ?: "-"}
                """.trimIndent()

                textSize = 14f
                setTextColor(0xFF172554.toInt())
            }

            // =====================================
            // TOMBOL EDIT
            // =====================================

            val tombolEdit = Button(this).apply {
                text = "Edit"
                isAllCaps = false
                textSize = 12f
                setSingleLine(true)

                setOnClickListener {

                    val inputTunjangan = EditText(
                        this@PenggajianActivity
                    ).apply {

                        hint = "Masukkan tunjangan baru"

                        inputType =
                            android.text.InputType.TYPE_CLASS_NUMBER or
                                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

                        setText(gaji.tunjangan.toString())
                    }

                    AlertDialog.Builder(this@PenggajianActivity)
                        .setTitle("Edit Penggajian")
                        .setMessage(
                            "Perbarui tunjangan untuk $namaKaryawan"
                        )
                        .setView(inputTunjangan)
                        .setPositiveButton("Simpan") { _, _ ->

                            val tunjanganBaru =
                                inputTunjangan.text.toString().toDoubleOrNull()

                            if (tunjanganBaru == null || tunjanganBaru < 0) {

                                Toast.makeText(
                                    this@PenggajianActivity,
                                    "Tunjangan tidak valid",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } else {

                                val dataBaru = gaji.copy(
                                    tunjangan = tunjanganBaru,
                                    totalGaji = gaji.gajiPokok +
                                            tunjanganBaru - gaji.potongan
                                )

                                val hasil = db.updatePenggajian(dataBaru)

                                if (hasil > 0) {

                                    Toast.makeText(
                                        this@PenggajianActivity,
                                        "Penggajian berhasil diperbarui",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    tampilkanRiwayat()

                                } else {

                                    Toast.makeText(
                                        this@PenggajianActivity,
                                        "Gagal memperbarui penggajian",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            }

            // =====================================
            // TOMBOL HAPUS
            // =====================================

            val tombolHapus = Button(this).apply {
                text = "Hapus"
                isAllCaps = false
                textSize = 12f
                setSingleLine(true)

                setOnClickListener {

                    AlertDialog.Builder(this@PenggajianActivity)
                        .setTitle("Hapus Penggajian")
                        .setMessage(
                            "Yakin ingin menghapus transaksi ini?"
                        )
                        .setPositiveButton("Hapus") { _, _ ->

                            val hasil = db.hapusPenggajian(
                                gaji.idPenggajian
                            )

                            if (hasil > 0) {

                                Toast.makeText(
                                    this@PenggajianActivity,
                                    "Data berhasil dihapus",
                                    Toast.LENGTH_SHORT
                                ).show()

                                tampilkanRiwayat()

                            } else {

                                Toast.makeText(
                                    this@PenggajianActivity,
                                    "Gagal menghapus data",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            }

            // =====================================
            // BARIS TOMBOL EDIT DAN HAPUS
            // =====================================

            val barisTombol = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, 12, 0, 0)
            }

            val parameterEdit = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginEnd = 6
            }

            val parameterHapus = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = 6
            }

            barisTombol.addView(tombolEdit, parameterEdit)
            barisTombol.addView(tombolHapus, parameterHapus)

            // MENAMBAHKAN KOMPONEN KE KARTU
            card.addView(informasi)
            card.addView(barisTombol)

            val parameter = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parameter.setMargins(0, 0, 0, 16)

            container.addView(card, parameter)
        }
    }

    // =====================================
    // MEMPERBARUI RIWAYAT SAAT KEMBALI
    // =====================================

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized && ::container.isInitialized) {
            muatKaryawan()
            tampilkanRiwayat()
        }
    }
}
