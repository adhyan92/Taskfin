package com.example.taskfin.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import com.example.taskfin.data.local.ThemePrefs
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentProfileBinding
import com.example.taskfin.utils.ThemeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()

    private var currentStatus = ""

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                viewLifecycleOwner.lifecycleScope.launch {
                    val error = viewModel.updateProfileImage(requireContext(), uri)
                    if (_binding == null) return@launch
                    if (error != null) Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // bar bawah tidak tertutup tombol navigasi atau keyboard
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            v.updatePadding(bottom = insets.getInsets(types).bottom)
            insets
        }

        ViewCompat.setBackgroundTintList(binding.tvProfileStatus, ColorStateList.valueOf(0xFFE2DFFF.toInt()))
        binding.tvProfileStatus.setTextColor(0xFF3525CD.toInt())

        showSavedData()

        // nama di bawah foto ikut berubah langsung saat diketik, tidak perlu menunggu Simpan
        binding.edtNama.doAfterTextChanged { binding.tvProfileName.text = it?.toString().orEmpty() }

        binding.btnKembali.setOnClickListener { goBack() }
        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_toSettings)
        }
        binding.btnFoto.setOnClickListener { imagePicker.launch("image/*") }
        binding.tvSemester.setOnClickListener { showSemesterMenu() }
        binding.btnSimpan.setOnClickListener { save() }
        setupBottomBar(binding.bottomBar, binding.bottomBar.navProfile)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) ThemeUtils.apply(binding.root, ThemePrefs.isDarkMode(requireContext()))
    }

    private fun showSavedData() {
        bind(viewModel.fullName, binding.edtNama)
        bind(viewModel.fullName, binding.tvProfileName)
        bind(viewModel.userStatus, binding.tvProfileStatus)
        bind(viewModel.birthDate, binding.edtTanggalLahir)
        bind(viewModel.gender, binding.edtGender)
        bind(viewModel.address, binding.edtAlamat)
        bind(viewModel.phoneNumber, binding.edtTelepon)
        bind(viewModel.semester, binding.tvSemester)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.userStatus.collect { status ->
                currentStatus = status
                applyStatusFields(status)
            }
        }

        binding.imgProfile.clipToOutline = true
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.profileImageUri.collect { uri ->
                if (uri != null) {
                    binding.imgProfile.setPadding(0, 0, 0, 0)
                    binding.imgProfile.load(uri) { crossfade(true) }
                    binding.viewRing.setBackgroundResource(R.drawable.bg_photo_ring_active)
                }
            }
        }
    }

    /** Sesuaikan label, hint, dan isi field Universitas/Jurusan sesuai status pengguna. */
    private fun applyStatusFields(status: String) {
        binding.colSemester.isVisible = status == "Mahasiswa"

        when (status) {
            "Pelajar" -> {
                binding.tvLabelUniv.text = "ASAL SEKOLAH"
                binding.edtUniversitas.hint = "Masukkan asal sekolah"
                binding.tvLabelJurusan.text = "JURUSAN"
                binding.edtJurusan.hint = "Masukkan jurusan"
                binding.edtUniversitas.setText(viewModel.university.value)
                binding.edtJurusan.setText(viewModel.jurusan.value)
            }
            "Pekerja" -> {
                binding.tvLabelUniv.text = "ASAL PERUSAHAAN"
                binding.edtUniversitas.hint = "Masukkan asal perusahaan"
                binding.tvLabelJurusan.text = "JABATAN"
                binding.edtJurusan.hint = "Masukkan jabatan"
                binding.edtUniversitas.setText(viewModel.company.value)
                binding.edtJurusan.setText(viewModel.jobPosition.value)
            }
            else -> { // Mahasiswa atau belum diisi
                binding.tvLabelUniv.text = "UNIVERSITAS"
                binding.edtUniversitas.hint = "Masukkan universitas"
                binding.tvLabelJurusan.text = "JURUSAN"
                binding.edtJurusan.hint = "Masukkan jurusan"
                binding.edtUniversitas.setText(viewModel.university.value)
                binding.edtJurusan.setText(viewModel.jurusan.value)
            }
        }
    }

    private fun bind(source: Flow<String>, target: TextView) {
        viewLifecycleOwner.lifecycleScope.launch {
            source.collect { target.text = it }
        }
    }

    private fun showSemesterMenu() {
        PopupMenu(requireContext(), binding.tvSemester).apply {
            (1..8).forEach { menu.add(it.toString()) }
            setOnMenuItemClickListener { item ->
                binding.tvSemester.text = item.title
                true
            }
            show()
        }
    }

    private fun save() {
        val univ: String
        val jur: String
        val sem: String
        val company: String
        val jobPosition: String

        if (currentStatus == "Pekerja") {
            univ = ""
            jur = ""
            sem = ""
            company = binding.edtUniversitas.text.toString()
            jobPosition = binding.edtJurusan.text.toString()
        } else {
            univ = binding.edtUniversitas.text.toString()
            jur = binding.edtJurusan.text.toString()
            sem = if (currentStatus == "Mahasiswa") binding.tvSemester.text.toString() else ""
            company = ""
            jobPosition = ""
        }

        binding.btnSimpan.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val error = viewModel.updateProfileData(
                name = binding.edtNama.text.toString(),
                univ = univ,
                bDate = binding.edtTanggalLahir.text.toString(),
                gen = binding.edtGender.text.toString(),
                addr = binding.edtAlamat.text.toString(),
                phone = binding.edtTelepon.text.toString(),
                sem = sem,
                jur = jur,
                company = company,
                jobPosition = jobPosition
            )
            if (_binding == null) return@launch
            binding.btnSimpan.isEnabled = true
            val message = error ?: "Perubahan Berhasil Disimpan!"
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun goBack() {
        val nav = findNavController()
        // setelah isi data diri tidak ada riwayat, jadi kembali ke Dashboard
        if (nav.previousBackStackEntry == null) {
            nav.navigate(R.id.action_toDashboardRoot)
        } else {
            nav.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}