package com.example.t4_mobile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {
    companion object {
        private const val ARG_NAME = "arg_name"
        private const val ARG_NIM = "arg_nim"
        private const val ARG_PRODI = "arg_prodi"
        private const val ARG_EMAIL = "arg_email"
        private const val ARG_SEMESTER = "arg_semester"
        private const val ARG_CREATED_AT = "arg_created_at"

        fun newInstance(
            name: String,
            nim: String,
            prodi: String,
            email: String,
            semester: Int,
            createdAt: String
        ): ProfileFragment {
            val fragment = ProfileFragment()
            val args = Bundle().apply {
                putString(ARG_NAME, name)
                putString(ARG_NIM, nim)
                putString(ARG_PRODI, prodi)
                putString(ARG_EMAIL, email)
                putInt(ARG_SEMESTER, semester)
                putString(ARG_CREATED_AT, createdAt)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvInisial = view.findViewById<TextView>(R.id.tvInisial)
        val tvDetailNama = view.findViewById<TextView>(R.id.tvDetailNama)
        val tvNim = view.findViewById<TextView>(R.id.tvNim)
        val tvProdi = view.findViewById<TextView>(R.id.tvProdi)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val tvSemester = view.findViewById<TextView>(R.id.tvSemester)
        val tvCreateAt = view.findViewById<TextView>(R.id.tvCreateAt)

        arguments?.let {
            val name = it.getString(ARG_NAME, "N/A")
            val nim = it.getString(ARG_NIM, "N/A")
            val prodi = it.getString(ARG_PRODI, "N/A")
            val email = it.getString(ARG_EMAIL, "N/A")
            val semester = it.getInt(ARG_SEMESTER, 1)
            val createdAt = it.getString(ARG_CREATED_AT, "-")

            tvDetailNama.text = name
            tvNim.text = nim
            tvProdi.text = prodi
            tvEmail.text = email
            tvSemester.text = semester.toString()
            tvCreateAt.text = createdAt

            tvInisial.text = name.split(" ").filter { kata -> kata.isNotEmpty() }
                .take(2).map { huruf -> huruf.first().uppercase() }.joinToString("")
        }
    }
}