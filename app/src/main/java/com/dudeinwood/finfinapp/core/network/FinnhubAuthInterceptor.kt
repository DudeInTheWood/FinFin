package com.dudeinwood.finfinapp.core.network

import okhttp3.Interceptor
import okhttp3.Response

class FinnhubAuthInterceptor(
    private val apiKey: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder()
            .addQueryParameter("token", apiKey)
            .build()

        return chain.proceed(request.newBuilder().url(url).build())
    }
}
