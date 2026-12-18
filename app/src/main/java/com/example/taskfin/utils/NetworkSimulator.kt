package com.example.taskfin.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.random.Random

/**
 * Mensimulasikan pengambilan data real-time dari "server" secara bertahap,
 * dengan persentase acak (bukan kelipatan genap) dan pengecekan koneksi internet
 * yang SESUNGGUHNYA di tiap langkah. Kalau device/emulator tidak terhubung ke
 * internet, otomatis melempar IllegalStateException tanpa perlu diatur manual.
 */
class NetworkSimulator(private val appContext: Context) {

    private fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Satu langkah pengambilan data. Melempar IllegalStateException kalau
     * koneksi internet device sedang tidak tersedia saat langkah ini dicek.
     */
    private suspend fun networkSimulator(percent: Int) {
        delay(600) // simulasi latensi jaringan
        if (!isNetworkAvailable()) {
            throw IllegalStateException("Koneksi terputus saat memuat data ($percent%)")
        }
    }

    /**
     * Flow yang memancarkan progres acak (tidak selalu kelipatan 20) mulai dari
     * sekitar 10-25, terus bertambah acak sampai mencapai 100. Berhenti total
     * kalau koneksi internet terputus di salah satu langkah.
     */
    fun fetchRealtimeData(): Flow<Int> = flow {
        var current = 0
        while (current < 100) {
            val increment = Random.nextInt(10, 26) // tambahan acak 10–25 per langkah
            current = (current + increment).coerceAtMost(100)
            networkSimulator(current)
            emit(current)
        }
    }.flowOn(Dispatchers.IO)
}