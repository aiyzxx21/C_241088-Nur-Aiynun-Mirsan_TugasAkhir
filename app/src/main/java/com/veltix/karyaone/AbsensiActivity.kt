
package com.veltix.karyaone

import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.model.Absensi
import java.text.SimpleDateFormat
import java.util.Locale

class AbsensiActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var spKaryawan: Spinner
    private lateinit var spStatus: Spinner
    private lateinit var etTanggal: EditText
    private lateinit var etJamMasuk: EditText
    private lateinit var etJamKeluar: EditText
    private lateinit var btnSimpan: Button
    private lateinit var containerAbsensi: LinearLayout

    private val daftarIdKaryawan = ArrayList<Long>()
    private var idAbsensiEdit: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_absensi)

        databaseHelper = DatabaseHelper(this)

        spKaryawan = findViewById(R.id.spKaryawanAbsensi)
        spStatus = findViewById(R.id.spStatusAbsensi)
        etTanggal = findViewById(R.id.etTanggalAbsensi)
        etJamMasuk = findViewById(R.id.etJamMasuk)
        etJamKeluar = findViewById(R.id.etJamKeluar)
        btnSimpan = findViewById(R.id.btnSimpanAbsensi)
        containerAbsensi = findViewById(R.id.containerAbsensi)

        muatDropdownKaryawan()

        btnSimpan.setOnClickListener {
            simpanAbsensi()
        }

        findViewById<Button>(R.id.btnKembaliAbsensi)
            .setOnClickListener {
                finish()
            }

        tampilkanAbsensi()
    }

    // ==========================================
    // MEMUAT DROPDOWN KARYAWAN
    // ==========================================

    private fun muatDropdownKaryawan() {

        val daftarKaryawan = databaseHelper.getAllKaryawan()

        daftarIdKaryawan.clear()

        val namaKaryawan = daftarKaryawan.map {
            daftarIdKaryawan.add(it.idKaryawan)
            it.nama
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            namaKaryawan
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spKaryawan.adapter = adapter
    }

    // ==========================================
    // MEMVALIDASI DAN MENORMALKAN WAKTU
    // ==========================================

    private fun normalisasiWaktu(waktu: String): String? {

        val nilai = waktu.trim()

        // Menerima format 08:00 maupun 8:00
        if (!nilai.matches(Regex("^\\d{1,2}:\\d{2}$"))) {
            return null
        }

        val bagian = nilai.split(":")

        val jam = bagian[0].toIntOrNull() ?: return null
        val menit = bagian[1].toIntOrNull() ?: return null

        if (jam !in 0..23 || menit !in 0..59) {
            return null
        }

        return String.format(
            Locale.US,
            "%02d:%02d",
            jam,
            menit
        )
    }

    // Mengubah waktu menjadi total menit
    private fun waktuKeMenit(waktu: String): Int? {

        val normal = normalisasiWaktu(waktu) ?: return null
        val bagian = normal.split(":")

        val jam = bagian[0].toInt()
        val menit = bagian[1].toInt()

        return (jam * 60) + menit
    }

    // ==========================================
    // VALIDASI TANGGAL
    // ==========================================

    private fun tanggalValid(tanggal: String): Boolean {

        return try {
            val format = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )

            format.isLenient = false

            val hasil = format.parse(tanggal)
            hasil != null && format.format(hasil) == tanggal

        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // MENYIMPAN DATA ABSENSI
    // ==========================================

    private fun simpanAbsensi() {

        val tanggal = etTanggal.text.toString().trim()
        val jamMasukInput = etJamMasuk.text.toString().trim()
        val jamKeluarInput = etJamKeluar.text.toString().trim()

        // Memeriksa data karyawan
        if (daftarIdKaryawan.isEmpty()) {
            Toast.makeText(
                this,
                "Tambahkan data karyawan terlebih dahulu",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Memeriksa tanggal
        if (tanggal.isEmpty()) {
            etTanggal.error = "Tanggal wajib diisi"
            etTanggal.requestFocus()
            return
        }

        if (!tanggalValid(tanggal)) {
            etTanggal.error = "Gunakan tanggal yang valid (YYYY-MM-DD)"
            etTanggal.requestFocus()
            return
        }

        // Memeriksa jam masuk
        val jamMasuk = if (jamMasukInput.isNotEmpty()) {
            normalisasiWaktu(jamMasukInput)
        } else {
            null
        }

        if (jamMasukInput.isNotEmpty() && jamMasuk == null) {
            etJamMasuk.error = "Contoh format yang benar: 08:00"
            etJamMasuk.requestFocus()
            return
        }

        // Memeriksa jam keluar
        val jamKeluar = if (jamKeluarInput.isNotEmpty()) {
            normalisasiWaktu(jamKeluarInput)
        } else {
            null
        }

        if (jamKeluarInput.isNotEmpty() && jamKeluar == null) {
            etJamKeluar.error = "Contoh format yang benar: 17:00"
            etJamKeluar.requestFocus()
            return
        }

        // Jam keluar harus setelah jam masuk
        if (jamMasuk != null && jamKeluar != null) {

            val menitMasuk = waktuKeMenit(jamMasuk)!!
            val menitKeluar = waktuKeMenit(jamKeluar)!!

            if (menitKeluar <= menitMasuk) {
                etJamKeluar.error =
                    "Jam keluar harus setelah jam masuk"
                etJamKeluar.requestFocus()
                return
            }
        }

        // Memeriksa pilihan karyawan
        val posisi = spKaryawan.selectedItemPosition

        if (posisi !in daftarIdKaryawan.indices) {
            Toast.makeText(
                this,
                "Silakan pilih karyawan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Membuat objek absensi
        val absensi = Absensi(
            idAbsensi = idAbsensiEdit,
            idKaryawan = daftarIdKaryawan[posisi],
            tanggal = tanggal,
            jamMasuk = jamMasuk,
            jamKeluar = jamKeluar,
            status = spStatus.selectedItem.toString()
        )

        try {

            if (idAbsensiEdit == 0L) {

                // MENAMBAHKAN DATA
                val hasil = databaseHelper.tambahAbsensi(absensi)

                if (hasil != -1L) {

                    Toast.makeText(
                        this,
                        "Absensi berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    bersihkanForm()
                    tampilkanAbsensi()

                } else {

                    Toast.makeText(
                        this,
                        "Gagal menyimpan absensi",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else {

                // MEMPERBARUI DATA
                val hasil = databaseHelper.updateAbsensi(absensi)

                if (hasil > 0) {

                    Toast.makeText(
                        this,
                        "Absensi berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    bersihkanForm()
                    tampilkanAbsensi()

                } else {

                    Toast.makeText(
                        this,
                        "Tidak ada perubahan data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Terjadi kesalahan: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ==========================================
    // MENAMPILKAN DAFTAR ABSENSI
    // ==========================================

    private fun tampilkanAbsensi() {

        containerAbsensi.removeAllViews()

        val daftarAbsensi = databaseHelper.getAllAbsensi()
        val daftarKaryawan = databaseHelper.getAllKaryawan()

        if (daftarAbsensi.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Belum ada data absensi."
                textSize = 14f
                setTextColor(android.graphics.Color.GRAY)
                setPadding(8, 20, 8, 20)
            }

            containerAbsensi.addView(kosong)
            return
        }

        for (absensi in daftarAbsensi) {

            val namaKaryawan = daftarKaryawan.find {
                it.idKaryawan == absensi.idKaryawan
            }?.nama ?: "Karyawan tidak ditemukan"

            buatItemAbsensi(absensi, namaKaryawan)
        }
    }

    // ==========================================
    // MEMBUAT KARTU ABSENSI
    // ==========================================

    private fun buatItemAbsensi(
        absensi: Absensi,
        namaKaryawan: String
    ) {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(android.graphics.Color.WHITE)
            elevation = 3f
        }

        val nama = TextView(this).apply {
            text = namaKaryawan
            textSize = 18f
            setTextColor(
                android.graphics.Color.rgb(32, 41, 56)
            )
            setTypeface(
                null,
                android.graphics.Typeface.BOLD
            )
        }

        val detail = TextView(this).apply {
            text = """
                Tanggal: ${absensi.tanggal}
                Jam Masuk: ${absensi.jamMasuk ?: "-"}
                Jam Keluar: ${absensi.jamKeluar ?: "-"}
                Status: ${absensi.status}
            """.trimIndent()

            textSize = 14f
            setTextColor(android.graphics.Color.DKGRAY)
            setPadding(0, 10, 0, 8)
        }

        // BARIS TOMBOL EDIT DAN HAPUS
        val barisTombol = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }

        // TOMBOL EDIT
        val btnEdit = Button(this).apply {
            text = "Edit"
            isAllCaps = false
            textSize = 12f
            setSingleLine(true)

            setOnClickListener {
                isiFormEdit(absensi)
            }
        }

        // TOMBOL HAPUS
        val btnHapus = Button(this).apply {
            text = "Hapus"
            isAllCaps = false
            textSize = 12f
            setSingleLine(true)

            setOnClickListener {
                konfirmasiHapus(absensi)
            }
        }

        // UKURAN TOMBOL SAMA RATA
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

        barisTombol.addView(btnEdit, parameterEdit)
        barisTombol.addView(btnHapus, parameterHapus)

        kartu.addView(nama)
        kartu.addView(detail)
        kartu.addView(barisTombol)

        val parameter = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 16
        }

        containerAbsensi.addView(kartu, parameter)
    }

    // ==========================================
    // MENGISI FORM EDIT
    // ==========================================

    private fun isiFormEdit(absensi: Absensi) {

        idAbsensiEdit = absensi.idAbsensi

        val posisi = daftarIdKaryawan.indexOf(
            absensi.idKaryawan
        )

        if (posisi >= 0) {
            spKaryawan.setSelection(posisi)
        }

        etTanggal.setText(absensi.tanggal)
        etJamMasuk.setText(absensi.jamMasuk ?: "")
        etJamKeluar.setText(absensi.jamKeluar ?: "")

        val daftarStatus = resources.getStringArray(
            R.array.status_absensi
        )

        val posisiStatus = daftarStatus.indexOf(
            absensi.status
        )

        if (posisiStatus >= 0) {
            spStatus.setSelection(posisiStatus)
        }

        btnSimpan.text = "Perbarui Absensi"

        Toast.makeText(
            this,
            "Silakan ubah data absensi",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ==========================================
    // KONFIRMASI HAPUS DATA
    // ==========================================

    private fun konfirmasiHapus(absensi: Absensi) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Absensi")
            .setMessage(
                "Apakah kamu yakin ingin menghapus catatan absensi ini?"
            )
            .setPositiveButton("Hapus") { _, _ ->

                try {

                    val hasil = databaseHelper.hapusAbsensi(
                        absensi.idAbsensi
                    )

                    if (hasil > 0) {

                        Toast.makeText(
                            this,
                            "Absensi berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (idAbsensiEdit == absensi.idAbsensi) {
                            bersihkanForm()
                        }

                        tampilkanAbsensi()

                    } else {

                        Toast.makeText(
                            this,
                            "Gagal menghapus absensi",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {

                    Toast.makeText(
                        this,
                        "Terjadi kesalahan: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ==========================================
    // MEMBERSIHKAN FORM
    // ==========================================

    private fun bersihkanForm() {

        idAbsensiEdit = 0

        etTanggal.text.clear()
        etJamMasuk.text.clear()
        etJamKeluar.text.clear()

        if (spKaryawan.count > 0) {
            spKaryawan.setSelection(0)
        }

        if (spStatus.count > 0) {
            spStatus.setSelection(0)
        }

        btnSimpan.text = "Simpan Absensi"
    }
}
