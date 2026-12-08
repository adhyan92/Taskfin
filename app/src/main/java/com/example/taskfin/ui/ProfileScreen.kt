package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentProfileBinding
import com.example.taskfin.viewmodel.ProfileViewModel
import com.example.taskfin.viewmodel.ViewModelFactory

class ProfileScreen : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        profileViewModel.currentUser?.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvProfileName.text = user.fullName
                binding.tvProfileUniv.text = if (user.university.isNotBlank()) user.university else "Mahasiswa Aktif"
            }
        }

        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(ProfileScreenDirections.actionProfileFragmentToEditProfileFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
