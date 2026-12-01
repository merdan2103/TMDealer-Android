package com.tmdealer.android.data

import android.content.Context
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class ApiMessage(val success: Boolean = false, val message: String? = null)
data class LoginRequest(val login: String, val password: String, val device_name: String = "TMDealer Android")
data class LoginResponse(
    val success: Boolean = false,
    val message: String? = null,
    val token_type: String? = null,
    val access_token: String? = null,
    val expires_in: Long? = null,
    val user: JsonObject? = null
)
data class RegisterRequest(
    val full_name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val password: String,
    val confirm_password: String
)
data class VerifyEmailRequest(val email: String, val code: String)
data class ResendCodeRequest(val email: String)
data class ScanRequest(val code: String)
data class SellRequest(val code: String, val buyer_name: String? = null, val buyer_phone: String? = null)
data class AccountActionRequest(
    val action: String,
    val full_name: String? = null,
    val phone: String? = null,
    val current_password: String? = null,
    val new_password: String? = null,
    val confirm_password: String? = null,
    val new_email: String? = null,
    val email_code: String? = null
)
data class ProfileSwitchRequest(val action: String = "switch", val profile_id: Long)

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiMessage
    @POST("api/v1/auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): ApiMessage
    @POST("api/v1/auth/resend-verification")
    suspend fun resendVerification(@Body request: ResendCodeRequest): ApiMessage
    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ResendCodeRequest): ApiMessage
    @POST("api/v1/auth/logout")
    suspend fun logout(): ApiMessage
    @GET("api/v1/auth/me")
    suspend fun me(): JsonObject
    @POST("api/v1/scan")
    suspend fun scan(@Body request: ScanRequest): JsonObject
    @GET("api/v1/history")
    suspend fun history(@Query("limit") limit: Int = 20, @Query("offset") offset: Int = 0): JsonObject
    @GET("api/v1/statistics")
    suspend fun statistics(): JsonObject
    @GET("api/v1/account")
    suspend fun account(): JsonObject
    @POST("api/v1/account")
    suspend fun accountAction(@Body request: AccountActionRequest): JsonObject
    @POST("api/v1/profiles")
    suspend fun switchProfile(@Body request: ProfileSwitchRequest): JsonObject
    @POST("api/v1/sell")
    suspend fun registerSale(@Body request: SellRequest): JsonObject
}

object TokenStorage {
    private const val PREFS = "tmdealer_session"
    private const val TOKEN = "access_token"
    fun save(context: Context, token: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(TOKEN, token).apply()
    }
    fun get(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TOKEN, null)
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(TOKEN).apply()
    }
}

object ApiClient {
    private const val BASE_URL = "https://tmdealer.nstruebel.com/"
    fun create(context: Context): ApiService {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(Interceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    TokenStorage.get(context)?.let { header("Authorization", "Bearer $it") }
                    header("Accept", "application/json")
                }.build()
                chain.proceed(request)
            }).build()
        return Retrofit.Builder().baseUrl(BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(ApiService::class.java)
    }
}
