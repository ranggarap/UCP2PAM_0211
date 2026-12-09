package com.example.ternakkuucp2.apiservice

import com.example.ternakkuucp2.modeldata.HewanDetailResponse
import com.example.ternakkuucp2.modeldata.HewanListResponse
import com.example.ternakkuucp2.modeldata.HewanRequest
import com.example.ternakkuucp2.modeldata.LoginRequest
import com.example.ternakkuucp2.modeldata.LoginResponse
import com.example.ternakkuucp2.modeldata.MessageResponse
import com.example.ternakkuucp2.modeldata.RegisterRequest
import com.example.ternakkuucp2.modeldata.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiTernak {

    @POST(ApiConfig.ENDPOINT_REGISTER)
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST(ApiConfig.ENDPOINT_LOGIN)
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET(ApiConfig.ENDPOINT_HEWAN)
    suspend fun getHewan(): HewanListResponse

    @GET("${ApiConfig.ENDPOINT_HEWAN}/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanDetailResponse

    @POST(ApiConfig.ENDPOINT_HEWAN)
    suspend fun createHewan(@Body request: HewanRequest): HewanDetailResponse

    @PUT("${ApiConfig.ENDPOINT_HEWAN}/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanDetailResponse

    @DELETE("${ApiConfig.ENDPOINT_HEWAN}/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
