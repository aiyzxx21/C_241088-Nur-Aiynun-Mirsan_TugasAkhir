
package com.veltix.karyaone

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.session.SessionManager
import com.veltix.karyaone.database.DatabaseHelper

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var db: DatabaseHelper

    // =====================================
    // FUNGSI UTAMA
    // =====================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi session dan database
        sessionManager = SessionManager(this)
        db = DatabaseHelper(this)

        // Menghubungkan komponen dashboard
        val tvNamaAdmin = findViewById<TextView>(R.id.tvNamaAdmin)

        val btnJabatan = findViewById<Button>(R.id.btnJabatan)
        val btnKaryawan = findViewById<Button>(R.id.btnKaryawan)
        val btnAbsensi = findViewById<Button>(R.id.btnAbsensi)
        val btnPenggajian = findViewById<Button>(R.id.btnPenggajian)

        val btnLaporanGaji =
            findViewById<Button>(R.id.btnLaporanGaji)

        val btnLaporanAbsensi =
            findViewById<Button>(R.id.btnLaporanAbsensi)

        val btnProfil =
            findViewById<Button>(R.id.btnProfil)

        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // =====================================
        // MENAMPILKAN NAMA ADMIN
        // =====================================

        val namaAdmin = sessionManager.getUserName()
        tvNamaAdmin.text = "Selamat datang, $namaAdmin"

        // =====================================
        // MENU JABATAN
        // =====================================

        btnJabatan.setOnClickListener {
            startActivity(
                Intent(this, JabatanActivity::class.java)
            )
        }

        // =====================================
        // MENU KARYAWAN
        // =====================================

        btnKaryawan.setOnClickListener {
            startActivity(
                Intent(this, KaryawanActivity::class.java)
            )
        }

        // =====================================
        // MENU ABSENSI
        // =====================================

        btnAbsensi.setOnClickListener {
            startActivity(
                Intent(this, AbsensiActivity::class.java)
            )
        }

        // =====================================
        // MENU PENGGAJIAN
        // =====================================

        btnPenggajian.setOnClickListener {
            startActivity(
                Intent(this, PenggajianActivity::class.java)
            )
        }

        // =====================================
        // MENU LAPORAN PENGGAJIAN
        // =====================================

        btnLaporanGaji.setOnClickListener {
            startActivity(
                Intent(this, LaporanPenggajianActivity::class.java)
            )
        }

        // =====================================
        // MENU LAPORAN ABSENSI
        // =====================================

        btnLaporanAbsensi.setOnClickListener {
            startActivity(
                Intent(this, LaporanAbsensiActivity::class.java)
            )
        }

        // =====================================
        // MENU PENGATURAN PROFIL
        // =====================================

        btnProfil.setOnClickListener {
            startActivity(
                Intent(this, ProfilActivity::class.java)
            )
        }

        // =====================================
        // MENU LOGOUT
        // =====================================

        btnLogout.setOnClickListener {

            sessionManager.logout()

            val intent = Intent(this, LoginActivity::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }

        // Memuat statistik dashboard
        tampilkanStatistik()
    }

    // =====================================
    // DASHBOARD STATISTIK
    // =====================================

    private fun tampilkanStatistik() {

        // Mengambil jumlah data dari database
        val totalKaryawan = db.getAllKaryawan().size
        val totalJabatan = db.getAllJabatan().size
        val totalAbsensi = db.getAllAbsensi().size
        val totalPenggajian = db.getAllPenggajian().size

        // Menampilkan jumlah karyawan
        findViewById<TextView>(R.id.tvTotalKaryawan).text =
            totalKaryawan.toString()

        // Menampilkan jumlah jabatan
        findViewById<TextView>(R.id.tvTotalJabatan).text =
            totalJabatan.toString()

        // Menampilkan jumlah absensi
        findViewById<TextView>(R.id.tvTotalAbsensi).text =
            totalAbsensi.toString()

        // Menampilkan jumlah transaksi penggajian
        findViewById<TextView>(R.id.tvTotalPenggajian).text =
            totalPenggajian.toString()
    }

    // =====================================
    // MEMPERBARUI STATISTIK
    // =====================================

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized) {
            tampilkanStatistik()

            // Memperbarui nama Admin setelah kembali dari profil
            findViewById<TextView>(R.id.tvNamaAdmin).text =
                "Selamat datang, ${sessionManager.getUserName()}"
        }
    }
}
