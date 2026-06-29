package com.example.data.api

import android.util.Log
import com.example.data.repository.FootballRepository
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.nio.charset.Charset
import org.json.JSONObject
import org.json.JSONArray

class NetworkResponseInterceptor : Interceptor {
    private val TAG = "JARVIS_API_AUDIT"

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url
        var newBuilder = originalRequest.newBuilder()

        // 1. Dynamic API-Football Gateway detection & translation (API-Sports vs RapidAPI)
        if (originalUrl.host == "v3.football.api-sports.io") {
            // Retrieve the configured key (prioritize header, fallback to Repository/BuildConfig)
            val apiKeyHeader = originalRequest.header("x-apisports-key")
            val apiFootballKey = (if (!apiKeyHeader.isNullOrBlank() && 
                                     apiKeyHeader != "YOUR_API_FOOTBALL_KEY" && 
                                     apiKeyHeader != "MY_API_FOOTBALL_KEY") {
                apiKeyHeader
            } else {
                FootballRepository.apiFootballKey
            }).trim()

            // A typical direct API-Sports key has 32 hex chars. RapidAPI keys are longer (~50 chars).
            val isRapidApiKey = apiFootballKey.length != 32 || 
                    !apiFootballKey.all { it.isDigit() || (it.lowercaseChar() in 'a'..'f') }

            if (isRapidApiKey && apiFootballKey.isNotBlank()) {
                // Rewrite target URL to RapidAPI v3 endpoint
                val originalPath = originalUrl.encodedPath
                val newPath = if (originalPath.startsWith("/v3")) originalPath else "/v3$originalPath"
                val newUrl = originalUrl.newBuilder()
                    .scheme("https")
                    .host("api-football-v1.p.rapidapi.com")
                    .encodedPath(newPath)
                    .build()

                newBuilder.url(newUrl)
                newBuilder.removeHeader("x-apisports-key")
                newBuilder.header("x-rapidapi-key", apiFootballKey)
                newBuilder.header("x-rapidapi-host", "api-football-v1.p.rapidapi.com")
            } else if (apiFootballKey.isNotBlank()) {
                // Direct API-Sports setup
                newBuilder.removeHeader("x-apisports-key")
                newBuilder.header("x-apisports-key", apiFootballKey)
            }
        }

        val request = newBuilder.build()

        // 2. Advanced Diagnostic Logging of outgoing request (Redacting sensitive Keys)
        fun maskKey(key: String?): String {
            if (key.isNullOrBlank()) return "[VACÍO]"
            if (key == "YOUR_API_FOOTBALL_KEY" || key == "MY_API_FOOTBALL_KEY") return "[NO_CONFIGURADO]"
            return if (key.length > 6) {
                key.take(3) + "..." + key.takeLast(3)
            } else {
                "..."
            }
        }

        val requestHeadersString = request.headers.names().joinToString(", ") { name ->
            val value = request.header(name)
            val maskedValue = if (name.contains("key", ignoreCase = true) || name.contains("auth", ignoreCase = true)) {
                maskKey(value)
            } else {
                value
            }
            "$name: $maskedValue"
        }

        Log.d(TAG, "================================================")
        Log.d(TAG, "📡 [SOLICITUD ENVIADA]")
        Log.d(TAG, "➔ URL Completa: ${request.url}")
        Log.d(TAG, "➔ Método HTTP : ${request.method}")
        Log.d(TAG, "➔ Encabezados : $requestHeadersString")
        Log.d(TAG, "================================================")

        val startTime = System.currentTimeMillis()
        val url = request.url
        val host = url.host
        val providerName = when {
            host.contains("api-sports") || host.contains("rapidapi") -> "API-Football"
            host.contains("football-data.org") -> "Football-Data.org"
            host.contains("thesportsdb") -> "TheSportsDB"
            host.contains("googleapis") -> "Gemini API"
            host.contains("restcountries") -> "Rest Countries"
            else -> "API Externa"
        }
        val endpointPath = url.encodedPath

