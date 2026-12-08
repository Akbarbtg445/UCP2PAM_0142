package com.example.ucppam2.data.remote

import com.example.ucppam2.data.model.DeleteResponse
import com.example.ucppam2.data.model.HewanListResponse
import com.example.ucppam2.data.model.HewanRequest
import com.example.ucppam2.data.model.HewanSingleResponse
import com.example.ucppam2.data.model.LoginRequest
import com.example.ucppam2.data.model.LoginResponse
import com.example.ucppam2.data.model.RegisterRequest
import com.example.ucppam2.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<DeleteResponse>
}