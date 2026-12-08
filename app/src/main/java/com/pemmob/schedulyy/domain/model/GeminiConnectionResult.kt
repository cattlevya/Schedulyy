package com.pemmob.schedulyy.domain.model

// Representasi status hasil pengujian koneksi ke API Gemini menggunakan Sealed Interface.
// Pola Sealed Interface / Class memudahkan exhaustive `when` handling pada UI/ViewModel
// tanpa perlu blok `else`, sehingga semua kondisi error tertangani secara aman (type-safe).

/**
 * Antarmuka tersegel (sealed interface) untuk mengelompokkan kemungkinan hasil tes koneksi Gemini.
 */
sealed interface GeminiConnectionResult {
    /** Kondisi koneksi sukses dan API Key valid, menyertakan daftar model yang tersedia. */
    data class Success(val message: String, val availableModels: List<String>) : GeminiConnectionResult
    
    /** Kondisi ketika API Key salah, kedaluwarsa, atau tidak memiliki izin (HTTP 400 / 403). */
    data class InvalidKey(val message: String) : GeminiConnectionResult
    
    /** Kondisi ketika kuota API gratis tercapai / terkena pembatasan frekuensi (HTTP 429 Too Many Requests). */
    data class RateLimit(val message: String) : GeminiConnectionResult
    
    /** Kondisi gangguan koneksi jaringan (misal tidak ada internet, socket timeout, host unreachable). */
    data class NetworkError(val message: String) : GeminiConnectionResult
    
    /** Kondisi error umum lainnya dari server Google (HTTP 500, dll). */
    data class GeneralError(val code: Int, val message: String) : GeminiConnectionResult
}
