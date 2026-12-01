package com.tmdealer.android.data

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class ApiMessage(
    val success: Boolean = false,
    val message: String? = null,
    val email: String? = null
)

data class LoginRequest(
    val login: String,
    val password: String,
    val device_name: String = "TMDealer Android"
)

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
data class PurchaseRequest(val code: String)

data class SellRequest(
    val code: String,
    val buyer_name: String? = null,
    val buyer_phone: String? = null
)

data class ProfileSelectRequest(val profile_id: Long)

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiMessage>

    @POST("api/v1/auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): Response<ApiMessage>

    @POST("api/v1/auth/resend-verification")
    suspend fun resendVerification(@Body request: ResendCodeRequest): Response<ApiMessage>

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ResendCodeRequest): Response<ApiMessage>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<ApiMessage>

    @GET("api/v1/auth/me")
    suspend fun me(): Response<JsonObject>

    @GET("api/v1/account")
    suspend fun account(): Response<JsonObject>

    @POST("api/v1/account")
    suspend fun accountAction(@Body request: JsonObject): Response<JsonObject>

    @GET("api/v1/profiles")
    suspend fun profiles(): Response<JsonObject>

    @POST("api/v1/profile/select")
    suspend fun selectProfile(@Body request: ProfileSelectRequest): Response<JsonObject>

    @POST("api/v1/scan")
    suspend fun scan(@Body request: ScanRequest): Response<JsonObject>

    @POST("api/v1/purchase")
    suspend fun confirmPurchase(@Body request: PurchaseRequest): Response<ApiMessage>

    @POST("api/v1/sell")
    suspend fun registerSale(@Body request: SellRequest): Response<ApiMessage>

    @GET("api/v1/sales")
    suspend fun sales(@Query("limit") limit: Int = 20, @Query("offset") offset: Int = 0): Response<JsonObject>

    @GET("api/v1/history")
    suspend fun history(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<JsonObject>

    @GET("api/v1/statistics")
    suspend fun statistics(): Response<JsonObject>
}
