package com.example.taskfin.ui

import android.app.DatePickerDialog
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.taskfin.ProfileViewModel
import com.example.taskfin.R
import com.example.taskfin.databinding.FragmentInputPersonalDataBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class InputPersonalDataFragment : Fragment() {

    private var _binding: FragmentInputPersonalDataBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by activityViewModels()

    private var imageUri: Uri? = null
    private var status = ""
    private var semester = ""
    private var gender = ""

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imageUri = uri
                if (_binding != null) showPhoto(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputPersonalDataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ruang di bawah supaya kolom tidak tertutup keyboard
        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollForm) { v, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            v.updatePadding(bottom = insets.getInsets(types).bottom)
            insets
        }

        if (savedInstanceState == null) {
            binding.edtNama.setText(viewModel.fullName.value.orEmpty())
            viewModel.birthDate.value.takeIf { it.isNotBlank() }
                ?.let { binding.edtTanggalLahir.setText(it) }
        }

        binding.imgProfile.clipToOutline = true
        imageUri?.let { showPhoto(it) }
        selectGender(gender)
        applyStatusFields(status)

        binding.btnKembali.setOnClickListener { findNavController().popBackStack() }
        binding.btnFoto.setOnClickListener { imagePicker.launch("image/*") }

        binding.tvStatus.setOnClickListener {
            showDropdown(binding.tvStatus, listOf("Mahasiswa", "Pelajar", "Pekerja")) {
                applyStatusFields(it)
            }
        }
        binding.tvSemester.setOnClickListener {
            showDropdown(binding.tvSemester, (1..8).map { it.toString() }) { semester = it }
        }

        binding.edtTanggalLahir.isFocusable = false
        binding.edtTanggalLahir.isFocusableInTouchMode = false
        binding.edtTanggalLahir.isCursorVisible = false
        binding.edtTanggalLahir.setOnClickListener { pickBirthDate() }

        binding.btnLaki.setOnClickListener { selectGender("Laki-laki") }
        binding.btnPerempuan.setOnClickListener { selectGender("Perempuan") }
        binding.btnSimpan.setOnClickListener { save() }
    }

    /** Tampilkan field tambahan sesuai status yang dipilih. */
    private fun applyStatusFields(selected: String) {
        status = selected
        binding.tvStatus.text = selected
        binding.layoutMahasiswa.isVisible = selected.isNotEmpty()
        binding.colSemester.isVisible = selected == "Mahasiswa"

        when (selected) {
            "Mahasiswa" -> {
                binding.tvLabelUniv.text = "UNIVERSITAS"
                binding.edtUniversitas.hint = "Masukkan universitas anda"
                binding.tvLabelJurusan.text = "JURUSAN"
                binding.edtJurusan.hint = "Jurusan anda"
            }
            "Pelajar" -> {
                binding.tvLabelUniv.text = "ASAL SEKOLAH"
                binding.edtUniversitas.hint = "Masukkan asal sekolah anda"
                binding.tvLabelJurusan.text = "JURUSAN"
                binding.edtJurusan.hint = "Jurusan anda"
                semester = ""
            }
            "Pekerja" -> {
                binding.tvLabelUniv.text = "ASAL PERUSAHAAN"
                binding.edtUniversitas.hint = "Masukkan asal perusahaan anda"
                binding.tvLabelJurusan.text = "JABATAN"
                binding.edtJurusan.hint = "Jabatan anda"
                semester = ""
            }
        }
    }

    private fun pickBirthDate() {
        val calendar = Calendar.getInstance()
        runCatching { dateFormat.parse(binding.edtTanggalLahir.text.toString()) }
            .getOrNull()
            ?.let { calendar.time = it }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                binding.edtTanggalLahir.setText(dateFormat.format(picked.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun showPhoto(uri: Uri) {
        binding.imgProfile.setPadding(0, 0, 0, 0)
        binding.imgProfile.load(uri)
    }

    private fun showDropdown(anchor: TextView, options: List<String>, onPick: (String) -> Unit) {
        PopupMenu(requireContext(), anchor).apply {
            options.forEach { menu.add(it) }
            setOnMenuItemClickListener { item ->
                anchor.text = item.title
                onPick(item.title.toString())
                true
            }
            show()
        }
    }

    private fun selectGender(value: String) {
        gender = value
        listOf(binding.btnLaki, binding.btnPerempuan).forEach {
            it.isSelected = it.text.toString() == value
            it.setTextColor(if (it.isSelected) Color.WHITE else Color.BLACK)
        }
    }

    private fun save() {
        val univ: String
        val jur: String
        val sem: String
        val company: String
        val jobPosition: String

        if (status == "Pekerja") {
            univ = ""
            jur = ""
            sem = ""
            company = binding.edtUniversitas.text.toString()
            jobPosition = binding.edtJurusan.text.toString()
        } else {
            univ = binding.edtUniversitas.text.toString()
            jur = binding.edtJurusan.text.toString()
            sem = if (status == "Mahasiswa") semester else ""
            company = ""
            jobPosition = ""
        }

        binding.btnSimpan.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            imageUri?.let { uri ->
                val photoError = viewModel.updateProfileImage(requireContext(), uri)
                if (_binding == null) return@launch
                if (photoError != null) {
                    binding.btnSimpan.isEnabled = true
                    Toast.makeText(requireContext(), photoError, Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }

            val error = viewModel.updateProfileData(
                name = binding.edtNama.text.toString(),
                univ = univ,
                bDate = binding.edtTanggalLahir.text.toString(),
                gen = gender,
                addr = binding.edtAlamat.text.toString(),
                phone = binding.edtTelepon.text.toString(),
                sem = sem,
                jur = jur,
                userStatus = status,
                company = company,
                jobPosition = jobPosition
            )
            if (_binding == null) return@launch
            if (error == null) {
                // layar berikutnya adalah Profil, tidak bisa kembali ke form ini
                findNavController().navigate(R.id.action_toDashboardRoot)
            } else {
                binding.btnSimpan.isEnabled = true
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}