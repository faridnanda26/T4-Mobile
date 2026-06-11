package com.example.t4_mobile

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.t4_mobile.database.AppDatabase
import com.example.t4_mobile.database.dao.StudentDao
import com.example.t4_mobile.database.entity.StudentEntity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddStudentActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var studentDao: StudentDao

    private lateinit var tvTitle: TextView
    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var spinnerProdi: Spinner
    private lateinit var etEmail: EditText
    private lateinit var etSemester: EditText
    private lateinit var btnSimpan: MaterialButton
    private lateinit var btnBack: ImageView

    private var studentId: Int = -1
    private var dataSiswaLama: StudentEntity? = null

    private val opsiProdi = listOf("Pilih Prodi", "Teknik Informatika", "Sistem Informasi", "Teknik Elektro", "Teknik Sipil", "Arsitektur")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_student)

        database = AppDatabase.getInstance(this)
        studentDao = database.StudentDao()

        studentId = intent.getIntExtra("STUDENT_ID", -1)

        etNama = findViewById(R.id.etNama)
        etNim = findViewById(R.id.etNim)
        spinnerProdi = findViewById(R.id.spinnerProdi)
        etEmail = findViewById(R.id.etEmail)
        etSemester = findViewById(R.id.etSemester)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnBack = findViewById(R.id.btnBack)

        val adapterProdi = ArrayAdapter(this, android.R.layout.simple_spinner_item, opsiProdi)
        adapterProdi.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerProdi.adapter = adapterProdi

        if (studentId != -1) {
            btnSimpan.text = "PERBARUI DATA"
            muatDataSiswaLama()
        }

        btnBack.setOnClickListener { finish() }
        btnSimpan.setOnClickListener { simpanAtauPerbaruiData() }
    }

    private fun muatDataSiswaLama() {
        lifecycleScope.launch {
            dataSiswaLama = studentDao.getStudentById(studentId)

            dataSiswaLama?.let { student ->
                etNama.setText(student.name)
                etNim.setText(student.nim)
                etEmail.setText(student.email)
                etSemester.setText(student.semester.toString())

                val indeksProdi = opsiProdi.indexOf(student.prodi)
                if (indeksProdi != -1) {
                    spinnerProdi.setSelection(indeksProdi)
                }
            }
        }
    }

    private fun simpanAtauPerbaruiData() {
        val nama = etNama.text.toString().trim()
        val nim = etNim.text.toString().trim()
        val prodiTerpilih = spinnerProdi.selectedItem.toString()
        val email = etEmail.text.toString().trim()
        val semesterStr = etSemester.text.toString().trim()

        if (nama.isEmpty() || nim.isEmpty() || email.isEmpty() || semesterStr.isEmpty()) {
            Toast.makeText(this, "Semua bidang wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (prodiTerpilih == "Pilih Prodi") {
            Toast.makeText(this, "Silakan pilih Program Studi!", Toast.LENGTH_SHORT).show()
            return
        }

        val semester = semesterStr.toInt()

        lifecycleScope.launch {
            if (studentId == -1) {
                val formatTanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val tanggalSekarang = formatTanggal.format(Date())

                val studentBaru = StudentEntity(
                    id = 0,
                    name = nama,
                    nim = nim,
                    prodi = prodiTerpilih,
                    email = email,
                    semester = semester,
                    createdAt = tanggalSekarang
                )

                val idHasilInsert = studentDao.insert(studentBaru)
                if (idHasilInsert > 0) {
                    Toast.makeText(this@AddStudentActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                val tanggalAsli = dataSiswaLama?.createdAt ?: "2026-06-11"

                val studentUpdate = StudentEntity(
                    id = studentId,
                    name = nama,
                    nim = nim,
                    prodi = prodiTerpilih,
                    email = email,
                    semester = semester,
                    createdAt = tanggalAsli
                )

                val jumlahBarisTerupdate = studentDao.update(studentUpdate)
                if (jumlahBarisTerupdate > 0) {
                    Toast.makeText(this@AddStudentActivity, "Data $nama berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@AddStudentActivity, "Gagal memperbarui data!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}