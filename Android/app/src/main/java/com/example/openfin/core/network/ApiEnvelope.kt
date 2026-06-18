package com.example.openfin.core.network

import kotlinx.serialization.Serializable

/**
 * Every backend response is wrapped in this envelope.
 *  - success: `{ success:true, message, data }`
 *  - error/validation: `{ success:false, message, errors? }` (see [ErrorBody])
 */
@Serializable
data class ApiEnvelope<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)

/** Body shape the backend returns for 4xx/5xx and validation failures. */
@Serializable
data class ErrorBody(
    val success: Boolean = false,
    val message: String? = null,
    val errors: List<ValidationError> = emptyList(),
)

@Serializable
data class ValidationError(
    val message: String? = null,
    val path: List<String> = emptyList(),
)
