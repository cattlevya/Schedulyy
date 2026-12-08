package com.pemmob.schedulyy.data.remote.gemini

import kotlinx.serialization.Serializable

/**
 * [DTO: GeminiModelListResponse]
 * Merepresentasikan skema JSON respon dari endpoint GET /v1beta/models.
 * Memuat daftar seluruh model AI yang didukung oleh Google Gemini API.
 */
@Serializable
data class GeminiModelListResponse(
    val models: List<GeminiModelDto> = emptyList()
)

/**
 * [DTO: GeminiModelDto]
 * Merepresentasikan metadata satu model Gemini tertentu.
 * - name: Nama resource path lengkap (contoh: "models/gemini-1.5-flash")
 * - supportedGenerationMethods: Daftar kapabilitas model (misal: "generateContent", "embedContent")
 */
@Serializable
data class GeminiModelDto(
    val name: String,
    val displayName: String? = null,
    val description: String? = null,
    val supportedGenerationMethods: List<String> = emptyList()
) {
    /**
     * [Property Getter: modelId]
     * Helper untuk menghapus prefix "models/" sehingga didapat nama bersih: "gemini-1.5-flash".
     */
    val modelId: String
        get() = name.removePrefix("models/")
}

/**
 * [DTO: GeminiErrorResponse]
 * Struktur JSON ketika server Google Gemini mengembalikan pesan error (kode HTTP 4xx / 5xx).
 */
@Serializable
data class GeminiErrorResponse(
    val error: GeminiErrorDetails? = null
)

/**
 * [DTO: GeminiErrorDetails]
 * Rincian kode status HTTP, pesan kesalahan, dan status deskriptif dari Gemini.
 */
@Serializable
data class GeminiErrorDetails(
    val code: Int = 0,
    val message: String = "",
    val status: String = ""
)

/**
 * [DTO: GeminiGenerateContentRequest]
 * Body JSON yang dikirimkan saat memanggil endpoint POST /models/{model}:generateContent.
 * Memuat konten teks/gambar serta parameter konfigurasi AI (generationConfig).
 */
@Serializable
data class GeminiGenerateContentRequest(
    val contents: List<GeminiContentDto>,
    val generationConfig: GeminiGenerationConfigDto? = null
)

/**
 * [DTO: GeminiContentDto]
 * Representasi percakapan atau input satu giliran (turn):
 * - parts: Komponen-komponen input (teks atau gambar)
 * - role: Peran pemanggil ("user" atau "model")
 */
@Serializable
data class GeminiContentDto(
    val parts: List<GeminiPartDto>,
    val role: String? = null
)

/**
 * [DTO: GeminiPartDto]
 * Bagian individual dari prompt:
 * - text: Digunakan untuk instruksi teks/system prompt
 * - inlineData: Digunakan untuk menyertakan gambar Base64 (Vision OCR)
 */
@Serializable
data class GeminiPartDto(
    val text: String? = null,
    val inlineData: GeminiInlineDataDto? = null
)

/**
 * [DTO: GeminiInlineDataDto]
 * Menampung payload data biner gambar langsung di dalam JSON:
 * - mimeType: Format gambar (misal: "image/jpeg", "image/png")
 * - data: String biner gambar yang telah di-encode menjadi format Base64
 */
@Serializable
data class GeminiInlineDataDto(
    val mimeType: String,
    val data: String
)

/**
 * [DTO: GeminiGenerationConfigDto]
 * Parameter pengaturan LLM:
 * - responseMimeType: "application/json" untuk memaksa Gemini menjawab format JSON murni
 * - temperature: Derajat kebebasan/kreativitas (0.0f - 1.0f). Nilai rendah (0.1f) dipilih agar jawaban konsisten dan tidak halusinasi
 */
@Serializable
data class GeminiGenerationConfigDto(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

/**
 * [DTO: GeminiGenerateContentResponse]
 * Respon JSON dari endpoint generateContent yang dikembalikan oleh Google.
 * - candidates: Daftar alternatif jawaban yang dihasilkan AI
 * - usageMetadata: Statistik jumlah token yang dihabiskan
 */
@Serializable
data class GeminiGenerateContentResponse(
    val candidates: List<GeminiCandidateDto> = emptyList(),
    val usageMetadata: GeminiUsageMetadataDto? = null
)

/**
 * [DTO: GeminiCandidateDto]
 * Satu opsi kandidat jawaban dari AI:
 * - content: Isi jawaban teks yang dihasilkan
 * - finishReason: Alasan selesai (misal: "STOP", "MAX_TOKENS", "SAFETY")
 */
@Serializable
data class GeminiCandidateDto(
    val content: GeminiContentDto? = null,
    val finishReason: String? = null
)

/**
 * [DTO: GeminiUsageMetadataDto]
 * Informasi konsumsi token prompt dan token output untuk analisis penggunaan kuota.
 */
@Serializable
data class GeminiUsageMetadataDto(
    val promptTokenCount: Int? = null,
    val candidatesTokenCount: Int? = null,
    val totalTokenCount: Int? = null
)
