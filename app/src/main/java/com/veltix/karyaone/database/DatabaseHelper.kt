
package com.veltix.karyaone.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import com.veltix.karyaone.model.User
import com.veltix.karyaone.model.Jabatan
import com.veltix.karyaone.model.Karyawan
import com.veltix.karyaone.model.Absensi
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import com.veltix.karyaone.model.Penggajian
import com.veltix.karyaone.model.KaryawanDenganJabatan

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "karyaone.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_JABATAN = "jabatan"
        const val TABLE_KARYAWAN = "karyawan"
        const val TABLE_ABSENSI = "absensi"
        const val TABLE_PENGGAJIAN = "penggajian"
    }

    // ==========================================
    // KEAMANAN PASSWORD
    // ==========================================

    private fun hashPassword(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            120000,
            256
        )

        return try {
            val factory = SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            )

            val hash = factory.generateSecret(spec).encoded

            val encodedSalt = Base64.encodeToString(
                salt,
                Base64.NO_WRAP
            )

            val encodedHash = Base64.encodeToString(
                hash,
                Base64.NO_WRAP
            )

            "$encodedSalt:$encodedHash"

        } finally {
            spec.clearPassword()
        }
    }

    private fun verifyPassword(
        password: String,
        storedPassword: String
    ): Boolean {
        return try {
            val parts = storedPassword.split(":")

            if (parts.size != 2) return false

            val salt = Base64.decode(parts[0], Base64.NO_WRAP)
            val storedHash = Base64.decode(parts[1], Base64.NO_WRAP)

            val spec = PBEKeySpec(
                password.toCharArray(),
                salt,
                120000,
                256
            )

            val inputHash = try {
                val factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                )
                factory.generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }

            MessageDigest.isEqual(storedHash, inputHash)

        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // PENGATURAN FOREIGN KEY
    // ==========================================

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ==========================================
    // MEMBUAT 5 TABEL DATABASE
    // ==========================================

    override fun onCreate(db: SQLiteDatabase) {

        // 1. TABEL USERS
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                id_user INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'admin'
            )
        """.trimIndent())

        // 2. TABEL JABATAN
        db.execSQL("""
            CREATE TABLE $TABLE_JABATAN (
                id_jabatan INTEGER PRIMARY KEY AUTOINCREMENT,
                nama_jabatan TEXT NOT NULL,
                gaji_pokok REAL NOT NULL DEFAULT 0,
                deskripsi TEXT
            )
        """.trimIndent())

        // 3. TABEL KARYAWAN
        db.execSQL("""
            CREATE TABLE $TABLE_KARYAWAN (
                id_karyawan INTEGER PRIMARY KEY AUTOINCREMENT,
                id_jabatan INTEGER NOT NULL,
                nama TEXT NOT NULL,
                jenis_kelamin TEXT,
                alamat TEXT,
                no_hp TEXT,
                tanggal_masuk TEXT,
                FOREIGN KEY (id_jabatan)
                    REFERENCES $TABLE_JABATAN(id_jabatan)
                    ON UPDATE CASCADE
                    ON DELETE RESTRICT
            )
        """.trimIndent())

        // 4. TABEL ABSENSI
        db.execSQL("""
            CREATE TABLE $TABLE_ABSENSI (
                id_absensi INTEGER PRIMARY KEY AUTOINCREMENT,
                id_karyawan INTEGER NOT NULL,
                tanggal TEXT NOT NULL,
                jam_masuk TEXT,
                jam_keluar TEXT,
                status TEXT NOT NULL,
                FOREIGN KEY (id_karyawan)
                    REFERENCES $TABLE_KARYAWAN(id_karyawan)
                    ON UPDATE CASCADE
                    ON DELETE RESTRICT
            )
        """.trimIndent())

        // 5. TABEL PENGGAJIAN
        db.execSQL("""
            CREATE TABLE $TABLE_PENGGAJIAN (
                id_penggajian INTEGER PRIMARY KEY AUTOINCREMENT,
                id_karyawan INTEGER NOT NULL,
                bulan TEXT NOT NULL,
                tahun INTEGER NOT NULL,
                gaji_pokok REAL NOT NULL DEFAULT 0,
                tunjangan REAL NOT NULL DEFAULT 0,
                potongan REAL NOT NULL DEFAULT 0,
                total_gaji REAL NOT NULL DEFAULT 0,
                tanggal_bayar TEXT,
                FOREIGN KEY (id_karyawan)
                    REFERENCES $TABLE_KARYAWAN(id_karyawan)
                    ON UPDATE CASCADE
                    ON DELETE RESTRICT,
                UNIQUE (id_karyawan, bulan, tahun)
            )
        """.trimIndent())
    }

    // ==========================================
    // REGISTRASI PENGGUNA
    // ==========================================

    fun registerUser(
        nama: String,
        email: String,
        password: String
    ): Boolean {

        val db = writableDatabase

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val hashedPassword = hashPassword(password, salt)

        val values = ContentValues().apply {
            put("nama", nama.trim())
            put("email", email.trim().lowercase())
            put("password", hashedPassword)
            put("role", "admin")
        }

        return try {
            db.insertOrThrow(TABLE_USERS, null, values)
            true

        } catch (e: SQLiteConstraintException) {
            false

        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // LOGIN PENGGUNA
    // ==========================================

    fun loginUser(
        email: String,
        password: String
    ): User? {

        val db = readableDatabase

        db.query(
            TABLE_USERS,
            null,
            "email = ?",
            arrayOf(email.trim().lowercase()),
            null,
            null,
            null
        ).use { cursor ->

            if (!cursor.moveToFirst()) {
                return null
            }

            val storedPassword = cursor.getString(
                cursor.getColumnIndexOrThrow("password")
            )

            if (!verifyPassword(password, storedPassword)) {
                return null
            }

            return User(
                idUser = cursor.getLong(
                    cursor.getColumnIndexOrThrow("id_user")
                ),
                nama = cursor.getString(
                    cursor.getColumnIndexOrThrow("nama")
                ),
                email = cursor.getString(
                    cursor.getColumnIndexOrThrow("email")
                ),
                password = "",
                role = cursor.getString(
                    cursor.getColumnIndexOrThrow("role")
                )
            )
        }
    }

    // ==========================================
    // MEMERIKSA EMAIL SUDAH TERDAFTAR
    // ==========================================

    fun isEmailRegistered(email: String): Boolean {

        val db = readableDatabase

        db.query(
            TABLE_USERS,
            arrayOf("id_user"),
            "email = ?",
            arrayOf(email.trim().lowercase()),
            null,
            null,
            null
        ).use { cursor ->

            return cursor.moveToFirst()
        }
    }

    // ==========================================
    // UPDATE PROFIL PENGGUNA
    // ==========================================

    fun updateProfilUser(
        idUser: Long,
        nama: String,
        email: String,
        passwordBaru: String
    ): Boolean {

        val db = writableDatabase

        // Memeriksa apakah email digunakan pengguna lain
        val cursor = db.rawQuery(
            """
            SELECT id_user FROM $TABLE_USERS
            WHERE email = ? AND id_user != ?
            """.trimIndent(),
            arrayOf(
                email.trim().lowercase(),
                idUser.toString()
            )
        )

        val emailSudahDigunakan = cursor.use {
            it.moveToFirst()
        }

        if (emailSudahDigunakan) {
            return false
        }

        // Menyiapkan data profil
        val values = ContentValues().apply {

            put("nama", nama.trim())
            put("email", email.trim().lowercase())

            // Password hanya diperbarui jika diisi
            if (passwordBaru.isNotEmpty()) {

                val salt = ByteArray(16)
                SecureRandom().nextBytes(salt)

                val hashedPassword = hashPassword(
                    passwordBaru,
                    salt
                )

                put("password", hashedPassword)
            }
        }

        // Menyimpan perubahan ke database
        return try {

            val hasil = db.update(
                TABLE_USERS,
                values,
                "id_user = ?",
                arrayOf(idUser.toString())
            )

            hasil > 0

        } catch (e: Exception) {
            false
        }
    }


    // ==========================================
    // CRUD DATA JABATAN
    // ==========================================

    // 1. TAMBAH DATA JABATAN
    fun tambahJabatan(jabatan: Jabatan): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nama_jabatan", jabatan.namaJabatan)
            put("gaji_pokok", jabatan.gajiPokok)
            put("deskripsi", jabatan.deskripsi)
        }

        return db.insert(TABLE_JABATAN, null, values)
    }

    // 2. MENAMPILKAN DATA JABATAN
    fun getAllJabatan(): ArrayList<Jabatan> {

        val daftarJabatan = ArrayList<Jabatan>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_JABATAN ORDER BY id_jabatan DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val jabatan = Jabatan(
                    idJabatan = it.getLong(
                        it.getColumnIndexOrThrow("id_jabatan")
                    ),
                    namaJabatan = it.getString(
                        it.getColumnIndexOrThrow("nama_jabatan")
                    ),
                    gajiPokok = it.getDouble(
                        it.getColumnIndexOrThrow("gaji_pokok")
                    ),
                    deskripsi = it.getString(
                        it.getColumnIndexOrThrow("deskripsi")
                    )
                )

                daftarJabatan.add(jabatan)
            }
        }

        return daftarJabatan
    }

    // 3. MENGUBAH DATA JABATAN
    fun updateJabatan(jabatan: Jabatan): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nama_jabatan", jabatan.namaJabatan)
            put("gaji_pokok", jabatan.gajiPokok)
            put("deskripsi", jabatan.deskripsi)
        }

        return db.update(
            TABLE_JABATAN,
            values,
            "id_jabatan = ?",
            arrayOf(jabatan.idJabatan.toString())
        )
    }

    // 4. MENGHAPUS DATA JABATAN
    fun hapusJabatan(idJabatan: Long): Int {

        val db = writableDatabase

        return db.delete(
            TABLE_JABATAN,
            "id_jabatan = ?",
            arrayOf(idJabatan.toString())
        )
    }

    // ==========================================
    // CRUD DATA KARYAWAN
    // ==========================================

    // 1. TAMBAH DATA KARYAWAN
    fun tambahKaryawan(karyawan: Karyawan): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_jabatan", karyawan.idJabatan)
            put("nama", karyawan.nama)
            put("jenis_kelamin", karyawan.jenisKelamin)
            put("alamat", karyawan.alamat)
            put("no_hp", karyawan.noHp)
            put("tanggal_masuk", karyawan.tanggalMasuk)
        }

        return db.insert(TABLE_KARYAWAN, null, values)
    }

    // 2. MENAMPILKAN DATA KARYAWAN
    fun getAllKaryawan(): ArrayList<Karyawan> {

        val daftarKaryawan = ArrayList<Karyawan>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_KARYAWAN ORDER BY id_karyawan DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val karyawan = Karyawan(
                    idKaryawan = it.getLong(
                        it.getColumnIndexOrThrow("id_karyawan")
                    ),
                    idJabatan = it.getLong(
                        it.getColumnIndexOrThrow("id_jabatan")
                    ),
                    nama = it.getString(
                        it.getColumnIndexOrThrow("nama")
                    ),
                    jenisKelamin = it.getString(
                        it.getColumnIndexOrThrow("jenis_kelamin")
                    ),
                    alamat = it.getString(
                        it.getColumnIndexOrThrow("alamat")
                    ),
                    noHp = it.getString(
                        it.getColumnIndexOrThrow("no_hp")
                    ),
                    tanggalMasuk = it.getString(
                        it.getColumnIndexOrThrow("tanggal_masuk")
                    )
                )

                daftarKaryawan.add(karyawan)
            }
        }

        return daftarKaryawan
    }

    // ==========================================
    // 2B. MENAMPILKAN DATA KARYAWAN DENGAN SQL JOIN
    // ==========================================

    fun getAllKaryawanDenganJabatan(): ArrayList<KaryawanDenganJabatan> {

        val daftarKaryawan = ArrayList<KaryawanDenganJabatan>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT
                k.id_karyawan,
                k.id_jabatan,
                k.nama,
                k.jenis_kelamin,
                k.alamat,
                k.no_hp,
                k.tanggal_masuk,
                j.nama_jabatan
            FROM karyawan k
            INNER JOIN jabatan j
                ON k.id_jabatan = j.id_jabatan
            ORDER BY k.id_karyawan DESC
            """.trimIndent(),
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val karyawan = KaryawanDenganJabatan(
                    idKaryawan = it.getLong(
                        it.getColumnIndexOrThrow("id_karyawan")
                    ),
                    idJabatan = it.getLong(
                        it.getColumnIndexOrThrow("id_jabatan")
                    ),
                    nama = it.getString(
                        it.getColumnIndexOrThrow("nama")
                    ),
                    jenisKelamin = it.getString(
                        it.getColumnIndexOrThrow("jenis_kelamin")
                    ),
                    alamat = it.getString(
                        it.getColumnIndexOrThrow("alamat")
                    ),
                    noHp = it.getString(
                        it.getColumnIndexOrThrow("no_hp")
                    ),
                    tanggalMasuk = it.getString(
                        it.getColumnIndexOrThrow("tanggal_masuk")
                    ),
                    namaJabatan = it.getString(
                        it.getColumnIndexOrThrow("nama_jabatan")
                    )
                )

                daftarKaryawan.add(karyawan)
            }
        }

        return daftarKaryawan
    }

    // 3. MENGUBAH DATA KARYAWAN
    fun updateKaryawan(karyawan: Karyawan): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_jabatan", karyawan.idJabatan)
            put("nama", karyawan.nama)
            put("jenis_kelamin", karyawan.jenisKelamin)
            put("alamat", karyawan.alamat)
            put("no_hp", karyawan.noHp)
            put("tanggal_masuk", karyawan.tanggalMasuk)
        }

        return db.update(
            TABLE_KARYAWAN,
            values,
            "id_karyawan = ?",
            arrayOf(karyawan.idKaryawan.toString())
        )
    }

    // 4. MENGHAPUS DATA KARYAWAN
    fun hapusKaryawan(idKaryawan: Long): Int {

        val db = writableDatabase

        return db.delete(
            TABLE_KARYAWAN,
            "id_karyawan = ?",
            arrayOf(idKaryawan.toString())
        )
    }

    // ==========================================
    // CRUD DATA ABSENSI
    // ==========================================

    // 1. TAMBAH DATA ABSENSI
    fun tambahAbsensi(absensi: Absensi): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_karyawan", absensi.idKaryawan)
            put("tanggal", absensi.tanggal)
            put("jam_masuk", absensi.jamMasuk)
            put("jam_keluar", absensi.jamKeluar)
            put("status", absensi.status)
        }

        return db.insert(TABLE_ABSENSI, null, values)
    }

    // 2. MENAMPILKAN DATA ABSENSI
    fun getAllAbsensi(): ArrayList<Absensi> {

        val daftarAbsensi = ArrayList<Absensi>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ABSENSI ORDER BY id_absensi DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val absensi = Absensi(
                    idAbsensi = it.getLong(
                        it.getColumnIndexOrThrow("id_absensi")
                    ),
                    idKaryawan = it.getLong(
                        it.getColumnIndexOrThrow("id_karyawan")
                    ),
                    tanggal = it.getString(
                        it.getColumnIndexOrThrow("tanggal")
                    ),
                    jamMasuk = it.getString(
                        it.getColumnIndexOrThrow("jam_masuk")
                    ),
                    jamKeluar = it.getString(
                        it.getColumnIndexOrThrow("jam_keluar")
                    ),
                    status = it.getString(
                        it.getColumnIndexOrThrow("status")
                    )
                )

                daftarAbsensi.add(absensi)
            }
        }

        return daftarAbsensi
    }

    // 3. MENGUBAH DATA ABSENSI
    fun updateAbsensi(absensi: Absensi): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_karyawan", absensi.idKaryawan)
            put("tanggal", absensi.tanggal)
            put("jam_masuk", absensi.jamMasuk)
            put("jam_keluar", absensi.jamKeluar)
            put("status", absensi.status)
        }

        return db.update(
            TABLE_ABSENSI,
            values,
            "id_absensi = ?",
            arrayOf(absensi.idAbsensi.toString())
        )
    }

    // 4. MENGHAPUS DATA ABSENSI
    fun hapusAbsensi(idAbsensi: Long): Int {

        val db = writableDatabase

        return db.delete(
            TABLE_ABSENSI,
            "id_absensi = ?",
            arrayOf(idAbsensi.toString())
        )
    }

