package com.tmdealer.android.data

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.tmdealer.android.BuildConfig
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    @Volatile var accessToken: String? = null
        private set

    @Volatile var refreshToken: String? = null
        private set

    @Volatile private var tokenStore: SecureTokenStore? = null

    private val refreshLock = Any()
    private val refreshHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun initialize(store: SecureTokenStore) {
        tokenStore = store
        accessToken = store.read()
        refreshToken = store.readRefresh()
    }

    fun saveTokens(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
        tokenStore?.save(access, refresh)
    }

    fun clearTokens() {
        accessToken = null
        refreshToken = null
        tokenStore?.clear()
    }

    private val tokenAuthenticator = Authenticator { _: Route?, response: Response ->
        if (response.request.header("Authorization").isNullOrBlank() || responseCount(response) >= 2) {
            return@Authenticator null
        }

        synchronized(refreshLock) {
            val sentAccess = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
            val currentAccess = accessToken

            // Another request may already have refreshed the token.
            if (!currentAccess.isNullOrBlank() && currentAccess != sentAccess) {
                return@synchronized response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }

            val currentRefresh = refreshToken ?: return@synchronized null
            val body = JSONObject().put("refresh", currentRefresh).toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())
            val refreshRequest = Request.Builder()
                .url(BuildConfig.API_BASE_URL + "api/v1/auth/refresh/")
                .post(body)
                .header("Accept", "application/json")
                .build()

            val refreshResponse = try {
                refreshHttpClient.newCall(refreshRequest).execute()
            } catch (_: Exception) {
                return@synchronized null
            }

            refreshResponse.use { result ->
                if (!result.isSuccessful) return@synchronized null
                val payload = try {
                    JSONObject(result.body?.string().orEmpty())
                } catch (_: Exception) {
                    return@synchronized null
                }
                val newAccess = payload.optString("access").takeIf { it.isNotBlank() }
                    ?: return@synchronized null
                // ROTATE_REFRESH_TOKENS is enabled on Django. Persist the rotated
                // refresh token when supplied; otherwise retain the current one.
                val newRefresh = payload.optString("refresh")
                    .takeIf { it.isNotBlank() } ?: currentRefresh
                saveTokens(newAccess, newRefresh)

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var current: Response? = response
        var count = 1
        while (current?.priorResponse != null) {
            count++
            current = current.priorResponse
        }
        return count
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .authenticator(tokenAuthenticator)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    accessToken?.let { header("Authorization", "Bearer $it") }
                    header("Accept", "application/json")
                }.build()
                chain.proceed(request)
            }
            .build()
    }

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(ApiService::class.java)
    }

    val publicService: ApiService by lazy {
        val publicClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(publicClient)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(ApiService::class.java)
    }
}
