package com.example.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    const val BASE_URL = "http://127.0.0.1:8080/"

    @Volatile var tokenSesion: String? = null

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { cadena ->
                val solicitud = cadena.request()
                val token = tokenSesion
                cadena.proceed(if (token == null) solicitud else solicitud.newBuilder()
                    .header("Authorization", "Bearer $token").build())
            }
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val usuarios: UsuariosApi by lazy { retrofit.create(UsuariosApi::class.java) }
    val cobranza: CobranzaApi by lazy { retrofit.create(CobranzaApi::class.java) }
    val habito: HabitoApi by lazy { retrofit.create(HabitoApi::class.java) }
    val reportes: ReportesApi by lazy { retrofit.create(ReportesApi::class.java) }
}
