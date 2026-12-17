package com.duoc.monitorsilos.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // Microservicios propios (Spring Boot)
    val silosApi: SilosApi by lazy { crear(ApiConfig.SILOS_BASE_URL).create(SilosApi::class.java) }
    val movimientosApi: MovimientosApi by lazy { crear(ApiConfig.MOVIMIENTOS_BASE_URL).create(MovimientosApi::class.java) }

    // API externa (independiente de los microservicios)
    val climaApi: ClimaApi by lazy { crear(ApiConfig.CLIMA_BASE_URL).create(ClimaApi::class.java) }
}
