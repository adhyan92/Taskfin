package com.example.taskfin.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.taskfin.databinding.FragmentDashboardBinding
import com.example.taskfin.ui.adapter.TaskAdapter
import com.example.taskfin.viewmodel.ProfileViewModel
import com.example.taskfin.viewmodel.TaskViewModel
import com.example.taskfin.viewmodel.ViewModelFactory

class DashboardScreen : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }
    private val taskViewModel: TaskViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        taskAdapter = TaskAdapter()
        binding.rvTasks.adapter = taskAdapter

        taskViewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            taskAdapter.submitList(tasks)
        }

        profileViewModel.currentUser?.observe(viewLifecycleOwner) { user ->
            if (user != null && user.fullName.isNotBlank()) {
                binding.tvUserName.text = "Selamat datang, ${user.fullName}"
            }
        }

        binding.btnSettings.setOnClickListener {
            findNavController().navigate(DashboardScreenDirections.actionDashboardFragmentToSettingsFragment())
        }

        binding.btnProfile.setOnClickListener {
            findNavController().navigate(DashboardScreenDirections.actionDashboardFragmentToProfileFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
