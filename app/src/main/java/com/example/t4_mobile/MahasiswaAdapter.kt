package com.example.t4_mobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.t4_mobile.database.entity.StudentEntity
import com.google.android.material.button.MaterialButton

class MahasiswaAdapter(
    private val listStudent: List<StudentEntity>,
    private val onItemClick: (StudentEntity) -> Unit,
    private val onEditClick: (StudentEntity) -> Unit,
    private val onDeleteClick: (StudentEntity) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.StudentViewHolder>() {

    private var filteredList: List<StudentEntity> = listStudent

    fun updateList(newList: List<StudentEntity>) {
        filteredList = newList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = filteredList.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mahasiswa, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = filteredList[position]

        holder.tvInisial.text = student.name.split(" ").filter { it.isNotEmpty() }
            .take(2).map { it.first().uppercase() }.joinToString("")

        holder.tvNama.text  = student.name
        holder.tvNim.text   = student.nim
        holder.tvProdi.text   = student.prodi

        holder.itemView.setOnClickListener { onItemClick(student) }
        holder.btnEdit.setOnClickListener { onEditClick(student) }
        holder.btnDelete.setOnClickListener { onDeleteClick(student) }
    }

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInisial: TextView = itemView.findViewById(R.id.tvInisial)
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvNim: TextView = itemView.findViewById(R.id.tvNim)
        val tvProdi: TextView = itemView.findViewById(R.id.tvProdi)

        // Hubungkan tombol dari XML baru
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }
}