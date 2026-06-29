package com.example.di

import android.util.Log
import com.example.data.api.FootballDataApiService
import com.example.data.api.TheSportsDbApiService
import com.example.data.db.AppDatabase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

val networkModule = module {
    // Room DB
    single { AppDatabase.getDatabase(get()) }
    single { get<AppDatabase>().footballDao() }

    // Moshi
    single {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    // Logger
    single {
        HttpLoggingInterceptor { message ->
            Log.d("SOCCER_API_DEBUG", message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    // OkHttpClient
    single {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    // Football-Data.org Retrofit
    single<Retrofit>(org.koin.core.qualifier.named("footballDataRetrofit")) {
        val baseClient: OkHttpClient = get()
        val authClient = baseClient.newBuilder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val apiKey = com.example.data.repository.FootballRepository.apiFootballKey
                val newRequest = if (apiKey.isNotBlank() && apiKey.length > 5) {
                    originalRequest.newBuilder()
                        .header("X-Auth-Token", apiKey)
                        .build()
                } else {
                    originalRequest
                }
                chain.proceed(newRequest)
            }
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.football-data.org/v4/")
            .client(authClient)
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    // TheSportsDB Retrofit
    single<Retrofit>(org.koin.core.qualifier.named("theSportsDbRetrofit")) {
        Retrofit.Builder()
            .baseUrl("https://www.thesportsdb.com/api/v1/json/3/")
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    // Gemini Retrofit
    single<Retrofit>(org.koin.core.qualifier.named("geminiRetrofit")) {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    // REST Countries Retrofit
    single<Retrofit>(org.koin.core.qualifier.named("restCountriesRetrofit")) {
        Retrofit.Builder()
            .baseUrl("https://restcountries.com/v3.1/")
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    // Services
    single<FootballDataApiService> {
        get<Retrofit>(org.koin.core.qualifier.named("footballDataRetrofit")).create(FootballDataApiService::class.java)
    }

    single<TheSportsDbApiService> {
        get<Retrofit>(org.koin.core.qualifier.named("theSportsDbRetrofit")).create(TheSportsDbApiService::class.java)
    }

    single<com.example.data.api.GeminiApiService> {
        get<Retrofit>(org.koin.core.qualifier.named("geminiRetrofit")).create(com.example.data.api.GeminiApiService::class.java)
    }

    single<com.example.data.api.RestCountriesApiService> {
        get<Retrofit>(org.koin.core.qualifier.named("restCountriesRetrofit")).create(com.example.data.api.RestCountriesApiService::class.java)
    }
}
