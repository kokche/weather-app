package github.kokche.data.remote.interceptors

import github.kokche.data.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val oldRequest = chain.request()
        val url = oldRequest.url.newBuilder().apply {
            addQueryParameter("appid", BuildConfig.OPENWEATHER_API_KEY)
        }.build()
        val newRequest = oldRequest.newBuilder().url(url).build()
        return chain.proceed(newRequest)
    }
}