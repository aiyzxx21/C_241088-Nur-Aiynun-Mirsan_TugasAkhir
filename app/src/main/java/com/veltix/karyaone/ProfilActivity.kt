
package com.veltix.karyaone

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper
import com.veltix.karyaone.session.SessionManager

class ProfilActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPasswordBaru: EditText
    private lateinit var etKonfirmasiPassword: EditText
    private lateinit var tvPesan: TextView

    private lateinit var btnSimpan: Button
    private lateinit var btnKembali: Button

    private var idUser: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        db = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        etNama = findViewById(R.id.etNamaProfil)
        etEmail = findViewById(R.id.etEmailProfil)
        etPasswordBaru = findViewById(R.id.etPasswordBaru)
        etKonfirmasiPassword = findViewById(R.id.etKonfirmasiPassword)
        tvPesan = findViewById(R.id.tvPesanProfil)

        btnSimpan = findViewById(R.id.btnSimpanProfil)
        btnKembali = findViewById(R.id.btnKembaliProfil)

        idUser = sessionManager.getUserId()

        tampilkanProfil()

        btnSimpan.setOnClickListener {
            simpanPerubahan()
        }

        btnKembali.setOnClickListener {
            finish()
        }
    }

    // =====================================
    // MENAMPILKAN PROFIL
    // =====================================

    private fun tampilkanProfil() {
        etNama.setText(sessionManager.getUserName())
        etEmail.setText(sessionManager.getUserEmail())

        etPasswordBaru.setText("")
        etKonfirmasiPassword.setText("")
        tvPesan.text = ""
    }

    // =====================================
    // VALIDASI DAN SIMPAN PERUBAHAN
    // =====================================

    private fun simpanPerubahan() {

        val nama = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val passwordBaru = etPasswordBaru.text.toString()
        val konfirmasiPassword = etKonfirmasiPassword.text.toString()

        if (nama.isEmpty()) {
            etNama.error = "Nama tidak boleh kosong"
            etNama.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Format email tidak valid"
            etEmail.requestFocus()
            return
        }

        if (passwordBaru.isNotEmpty()) {

            if (passwordBaru.length < 8) {
                etPasswordBaru.error = "Password minimal 8 karakter"
                etPasswordBaru.requestFocus()
                return
            }

            if (passwordBaru != konfirmasiPassword) {
                etKonfirmasiPassword.error =
                    "Konfirmasi password tidak cocok"
                etKonfirmasiPassword.requestFocus()
                return
            }
        }

        if (idUser <= 0) {
            tvPesan.text = "ID pengguna tidak ditemukan"
            return
        }

        // Memperbarui data pada database
        val berhasil = db.updateProfilUser(
            idUser,
            nama,
            email,
            passwordBaru
        )

        if (berhasil) {

            // Memperbarui data sesi login
            sessionManager.updateUserProfile(
                nama,
                email
            )

            Toast.makeText(
                this,
                "Profil berhasil diperbarui",
                Toast.LENGTH_LONG
            ).show()

            etPasswordBaru.setText("")
            etKonfirmasiPassword.setText("")
            tvPesan.text = "Perubahan profil berhasil disimpan"

        } else {

            tvPesan.text =
                "Gagal memperbarui profil. Email mungkin sudah digunakan."
        }
    }
}
