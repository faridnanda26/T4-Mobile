package com.example.t4_mobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.t4_mobile.database.AppDatabase
import com.example.t4_mobile.database.dao.StudentDao
import com.example.t4_mobile.database.entity.StudentEntity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {
    private lateinit var database: AppDatabase
    private lateinit var studentDao: StudentDao
    private lateinit var mahasiswaAdapter: MahasiswaAdapter
    private lateinit var etName: EditText
    private lateinit var rvMahasiswa: RecyclerView
    private lateinit var tvHint: TextView

    private var listResult = mutableListOf<StudentEntity>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getInstance(requireContext())
        studentDao = database.StudentDao()

        etName = view.findViewById(R.id.etName)
        rvMahasiswa = view.findViewById(R.id.rvMahasiswa)
        tvHint = view.findViewById(R.id.tvHint)

        setupAdapter()

        rvMahasiswa.layoutManager = LinearLayoutManager(requireContext())
        rvMahasiswa.adapter = mahasiswaAdapter

        lifecycleScope.launch {
            val dataSemua = studentDao.getAllStudents()
            if (dataSemua.isEmpty()) {
                tvHint.text = "Belum ada data mahasiswa"
                tvHint.visibility = View.VISIBLE
            } else {
                tvHint.visibility = View.GONE
                mahasiswaAdapter.updateList(dataSemua)
            }
        }

        etName.addTextChangedListener { editable ->
            val keywordInput = editable.toString().trim()

            if (keywordInput.isEmpty()) {
                lifecycleScope.launch {
                    val dataSemua = studentDao.getAllStudents()
                    mahasiswaAdapter.updateList(dataSemua)
                    tvHint.visibility = View.GONE
                }
            } else {
                lifecycleScope.launch {
                    val queryPattern = "%$keywordInput%"
                    val hasilPencarian = studentDao.searchStudents(queryPattern)

                    mahasiswaAdapter.updateList(hasilPencarian)

                    if (hasilPencarian.isEmpty()) {
                        tvHint.text = "Mahasiswa tidak ditemukan"
                        tvHint.visibility = View.VISIBLE
                    } else {
                        tvHint.visibility = View.GONE
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val currentText = etName.text.toString().trim()
        lifecycleScope.launch {
            if (currentText.isEmpty()) {
                val dataSemua = studentDao.getAllStudents()
                mahasiswaAdapter.updateList(dataSemua)
            } else {
                val hasilPencarian = studentDao.searchStudents("%$currentText%")
                mahasiswaAdapter.updateList(hasilPencarian)
            }
        }
    }

    private fun setupAdapter() {
        mahasiswaAdapter = MahasiswaAdapter(
            listStudent = listResult,

            // OTOMATIS BERPINDAH KE PROFILE FRAGMENT
            onItemClick = { student ->
                val fragmentProfil = ProfileFragment.newInstance(
                    name = student.name,
                    nim = student.nim,
                    prodi = student.prodi,
                    email = student.email,
                    semester = student.semester,
                    createdAt = student.createdAt
                )

                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragmentProfil)
                    .addToBackStack(null)
                    .commit()

                try {
                    val nav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
                    nav.menu.findItem(R.id.nav_profile).isChecked = true
                } catch (e: Exception) {}
            },

            onEditClick = { student ->
                val intent = Intent(requireContext(), AddStudentActivity::class.java).apply {
                    putExtra("STUDENT_ID", student.id)
                }
                startActivity(intent)
            },

            onDeleteClick = { student ->
                lifecycleScope.launch {
                    val rowsDeleted = studentDao.deleteById(student.id)
                    if (rowsDeleted > 0) {
                        Toast.makeText(requireContext(), "${student.name} berhasil dihapus!", Toast.LENGTH_SHORT).show()

                        val currentText = etName.text.toString().trim()
                        if (currentText.isNotEmpty()) {
                            val hasilPencarianTerbaru = studentDao.searchStudents("%$currentText%")
                            mahasiswaAdapter.updateList(hasilPencarianTerbaru)
                            if (hasilPencarianTerbaru.isEmpty()) {
                                tvHint.text = "Mahasiswa tidak ditemukan"
                                tvHint.visibility = View.VISIBLE
                            }
                        } else {
                            val dataSemua = studentDao.getAllStudents()
                            mahasiswaAdapter.updateList(dataSemua)
                        }
                    }
                }
            }
        )
    }
}