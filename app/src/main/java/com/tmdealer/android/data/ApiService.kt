package com.tmdealer.android.data

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class LoginRequest(
    val email: String,
    val password: String
)

data class JwtTokenResponse(
    val access: String? = null,
    val refresh: String? = null
)

data class BuyerRegistrationRequest(
    val email: String,
    val password: String,
    val first_name: String,
    val last_name: String,
    val phone: String = ""
)

data class LogoutRequest(val refresh: String)
data class PhoneVerificationRequest(val phone: String? = null)
data class PhoneVerificationCodeRequest(val code: String)
data class EmailChangeRequest(val email: String)
data class AccountNameUpdateRequest(val first_name: String, val last_name: String)

data class SaleCreateRequest(
    val token: String,
    val sale_type: String,
    val consent_given: Boolean = false,
    val buyer_name: String? = null,
    val buyer_phone: String? = null
)

interface ApiService {
    @POST("api/v1/auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<JwtTokenResponse>

    @POST("api/v1/auth/refresh/")
    suspend fun refresh(@Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/auth/register/")
    suspend fun register(@Body request: BuyerRegistrationRequest): Response<JsonObject>

    @GET("api/v1/auth/verify-email/")
    suspend fun verifyEmail(@Query("token") token: String): Response<JsonObject>

    @GET("api/v1/auth/me/")
    suspend fun me(): Response<JsonObject>

    @POST("api/v1/auth/logout/")
    suspend fun logout(@Body request: LogoutRequest): Response<JsonObject>

    @GET("api/v1/auth/profile/")
    suspend fun retailSellerProfile(): Response<JsonObject>

    @PATCH("api/v1/auth/profile/")
    suspend fun updateRetailSellerProfile(@Body request: JsonObject): Response<JsonObject>

    @PATCH("api/v1/auth/me/")
    suspend fun updateAccountName(@Body request: AccountNameUpdateRequest): Response<JsonObject>

    @POST("api/v1/auth/phone/request-verification/")
    suspend fun requestPhoneVerification(@Body request: PhoneVerificationRequest): Response<JsonObject>

    @POST("api/v1/auth/phone/confirm-verification/")
    suspend fun confirmPhoneVerification(@Body request: PhoneVerificationCodeRequest): Response<JsonObject>

    @POST("api/v1/auth/email/request-change/")
    suspend fun requestEmailChange(@Body request: EmailChangeRequest): Response<JsonObject>

    @GET("api/v1/catalog/scan/{token}/")
    suspend fun scan(@Path("token") token: String): Response<JsonObject>

    @POST("api/v1/catalog/sales/")
    suspend fun registerSale(@Body request: SaleCreateRequest): Response<JsonObject>

    @POST("api/v1/catalog/scan/{token}/claim/")
    suspend fun confirmPurchase(@Path("token") token: String): Response<JsonObject>

    @GET("api/v1/catalog/my-purchases/")
    suspend fun purchases(): Response<JsonArray>

    @GET("api/v1/catalog/my-sales/")
    suspend fun sales(): Response<JsonArray>
}
