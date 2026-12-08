package com.pemmob.schedulyy.domain.remote

import com.pemmob.schedulyy.data.remote.gemini.GeminiGenerateContentRequest
import com.pemmob.schedulyy.data.remote.gemini.GeminiGenerateContentResponse
import com.pemmob.schedulyy.domain.model.GeminiConnectionResult

// Kontrak Antarmuka (Interface) untuk berinteraksi dengan API Google Gemini AI.
// Berada pada lapisan domain (Domain Layer) dalam arsitektur Clean Architecture,
// sehingga lapisan use-case/ViewModel tidak terikat langsung pada pustaka HTTP tertentu (OkHttp/Retrofit).

/**
 * Interface GeminiClient mendefinisikan operasi jaringan yang dapat dilakukan terhadap Gemini AI.
 */
interface GeminiClient {
    /**
     * Menguji validitas koneksi dan API Key ke Google AI Studio.
     *
     * @param apiKey Kunci API Google Gemini milik pengguna (sudah didekripsi dari Datastore).
     * @return [GeminiConnectionResult] status hasil pengetesan (Success, InvalidKey, RateLimit, NetworkError, GeneralError).
     */
    suspend fun testConnection(apiKey: String): GeminiConnectionResult

    /**
     * Mengambil daftar model AI Gemini yang didukung dan tersedia untuk API Key tersebut (misal: gemini-1.5-flash, gemini-1.5-pro).
     *
     * @param apiKey Kunci API Google Gemini.
     * @return [Result] membungkus List nama model jika sukses atau Throwable jika gagal.
     */
    suspend fun getAvailableModels(apiKey: String): Result<List<String>>

    /**
     * Mengirim prompt teks dan/atau data gambar ke endpoint Gemini `generateContent`.
     * Digunakan pada fitur AI OCR multimodal untuk mengekstraksi jadwal kuliah dan tugas.
     *
     * @param apiKey Kunci API Google Gemini.
     * @param model Nama model yang digunakan (default: "gemini-1.5-flash").
     * @param request Objek payload permintaan yang memuat teks prompt dan data base64 gambar.
     * @return [Result] membungkus [GeminiGenerateContentResponse] dari Google.
     */
    suspend fun generateContent(
        apiKey: String,
        model: String,
        request: GeminiGenerateContentRequest
    ): Result<GeminiGenerateContentResponse>
}
