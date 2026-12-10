package com.example.taskfin.ui

import android.app.Dialog
import androidx.fragment.app.Fragment
import com.example.taskfin.databinding.DialogPolicyBinding
import com.example.taskfin.databinding.ItemPolicyBinding

class Policy(val title: String, val intro: String, val items: List<Pair<String, String>>)

val termsPolicy = Policy(
    "Syarat & Ketentuan",
    "Selamat datang di TaskFin!\n\nDengan menggunakan aplikasi ini, Anda menyetujui syarat dan ketentuan berikut:",
    listOf(
        "Penggunaan Layanan" to "Aplikasi ini ditujukan untuk mempermudah pencatatan tugas kuliah dan pengelolaan keuangan harian mahasiswa.",
        "Akun Pengguna" to "Anda bertanggung jawab penuh untuk menjaga kerahasiaan kata sandi serta keamanan akun Anda.",
        "Penggunaan yang Dilarang" to "Dilarang keras menyalahgunakan sistem, memasukkan data palsu, atau mencoba melakukan peretasan pada aplikasi ini.",
        "Perubahan Layanan" to "Pengembang berhak mengubah, memperbarui, atau menghentikan fitur tertentu tanpa pemberitahuan sebelumnya.",
        "Pembatasan Tanggung Jawab" to "TaskFin tidak bertanggung jawab atas kerugian finansial pribadi yang disebabkan oleh kelalaian atau kesalahan input data oleh pengguna."
    )
)

val privacyPolicy = Policy(
    "Kebijakan Privasi",
    "Kami menghargai privasi Anda. Dokumen ini menjelaskan bagaimana data Anda dikumpulkan dan dilindungi:",
    listOf(
        "Informasi yang Kami Kumpulkan" to "Kami mengumpulkan informasi berupa Nama Lengkap, Alamat Email, serta data pencatatan tugas dan transaksi keuangan yang Anda masukkan secara sukarela.",
        "Penggunaan Informasi" to "Data Anda digunakan semata-mata untuk mempersonalisasi tips keuangan, menyusun grafik analisis statistik, serta jadwal akademik Anda.",
        "Keamanan Data" to "Kami menerapkan langkah-langkah keamanan teknis untuk melindungi data pribadi Anda dari akses tanpa izin.",
        "Pembagian Data" to "Kami TIDAK AKAN PERNAH menjual, menyewakan, atau membagikan data pribadi Anda kepada pihak ketiga.",
        "Hak Pengguna" to "Anda berhak memperbarui data diri Anda kapan saja melalui layar Profil atau memperbarui data akun."
    )
)

fun Fragment.showPolicyDialog(policy: Policy) {
    val dialog = Dialog(requireContext())
    val binding = DialogPolicyBinding.inflate(layoutInflater)

    binding.tvJudul.text = policy.title
    binding.tvIntro.text = policy.intro
    policy.items.forEachIndexed { index, (title, description) ->
        val item = ItemPolicyBinding.inflate(layoutInflater, binding.layoutIsi, true)
        item.tvNomor.text = "${index + 1}."
        item.tvNama.text = title
        item.tvDeskripsi.text = description
    }
    binding.btnMengerti.setOnClickListener { dialog.dismiss() }

    dialog.setContentView(binding.root)
    dialog.show()
    dialog.window?.apply {
        setBackgroundDrawableResource(android.R.color.transparent)
        val metrics = resources.displayMetrics
        setLayout((metrics.widthPixels * 0.9).toInt(), (460 * metrics.density).toInt())
    }
}