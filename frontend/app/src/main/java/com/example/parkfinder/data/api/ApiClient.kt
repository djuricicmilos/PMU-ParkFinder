package com.example.parkfinder.data.api

import android.util.Log
import com.example.parkfinder.util.Constants
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private var token: String = ""
    private var mRetrofit: Retrofit? = null
    private var mMapsRetrofit: Retrofit? = null
    private var mHttpLoggingInterceptor = HttpLoggingInterceptor()
        .setLevel(HttpLoggingInterceptor.Level.BODY)

    fun init(t: String) {
        token = t

        mOkHttpClient = OkHttpClient
            .Builder()
            .addInterceptor(mHttpLoggingInterceptor)
            .addInterceptor(AuthInterceptor { token })
            .build()

        mRetrofit = null
        mMapsRetrofit = null
    }

    private var mOkHttpClient = OkHttpClient
        .Builder()
        .addInterceptor(mHttpLoggingInterceptor)
        .addInterceptor(AuthInterceptor { token })
        .build()

    val client: Retrofit?
        get() {
            if (mRetrofit == null) {
                mRetrofit = Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL)
                    .client(mOkHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return mRetrofit
        }

    val mapsClient: Retrofit?
        get() {
            if (mMapsRetrofit == null) {
                mMapsRetrofit = Retrofit.Builder()
                    .baseUrl(Constants.MAPS_URL)
                    .client(mOkHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            return mMapsRetrofit
        }
}

class AuthInterceptor(private val getToken: () -> String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = getToken()
        val requestBuilder = chain.request().newBuilder()

        if (token.isNotEmpty()) {
            Log.d("TOKEN JE PRISUTAN", requestBuilder.toString())
            requestBuilder.addHeader("Authorization", "Bearer $token")
            Log.d("HEADER", requestBuilder.toString())
        } else {
            Log.d("TOKEN JE PRAZAN", chain.request().toString())
        }

        return chain.proceed(requestBuilder.build())
    }
}
