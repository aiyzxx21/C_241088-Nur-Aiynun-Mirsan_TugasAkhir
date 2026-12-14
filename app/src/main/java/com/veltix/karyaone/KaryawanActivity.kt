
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
import com.veltix.karyaone.model.Karyawan
import com.veltix.karyaone.model.KaryawanDenganJabatan

class KaryawanActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var etNama: EditText
    private lateinit var etAlamat: EditText
    private lateinit var etNoHp: EditText
    private lateinit var etTanggalMasuk: EditText

    private lateinit var spJabatan: Spinner
    private lateinit var spJenisKelamin: Spinner

    private lateinit var containerKaryawan: LinearLayout
    private lateinit var btnSimpan: Button

    private var idKaryawanEdit: Long = 0

    private var daftarIdJabatan = ArrayList<Long>()
    private var daftarNamaJabatan = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_karyawan)

        databaseHelper = DatabaseHelper(this)

        // MENGHUBUNGKAN KOMPONEN LAYOUT
        etNama = findViewById(R.id.etNamaKaryawan)
        etAlamat = findViewById(R.id.etAlamat)
        etNoHp = findViewById(R.id.etNoHp)
        etTanggalMasuk = findViewById(R.id.etTanggalMasuk)

        spJabatan = findViewById(R.id.spJabatan)
        spJenisKelamin = findViewById(R.id.spJenisKelamin)

        containerKaryawan = findViewById(R.id.containerKaryawan)
        btnSimpan = findViewById(R.id.btnSimpanKaryawan)

        // MEMUAT DROPDOWN JABATAN
        muatDropdownJabatan()

        btnSimpan.setOnClickListener {
            simpanKaryawan()
        }

        findViewById<Button>(R.id.btnKembaliKaryawan)
            .setOnClickListener {
                finish()
            }

        tampilkanKaryawan()
    }

    // ==========================================
    // MEMUAT DROPDOWN JABATAN
    // ==========================================

    private fun muatDropdownJabatan() {

        val daftarJabatan = databaseHelper.getAllJabatan()

        daftarIdJabatan.clear()
        daftarNamaJabatan.clear()

        for (jabatan in daftarJabatan) {
            daftarIdJabatan.add(jabatan.idJabatan)
            daftarNamaJabatan.add(jabatan.namaJabatan)
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarNamaJabatan
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spJabatan.adapter = adapter
    }

    // ==========================================
    // MENYIMPAN DATA KARYAWAN
    // ==========================================

    private fun simpanKaryawan() {

        val nama = etNama.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()
        val noHp = etNoHp.text.toString().trim()
        val tanggalMasuk = etTanggalMasuk.text.toString().trim()

        if (nama.isEmpty()) {
            etNama.error = "Nama karyawan wajib diisi"
            etNama.requestFocus()
            return
        }

        if (daftarIdJabatan.isEmpty()) {
            Toast.makeText(
                this,
                "Tambahkan data jabatan terlebih dahulu",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (spJabatan.selectedItemPosition < 0) {
            Toast.makeText(
                this,
                "Silakan pilih jabatan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (
            tanggalMasuk.isNotEmpty() &&
            !tanggalMasuk.matches(
                Regex("\\d{4}-\\d{2}-\\d{2}")
            )
        ) {
            etTanggalMasuk.error = "Gunakan format YYYY-MM-DD"
            return
        }

        val posisiJabatan = spJabatan.selectedItemPosition
        val idJabatan = daftarIdJabatan[posisiJabatan]

        val jenisKelamin =
            spJenisKelamin.selectedItem?.toString() ?: "-"

        val karyawan = Karyawan(
            idKaryawan = idKaryawanEdit,
            idJabatan = idJabatan,
            nama = nama,
            jenisKelamin = jenisKelamin,
            alamat = alamat,
            noHp = noHp,
            tanggalMasuk = tanggalMasuk
        )

        try {

            if (idKaryawanEdit == 0L) {

                // TAMBAH KARYAWAN
                val hasil = databaseHelper.tambahKaryawan(karyawan)

                if (hasil != -1L) {

                    Toast.makeText(
                        this,
                        "Karyawan berhasil ditambahkan",
                        Toast.LENGTH_SHORT
                    ).show()

                    bersihkanForm()
                    muatDropdownJabatan()
                    tampilkanKaryawan()

                } else {

                    Toast.makeText(
                        this,
                        "Gagal menambahkan karyawan",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else {

                // UPDATE KARYAWAN
                val hasil = databaseHelper.updateKaryawan(karyawan)

                if (hasil > 0) {

                    Toast.makeText(
                        this,
                        "Data karyawan berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    bersihkanForm()
                    muatDropdownJabatan()
                    tampilkanKaryawan()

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
                "Gagal menyimpan data: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ==========================================
    // MENAMPILKAN DATA KARYAWAN DENGAN SQL JOIN
    // ==========================================

    private fun tampilkanKaryawan() {

        containerKaryawan.removeAllViews()

        // Mengambil data karyawan dan jabatan
        // menggunakan fungsi SQL INNER JOIN
        val daftarKaryawan =
            databaseHelper.getAllKaryawanDenganJabatan()

        if (daftarKaryawan.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Belum ada data karyawan."
                textSize = 14f
                setTextColor(android.graphics.Color.GRAY)
                setPadding(8, 20, 8, 20)
            }

            containerKaryawan.addView(kosong)
            return
        }

        for (karyawan in daftarKaryawan) {
            buatItemKaryawan(karyawan)
        }
    }

    // ==========================================
    // MEMBUAT KARTU KARYAWAN
    // ==========================================

    private fun buatItemKaryawan(
        karyawan: KaryawanDenganJabatan
    ) {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        val nama = TextView(this).apply {
            text = karyawan.nama
            textSize = 18f
            setTextColor(
                android.graphics.Color.rgb(32, 41, 56)
            )
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val detail = TextView(this).apply {

            text = """
                Jabatan: ${karyawan.namaJabatan}
                Jenis Kelamin: ${karyawan.jenisKelamin ?: "-"}
                Alamat: ${karyawan.alamat ?: "-"}
                No. HP: ${karyawan.noHp ?: "-"}
                Tanggal Masuk: ${karyawan.tanggalMasuk ?: "-"}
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
                isiFormEdit(karyawan.toKaryawan())
            }
        }

        // TOMBOL HAPUS
        val btnHapus = Button(this).apply {
            text = "Hapus"
            isAllCaps = false
            textSize = 12f
            setSingleLine(true)

            setOnClickListener {
                konfirmasiHapus(karyawan.toKaryawan())
            }
        }

        // MEMBAGI LEBAR TOMBOL SECARA SAMA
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

        containerKaryawan.addView(kartu, parameter)
    }

    // ==========================================
    // KONVERSI HASIL JOIN KE MODEL KARYAWAN
    // ==========================================

    private fun KaryawanDenganJabatan.toKaryawan(): Karyawan {

        return Karyawan(
            idKaryawan = idKaryawan,
            idJabatan = idJabatan,
            nama = nama,
            jenisKelamin = jenisKelamin,
            alamat = alamat,
            noHp = noHp,
            tanggalMasuk = tanggalMasuk
        )
    }

    // ==========================================
    // MENGISI FORM EDIT
    // ==========================================

    private fun isiFormEdit(karyawan: Karyawan) {

        idKaryawanEdit = karyawan.idKaryawan

        etNama.setText(karyawan.nama)
        etAlamat.setText(karyawan.alamat ?: "")
        etNoHp.setText(karyawan.noHp ?: "")
        etTanggalMasuk.setText(karyawan.tanggalMasuk ?: "")

        val posisi = daftarIdJabatan.indexOf(karyawan.idJabatan)

        if (posisi >= 0) {
            spJabatan.setSelection(posisi)
        }

        val posisiGender =
            if (karyawan.jenisKelamin == "Perempuan") {
                1
            } else {
                0
            }

        if (posisiGender < spJenisKelamin.count) {
            spJenisKelamin.setSelection(posisiGender)
        }

        btnSimpan.text = "Perbarui Karyawan"

        Toast.makeText(
            this,
            "Silakan ubah data karyawan",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ==========================================
    // KONFIRMASI HAPUS DATA KARYAWAN
    // ==========================================

    private fun konfirmasiHapus(karyawan: Karyawan) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Karyawan")
            .setMessage(
                "Apakah kamu yakin ingin menghapus ${karyawan.nama}?"
            )
            .setPositiveButton("Hapus") { _, _ ->

                try {

                    val hasil = databaseHelper.hapusKaryawan(
                        karyawan.idKaryawan
                    )

                    if (hasil > 0) {

                        Toast.makeText(
                            this,
                            "Data karyawan berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (idKaryawanEdit == karyawan.idKaryawan) {
                            bersihkanForm()
                        }

                        tampilkanKaryawan()

                    } else {

                        Toast.makeText(
                            this,
                            "Karyawan gagal dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {

                    Toast.makeText(
                        this,
                        "Karyawan tidak dapat dihapus karena masih memiliki data absensi atau penggajian",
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

        idKaryawanEdit = 0

        etNama.text.clear()
        etAlamat.text.clear()
        etNoHp.text.clear()
        etTanggalMasuk.text.clear()

        if (spJabatan.count > 0) {
            spJabatan.setSelection(0)
        }

        if (spJenisKelamin.count > 0) {
            spJenisKelamin.setSelection(0)
        }

        btnSimpan.text = "Simpan Karyawan"
    }
}
