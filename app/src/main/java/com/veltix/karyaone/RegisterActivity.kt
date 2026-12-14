
package com.veltix.karyaone

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.karyaone.database.DatabaseHelper

class RegisterActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        databaseHelper = DatabaseHelper(this)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etKonfirmasiPassword =
            findViewById<EditText>(R.id.etKonfirmasiPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)
        val tvPesan = findViewById<TextView>(R.id.tvPesan)

        // Proses registrasi
        btnRegister.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val konfirmasiPassword =
                etKonfirmasiPassword.text.toString()

            tvPesan.text = ""

            // Validasi input kosong
            if (nama.isEmpty() || email.isEmpty() ||
                password.isEmpty() || konfirmasiPassword.isEmpty()
            ) {
                tvPesan.text = "Semua kolom wajib diisi!"
                return@setOnClickListener
            }

            // Validasi format email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tvPesan.text = "Format email tidak valid!"
                return@setOnClickListener
            }

            // Validasi panjang password
            if (password.length < 8) {
                tvPesan.text = "Password minimal 8 karakter!"
                return@setOnClickListener
            }

            // Validasi konfirmasi password
            if (password != konfirmasiPassword) {
                tvPesan.text = "Konfirmasi password tidak cocok!"
                return@setOnClickListener
            }

            // Memeriksa email duplikat
            if (databaseHelper.isEmailRegistered(email)) {
                tvPesan.text = "Email sudah terdaftar!"
                return@setOnClickListener
            }

            // Menyimpan pengguna ke database
            val berhasil = databaseHelper.registerUser(
                nama,
                email,
                password
            )

            if (berhasil) {

                Toast.makeText(
                    this,
                    "Registrasi berhasil! Silakan login.",
                    Toast.LENGTH_LONG
                ).show()

                val intent = Intent(
                    this,
                    LoginActivity::class.java
                )

                startActivity(intent)
                finish()

            } else {
                tvPesan.text =
                    "Registrasi gagal. Silakan coba kembali."
            }
        }

        // Kembali ke halaman login
        tvLogin.setOnClickListener {
            finish()
        }
    }
}
