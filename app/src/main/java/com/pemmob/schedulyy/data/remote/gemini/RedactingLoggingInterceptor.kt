package com.pemmob.schedulyy.data.remote.gemini

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

class RedactingLoggingInterceptor(
    private val isDebug: Boolean = false
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        if (!isDebug) {
            return chain.proceed(originalRequest)
        }

        val redactedUrl = originalRequest.url.newBuilder().apply {
            if (originalRequest.url.queryParameter("wstoken") != null) {
                setQueryParameter("wstoken", "[REDACTED]")
            }
            if (originalRequest.url.queryParameter("authtoken") != null) {
                setQueryParameter("authtoken", "[REDACTED]")
            }
        }.build()

        val headers = originalRequest.headers
        val safeHeaders = headers.names().associateWith { name ->
            if (name.equals("x-goog-api-key", ignoreCase = true) ||
                name.equals("authorization", ignoreCase = true)
            ) {
                "[REDACTED]"
            } else {
                headers.values(name).joinToString(", ")
            }
        }

        Log.d(TAG, "--> ${originalRequest.method} $redactedUrl")
        Log.d(TAG, "Headers: $safeHeaders")

        val response = chain.proceed(originalRequest)
        Log.d(TAG, "<-- ${response.code} ${response.message} ($redactedUrl)")
        return response
    }

    companion object {
        private const val TAG = "SchedulyyHttp"
    }
}