// ==========================================
// CRUD PENGGAJIAN
// ==========================================

    // TAMBAH DATA PENGGAJIAN
    fun tambahPenggajian(penggajian: Penggajian): Long {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_karyawan", penggajian.idKaryawan)
            put("bulan", penggajian.bulan)
            put("tahun", penggajian.tahun)
            put("gaji_pokok", penggajian.gajiPokok)
            put("tunjangan", penggajian.tunjangan)
            put("potongan", penggajian.potongan)
            put(
                "total_gaji",
                penggajian.gajiPokok + penggajian.tunjangan - penggajian.potongan
            )
            put("tanggal_bayar", penggajian.tanggalBayar)
        }

        return try {
            db.insertOrThrow(TABLE_PENGGAJIAN, null, values)
        } catch (e: SQLiteConstraintException) {
            -1L
        }
    }

    // AMBIL SEMUA DATA PENGGAJIAN
    fun getAllPenggajian(): ArrayList<Penggajian> {
        val daftarPenggajian = ArrayList<Penggajian>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_PENGGAJIAN ORDER BY tahun DESC, bulan DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val penggajian = Penggajian(
                    idPenggajian = it.getLong(
                        it.getColumnIndexOrThrow("id_penggajian")
                    ),
                    idKaryawan = it.getLong(
                        it.getColumnIndexOrThrow("id_karyawan")
                    ),
                    bulan = it.getString(
                        it.getColumnIndexOrThrow("bulan")
                    ),
                    tahun = it.getInt(
                        it.getColumnIndexOrThrow("tahun")
                    ),
                    gajiPokok = it.getDouble(
                        it.getColumnIndexOrThrow("gaji_pokok")
                    ),
                    tunjangan = it.getDouble(
                        it.getColumnIndexOrThrow("tunjangan")
                    ),
                    potongan = it.getDouble(
                        it.getColumnIndexOrThrow("potongan")
                    ),
                    totalGaji = it.getDouble(
                        it.getColumnIndexOrThrow("total_gaji")
                    ),
                    tanggalBayar = it.getString(
                        it.getColumnIndexOrThrow("tanggal_bayar")
                    )
                )

                daftarPenggajian.add(penggajian)
            }
        }

        return daftarPenggajian
    }

    // UPDATE DATA PENGGAJIAN
    fun updatePenggajian(penggajian: Penggajian): Int {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("id_karyawan", penggajian.idKaryawan)
            put("bulan", penggajian.bulan)
            put("tahun", penggajian.tahun)
            put("gaji_pokok", penggajian.gajiPokok)
            put("tunjangan", penggajian.tunjangan)
            put("potongan", penggajian.potongan)
            put(
                "total_gaji",
                penggajian.gajiPokok + penggajian.tunjangan - penggajian.potongan
            )
            put("tanggal_bayar", penggajian.tanggalBayar)
        }

        return try {
            db.update(
                TABLE_PENGGAJIAN,
                values,
                "id_penggajian = ?",
                arrayOf(penggajian.idPenggajian.toString())
            )
        } catch (e: SQLiteConstraintException) {
            -1
        }
    }

    // HAPUS DATA PENGGAJIAN
    fun hapusPenggajian(idPenggajian: Long): Int {
        val db = writableDatabase

        return db.delete(
            TABLE_PENGGAJIAN,
            "id_penggajian = ?",
            arrayOf(idPenggajian.toString())
        )
    }

    // ==========================================
    // UPGRADE DATABASE
    // ==========================================

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Tambahkan proses migrasi jika struktur database
        // mengalami perubahan pada versi berikutnya.
    }
}
