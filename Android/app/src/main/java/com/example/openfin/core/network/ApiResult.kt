package com.example.openfin.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

/** Outcome of a single network call. */
sealed interface ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>
    data class Error(
        val code: Int?,
        val message: String,
        val validationErrors: List<ValidationError> = emptyList(),
    ) : ApiResult<Nothing>
    data object NetworkError : ApiResult<Nothing>
}

/** True when the failure was caused by lack of connectivity (drives offline fallbacks). */
val ApiResult<*>.isOffline: Boolean get() = this is ApiResult.NetworkError

/** First human-readable validation message, if any (mirrors joi error.details). */
val ApiResult.Error.firstValidationMessage: String?
    get() = validationErrors.firstOrNull()?.message

private fun <T> parseError(json: Json, resp: Response<T>): ApiResult.Error {
    val raw = resp.errorBody()?.string()
    val parsed = raw?.let { runCatching { json.decodeFromString<ErrorBody>(it) }.getOrNull() }
    return ApiResult.Error(
        code = resp.code(),
        message = parsed?.message ?: "Request failed (${resp.code()})",
        validationErrors = parsed?.errors ?: emptyList(),
    )
}

/**
 * Runs a Retrofit call returning an [ApiEnvelope] with a data payload and maps it to an
 * [ApiResult], decoding the backend's error envelope on failure. Never throws.
 */
suspend fun <T> safeApiCall(
    json: Json,
    call: suspend () -> Response<ApiEnvelope<T>>,
): ApiResult<T> {
    return try {
        val resp = call()
        if (resp.isSuccessful) {
            val data = resp.body()?.data
            if (data != null) ApiResult.Success(data)
            else ApiResult.Error(resp.code(), resp.body()?.message ?: "Empty response body")
        } else {
            parseError(json, resp)
        }
    } catch (e: IOException) {
        ApiResult.NetworkError
    } catch (e: Exception) {
        ApiResult.Error(null, e.message ?: "Unexpected error")
    }
}

/**
 * Runs a message-only Retrofit call (no meaningful data payload) and maps a 2xx to
 * [ApiResult.Success] of the server message, decoding the error envelope on failure.
 */
suspend fun safeUnitCall(
    json: Json,
    call: suspend () -> Response<ApiEnvelope<JsonElement>>,
): ApiResult<String> {
    return try {
        val resp = call()
        if (resp.isSuccessful) ApiResult.Success(resp.body()?.message ?: "OK")
        else parseError(json, resp)
    } catch (e: IOException) {
        ApiResult.NetworkError
    } catch (e: Exception) {
        ApiResult.Error(null, e.message ?: "Unexpected error")
    }
}
