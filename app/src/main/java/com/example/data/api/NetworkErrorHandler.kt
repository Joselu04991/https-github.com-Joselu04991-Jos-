package com.example.data.api

import android.util.Log
import retrofit2.HttpException
import java.io.IOException

/**
 * Base class/state for network handling in the UI.
 * Captures the exact, unmasked error from the API and proposes a retry state.
 */
sealed class NetworkState<out T> {
    object Idle : NetworkState<Nothing>()
    object Loading : NetworkState<Nothing>()
    data class Success<out T>(val data: T) : NetworkState<T>()
    
    data class Error(
        val message: String,
        val exception: Throwable,
        val canRetry: Boolean = true,
        val retryAction: (() -> Unit)? = null
    ) : NetworkState<Nothing>()
}

object NetworkErrorHandler {
    private const val TAG = "NetworkErrorHandler"

    /**
     * Executes an API call safely, preserving the exact exception message.
     * Attaches an auto-retry action that the UI can call.
     */
    suspend fun <T> safeApiCall(
        retryAction: (() -> Unit)? = null,
        apiCall: suspend () -> T
    ): NetworkState<T> {
        return try {
            NetworkState.Success(apiCall())
        } catch (throwable: Throwable) {
            val errorMessage = parseException(throwable)
            Log.e(TAG, "Exact network error captured: $errorMessage", throwable)
            NetworkState.Error(
                message = errorMessage,
                exception = throwable,
                canRetry = true,
                retryAction = retryAction
            )
        }
    }

    /**
     * Helper to parse the precise exception details from Retrofit, OkHttp, or internal Interceptors.
     */
    fun parseException(throwable: Throwable): String {
        return when (throwable) {
            is IOException -> {
                // Captures network failures, timeouts, and customized errors thrown from interceptors
                throwable.message ?: "IOException: Error de conexión"
            }
            is HttpException -> {
                val code = throwable.code()
                val bodyStr = throwable.response()?.errorBody()?.string() ?: ""
                "HTTP $code: ${throwable.message()}. Detalle: $bodyStr"
            }
            else -> {
                throwable.localizedMessage ?: throwable.message ?: "Excepción inesperada: ${throwable.javaClass.simpleName}"
            }
        }
    }
}
