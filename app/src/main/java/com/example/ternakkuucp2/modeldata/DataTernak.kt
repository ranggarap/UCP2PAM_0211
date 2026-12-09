package com.example.ternakkuucp2.modeldata

import com.google.gson.annotations.SerializedName

/** Nilai status sesuai kontrak API backend, dipakai di satu tempat saja. */
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}

/** Model utama yang dipakai seluruh layar. */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String,
    val harga: Long,
    val status: String,
    val createdAt: String,
    val updatedAt: String
) {
    val isTersedia: Boolean
        get() = status.equals(StatusHewan.TERSEDIA, ignoreCase = true)
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Long,
    val status: String
)

data class HewanDto(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Long = 0,
    val status: String = StatusHewan.TERSEDIA,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: HewanDto? = null
)

data class MessageResponse(
    val success: Boolean = false,
    val message: String? = null
)

fun HewanDto.toHewan(): Hewan = Hewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga,
    status = status.ifBlank { StatusHewan.TERSEDIA },
    createdAt = createdAt.orEmpty(),
    updatedAt = updatedAt.orEmpty()
)
