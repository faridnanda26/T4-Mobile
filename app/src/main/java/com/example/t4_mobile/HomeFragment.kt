package com.example.t4_mobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.t4_mobile.database.AppDatabase
import com.example.t4_mobile.database.dao.StudentDao
import com.example.t4_mobile.database.entity.StudentEntity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private lateinit var database: AppDatabase
    private lateinit var studentDao: StudentDao
    private lateinit var mahasiswaAdapter: MahasiswaAdapter
    private lateinit var rvMahasiswa: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    private var listMahasiswa = mutableListOf<StudentEntity>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getInstance(requireContext())
        studentDao = database.StudentDao()

        rvMahasiswa = view.findViewById(R.id.rvMahasiswa)
        fabAdd = view.findViewById(R.id.fabAdd)

        setupAdapter()

        rvMahasiswa.layoutManager = LinearLayoutManager(requireContext())
        rvMahasiswa.adapter = mahasiswaAdapter

        loadAndPrepareDatabase()

        fabAdd.setOnClickListener {
            val intent = Intent(requireContext(), AddStudentActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            refreshDataList()
        }
    }

    private fun setupAdapter() {
        mahasiswaAdapter = MahasiswaAdapter(
            listStudent = listMahasiswa,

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
                    putExtra("STUDENT_ID", student.id) // Mengirim ID untuk mode Edit
                }
                startActivity(intent)
            },

            onDeleteClick = { student ->
                lifecycleScope.launch {
                    val rowsDeleted = studentDao.deleteById(student.id)
                    if (rowsDeleted > 0) {
                        Toast.makeText(requireContext(), "${student.name} berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        refreshDataList()
                    }
                }
            }
        )
    }

    private fun loadAndPrepareDatabase() {
        lifecycleScope.launch {
            val dataAwal = listOf(
                StudentEntity(
                    id = 0,
                    name = "Ahmad Fauzi",
                    nim = "2024001",
                    prodi = "Teknik Informatika",
                    email = "ahmad.fauzi@student.unram.ac.id",
                    semester = 3,
                    createdAt = "2026-06-11"
                ),
                StudentEntity(
                    id = 0,
                    name = "Budi Santoso",
                    nim = "2024002",
                    prodi = "Sistem Informasi",
                    email = "budi.santoso@student.unram.ac.id",
                    semester = 3,
                    createdAt = "2026-06-11"
                ),
                StudentEntity(
                    id = 0,
                    name = "Clara Wijaya",
                    nim = "2024003",
                    prodi = "Teknik Elektro",
                    email = "clara.wijaya@student.unram.ac.id",
                    semester = 5,
                    createdAt = "2026-06-11"
                )
            )

            val jumlahData = studentDao.getStudentCount()

            if (jumlahData == 0) {
                studentDao.insertAll(dataAwal)
                Toast.makeText(requireContext(), "3 Data awal berhasil dimasukkan!", Toast.LENGTH_SHORT).show()
            }
            refreshDataList()
        }
    }

    private suspend fun refreshDataList() {
        val dataTerbaru = studentDao.getAllStudents()
        mahasiswaAdapter.updateList(dataTerbaru)
    }
}