package com.example.ternakkuucp2.repository

import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.apiservice.ApiException
import com.example.ternakkuucp2.apiservice.ServiceApiTernak
import com.example.ternakkuucp2.apiservice.safeApiCall
import com.example.ternakkuucp2.modeldata.Hewan
import com.example.ternakkuucp2.modeldata.HewanRequest
import com.example.ternakkuucp2.modeldata.toHewan

class RepositoryTernak(private val api: ServiceApiTernak) {

    suspend fun getHewan(): Result<List<Hewan>> = safeApiCall {
        val response = api.getHewan()
        if (!response.success) {
            throw ApiException(
                response.message ?: ContainerApp.string(R.string.repo_error_load)
            )
        }
        response.data.map { it.toHewan() }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> = safeApiCall {
        val response = api.getHewanById(id)
        val data = response.data
            ?: throw ApiException(
                response.message ?: ContainerApp.string(R.string.repo_error_detail)
            )
        data.toHewan()
    }

    suspend fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: Long,
        status: String
    ): Result<Hewan> = safeApiCall {
        val response = api.createHewan(
            HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir,
                harga = harga,
                status = status
            )
        )
        val data = response.data
            ?: throw ApiException(
                response.message ?: ContainerApp.string(R.string.repo_error_create)
            )
        data.toHewan()
    }

    suspend fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: Long,
        status: String
    ): Result<Hewan> = safeApiCall {
        val response = api.updateHewan(
            id = id,
            request = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tanggalLahir,
                harga = harga,
                status = status
            )
        )
        val data = response.data
            ?: throw ApiException(
                response.message ?: ContainerApp.string(R.string.repo_error_update)
            )
        data.toHewan()
    }

    suspend fun deleteHewan(id: Int): Result<String> = safeApiCall {
        val response = api.deleteHewan(id)
        if (!response.success) {
            throw ApiException(
                response.message ?: ContainerApp.string(R.string.repo_error_delete)
            )
        }
        response.message ?: ContainerApp.string(R.string.repo_delete_success)
    }
}
