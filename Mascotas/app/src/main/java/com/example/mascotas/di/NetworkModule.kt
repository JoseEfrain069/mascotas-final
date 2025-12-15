package com.example.mascotas.di

import com.example.mascotas.data.api.ApiService
import com.example.mascotas.data.local.GestorSesion
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val URL_BASE = "https://apimascotas.jmacboy.com/api/"

    @Provides
    @Singleton
    fun proveerInterceptorAutenticacion(gestorSesion: GestorSesion): Interceptor {
        return Interceptor { cadena ->
            val solicitudOriginal = cadena.request()
            val token = gestorSesion.obtenerTokenSincrono()

            val solicitud = if (token != null) {
                solicitudOriginal.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .header("Accept", "application/json")
                    .build()
            } else {
                solicitudOriginal.newBuilder()
                    .header("Accept", "application/json")
                    .build()
            }

            cadena.proceed(solicitud)
        }
    }

    @Provides
    @Singleton
    fun proveerLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun proveerOkHttpClient(
        interceptorAutenticacion: Interceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(interceptorAutenticacion)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun proveerRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun proveerApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}