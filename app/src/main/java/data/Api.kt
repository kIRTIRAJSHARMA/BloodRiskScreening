package com.odisha.bloodrisk.data

import com.odisha.bloodriskscreening.Config
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface RiskApi {
    @POST("v1/predict")
    suspend fun predict(@Body request: PredictRequest): PredictResponse
}

object ApiFactory {
    fun create(): RiskApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder().addHeader("X-API-Key", Config.API_KEY).build()
                )
            }
            .build()
        return Retrofit.Builder()
            .baseUrl(Config.BASE_URL)               // must end with "/"
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RiskApi::class.java)
    }
}

class RiskRepository(private val api: RiskApi = ApiFactory.create()) {
    suspend fun predict(req: PredictRequest): Result<PredictResponse> = runCatching { api.predict(req) }
}