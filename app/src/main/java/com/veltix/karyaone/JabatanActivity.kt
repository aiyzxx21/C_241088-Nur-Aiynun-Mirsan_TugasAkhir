
package com.veltix.karyaone

import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.model.Jabatan
import java.text.NumberFormat
import java.util.Locale

class JabatanActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var containerJabatan: LinearLayout

    private lateinit var etNamaJabatan: EditText
    private lateinit var etGajiPokok: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var btnSimpanJabatan: Button

    private var idJabatanEdit: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jabatan)

        databaseHelper = DatabaseHelper(this)

        etNamaJabatan = findViewById(R.id.etNamaJabatan)
        etGajiPokok = findViewById(R.id.etGajiPokok)
        etDeskripsi = findViewById(R.id.etDeskripsi)
        btnSimpanJabatan = findViewById(R.id.btnSimpanJabatan)
        containerJabatan = findViewById(R.id.containerJabatan)

        btnSimpanJabatan.setOnClickListener {
            simpanJabatan()
        }

        findViewById<Button>(R.id.btnKembali).setOnClickListener {
            finish()
        }

        tampilkanJabatan()
    }

    // ==========================================
    // SIMPAN DAN UPDATE DATA JABATAN
    // ==========================================

    private fun simpanJabatan() {

        val nama = etNamaJabatan.text.toString().trim()
        val gajiText = etGajiPokok.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()

        if (nama.isEmpty() || gajiText.isEmpty()) {
            Toast.makeText(
                this,
                "Nama jabatan dan gaji pokok wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val gaji = gajiText.replace(",", ".").toDoubleOrNull()

        if (gaji == null || gaji < 0) {
            etGajiPokok.error = "Masukkan nominal gaji yang valid"
            return
        }

        val jabatan = Jabatan(
            idJabatan = idJabatanEdit,
            namaJabatan = nama,
            gajiPokok = gaji,
            deskripsi = deskripsi.ifEmpty { null }
        )

        if (idJabatanEdit == 0L) {

            val hasil = databaseHelper.tambahJabatan(jabatan)

            if (hasil != -1L) {
                Toast.makeText(
                    this,
                    "Jabatan berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()

                bersihkanForm()
                tampilkanJabatan()

            } else {
                Toast.makeText(
                    this,
                    "Gagal menambahkan jabatan",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } else {

            val hasil = databaseHelper.updateJabatan(jabatan)

            if (hasil > 0) {
                Toast.makeText(
                    this,
                    "Jabatan berhasil diperbarui",
                    Toast.LENGTH_SHORT
                ).show()

                bersihkanForm()
                tampilkanJabatan()

            } else {
                Toast.makeText(
                    this,
                    "Tidak ada perubahan data atau update gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // ==========================================
    // MENAMPILKAN DATA JABATAN
    // ==========================================

    private fun tampilkanJabatan() {

        containerJabatan.removeAllViews()

        val daftarJabatan = databaseHelper.getAllJabatan()

        if (daftarJabatan.isEmpty()) {

            val kosong = TextView(this).apply {
                text = "Belum ada data jabatan."
                textSize = 14f
                setTextColor(android.graphics.Color.GRAY)
                setPadding(8, 20, 8, 20)
            }

            containerJabatan.addView(kosong)
            return
        }

        for (jabatan in daftarJabatan) {
            buatItemJabatan(jabatan)
        }
    }

    // ==========================================
    // MEMBUAT KARTU DATA JABATAN
    // ==========================================

    private fun buatItemJabatan(jabatan: Jabatan) {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        val nama = TextView(this).apply {
            text = jabatan.namaJabatan
            textSize = 18f
            setTextColor(android.graphics.Color.rgb(32, 41, 56))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        val gaji = TextView(this).apply {
            text = "Gaji Pokok: ${formatRupiah.format(jabatan.gajiPokok)}"
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(36, 87, 197))
            setPadding(0, 8, 0, 4)
        }

        val deskripsi = TextView(this).apply {
            text = "Deskripsi: ${jabatan.deskripsi ?: "-"}"
            textSize = 13f
            setTextColor(android.graphics.Color.DKGRAY)
        }

        // BARIS TOMBOL EDIT DAN HAPUS
        val barisTombol = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }

        val btnEdit = Button(this).apply {
            text = "Edit"
            isAllCaps = false
            textSize = 12f
            setSingleLine(true)

            setOnClickListener {
                isiFormEdit(jabatan)
            }
        }

        val btnHapus = Button(this).apply {
            text = "Hapus"
            isAllCaps = false
            textSize = 12f
            setSingleLine(true)

            setOnClickListener {
                konfirmasiHapus(jabatan)
            }
        }

        // Kedua tombol mendapatkan lebar yang sama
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
        kartu.addView(gaji)
        kartu.addView(deskripsi)
        kartu.addView(barisTombol)

        val parameter = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 16
        }

        containerJabatan.addView(kartu, parameter)
    }

    // ==========================================
    // EDIT DATA JABATAN
    // ==========================================

    private fun isiFormEdit(jabatan: Jabatan) {

        idJabatanEdit = jabatan.idJabatan

        etNamaJabatan.setText(jabatan.namaJabatan)
        etGajiPokok.setText(jabatan.gajiPokok.toString())
        etDeskripsi.setText(jabatan.deskripsi ?: "")

        btnSimpanJabatan.text = "Perbarui Jabatan"

        Toast.makeText(
            this,
            "Silakan ubah data jabatan",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ==========================================
    // KONFIRMASI HAPUS DATA
    // ==========================================

    private fun konfirmasiHapus(jabatan: Jabatan) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Jabatan")
            .setMessage(
                "Apakah kamu yakin ingin menghapus jabatan ${jabatan.namaJabatan}?"
            )
            .setPositiveButton("Hapus") { _, _ ->

                try {

                    val hasil = databaseHelper.hapusJabatan(
                        jabatan.idJabatan
                    )

                    if (hasil > 0) {

                        Toast.makeText(
                            this,
                            "Jabatan berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (idJabatanEdit == jabatan.idJabatan) {
                            bersihkanForm()
                        }

                        tampilkanJabatan()

                    } else {

                        Toast.makeText(
                            this,
                            "Jabatan gagal dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {

                    Toast.makeText(
                        this,
                        "Jabatan tidak dapat dihapus karena masih digunakan karyawan",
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

        idJabatanEdit = 0

        etNamaJabatan.text.clear()
        etGajiPokok.text.clear()
        etDeskripsi.text.clear()

        btnSimpanJabatan.text = "Simpan Jabatan"
    }
}