        // 3. Fire the request with precise transport error handling
        val response: Response
        try {
            response = chain.proceed(request)
        } catch (e: IOException) {
            val duration = System.currentTimeMillis() - startTime
            Log.e(TAG, "❌ [ERROR DE RED / EXCEPCIÓN KOTLIN/OKHTTP]: ${e.localizedMessage}", e)
            ApiAuditLogger.log(
                provider = providerName,
                endpoint = endpointPath,
                statusCode = 0,
                message = e.localizedMessage ?: "Error de Red",
                responseTimeMs = duration,
                isSuccess = false
            )
            throw e
        }

        val duration = System.currentTimeMillis() - startTime

        Log.d(TAG, "================================================")
        Log.d(TAG, "🏁 [RESPUESTA RECIBIDA]")
        Log.d(TAG, "➔ Código HTTP : ${response.code}")
        Log.d(TAG, "➔ Mensaje HTTP: ${response.message}")
        Log.d(TAG, "================================================")

        // 4. Read response body safely for body logging & error propagation
        val responseBody = response.body
        var responseBodyString = ""
        if (responseBody != null) {
            try {
                val source = responseBody.source()
                source.request(Long.MAX_VALUE) // Buffer entire body
                val buffer = source.buffer
                val charset = responseBody.contentType()?.charset(Charset.forName("UTF-8")) ?: Charset.forName("UTF-8")
                responseBodyString = buffer.clone().readString(charset)
                Log.d(TAG, "➔ Response Body: $responseBodyString")
            } catch (e: Exception) {
                Log.e(TAG, "⚠️ Error al leer el cuerpo de la respuesta para el logcat", e)
            }
        }

        // Validate HTTP response success codes (e.g. 401, 403, 404, 500)
        if (!response.isSuccessful) {
            Log.e(TAG, "❌ [ERROR HTTP DE API]: Servidor devolvió código ${response.code} - ${response.message}")
            ApiAuditLogger.log(
                provider = providerName,
                endpoint = endpointPath,
                statusCode = response.code,
                message = response.message.ifBlank { "HTTP Error" },
                responseTimeMs = duration,
                isSuccess = false
            )
            throw IOException("Error de API (${response.code}): ${response.message}. Detalle: $responseBodyString")
        }

        // 5. Inspect API response payload to parse and bubble up specific errors from API-Football
        var parsedErrorMsg: String? = null
        if (responseBodyString.isNotBlank() && responseBodyString.trim().startsWith("{")) {
            try {
                val jsonObject = JSONObject(responseBodyString)
                if (jsonObject.has("errors")) {
                    val errorsObj = jsonObject.get("errors")
                    var preciseErrorMsg: String? = null

                    if (errorsObj is JSONObject) {
                        val keys = errorsObj.keys()
                        if (keys.hasNext()) {
                            val firstKey = keys.next()
                            val errorVal = errorsObj.optString(firstKey)
                            if (errorVal.isNotBlank() && errorVal != "null") {
                                preciseErrorMsg = "Error [$firstKey]: $errorVal"
                            }
                        }
                    } else if (errorsObj is JSONArray) {
                        if (errorsObj.length() > 0) {
                            val errorVal = errorsObj.optString(0)
                            if (errorVal.isNotBlank() && errorVal != "null") {
                                preciseErrorMsg = "Error: $errorVal"
                            }
                        }
                    }

                    if (preciseErrorMsg != null) {
                        parsedErrorMsg = preciseErrorMsg
                        Log.e(TAG, "🚨 [ERROR INTERNO DE API DETECTADO]: $preciseErrorMsg")
                    }
                }
            } catch (e: Exception) {
                // For general JSON Parsing exceptions, let Moshi take over
            }
        }

        if (parsedErrorMsg != null) {
            ApiAuditLogger.log(
                provider = providerName,
                endpoint = endpointPath,
                statusCode = response.code,
                message = parsedErrorMsg,
                responseTimeMs = duration,
                isSuccess = false
            )
            throw IOException("Error devuelto por la API-Football: $parsedErrorMsg")
        } else {
            ApiAuditLogger.log(
                provider = providerName,
                endpoint = endpointPath,
                statusCode = response.code,
                message = "Éxito (HTTP ${response.code})",
                responseTimeMs = duration,
                isSuccess = true
            )
        }

        return response
    }
}
