/*
 * Luna - Unified Music Application (GPL-3.0)
 * Common result/error modeling shared across modules.
 */
package com.luna.music.common.result

/**
 * A discriminated result used by repositories and providers so the UI layer can
 * render loading / data / error states without exceptions leaking upward.
 */
sealed interface LunaResult<out T> {
    data object Loading : LunaResult<Nothing>

    data class Success<T>(
        val data: T,
    ) : LunaResult<T>

    data class Failure(
        val error: LunaError,
    ) : LunaResult<Nothing>
}

data class LunaError(
    val code: ErrorCode,
    val message: String? = null,
    val cause: Throwable? = null,
) {
    enum class ErrorCode {
        NETWORK,
        NOT_FOUND,
        PARSE,
        AUTH_REQUIRED,
        UNSUPPORTED,
        UNKNOWN,
    }

    companion object {
        fun network(message: String? = null, cause: Throwable? = null) = LunaError(ErrorCode.NETWORK, message, cause)

        fun notFound(message: String? = null) = LunaError(ErrorCode.NOT_FOUND, message)

        fun parse(message: String? = null, cause: Throwable? = null) = LunaError(ErrorCode.PARSE, message, cause)

        fun authRequired(message: String? = null) = LunaError(ErrorCode.AUTH_REQUIRED, message)

        fun unsupported(message: String? = null) = LunaError(ErrorCode.UNSUPPORTED, message)

        fun unknown(message: String? = null, cause: Throwable? = null) = LunaError(ErrorCode.UNKNOWN, message, cause)
    }
}

inline fun <T> LunaResult<T>.onSuccess(action: (T) -> Unit): LunaResult<T> {
    if (this is LunaResult.Success) action(data)
    return this
}

inline fun <T> LunaResult<T>.onFailure(action: (LunaError) -> Unit): LunaResult<T> {
    if (this is LunaResult.Failure) action(error)
    return this
}

fun <T> T.asSuccess(): LunaResult<T> = LunaResult.Success(this)
