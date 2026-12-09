package com.example.ternakkuucp2.apiservice

import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.ErrorResponse
import com.example.ternakkuucp2.repository.ContainerApp
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ApiException(message: String) : Exception(message)

/**
 * Membungkus pemanggilan API agar seluruh error (HTTP, koneksi, parsing)
 * diterjemahkan menjadi pesan yang ramah untuk pengguna.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: ApiException) {
    Result.failure(e)
} catch (e: HttpException) {
    Result.failure(ApiException(parseHttpError(e)))
} catch (e: SocketTimeoutException) {
    Result.failure(ApiException(ContainerApp.string(R.string.error_timeout)))
} catch (e: ConnectException) {
    Result.failure(ApiException(ContainerApp.string(R.string.error_connect)))
} catch (e: UnknownHostException) {
    Result.failure(ApiException(ContainerApp.string(R.string.error_host)))
} catch (e: IOException) {
    Result.failure(ApiException(ContainerApp.string(R.string.error_io)))
} catch (e: Exception) {
    Result.failure(
        ApiException(e.message ?: ContainerApp.string(R.string.error_unknown))
    )
}

private fun parseHttpError(exception: HttpException): String {
    val rawBody = try {
        exception.response()?.errorBody()?.string()
    } catch (_: Exception) {
        null
    }

    if (!rawBody.isNullOrBlank()) {
        try {
            val parsed = Gson().fromJson(rawBody, ErrorResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() }?.let { return it }
            parsed?.errors?.firstOrNull()?.msg?.takeIf { it.isNotBlank() }?.let { return it }
        } catch (_: JsonSyntaxException) {
            // Bukan JSON, lanjut ke pesan default.
        }
    }

    return when (exception.code()) {
        401 -> ContainerApp.string(R.string.error_unauthorized)
        403 -> ContainerApp.string(R.string.error_forbidden)
        404 -> ContainerApp.string(R.string.error_not_found)
        in 500..599 -> ContainerApp.string(R.string.error_server)
        else -> ContainerApp.string(R.string.error_request_code, exception.code())
    }
}
