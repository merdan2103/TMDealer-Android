package com.tmdealer.android.data

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonElement
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class LoginRequest(
    val phone: String,
    val password: String
)

data class JwtTokenResponse(
    val access: String? = null,
    val refresh: String? = null
)

data class BuyerRegistrationRequest(
    val phone: String,
    val password: String,
    val first_name: String,
    val last_name: String,
    val email: String? = null
)

data class PhoneOtpRequest(val phone: String, val purpose: String)
data class VerifyPhoneOtpRequest(val phone: String, val purpose: String, val code: String)
data class PasswordResetRequest(val phone: String)
data class PasswordResetConfirmRequest(
    val phone: String,
    val code: String,
    val new_password: String,
    val confirm_password: String
)
data class PhoneChangeRequest(val phone: String)
data class PhoneChangeConfirmRequest(val phone: String, val code: String)

data class LogoutRequest(val refresh: String)
data class EmailChangeRequest(val email: String)
data class AccountNameUpdateRequest(val first_name: String, val last_name: String)

data class SaleCreateRequest(
    val token: String,
    val quantity: Int = 1,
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

    @POST("api/v1/auth/phone/request-otp/")
    suspend fun requestPhoneOtp(@Body request: PhoneOtpRequest): Response<JsonObject>

    @POST("api/v1/auth/phone/verify-otp/")
    suspend fun verifyPhoneOtp(@Body request: VerifyPhoneOtpRequest): Response<JwtTokenResponse>

    @POST("api/v1/auth/password-reset/request/")
    suspend fun requestPasswordReset(@Body request: PasswordResetRequest): Response<JsonObject>

    @POST("api/v1/auth/password-reset/confirm/")
    suspend fun confirmPasswordReset(@Body request: PasswordResetConfirmRequest): Response<JsonObject>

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

    @POST("api/v1/auth/phone/request-change/")
    suspend fun requestPhoneChange(@Body request: PhoneChangeRequest): Response<JsonObject>

    @POST("api/v1/auth/phone/verify-change/")
    suspend fun confirmPhoneChange(@Body request: PhoneChangeConfirmRequest): Response<JsonObject>

    @POST("api/v1/auth/email/request-change/")
    suspend fun requestEmailChange(@Body request: EmailChangeRequest): Response<JsonObject>

    @GET("api/v1/catalog/scan/{token}/")
    suspend fun scan(@Path("token") token: String): Response<JsonObject>

    @POST("api/v1/catalog/sales/")
    suspend fun registerSale(@Body request: SaleCreateRequest): Response<JsonObject>

    @POST("api/v1/catalog/stock/groups/{token}/sales/")
    suspend fun registerGroupSale(@Path("token") token: String, @Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/catalog/stock/groups/{token}/claim/")
    suspend fun confirmGroupPurchase(@Path("token") token: String, @Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/catalog/scan/{token}/claim/")
    suspend fun confirmPurchase(@Path("token") token: String): Response<JsonObject>

    @GET("api/v1/catalog/my-purchases/")
    suspend fun purchases(): Response<JsonArray>

    @GET("api/v1/catalog/my-sales/")
    suspend fun sales(): Response<JsonArray>

    @GET("api/v1/auth/applications/")
    suspend fun registrationApplications(): Response<JsonElement>

    @POST("api/v1/auth/applications/")
    suspend fun createRegistrationApplication(@Body request: JsonObject): Response<JsonObject>

    @PATCH("api/v1/auth/applications/{id}/")
    suspend fun updateRegistrationApplication(@Path("id") id: String, @Body request: JsonObject): Response<JsonObject>

    @GET("api/v1/catalog/products/")
    suspend fun products(): Response<JsonArray>

    @POST("api/v1/catalog/product-applications/")
    suspend fun createProductApplication(@Body request: JsonObject): Response<JsonObject>

    @Multipart
    @POST("api/v1/catalog/product-applications/")
    suspend fun createProductApplicationWithImage(
        @Part("name") name: RequestBody,
        @Part("brand") brand: RequestBody,
        @Part("model") model: RequestBody,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody,
        @Part("gtin") gtin: RequestBody,
        @Part("quantity") quantity: RequestBody,
        @Part("package_quantity") packageQuantity: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<JsonObject>

    @GET("api/v1/catalog/product-applications/")
    suspend fun productApplications(): Response<JsonArray>

    @PATCH("api/v1/catalog/product-applications/{id}/")
    suspend fun updateProductApplication(@Path("id") id: String, @Body request: JsonObject): Response<JsonObject>

    @GET("api/v1/catalog/stock/groups/")
    suspend fun stockGroups(): Response<JsonArray>

    @GET("api/v1/catalog/stock/groups/{token}/qr/")
    suspend fun stockGroupQr(@Path("token") token: String): Response<ResponseBody>

    @POST("api/v1/catalog/stock/groups/")
    suspend fun createStockGroup(@Body request: JsonObject): Response<JsonObject>

    @GET("api/v1/catalog/stock/transfers/")
    suspend fun stockTransfers(): Response<JsonArray>

    @POST("api/v1/catalog/stock/transfers/")
    suspend fun createStockTransfer(@Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/catalog/stock/groups/transfer/")
    suspend fun createStockGroupTransfer(@Body request: JsonObject): Response<JsonObject>

    @GET("api/v1/catalog/stock/recipients/")
    suspend fun stockRecipients(): Response<JsonArray>

    @POST("api/v1/catalog/stock/transfers/{id}/{decision}/")
    suspend fun decideStockTransfer(@Path("id") id: String, @Path("decision") decision: String): Response<JsonObject>

    @POST("api/v1/catalog/stock/returns/")
    suspend fun createStockReturn(@Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/catalog/stock/groups/{token}/open/")
    suspend fun openStockGroup(@Path("token") token: String, @Body request: JsonObject): Response<JsonObject>

    @POST("api/v1/catalog/stock/groups/{token}/transfer/")
    suspend fun transferStockGroup(@Path("token") token: String, @Body request: JsonObject): Response<JsonObject>
}

