package com.example.parkfinder.data.api
import com.example.parkfinder.data.DTO.requests.auth.LoginRequest
import com.example.parkfinder.data.DTO.requests.auth.RegisterRequest
import com.example.parkfinder.data.DTO.requests.auth.VerifyRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.auth.LoginResponse
import com.example.parkfinder.data.DTO.responses.auth.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("Auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequest
    ) : Response<BaseApiResponse<LoginResponse>>

    @POST("Auth/register")
    suspend fun register(
        @Body registerRequest: RegisterRequest
    ) : Response<BaseApiResponse<RegisterResponse>>

    @POST("Auth/verify-user")
    suspend fun verify(
        @Body verifyRequest: VerifyRequest
    ) : Response<BaseApiResponse<LoginResponse>>

    companion object {
        fun getApi(): AuthApi? {
            return ApiClient.client?.create(AuthApi::class.java)
        }
    }
}