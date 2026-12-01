package com.tmdealer.android.data

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class LoginRequest(val login: String, val password: String, @SerializedName("device_name") val deviceName: String = "TMDealer Android")
data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val email: String,
    val phone: String?,
    val password: String,
    @SerializedName("confirm_password") val confirmPassword: String
)
data class VerifyEmailRequest(val email: String, val code: String)
data class LoginUser(val id: Long, @SerializedName("full_name") val fullName: String, val username: String, val email: String, val phone: String?, val role: String)
data class LoginResponse(val success: Boolean, val message: String?, @SerializedName("access_token") val accessToken: String?, val user: LoginUser?)
data class BasicResponse(val success: Boolean, val message: String?, val email: String?)
data class ProfileDto(
    val id: Long,
    @SerializedName("profile_type") val profileType: String,
    @SerializedName("company_name") val companyName: String,
    val status: String,
    @SerializedName("manufacturer_id") val manufacturerId: Long? = null,
    @SerializedName("brand_name") val brandName: String? = null
)
data class ProfilesResponse(val success: Boolean, val profiles: List<ProfileDto> = emptyList(), @SerializedName("active_profile_id") val activeProfileId: Long? = null)
data class MeResponse(val success: Boolean, val user: LoginUser?)
data class SelectProfileRequest(val action: String = "switch", @SerializedName("profile_id") val profileId: Long)
data class SelectProfileResponse(val success: Boolean, val message: String?, @SerializedName("active_profile") val activeProfile: ProfileDto?)
data class ScanRequest(val code: String)
data class ProductDto(
    @SerializedName("code_value") val codeValue: String,
    @SerializedName("code_type") val codeType: String?,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("product_name") val productName: String,
    val model: String?,
    val description: String?,
    @SerializedName("country_of_origin") val countryOfOrigin: String?,
    @SerializedName("manufacturer_name") val manufacturerName: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("sold_at") val soldAt: String?,
    @SerializedName("sold_by_name") val soldByName: String?,
    @SerializedName("is_sold") val isSold: Boolean,
    @SerializedName("is_purchased") val isPurchased: Boolean
)
data class ScanResponse(val success: Boolean, val found: Boolean, val message: String?, val product: ProductDto?)
data class PurchaseResponse(val success: Boolean, val message: String?, @SerializedName("purchase_id") val purchaseId: Long? = null)
data class SellRequest(
    val code: String,
    @SerializedName("buyer_name") val buyerName: String? = null,
    @SerializedName("buyer_phone") val buyerPhone: String? = null
)

interface ApiService {
    @GET("auth/me.php")
    suspend fun me(): Response<MeResponse>

    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<BasicResponse>

    @POST("auth/verify-email.php")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): Response<BasicResponse>

    @POST("auth/resend-verification.php")
    suspend fun resendVerification(@Body request: Map<String, String>): Response<BasicResponse>

    @POST("auth/logout.php")
    suspend fun logout(): Response<BasicResponse>

    @GET("profiles.php")
    suspend fun profiles(): Response<ProfilesResponse>

    @POST("profiles.php")
    suspend fun selectProfile(@Body request: SelectProfileRequest): Response<SelectProfileResponse>

    @POST("scan.php")
    suspend fun scan(@Body request: ScanRequest): Response<ScanResponse>

    @POST("purchase.php")
    suspend fun confirmPurchase(@Body request: ScanRequest): Response<PurchaseResponse>

    @POST("sell.php")
    suspend fun registerSale(@Body request: SellRequest): Response<BasicResponse>
}
