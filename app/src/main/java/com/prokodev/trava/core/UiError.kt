package com.prokodev.trava.core

import androidx.annotation.StringRes
import com.prokodev.trava.R
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

enum class UiError(@StringRes val message: Int) {
    NETWORK(R.string.error_network),
    SERVER(R.string.error_server),
    UNKNOWN(R.string.error_unknown),
}

fun Throwable.toUiError(): UiError = when (this) {
    is IOException -> UiError.NETWORK
    is HttpException -> UiError.SERVER
    else -> UiError.UNKNOWN
}

inline fun <T> resultOf(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
