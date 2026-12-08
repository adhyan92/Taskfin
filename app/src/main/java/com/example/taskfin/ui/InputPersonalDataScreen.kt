package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentInputPersonalDataBinding
import com.example.taskfin.viewmodel.ProfileViewModel
import com.example.taskfin.viewmodel.ViewModelFactory

class InputPersonalDataScreen : Fragment() {

    private var _binding: FragmentInputPersonalDataBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputPersonalDataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            val university = binding.etUniversity.text.toString().trim()
            val jurusan = binding.etJurusan.text.toString().trim()
            val semester = binding.etSemester.text.toString().trim()

            profileViewModel.updateProfileData(
                univ = university,
                jur = jurusan,
                sem = semester
            )
            Toast.makeText(requireContext(), "Profil berhasil disimpan ke Room Database!", Toast.LENGTH_SHORT).show()
            findNavController().navigate(InputPersonalDataScreenDirections.actionInputPersonalDataFragmentToProfileFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
