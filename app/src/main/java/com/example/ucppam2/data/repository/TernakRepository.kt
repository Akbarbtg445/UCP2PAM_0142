package com.example.ucppam2.data.repository

import com.example.ucppam2.data.local.TokenManager
import com.example.ucppam2.data.model.HewanDto
import com.example.ucppam2.data.model.HewanRequest
import com.example.ucppam2.data.model.LoginRequest
import com.example.ucppam2.data.model.RegisterRequest
import com.example.ucppam2.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private fun parseErrorMessage(response: Response<*>): String {
        if (response.code() == 401) {
            return "Sesi berakhir atau tidak valid (401). Silakan login kembali."
        }
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                JSONObject(errorBody).optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan jaringan (${response.code()})"
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenManager.saveSession(body.token, body.user.username)
                Result.success(body.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun getAllHewan(): Result<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambahkan ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus ternak: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getUsername(): String = tokenManager.getUsername()
    fun logout() = tokenManager.clearSession()
}