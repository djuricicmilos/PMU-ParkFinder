package com.example.parkfinder.data.api

import com.example.parkfinder.data.DTO.requests.car.AddCarRequest
import com.example.parkfinder.data.DTO.requests.car.GetCarByUserIdRequest
import com.example.parkfinder.data.DTO.responses.BaseApiResponse
import com.example.parkfinder.data.DTO.responses.car.CarResponse
import com.example.parkfinder.data.DTO.responses.car.GetCarByUserIdResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface CarApi {

    @POST("Car/addCar")
    suspend fun addCar(
        @Body addCarRequest: AddCarRequest
    ) : Response<BaseApiResponse<CarResponse>>

    @GET("Car/GetCarsByUserId")
    suspend fun GetCarByUserId(
        @Query("Id") UserId: Long // Pass the ID as a query parameter
    ) : Response<BaseApiResponse<GetCarByUserIdResponse>>

    @DELETE("Car/DeleteCarById")
    suspend fun DeleteCarById(
        @Query("Id") CarId: Long // Pass the ID as a query parameter
    ) : Response<BaseApiResponse<GetCarByUserIdResponse>>
    @GET("Car/GetCarById")
    suspend fun GetCarById(
        @Query("Id") Id: Long // Pass the ID as a query parameter
    ) : Response<BaseApiResponse<GetCarByUserIdResponse>>

    @PUT("Car/UpdateCar")
    suspend fun UpdateCar(
        @Body addCarRequest: AddCarRequest
    ) : Response<BaseApiResponse<GetCarByUserIdResponse>>

    @Multipart
    @PUT("Car/UpdateCar/{carId}/{plateNumber}/{brand}")
    suspend fun UpdateCarWithImage(
        @Path("carId") carId: Long,
        @Path("plateNumber") plateNumber: String,
        @Path("brand") brand: String,
        @Part file: MultipartBody.Part
    ) : Response<BaseApiResponse<GetCarByUserIdResponse>>

    companion object {
        fun getApi(): CarApi? {
            return ApiClient.client?.create(CarApi::class.java)
        }
    }
}