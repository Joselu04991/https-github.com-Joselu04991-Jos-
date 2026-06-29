package com.example.data.api

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class RestCountry(
    val name: CountryName,
    val cca2: String,
    val flags: CountryFlags
)

@JsonClass(generateAdapter = true)
data class CountryName(
    val common: String,
    val official: String
)

@JsonClass(generateAdapter = true)
data class CountryFlags(
    val png: String,
    val svg: String
)

interface RestCountriesApiService {
    @GET("name/{name}?fullText=true")
    suspend fun getCountryByName(@Path("name") name: String): List<RestCountry>

    @GET("all")
    suspend fun getAllCountries(): List<RestCountry>
}
