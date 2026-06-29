package com.example.data.model

import java.io.Serializable

data class DiagnosticResult(
    val statusCode: Int,
    val rawJson: String,
    val requestsCurrent: Int?,
    val requestsLimit: Int?,
    val rateLimitLimitHeader: String?,
    val rateLimitRemainingHeader: String?,
    val isSuccessful: Boolean,
    val errorMessage: String? = null
) : Serializable
