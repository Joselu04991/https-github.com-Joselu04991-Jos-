package com.example.data.api

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ApiLog(
    val provider: String,
    val endpoint: String,
    val statusCode: Int,
    val message: String,
    val responseTimeMs: Long,
    val isSuccess: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

object ApiAuditLogger {
    private val _logs = MutableStateFlow<List<ApiLog>>(emptyList())
    val logs: StateFlow<List<ApiLog>> = _logs.asStateFlow()

    fun log(
        provider: String,
        endpoint: String,
        statusCode: Int,
        message: String,
        responseTimeMs: Long,
        isSuccess: Boolean
    ) {
        val newLog = ApiLog(provider, endpoint, statusCode, message, responseTimeMs, isSuccess)
        val currentList = _logs.value.toMutableList()
        currentList.add(0, newLog)
        if (currentList.size > 50) {
            currentList.removeAt(currentList.size - 1)
        }
        _logs.value = currentList
    }

    fun getLatestFailure(): ApiLog? {
        return _logs.value.firstOrNull { !it.isSuccess }
    }
}
