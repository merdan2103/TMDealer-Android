package com.tmdealer.android

import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.tmdealer.android.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

private val Navy = Color(0xFF102A56)
private val Blue = Color(0xFF155EEF)
private val Green = Color(0xFF20BF63)
private val Teal = Color(0xFF0D9B83)
private val Purple = Color(0xFF8755D9)
private val Orange = Color(0xFFE18A25)
private val Muted = Color(0xFF64748B)
private val Pale = Color(0xFFF4F7FC)

private val AppLanguage = staticCompositionLocalOf { "ru" }

private val translations = mapOf(
    "PRODUCT IDENTIFICATION PLATFORM" to listOf("PRODUCT IDENTIFICATION PLATFORM", "ПЛАТФОРМА ИДЕНТИФИКАЦИИ ПРОДУКЦИИ", "ÖNÜM ÖZLEŞDIRIŞ PLATFORMASY"),
    "Trust Every Product" to listOf("Trust Every Product", "Доверяйте каждому товару", "Her önüme ynanyň"),
    "Verify with TMDealer" to listOf("Verify with TMDealer", "Проверяйте с TMDealer", "TMDealer bilen barlaň"),
    "Identify products, verify authenticity and connect manufacturers with customers through one simple platform." to listOf(
        "Identify products, verify authenticity and connect manufacturers with customers through one simple platform.",
        "Идентифицируйте товары, проверяйте подлинность и связывайте производителей с покупателями на одной платформе.",
        "Önümleri anyklaň, hakykylygyny barlaň we öndürijileri müşderiler bilen bir platformada birleşdiriň."
    ),
    "Scan • Verify • Trust" to listOf("Scan • Verify • Trust", "Сканируй • Проверяй • Доверяй", "Skanirle • Barla • Ynan"),
    "QR Verification" to listOf("QR Verification", "Проверка QR-кода", "QR barlagy"),
    "Verify products instantly" to listOf("Verify products instantly", "Проверяйте товары мгновенно", "Önümleri dessine barlaň"),
    "Product Trust" to listOf("Product Trust", "Доверие к продукции", "Önüme ynam"),
    "Reliable product information" to listOf("Reliable product information", "Достоверная информация о товаре", "Önüm barada ygtybarly maglumat"),
    "For Retail Sellers" to listOf("For Retail Sellers", "Для розничных продавцов", "Bölek satujylar üçin"),
    "Register retail sales" to listOf("Register retail sales", "Регистрация розничных продаж", "Bölek satuwlary bellige almak"),
    "Easy to Use" to listOf("Easy to Use", "Простота использования", "Ulanmak aňsat"),
    "Everything in one app" to listOf("Everything in one app", "Всё в одном приложении", "Hemmesi bir programmada"),
    "Sign In" to listOf("Sign In", "Войти", "Giriş"),
    "Welcome back" to listOf("Welcome back", "С возвращением", "Täzeden hoş geldiňiz"),
    "Sign in to your TMDealer account" to listOf("Sign in to your TMDealer account", "Войдите в аккаунт TMDealer", "TMDealer hasabyňyza giriň"),
    "Email or username" to listOf("Email or username", "Email или имя пользователя", "Email ýa-da ulanyjy ady"),
    "Password" to listOf("Password", "Пароль", "Açar söz"),
    "Forgot password?" to listOf("Forgot password?", "Забыли пароль?", "Açar sözüňizi unutdyňyzmy?"),
    "Enter your account email. We will send a password reset link if the account is eligible." to listOf("Enter your account email. We will send a password reset link if the account is eligible.", "Введите email аккаунта. Если аккаунт существует, мы отправим ссылку для сброса пароля.", "Hasabyňyzyň email salgysyny giriziň. Hasap bar bolsa, açar sözi täzelemek üçin baglanyşyk ibereris."),
    "Send reset link" to listOf("Send reset link", "Отправить ссылку", "Täzeleme baglanyşygyny iber"),
    "Password reset email sent" to listOf("Password reset email sent", "Если аккаунт существует, письмо со ссылкой для сброса пароля отправлено.", "Hasap bar bolsa, açar sözi täzelemek üçin hat iberildi."),
    "Enter a valid email address." to listOf("Enter a valid email address.", "Введите корректный email.", "Dogry email salgysyny giriziň."),
    "Back to sign in" to listOf("Back to sign in", "Вернуться ко входу", "Girişe dolan"),
    "Don't have an account? Create one" to listOf("Don't have an account? Create one", "Нет аккаунта? Создайте его", "Hasabyňyz ýokmy? Dörediň"),
    "Create account" to listOf("Create account", "Создать аккаунт", "Hasap döretmek"),
    "Register your TMDealer account" to listOf("Register your TMDealer account", "Зарегистрируйте аккаунт TMDealer", "TMDealer hasabyňyzy bellige alyň"),
    "First name" to listOf("First name", "Имя", "Ady"),
    "Last name" to listOf("Last name", "Фамилия", "Familiýasy"),
    "Username" to listOf("Username", "Имя пользователя", "Ulanyjy ady"),
    "Email address" to listOf("Email address", "Email", "Email salgysy"),
    "Phone number" to listOf("Phone number", "Номер телефона", "Telefon belgisi"),
    "Password (minimum 12 characters)" to listOf("Password (minimum 12 characters)", "Пароль (не менее 12 символов)", "Açar söz (iň az 12 harp)"),
    "Confirm password" to listOf("Confirm password", "Повторите пароль", "Açar sözi tassyklaň"),
    "Verify your email" to listOf("Verify your email", "Подтвердите email", "Email-iňizi tassyklaň"),
    "Verification code" to listOf("Verification code", "Код подтверждения", "Tassyklaýyş kody"),
    "Verify Email" to listOf("Verify Email", "Подтвердить email", "Email-i tassyklaň"),
    "Resend verification code" to listOf("Resend verification code", "Отправить код повторно", "Kody täzeden iber"),
    "Welcome to TMDealer" to listOf("Welcome to TMDealer", "Добро пожаловать в TMDealer", "TMDealer-e hoş geldiňiz"),
    "Customer account" to listOf("Customer account", "Аккаунт пользователя", "Ulanyjy hasaby"),
    "User role" to listOf("User", "Пользователь", "Ulanyjy"),
    "Retail Seller role" to listOf("Retail Seller", "Розничный продавец", "Bölek satujy"),
    "Scan QR Code" to listOf("Scan QR Code", "Сканировать QR-код", "QR kody skanirle"),
    "Verify a product" to listOf("Verify a product", "Проверить товар", "Önümi barla"),
    "My purchases" to listOf("My purchases", "Мои покупки", "Meniň satyn alan zatlarym"),
    "View products you confirmed buying" to listOf("View products you confirmed buying", "Просмотр подтверждённых вами покупок", "Tassyklanan satyn alyşlaryňyzy görüň"),
    "Account settings" to listOf("Account settings", "Настройки аккаунта", "Hasap sazlamalary"),
    "Sign Out" to listOf("Sign Out", "Выйти", "Hasapdan çyk"),
    "Scan Product QR" to listOf("Scan Product QR", "Сканирование QR-кода товара", "Önümiň QR koduny skanirle"),
    "Point your camera at a TMDealer product QR code." to listOf("Point your camera at a TMDealer product QR code.", "Наведите камеру на QR-код товара TMDealer.", "Kamerany TMDealer önüm QR koduna gönükdiriň."),
    "Allow Camera" to listOf("Allow Camera", "Разрешить камеру", "Kamera rugsat ber"),
    "Scan Another Product" to listOf("Scan Another Product", "Сканировать другой товар", "Başga önümi skanirle"),
    "Product verified" to listOf("Product verified", "Товар найден в TMDealer", "Önüm TMDealer-de tapyldy"),
    "Product" to listOf("Product", "Товар", "Önüm"),
    "Model" to listOf("Model", "Модель", "Model"),
    "Manufacturer" to listOf("Manufacturer", "Производитель", "Öndüriji"),
    "Category" to listOf("Category", "Категория", "Kategoriýa"),
    "Country of origin" to listOf("Country of origin", "Страна происхождения", "Gelip çykan ýurdy"),
    "Description" to listOf("Description", "Описание", "Beýany"),
    "QR code" to listOf("QR code", "QR-код", "QR kod"),
    "SOLD" to listOf("SOLD", "ПРОДАНО", "SATYLDY"),
    "Your session is saved" to listOf("Your session is saved", "Сессия сохранена", "Sessiýa saklandy"),
    "Retry" to listOf("Retry", "Повторить", "Gaýtadan synanyş"),
    "Retail Seller workspace" to listOf("Retail Seller workspace", "Кабинет розничного продавца", "Bölek satuwçy paneli"),
    "Switch to buyer mode" to listOf("Switch to buyer mode", "Режим покупателя", "Alyjy tertibi"),
    "Register a sale" to listOf("Register a sale", "Зарегистрировать продажу", "Satuwy bellige al"),
    "Register Sale" to listOf("Register Sale", "Зарегистрировать продажу", "Satuwy bellige al"),
    "Buyer agrees to share contact details" to listOf("Buyer agrees to share contact details", "Покупатель согласен оставить контактные данные", "Alyjy habarlaşmak maglumatlaryny bermäge razy"),
    "Buyer name (optional)" to listOf("Buyer name (optional)", "Имя покупателя (необязательно)", "Alyjynyň ady (hökmany däl)"),
    "Buyer phone (optional)" to listOf("Buyer phone (optional)", "Телефон покупателя (необязательно)", "Alyjynyň telefony (hökmany däl)"),
    "I bought this product" to listOf("I bought this product", "Я купил этот товар", "Men bu önümi satyn aldym"),
    "Purchase confirmed" to listOf("Purchase confirmed", "Покупка подтверждена", "Satyn alyş tassyklandy"),
    "Group package found" to listOf("Group package found", "Групповая упаковка обнаружена", "Topar gaplamasy tapyldy"),
    "Group token" to listOf("Group token", "Токен группы", "Topar tokeni"),
    "Sell group" to listOf("Sell group", "Продать упаковку", "Topary sat"),
    "Confirm group purchase" to listOf("Confirm group purchase", "Подтвердить покупку упаковки", "Toparyň satyn alşyny tassykla"),
    "Number of packages" to listOf("Number of packages", "Количество упаковок", "Gaplamalaryň sany"),
    "Units per package" to listOf("Units per package", "Штук в одной упаковке", "Bir gaplamadaky birlikler"),
    "Registered group sale" to listOf("Group sale registered", "Продажа упаковки зарегистрирована", "Toparyň satuwy bellige alyndy"),
    "Group purchase confirmed" to listOf("Group purchase confirmed", "Покупка упаковки подтверждена", "Toparyň satyn alşy tassyklandy"),
    "Sale quantity" to listOf("Sale quantity", "Количество товара", "Haryt mukdary"),
    "Units in group" to listOf("Units in group", "Единиц в упаковке", "Topardaky birlikler"),
    "Press back again to exit" to listOf("Press back again to exit", "Нажмите «Назад» ещё раз, чтобы выйти", "Çykmak üçin yza düwmesine ýene bir gezek basyň")
)

private fun tr(language: String, key: String): String {
    val index = when (language) { "en" -> 0; "tk" -> 2; else -> 1 }
    return translations[key]?.get(index) ?: key
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

data class AccountUser(
    val id: String,
    val fullName: String,
    val username: String,
    val email: String,
    val role: String,
    val phone: String = "",
    val emailVerified: Boolean = false,
    val firstName: String = "",
    val lastName: String = "",
    val phoneVerified: Boolean = false
)

data class BusinessProfile(
    val id: Long,
    val profileType: String,
    val companyName: String,
    val status: String
)

private fun JsonObject.accountUser(): AccountUser {
    val firstName = str("first_name").orEmpty()
    val lastName = str("last_name").orEmpty()
    return AccountUser(
        id = str("id").orEmpty(),
        fullName = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" "),
        username = str("phone").orEmpty(),
        email = str("email").orEmpty(),
        role = str("role") ?: "buyer",
        phone = str("phone").orEmpty(),
        emailVerified = get("email_verified")?.asBoolean ?: false,
        firstName = firstName,
        lastName = lastName,
        phoneVerified = get("phone_verified")?.asBoolean ?: false
    )
}

private fun JsonObject.str(name: String): String? =
    get(name)?.takeUnless { it.isJsonNull }?.let { runCatching { it.asString }.getOrNull() }

// Business roles are enabled as independent mobile modules. The backend remains
// authoritative for role grants and every protected operation.
/**
 * QR labels encode a public verification URL, while the API expects only
 * product_codes.code_value (for example: TM-261201-8212CB1E6986502D).
 * Accept raw codes and URLs from our own verification domain only.
 */
private fun createProductImagePart(context: Context, uri: Uri): MultipartBody.Part {
    val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
    require(mimeType.startsWith("image/")) { "Выберите файл изображения товара." }
    val fileName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }?.takeIf { it.isNotBlank() } ?: "product-image.jpg"
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IllegalArgumentException("Не удалось прочитать выбранное изображение.")
    require(bytes.isNotEmpty()) { "Выбранный файл пуст." }
    return MultipartBody.Part.createFormData(
        "image",
        fileName,
        bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    )
}

private fun normalizeQrPayload(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty()) return value
    if (!value.startsWith("http://", ignoreCase = true) &&
        !value.startsWith("https://", ignoreCase = true)) return value

    val uri = android.net.Uri.parse(value)
    val host = uri.host?.lowercase()
    require(host == "tmdealer.fsp.pe") { "QR-код содержит неизвестную ссылку" }
    val segments = uri.pathSegments
    require(segments.size == 2 && segments[0].equals("verify", ignoreCase = true)) {
        "Некорректная ссылка QR-кода TMDealer"
    }
    return segments[1].trim()
}

private data class ParsedQr(val token: String, val payload: String = "")

private fun parseBusinessQr(raw: String): ParsedQr {
    val value = raw.trim()
    val parts = value.split('|')
    if (parts.size >= 3 && parts.first() == "TMG1" && parts.all { it.isNotBlank() }) {
        return ParsedQr(parts[1], value)
    }
    if (parts.size == 2 && parts.first() == "TMP1" && parts[1].isNotBlank()) {
        return ParsedQr(value, value)
    }
    return ParsedQr(normalizeQrPayload(value))
}

private fun isMobileAccountRole(role: String): Boolean =
    role.trim().lowercase() in setOf("buyer", "retail_seller", "dealer", "manufacturer")

private fun <T> Response<T>.failureMessage(fallback: String): String {
    val text = try { errorBody()?.string() } catch (_: Exception) { null }
    val message = runCatching {
        text?.let {
            val json = com.google.gson.JsonParser.parseString(it)
            if (!json.isJsonObject) return@let json.toString()
            val obj = json.asJsonObject
            obj.get("detail")?.takeUnless { value -> value.isJsonNull }?.asString
                ?: obj.get("message")?.takeUnless { value -> value.isJsonNull }?.asString
                ?: obj.entrySet().firstOrNull()?.value?.let { value ->
                    if (value.isJsonArray) value.asJsonArray.firstOrNull()?.asString
                    else if (value.isJsonPrimitive) value.asString else null
                }
        }
    }.getOrNull()
    return message?.takeIf { it.isNotBlank() } ?: "$fallback (HTTP ${code()})"
}

class MainActivity : ComponentActivity() {
    private var verificationToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.WHITE
        window.navigationBarColor = AndroidColor.WHITE
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true
        val tokenStore = SecureTokenStore(this)
        ApiClient.initialize(tokenStore)
        verificationToken = intent?.data?.getQueryParameter("verify_email_token")
        setContent {
            TMDealerApp(
                tokenStore = tokenStore,
                verificationToken = verificationToken,
                onVerificationConsumed = { verificationToken = null }
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        verificationToken = intent.data?.getQueryParameter("verify_email_token")
    }
}

@Composable
private fun TMDealerApp(
    tokenStore: SecureTokenStore,
    verificationToken: String?,
    onVerificationConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val api = remember { ApiClient.service }
    var page by remember { mutableStateOf(if (ApiClient.accessToken == null) "home" else "checking") }
    val backStack = remember { mutableStateListOf<String>() }
    var language by remember {
        mutableStateOf(context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .getString("language", "ru") ?: "ru")
    }
    var user by remember { mutableStateOf<AccountUser?>(null) }
    var profiles by remember { mutableStateOf<List<BusinessProfile>>(emptyList()) }
    var activeProfile by remember { mutableStateOf<BusinessProfile?>(null) }
    var pendingPhone by remember { mutableStateOf("") }
    var globalError by remember { mutableStateOf<String?>(null) }
    var product by remember { mutableStateOf<JsonObject?>(null) }
    var scanCode by remember { mutableStateOf("") }
    var groupQrPayload by remember { mutableStateOf("") }
    var groupInfo by remember { mutableStateOf<JsonObject?>(null) }
    var buyerConsent by remember { mutableStateOf(false) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var exitPending by remember { mutableStateOf(false) }

    fun navigate(target: String) {
        exitPending = false
        backStack.add(page)
        page = target
        globalError = null
    }
    fun goBack() {
        exitPending = false
        if (backStack.isNotEmpty()) {
            page = backStack.removeAt(backStack.lastIndex)
            globalError = null
        } else if (user != null && page in listOf("dashboard", "business", "seller")) {
            // The authenticated dashboard is not the app root. Back/edge-swipe
            // must return to the landing page instead of finishing the Activity.
            page = "home"
            globalError = null
        } else if (user == null && page != "home") {
            page = "home"
            globalError = null
        }
        // Only the landing page is the true app root; system Back may exit there.
    }
    fun setLanguage(value: String) {
        language = value
        context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .edit().putString("language", value).apply()
    }
    suspend fun loadProfiles() {
        if (user?.role.equals("retail_seller", ignoreCase = true)) {
            val response = api.retailSellerProfile()
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить профиль розничного продавца"))
            }
            val sellerProfile = BusinessProfile(
                id = 0L,
                profileType = "retail_seller",
                companyName = body.str("company_name").orEmpty(),
                status = "approved"
            )
            profiles = listOf(sellerProfile)
            activeProfile = sellerProfile
        } else {
            profiles = emptyList()
            activeProfile = null
        }
    }
    fun clearSession() {
        ApiClient.clearTokens()
        context.getSharedPreferences("tmdealer_preferences", Context.MODE_PRIVATE).edit()
            .remove("last_dashboard_user_id")
            .remove("last_dashboard_role")
            .apply()
        user = null
        profiles = emptyList()
        activeProfile = null
        product = null
        page = "home"
        backStack.clear()
    }
    fun rememberDashboardRole(account: AccountUser) {
        context.getSharedPreferences("tmdealer_preferences", Context.MODE_PRIVATE).edit()
            .putString("last_dashboard_user_id", account.id)
            .putString("last_dashboard_role", account.role.lowercase())
            .apply()
    }
    fun restoreDashboardRole(account: AccountUser): AccountUser {
        val preferences = context.getSharedPreferences("tmdealer_preferences", Context.MODE_PRIVATE)
        val savedRole = preferences.getString("last_dashboard_role", null)
        val savedUserId = preferences.getString("last_dashboard_user_id", null)
        return if (savedUserId == account.id && savedRole in setOf("buyer", "retail_seller", "dealer", "manufacturer")) {
            account.copy(role = savedRole!!)
        } else account
    }
    BackHandler(enabled = true) {
        if (page == "home" && backStack.isEmpty()) {
            if (exitPending) {
                context.findActivity()?.finish()
            } else {
                exitPending = true
                Toast.makeText(context, tr(language, "Press back again to exit"), Toast.LENGTH_SHORT).show()
                scope.launch {
                    delay(2000)
                    exitPending = false
                }
            }
        } else {
            goBack()
        }
    }

    LaunchedEffect(Unit) {
        if (!ApiClient.accessToken.isNullOrBlank()) {
            try {
                val response = api.me()
                val body = response.body()
                if (!response.isSuccessful || body == null) {
                    if (response.code() == 401 || response.code() == 403) {
                        clearSession()
                        return@LaunchedEffect
                    }
                    throw IllegalStateException(response.failureMessage("Не удалось восстановить сессию"))
                }
                val restored = restoreDashboardRole(body.accountUser())
                if (!isMobileAccountRole(restored.role)) {
                    clearSession()
                    page = "role_denied"
                    return@LaunchedEffect
                }
                user = restored
                rememberDashboardRole(restored)
                loadProfiles()
                page = when (restored.role.lowercase()) {
                    "retail_seller" -> "seller"
                    "dealer", "manufacturer" -> "business"
                    else -> "dashboard"
                }
            } catch (e: Exception) {
                globalError = e.message ?: "Нет соединения с сервером"
                page = "session_error"
            }
        }
    }

    LaunchedEffect(verificationToken) {
        val token = verificationToken?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        try {
            val response = api.verifyEmail(token)
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                throw IllegalStateException(response.failureMessage("Не удалось подтвердить Email"))
            }
            globalError = body.str("detail") ?: "Email успешно подтверждён."
            page = "login"
            backStack.clear()
        } catch (e: Exception) {
            globalError = e.message ?: "Ошибка подтверждения Email"
            page = "login"
        } finally {
            onVerificationConsumed()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue, secondary = Teal, background = Pale, surface = Color.White,
            onPrimary = Color.White, onBackground = Navy, onSurface = Navy
        ),
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp)
        )
    ) {
        CompositionLocalProvider(AppLanguage provides language) {
            Surface(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                color = Pale
            ) {
                when (page) {
                    "home" -> LandingPage(
                        language = language,
                        authenticated = user != null,
                        onLanguageChange = ::setLanguage,
                        onSignIn = { navigate("login") },
                        onProfile = {
                            navigate(when (user?.role?.lowercase()) {
                                "retail_seller" -> "seller"
                                "dealer", "manufacturer" -> "business"
                                else -> "dashboard"
                            })
                        },
                        onPublicVerify = { navigate("public_scan") }
                    )
                    "public_scan" -> PublicScanPage(
                        language = language,
                        api = ApiClient.publicService,
                        onBack = ::goBack
                    )
                    "login" -> LoginPage(
                        language = language,
                        onBack = ::goBack,
                        onRegister = { navigate("register") },
                        onForgotPassword = { navigate("forgot_password") },
                        onSubmit = { phone, password, setError, setBusy ->
                            if (phone.isBlank() || password.isBlank()) {
                                setError("Введите номер телефона и пароль.")
                            } else {
                                setBusy(true)
                                scope.launch {
                                    try {
                                        val response = api.login(LoginRequest(phone.trim(), password))
                                        val tokens = response.body()
                                        if (!response.isSuccessful || tokens?.access.isNullOrBlank() || tokens?.refresh.isNullOrBlank()) {
                                            throw IllegalStateException(response.failureMessage("Ошибка авторизации"))
                                        }

                                        ApiClient.saveTokens(tokens.access!!, tokens.refresh!!)
                                        val meResponse = api.me()
                                        val accountJson = meResponse.body()
                                        if (!meResponse.isSuccessful || accountJson == null) {
                                            ApiClient.clearTokens()
                                            throw IllegalStateException(meResponse.failureMessage("Не удалось загрузить аккаунт"))
                                        }

                                        val account = accountJson.accountUser()
                                        if (!isMobileAccountRole(account.role)) {
                                            clearSession()
                                            page = "role_denied"
                                            return@launch
                                        }

                                        user = account
                                        rememberDashboardRole(account)
                                        loadProfiles()
                                        backStack.clear()
                                        page = when (account.role.lowercase()) {
                                            "retail_seller" -> "seller"
                                            "dealer", "manufacturer" -> "business"
                                            else -> "dashboard"
                                        }
                                    } catch (e: Exception) {
                                        setError(e.message ?: "Не удалось выполнить вход")
                                    } finally {
                                        setBusy(false)
                                    }
                                }
                            }
                        }
                    )
                    "register" -> RegisterPage(
                        language = language,
                        onBack = ::goBack,
                        onSubmit = { firstName, lastName, email, phone, password, confirm, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    if (firstName.isBlank()) throw IllegalArgumentException("Введите имя.")
                                    if (lastName.isBlank()) throw IllegalArgumentException("Введите фамилию.")
                                    if (phone.isBlank()) throw IllegalArgumentException("Введите номер телефона.")
                                    if (email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                        throw IllegalArgumentException("Введите корректный Email.")
                                    }
                                    if (password.length < 12) throw IllegalArgumentException("Пароль должен содержать не менее 12 символов.")
                                    if (password != confirm) throw IllegalArgumentException("Пароли не совпадают.")

                                    val request = BuyerRegistrationRequest(
                                        phone = phone.trim(),
                                        password = password,
                                        first_name = firstName.trim(),
                                        last_name = lastName.trim(),
                                        email = email.trim().takeIf { it.isNotBlank() }
                                    )
                                    val response = api.register(request)
                                    if (!response.isSuccessful) {
                                        throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать аккаунт"))
                                    }
                                    pendingPhone = phone.trim()
                                    navigate("verify_phone")
                                } catch (e: Exception) {
                                    setError(e.message ?: "Ошибка регистрации")
                                } finally {
                                    setBusy(false)
                                }
                            }
                        }
                    )
                    "verify_phone" -> PhoneOtpPage(
                        language = language,
                        phone = pendingPhone,
                        onBack = ::goBack,
                        onResend = { setError ->
                            scope.launch {
                                try {
                                    val result = api.requestPhoneOtp(PhoneOtpRequest(pendingPhone, "registration"))
                                    if (!result.isSuccessful) throw IllegalStateException(result.failureMessage("Не удалось отправить SMS-код"))
                                } catch (e: Exception) { setError(e.message ?: "Не удалось отправить SMS-код") }
                            }
                        },
                        onVerify = { code, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.verifyPhoneOtp(VerifyPhoneOtpRequest(pendingPhone, "registration", code))
                                    val tokens = response.body()
                                    if (!response.isSuccessful || tokens?.access.isNullOrBlank() || tokens?.refresh.isNullOrBlank()) {
                                        throw IllegalStateException(response.failureMessage("Не удалось подтвердить номер телефона"))
                                    }
                                    ApiClient.saveTokens(tokens.access!!, tokens.refresh!!)
                                    val meResponse = api.me()
                                    val accountJson = meResponse.body()
                                    if (!meResponse.isSuccessful || accountJson == null) {
                                        ApiClient.clearTokens()
                                        throw IllegalStateException(meResponse.failureMessage("Не удалось загрузить аккаунт"))
                                    }
                                    val account = accountJson.accountUser()
                                    if (!isMobileAccountRole(account.role)) {
                                        clearSession(); page = "role_denied"; return@launch
                                    }
                                    user = account
                                    rememberDashboardRole(account)
                                    loadProfiles()
                                    pendingPhone = ""
                                    backStack.clear()
                                    page = when (account.role.lowercase()) {
                                        "retail_seller" -> "seller"
                                        "dealer", "manufacturer" -> "business"
                                        else -> "dashboard"
                                    }
                                } catch (e: Exception) { setError(e.message ?: "Ошибка подтверждения номера") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "forgot_password" -> PasswordResetPage(
                        language = language,
                        onBack = ::goBack,
                        onRequestCode = { phone, setBusy, setError, setNotice ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.requestPasswordReset(PasswordResetRequest(phone.trim()))
                                    if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось запросить SMS-код"))
                                    setNotice(response.body()?.str("detail") ?: "Если номер зарегистрирован, SMS-код будет отправлен.")
                                } catch (e: Exception) { setError(e.message ?: "Ошибка запроса кода") }
                                finally { setBusy(false) }
                            }
                        },
                        onConfirm = { phone, code, newPassword, confirmPassword, setBusy, setError, setNotice ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.confirmPasswordReset(PasswordResetConfirmRequest(phone.trim(), code, newPassword, confirmPassword))
                                    if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось изменить пароль"))
                                    setNotice(response.body()?.str("detail") ?: "Пароль изменён. Теперь войдите в аккаунт.")
                                } catch (e: Exception) { setError(e.message ?: "Ошибка восстановления пароля") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "checking" -> Column(
                        Modifier.fillMaxSize().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Blue)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "Восстанавливаем сессию TMDealer...",
                            color = Navy,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    "session_error" -> SessionErrorPage(globalError ?: "Не удалось связаться с сервером", onRetry = { page = "checking" }, onBack = ::clearSession)
                    "role_denied" -> RoleDeniedPage(onBack = ::clearSession)
                    "dashboard" -> UserDashboard(
                        user = user,
                        profiles = profiles,
                        language = language,
                        onLanguage = ::setLanguage,
                        onScan = { scanCode = ""; product = null; groupQrPayload = ""; groupInfo = null; navigate("scan") },
                        onPurchases = { navigate("purchases") },
                        onBusinessApplication = { navigate("business_application") },
                        onSettings = { navigate("account") },
                        onLogout = {
                            scope.launch {
                                val refresh = ApiClient.refreshToken
                                if (!refresh.isNullOrBlank()) {
                                    runCatching { api.logout(LogoutRequest(refresh)) }
                                }
                                clearSession()
                            }
                        }
                    )
                    "business" -> BusinessDashboard(
                        user = user,
                        api = api,
                        language = language,
                        onLanguage = ::setLanguage,
                        onSettings = { navigate("account") },
                        onLogout = {
                            scope.launch {
                                val refresh = ApiClient.refreshToken
                                if (!refresh.isNullOrBlank()) runCatching { api.logout(LogoutRequest(refresh)) }
                                clearSession()
                            }
                        }
                    )
                    "seller_stock" -> SellerStockPage(
                        api = api,
                        userId = user?.id.orEmpty(),
                        language = language,
                        onBack = ::goBack
                    )
                    "seller" -> RetailSellerDashboard(
                        profile = activeProfile,
                        api = api,
                        language = language,
                        onLanguage = ::setLanguage,
                        onScan = { scanCode = ""; product = null; groupQrPayload = ""; groupInfo = null; navigate("seller_scan") },
                        onSales = { navigate("sales") },
                        onStock = { navigate("seller_stock") },
                        onSettings = { navigate("account") },
                        onLogout = {
                            scope.launch {
                                val refresh = ApiClient.refreshToken
                                if (!refresh.isNullOrBlank()) {
                                    runCatching { api.logout(LogoutRequest(refresh)) }
                                }
                                clearSession()
                            }
                        }
                    )
                    "scan", "seller_scan" -> ScanPage(
                        language = language,
                        api = api,
                        startCode = scanCode,
                        sellerMode = page == "seller_scan",
                        onBack = ::goBack,
                        onFound = { found, token ->
                            product = found
                            scanCode = token
                            groupQrPayload = ""
                            groupInfo = null
                            globalError = null
                            page = "product"
                        },
                        onGroupFound = { token, payload, info ->
                            product = null
                            scanCode = token
                            groupQrPayload = payload
                            groupInfo = info
                            globalError = null
                            page = "group"
                        },
                        onError = { globalError = it }
                    )
                    "group" -> StockGroupPage(
                        language = language,
                        token = scanCode,
                        payload = groupQrPayload,
                        info = groupInfo,
                        sellerMode = activeProfile?.profileType == "retail_seller",
                        loading = busy,
                        message = globalError,
                        onBack = ::goBack,
                        onSell = { saleType, buyerNameValue, buyerPhoneValue, consent ->
                            scope.launch {
                                busy = true
                                try {
                                    val request = JsonObject().apply {
                                        addProperty("sale_type", saleType)
                                        addProperty("buyer_name", if (saleType == "personal_data") buyerNameValue.trim() else "")
                                        addProperty("buyer_phone", if (saleType == "personal_data") buyerPhoneValue.trim() else "")
                                        addProperty("consent_given", saleType == "personal_data" && consent)
                                        addProperty("qr_payload", groupQrPayload)
                                    }
                                    val response = api.registerGroupSale(scanCode, request)
                                    val body = response.body()
                                    if (!response.isSuccessful || body == null) throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать продажу упаковки"))
                                    globalError = tr(language, "Registered group sale")
                                    groupInfo = JsonObject().apply {
                                        addProperty("status", body.str("status") ?: "completed")
                                        addProperty("items_count", body.get("items_count")?.toString()?.trim('"') ?: "")
                                    }
                                } catch (e: Exception) {
                                    globalError = e.message ?: "Ошибка продажи упаковки"
                                } finally { busy = false }
                            }
                        },
                        onConfirmPurchase = {
                            scope.launch {
                                busy = true
                                try {
                                    val response = api.confirmGroupPurchase(scanCode, JsonObject().apply { addProperty("qr_payload", groupQrPayload) })
                                    val body = response.body()
                                    if (!response.isSuccessful || body == null) throw IllegalStateException(response.failureMessage("Не удалось подтвердить покупку упаковки"))
                                    globalError = tr(language, "Group purchase confirmed")
                                    groupInfo = JsonObject().apply { addProperty("status", "completed") }
                                } catch (e: Exception) {
                                    globalError = e.message ?: "Ошибка подтверждения покупки упаковки"
                                } finally { busy = false }
                            }
                        }
                    )
                    "product" -> ProductPage(
                        language = language,
                        product = product,
                        qrToken = scanCode,
                        loading = busy,
                        message = globalError,
                        sellerMode = activeProfile?.profileType == "retail_seller",
                        onBack = ::goBack,
                        onSell = { count, saleType, buyerNameValue, buyerPhoneValue, consent ->
                            scope.launch {
                                busy = true
                                try {
                                    val request = SaleCreateRequest(
                                        token = scanCode,
                                        quantity = count,
                                        sale_type = saleType,
                                        consent_given = consent,
                                        buyer_name = if (saleType == "personal_data") buyerNameValue.trim() else null,
                                        buyer_phone = if (saleType == "personal_data") buyerPhoneValue.trim() else null
                                    )
                                    val response = api.registerSale(request)
                                    val body = response.body()
                                    if (!response.isSuccessful || body == null) {
                                        throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать продажу"))
                                    }
                                    globalError = if (body.str("status") == "pending") {
                                        "Продажа зарегистрирована. Ожидается подтверждение покупки покупателем."
                                    } else {
                                        "Продажа успешно зарегистрирована."
                                    }
                                    val refreshed = api.scan(scanCode)
                                    if (refreshed.isSuccessful) product = refreshed.body() ?: product
                                } catch (e: Exception) {
                                    globalError = e.message ?: "Ошибка регистрации продажи"
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        onPurchase = {
                            scope.launch {
                                busy = true
                                try {
                                    val response = api.confirmPurchase(scanCode)
                                    val body = response.body()
                                    if (!response.isSuccessful || body == null) {
                                        throw IllegalStateException(response.failureMessage("Не удалось подтвердить покупку"))
                                    }
                                    globalError = body.str("detail") ?: tr(language, "Purchase confirmed")
                                    val refreshed = api.scan(scanCode)
                                    if (refreshed.isSuccessful) product = refreshed.body() ?: product
                                } catch (e: Exception) {
                                    globalError = e.message ?: "Ошибка подтверждения покупки"
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    )
                    "purchases" -> PurchasesHistoryPage(language, api, ::goBack)
                    "sales" -> SalesHistoryPage(language, api, ::goBack)
                    "business_application" -> BusinessApplicationPage(
                        language = language,
                        user = user,
                        api = api,
                        onBack = ::goBack
                    )
                    "account" -> AccountSettingsPage(language, api, user, ::goBack)
                    else -> SessionErrorPage("Экран пока не реализован", onRetry = { page = "dashboard" }, onBack = ::goBack)
                }
            }
        }
    }
}

@Composable
private fun PublicScanPage(
    language: String,
    api: ApiService,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var authentic by remember { mutableStateOf<Boolean?>(null) }
    var productName by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submitCode(raw: String) {
        if (busy) return
        val normalized = runCatching { normalizeQrPayload(raw) }.getOrElse {
            error = it.message ?: "Некорректный QR-код"
            authentic = null
            return
        }
        if (normalized.isBlank()) return
        code = raw
        busy = true
        error = null
        authentic = null
        productName = null
        scope.launch {
            try {
                val response = api.scan(normalized)
                val body = response.body()
                if (response.code() == 404) {
                    authentic = false
                } else if (!response.isSuccessful || body == null) {
                    throw IllegalStateException(response.failureMessage("Не удалось проверить QR-код"))
                } else {
                    authentic = body.get("authentic")?.asBoolean == true
                    productName = body.str("product_name")
                }
            } catch (e: Exception) {
                error = e.message ?: "Ошибка проверки QR-кода"
            } finally {
                busy = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Публичная проверка QR", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "Наведите камеру на QR-код товара. В гостевом режиме отображаются только название товара и результат проверки подлинности.",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
        QrCameraScanner(Modifier.fillMaxWidth(), onCodeDetected = { value ->
            if (!busy) submitCode(value)
        })
        OutlinedTextField(
            value = code,
            onValueChange = { code = it; authentic = null; productName = null; error = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("QR-код или ссылка") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitCode(code) })
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        when (authentic) {
            true -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, null, tint = Teal, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("QR-код найден в TMDealer", color = Teal, fontWeight = FontWeight.Bold)
                    }
                    Text(productName.orEmpty(), color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Подлинность QR подтверждена системой TMDealer.", color = Muted, fontSize = 13.sp)
                }
            }
            false -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("QR-код не найден", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Text("Система TMDealer не подтвердила этот код.", color = Muted, fontSize = 13.sp)
                }
            }
            null -> Unit
        }
    }
}

@Composable
private fun LandingPage(
    language: String,
    authenticated: Boolean,
    onLanguageChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onProfile: () -> Unit,
    onPublicVerify: () -> Unit
) {
    val pageBackground = Brush.verticalGradient(listOf(Color(0xFFE7F0FF), Color(0xFFF8FAFF), Color(0xFFE9FBF5)))
    Column(Modifier.fillMaxSize().background(pageBackground).verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.96f)).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BrandLogo()
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguagePicker(language, onLanguageChange)
                Spacer(Modifier.width(8.dp))
                if (authenticated) {
                    IconButton(onClick = onProfile, modifier = Modifier.size(46.dp).background(Color(0xFFE8F1FF), RoundedCornerShape(16.dp))) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Blue, modifier = Modifier.size(27.dp))
                    }
                } else {
                    Button(onClick = onSignIn, shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)) {
                        Text(tr(language, "Sign In"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = Color(0xFFE5EEFF), shape = RoundedCornerShape(50)) {
                Text(tr(language, "PRODUCT IDENTIFICATION PLATFORM"), color = Color(0xFF155EEF), fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
            }
            Text(tr(language, "Trust Every Product"), color = Navy, fontSize = 30.sp, lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(tr(language, "Verify with TMDealer"), color = Blue, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(tr(language, "Identify products, verify authenticity and connect manufacturers with customers through one simple platform."),
                color = Color(0xFF64748B), fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            Surface(color = Color.White, shape = RoundedCornerShape(24.dp), shadowElevation = 5.dp, modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.product_verification_hero),
                    contentDescription = "TMDealer product verification",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, null, tint = Teal, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(7.dp))
                Text(tr(language, "Scan • Verify • Trust").uppercase(), color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
            }
            OutlinedButton(
                onClick = onPublicVerify,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, null)
                Spacer(Modifier.width(8.dp))
                Text("Проверить QR-код без входа")
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.QrCodeScanner, tr(language, "QR Verification"), tr(language, "Verify products instantly"), Blue, Modifier.weight(1f))
                LandingFeatureCard(Icons.Default.Verified, tr(language, "Product Trust"), tr(language, "Reliable product information"), Teal, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.Factory, tr(language, "For Retail Sellers"), tr(language, "Register retail sales"), Purple, Modifier.weight(1f))
                LandingFeatureCard(Icons.Default.Person, tr(language, "Easy to Use"), tr(language, "Everything in one app"), Orange, Modifier.weight(1f))
            }
        }
        Text("© TMDealer • Product Identification Platform", color = Color(0xFF718096), fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun LandingFeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = 0.97f), shape = RoundedCornerShape(20.dp), shadowElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(38.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(23.dp))
            }
            Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(description, color = Color(0xFF64748B), fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun LanguagePicker(current: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Text(when (current) { "ru" -> "RU"; "tk" -> "TK"; else -> "EN" }, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("English") }, onClick = { expanded = false; onSelected("en") })
            DropdownMenuItem(text = { Text("Русский") }, onClick = { expanded = false; onSelected("ru") })
            DropdownMenuItem(text = { Text("Türkmençe") }, onClick = { expanded = false; onSelected("tk") })
        }
    }
}

@Composable
private fun PasswordInputField(value: String, onValueChange: (String) -> Unit, label: String) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
        label = { Text(label) }, singleLine = true,
        visualTransformation = if (visible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password", tint = Muted)
            }
        },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun LoginPage(
    language: String,
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: (String, String, (String) -> Unit, (Boolean) -> Unit) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AuthFrame(
        title = tr(language, "Welcome back"),
        subtitle = tr(language, "Sign in to your TMDealer account"),
        onBack = onBack
    ) {
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; error = null },
            label = { Text(tr(language, "Phone number")) },
            placeholder = { Text("+993…") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp)
        )
        PasswordInputField(password, { password = it; error = null }, tr(language, "Password"))
        TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) {
            Text("Забыли пароль?")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        Button(
            onClick = {
                if (phone.isBlank() || password.isBlank()) error = "Введите номер телефона и пароль."
                else onSubmit(phone, password, { error = it }, { busy = it })
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(tr(language, "Sign In"), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
            Text(tr(language, "Don't have an account? Create one"))
        }
    }
}

@Composable
private fun RegisterPage(
    language: String,
    onBack: () -> Unit,
    onSubmit: (String, String, String, String, String, String, (Boolean) -> Unit, (String) -> Unit) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AuthFrame(tr(language, "Create account"), tr(language, "Register your TMDealer account"), onBack) {
        OutlinedTextField(firstName, { firstName = it; error = null }, label = { Text(tr(language, "First name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(lastName, { lastName = it; error = null }, label = { Text(tr(language, "Last name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            phone, { phone = it; error = null },
            label = { Text(tr(language, "Phone number")) },
            placeholder = { Text("+993…") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        OutlinedTextField(
            email, { email = it; error = null },
            label = { Text("Email (необязательно)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        PasswordInputField(password, { password = it }, tr(language, "Password (minimum 12 characters)"))
        PasswordInputField(confirm, { confirm = it }, tr(language, "Confirm password"))
        Text("Для активации аккаунта потребуется подтвердить номер SMS-кодом.", color = Muted, fontSize = 12.sp)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onSubmit(firstName, lastName, email, phone, password, confirm, { busy = it }, { error = it }) },
            enabled = !busy && firstName.isNotBlank() && lastName.isNotBlank() && phone.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(tr(language, "Create account"))
        }
    }
}

@Composable
private fun PhoneOtpPage(
    language: String,
    phone: String,
    onBack: () -> Unit,
    onResend: ((String) -> Unit) -> Unit,
    onVerify: (String, (Boolean) -> Unit, (String) -> Unit) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AuthFrame("Подтверждение телефона", "Мы отправили SMS с кодом на $phone. Введите 6 цифр, чтобы активировать аккаунт.", onBack) {
        Icon(Icons.Default.Verified, contentDescription = null, tint = Teal, modifier = Modifier.size(42.dp))
        OutlinedTextField(
            value = code, onValueChange = { code = it.filter(Char::isDigit).take(6); error = null },
            modifier = Modifier.fillMaxWidth(), label = { Text("SMS-код") },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        Button(
            onClick = { onVerify(code, { busy = it }, { error = it }) },
            enabled = !busy && code.length == 6,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Подтвердить номер")
        }
        TextButton(onClick = { onResend { error = it } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Отправить код повторно")
        }
    }
}

@Composable
private fun PasswordResetPage(
    language: String,
    onBack: () -> Unit,
    onRequestCode: (String, (Boolean) -> Unit, (String) -> Unit, (String) -> Unit) -> Unit,
    onConfirm: (String, String, String, String, (Boolean) -> Unit, (String) -> Unit, (String) -> Unit) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var requested by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    AuthFrame("Восстановление пароля", "Введите номер телефона, связанный с аккаунтом TMDealer.", onBack) {
        OutlinedTextField(phone, { phone = it; error = null }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Номер телефона") }, placeholder = { Text("+993…") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        Button(
            onClick = {
                onRequestCode(phone, { busy = it }, { error = it }, { notice = it; requested = true })
            },
            enabled = !busy && phone.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Получить SMS-код") }
        if (requested) {
            OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6); error = null },
                modifier = Modifier.fillMaxWidth(), label = { Text("SMS-код") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            PasswordInputField(newPassword, { newPassword = it; error = null }, "Новый пароль")
            PasswordInputField(confirmPassword, { confirmPassword = it; error = null }, "Повторите новый пароль")
            Button(
                onClick = {
                    if (newPassword.length < 12) error = "Пароль должен содержать не менее 12 символов."
                    else if (newPassword != confirmPassword) error = "Пароли не совпадают."
                    else onConfirm(phone, code, newPassword, confirmPassword, { busy = it }, { error = it }, { notice = it })
                },
                enabled = !busy && code.length == 6 && newPassword.isNotBlank() && confirmPassword.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Сохранить новый пароль") }
        }
        notice?.let { Text(it, color = Teal, fontSize = 13.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
    }
}

@Composable
private fun AuthFrame(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE7F0FF), Color(0xFFF8FAFF), Color(0xFFE9FBF5))))
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.tmdealer_logo),
                contentDescription = "TMDealer",
                modifier = Modifier.width(66.dp).height(72.dp)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Navy, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.height(2.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
        Text("TMDealer — доверие в каждой покупке", color = Blue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun UserDashboard(
    language: String,
    user: AccountUser?,
    profiles: List<BusinessProfile>,
    onLanguage: (String) -> Unit,
    onScan: () -> Unit,
    onPurchases: () -> Unit,
    onBusinessApplication: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Главная") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; onScan() },
                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    label = { Text("QR-проверка") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; onPurchases() },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Покупки") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3; onBusinessApplication() },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                    label = { Text("Заявка") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4; onSettings() },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Профиль") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandLogo()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguagePicker(language, onLanguage)
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, "Sign out", tint = Navy)
                    }
                }
            }
            Text("Добро пожаловать, ${user?.fullName?.ifBlank { user.phone } ?: "TMDealer"}",
                color = Navy, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(user?.phone.orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                        Text(tr(language, "User role"), color = Muted, fontSize = 12.sp)
                    }
                }
            }
            Text("Ваши возможности", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            DashboardAction(Icons.Default.QrCodeScanner, "Проверить товар",
                "Отсканируйте QR-код и получите доступную информацию о товаре", onScan)
            DashboardAction(Icons.Default.History, "Мои покупки",
                "Товары, покупку которых вы подтвердили в своём аккаунте", onPurchases)
            Text("Подтверждение покупки доступно только для зарегистрированной на ваш аккаунт продажи, ожидающей подтверждения.",
                color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

private data class BusinessApplicationForm(
    val businessType: String = "manufacturer",
    val companyName: String = "",
    val country: String = "",
    val city: String = "",
    val contactPerson: String = "",
    val contactPosition: String = "",
    val workEmail: String = "",
    val phone: String = "",
    val website: String = "",
    val applicantComment: String = ""
) {
    fun toJson(): JsonObject = JsonObject().apply {
        addProperty("business_type", businessType)
        addProperty("company_name", companyName.trim())
        addProperty("country", country.trim())
        addProperty("city", city.trim())
        addProperty("contact_person", contactPerson.trim())
        addProperty("contact_position", contactPosition.trim())
        addProperty("work_email", workEmail.trim())
        addProperty("phone", phone.trim())
        addProperty("website", website.trim())
        addProperty("applicant_comment", applicantComment.trim())
    }
}

private fun applicationItems(element: com.google.gson.JsonElement?): List<JsonObject> {
    if (element == null || element.isJsonNull) return emptyList()
    return runCatching {
        when {
            element.isJsonArray -> element.asJsonArray.mapNotNull { it.takeIf { v -> v.isJsonObject }?.asJsonObject }
            element.isJsonObject -> {
                val results = element.asJsonObject.get("results")
                if (results != null && results.isJsonArray) results.asJsonArray.mapNotNull { it.takeIf { v -> v.isJsonObject }?.asJsonObject }
                else emptyList()
            }
            else -> emptyList()
        }
    }.getOrDefault(emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusinessApplicationPage(
    language: String,
    user: AccountUser?,
    api: ApiService,
    onBack: () -> Unit
) {
    val isEmailVerified = user?.phoneVerified == true
    var application by remember { mutableStateOf<JsonObject?>(null) }
    var form by remember { mutableStateOf(BusinessApplicationForm()) }
    var editing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var typeMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val ru = language == "ru"
    val tk = language == "tk"
    fun tr3(en: String, ruText: String, tkText: String) = when { ru -> ruText; tk -> tkText; else -> en }
    fun statusLabel(status: String) = when (status) {
        "pending" -> tr3("Pending", "На рассмотрении", "Garaşylýar")
        "approved" -> tr3("Approved", "Одобрена", "Tassyklandy")
        "rejected" -> tr3("Rejected", "Отклонена", "Ret edildi")
        "revision_required" -> tr3("Revision required", "Требуется доработка", "Düzediş talap edilýär")
        else -> status
    }
    fun fillFrom(item: JsonObject?) {
        application = item
        if (item != null) {
            form = BusinessApplicationForm(
                businessType = item.str("business_type") ?: "manufacturer",
                companyName = item.str("company_name").orEmpty(),
                country = item.str("country").orEmpty(),
                city = item.str("city").orEmpty(),
                contactPerson = item.str("contact_person").orEmpty(),
                contactPosition = item.str("contact_position").orEmpty(),
                workEmail = item.str("work_email").orEmpty(),
                phone = item.str("phone").orEmpty(),
                website = item.str("website").orEmpty(),
                applicantComment = item.str("applicant_comment").orEmpty()
            )
        }
    }
    suspend fun load() {
        loading = true
        error = null
        try {
            val response = api.registrationApplications()
            val body = response.body()
            if (!response.isSuccessful || body == null) throw IllegalStateException(response.failureMessage(tr3("Unable to load application", "Не удалось загрузить заявку", "Arzany ýükläp bolmady")))
            fillFrom(applicationItems(body).firstOrNull())
        } catch (e: Exception) {
            error = e.message ?: tr3("Unable to load application", "Не удалось загрузить заявку", "Arzany ýükläp bolmady")
        } finally { loading = false }
    }
    LaunchedEffect(user?.id) { load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr3("Business application", "Бизнес-заявка", "Işewürlik arzasy")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                tr3("Apply for a business role", "Заявка на бизнес-роль", "Işewürlik wezipesine arza"),
                color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr3("Choose the role you need. Access is enabled only after administrator approval.",
                    "Выберите нужную роль. Доступ откроется только после одобрения администратором.",
                    "Gerekli görnüşi saýlaň. Elýeterlilik diňe administrator tassyklandan soň açylar."),
                color = Muted
            )
            if (!isEmailVerified) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E5))) {
                    Text(
                        tr3("Verify your phone number before submitting an application.",
                            "Перед подачей заявки подтвердите номер телефона.",
                            "Arza bermezden öň telefon belgiňizi tassyklaň."),
                        Modifier.padding(14.dp), color = Orange
                    )
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            notice?.let { Text(it, color = Teal) }
            if (loading) {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (application != null && !editing) {
                val item = application!!
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(item.str("company_name").orEmpty(), color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text(
                            when (item.str("business_type")) {
                                "manufacturer" -> tr3("Manufacturer", "Производитель", "Öndüriji")
                                "dealer" -> tr3("Dealer", "Дилер", "Diler")
                                else -> tr3("Retail Seller", "Розничный продавец", "Bölek satuwçy")
                            },
                            color = Blue, fontWeight = FontWeight.SemiBold
                        )
                        Text(statusLabel(item.str("status").orEmpty()), color = Navy, fontWeight = FontWeight.Bold)
                        val review = item.str("review_comment").orEmpty()
                        if (review.isNotBlank()) {
                            Divider()
                            Text(tr3("Administrator comment", "Комментарий администратора", "Administratoryň düşündirişi"), color = Muted, fontSize = 12.sp)
                            Text(review, color = Navy)
                        }
                        Text(listOf(item.str("country"), item.str("city")).filterNotNull().joinToString(", "), color = Muted)
                        if (item.str("status") == "revision_required") {
                            Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(tr3("Edit application", "Исправить заявку", "Arzany düzet"))
                            }
                        }
                    }
                }
            } else if (application == null && !editing) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr3("No application submitted yet.", "Вы ещё не подавали заявку.", "Siz entek arza bermediňiz."), color = Navy)
                        Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(tr3("Create application", "Создать заявку", "Arza döret"))
                        }
                    }
                }
            }
            if (editing && !loading) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text(tr3("Business details", "Данные компании", "Kompaniýa maglumatlary"), color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = typeMenu, onExpandedChange = { if (application == null) typeMenu = !typeMenu }) {
                            OutlinedTextField(
                                value = when (form.businessType) {
                                    "manufacturer" -> tr3("Manufacturer", "Производитель", "Öndüriji")
                                    "dealer" -> tr3("Dealer", "Дилер", "Diler")
                                    else -> tr3("Retail Seller", "Розничный продавец", "Bölek satuwçy")
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(tr3("Business type", "Тип бизнеса", "Işewürligiň görnüşi")) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenu) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                                listOf("manufacturer", "dealer", "retail_seller").forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(when(type) {
                                            "manufacturer" -> tr3("Manufacturer", "Производитель", "Öndüriji")
                                            "dealer" -> tr3("Dealer", "Дилер", "Diler")
                                            else -> tr3("Retail Seller", "Розничный продавец", "Bölek satuwçy")
                                        }) },
                                        onClick = { form = form.copy(businessType = type); typeMenu = false }
                                    )
                                }
                            }
                        }
                        @Composable
                        fun field(label: String, value: String, update: (String) -> Unit, required: Boolean = true, singleLine: Boolean = true) {
                            OutlinedTextField(
                                value = value, onValueChange = update, label = { Text(label) },
                                modifier = Modifier.fillMaxWidth(), singleLine = singleLine,
                                keyboardOptions = if (label.contains("email", true) || label.contains("почт", true)) KeyboardOptions(keyboardType = KeyboardType.Email) else KeyboardOptions.Default
                            )
                        }
                        field(tr3("Company name *", "Название компании *", "Kompaniýanyň ady *"), form.companyName, { form = form.copy(companyName = it) })
                        field(tr3("Country *", "Страна *", "Ýurt *"), form.country, { form = form.copy(country = it) })
                        field(tr3("City *", "Город *", "Şäher *"), form.city, { form = form.copy(city = it) })
                        field(tr3("Contact person *", "Контактное лицо *", "Habarlaşylýan adam *"), form.contactPerson, { form = form.copy(contactPerson = it) })
                        field(tr3("Position *", "Должность *", "Wezipesi *"), form.contactPosition, { form = form.copy(contactPosition = it) })
                        field(tr3("Work email *", "Рабочий Email *", "Iş Email *"), form.workEmail, { form = form.copy(workEmail = it) })
                        field(tr3("Phone *", "Телефон *", "Telefon *"), form.phone, { form = form.copy(phone = it) })
                        field(tr3("Website (optional)", "Сайт (необязательно)", "Websaýt (hökmany däl)"), form.website, { form = form.copy(website = it) }, required = false)
                        OutlinedTextField(
                            value = form.applicantComment, onValueChange = { form = form.copy(applicantComment = it) },
                            label = { Text(tr3("Additional comment (optional)", "Дополнительный комментарий (необязательно)", "Goşmaça düşündiriş (hökmany däl)")) },
                            modifier = Modifier.fillMaxWidth(), minLines = 3
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { editing = false }, modifier = Modifier.weight(1f), enabled = !saving) {
                                Text(tr3("Cancel", "Отмена", "Ýatyr"))
                            }
                            Button(
                                onClick = {
                                    val required = listOf(form.companyName, form.country, form.city, form.contactPerson, form.contactPosition, form.workEmail, form.phone)
                                    if (!isEmailVerified) {
                                        error = tr3("Verify your phone number first.", "Сначала подтвердите номер телефона.", "Ilki telefon belgiňizi tassyklaň.")
                                    } else if (required.any { it.isBlank() } ||
                                        !android.util.Patterns.EMAIL_ADDRESS.matcher(form.workEmail.trim()).matches() ||
                                        (form.website.isNotBlank() && !android.util.Patterns.WEB_URL.matcher(form.website.trim()).matches())
                                    ) {
                                        error = tr3("Complete all required fields and check email/website format.", "Заполните обязательные поля и проверьте формат Email/сайта.", "Hökmany meýdanlary dolduryň we Email/Websaýt formatyny barlaň.")
                                    } else {
                                        scope.launch {
                                            saving = true; error = null; notice = null
                                            try {
                                                val response = if (application?.str("status") == "revision_required") {
                                                    api.updateRegistrationApplication(application!!.str("id").orEmpty(), form.toJson())
                                                } else {
                                                    api.createRegistrationApplication(form.toJson())
                                                }
                                                if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage(tr3("Unable to save application", "Не удалось сохранить заявку", "Arzany ýatda saklap bolmady")))
                                                fillFrom(response.body())
                                                editing = false
                                                notice = tr3("Application saved successfully.", "Заявка успешно сохранена.", "Arza üstünlikli ýatda saklandy.")
                                            } catch (e: Exception) {
                                                error = e.message ?: tr3("Unable to save application", "Не удалось сохранить заявку", "Arzany ýatda saklap bolmady")
                                            } finally { saving = false }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f), enabled = !saving && isEmailVerified
                            ) {
                                if (saving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else Text(if (application == null) tr3("Submit", "Отправить", "Iber") else tr3("Save", "Сохранить", "Ýatda sakla"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SellerStockPage(
    api: ApiService,
    userId: String,
    language: String,
    onBack: () -> Unit
) {
    var selected by remember { mutableStateOf(0) }
    var transfers by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var products by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var groups by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var selectedProduct by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var groupPayload by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val ru = language == "ru"
    val tk = language == "tk"
    fun tr3(en: String, ruText: String, tkText: String) = when { ru -> ruText; tk -> tkText; else -> en }
    fun statusLabel(status: String) = when (status) {
        "pending" -> tr3("Pending", "Ожидает подтверждения", "Tassyklama garaşýar")
        "confirmed" -> tr3("Confirmed", "Принята", "Kabul edildi")
        "rejected" -> tr3("Rejected", "Отклонена", "Ret edildi")
        else -> status
    }
    suspend fun reload() {
        loading = true
        error = null
        try {
            val t = api.stockTransfers()
            val p = api.products()
            val g = api.stockGroups()
            if (!t.isSuccessful || t.body() == null) throw IllegalStateException(t.failureMessage("Не удалось загрузить передачи"))
            if (!p.isSuccessful || p.body() == null) throw IllegalStateException(p.failureMessage("Не удалось загрузить товары"))
            transfers = t.body()!!.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
            products = p.body()!!.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
            groups = if (g.isSuccessful) g.body()?.mapNotNull { runCatching { it.asJsonObject }.getOrNull() } ?: emptyList() else emptyList()
            if (selectedProduct.isBlank()) selectedProduct = products.firstOrNull()?.str("id").orEmpty()
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить склад"
        } finally { loading = false }
    }
    LaunchedEffect(userId) { reload() }

    val incoming = transfers.filter { it.str("recipient_id") == userId && it.str("status") == "pending" }
    val outgoing = transfers.filter { it.str("sender_id") == userId }
    val returns = transfers.filter { it.str("transfer_type") == "return" }
    val parsedGroupToken = groupPayload.trim().split("|").let { parts ->
        if (parts.size >= 3 && parts.firstOrNull() == "TMG1" && parts.all { it.isNotBlank() }) parts[1] else ""
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr3("Stock", "Склад и приёмка", "Ammar")) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = { IconButton(onClick = { scope.launch { reload() } }) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") } }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf(
                    tr3("Receiving", "Приёмка", "Kabul etmek"),
                    tr3("Returns", "Возвраты", "Gaýtaryş"),
                    tr3("History", "История", "Taryh")
                ).forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(when(index) { 0 -> Icons.Default.Inventory2; 1 -> Icons.Default.Undo; else -> Icons.Default.History }, contentDescription = null) },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                tr3("Stock movements", "Поступление и возврат товара", "Haryt kabul etmek we gaýtarmak"),
                color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr3("Accept incoming goods or return unsold goods only to the supplier from whom they were received.",
                    "Принимайте поступивший товар или возвращайте непроданный только тому поставщику, от которого он был получен.",
                    "Gelen harytlary kabul ediň ýa-da satylmadyk harydy diňe alan üpjün edijiňize gaýtaryň."),
                color = Muted, fontSize = 13.sp
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            notice?.let { Text(it, color = Teal) }
            if (loading) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else when (selected) {
                0 -> {
                    Text(tr3("Incoming transfers", "Входящие передачи", "Gelen geçirmeler"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (incoming.isEmpty()) Text(tr3("No transfers awaiting receipt.", "Нет передач, ожидающих приёмки.", "Kabul edilmegine garaşýan geçirme ýok."), color = Muted)
                    incoming.forEach { item ->
                        val id = item.str("id").orEmpty()
                        val items = item.get("items")?.takeIf { it.isJsonArray }?.asJsonArray
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(tr3("Incoming goods", "Поступление товара", "Haryt kabul etmek"), color = Navy, fontWeight = FontWeight.Bold)
                                Text(tr3("Units", "Количество", "Mukdary") + ": ${items?.size() ?: 0}", color = Muted)
                                items?.forEach { element ->
                                    val row = runCatching { element.asJsonObject }.getOrNull()
                                    Text("• " + (row?.str("product_name") ?: "Товар"), color = Navy, fontSize = 13.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                busy = true; error = null; notice = null
                                                try {
                                                    val result = api.decideStockTransfer(id, "confirm")
                                                    if (!result.isSuccessful) throw IllegalStateException(result.failureMessage("Не удалось подтвердить приёмку"))
                                                    notice = tr3("Goods received. Your stock was updated.", "Приёмка подтверждена. Остатки обновлены.", "Haryt kabul edildi. Galyndy täzelendi.")
                                                    reload()
                                                } catch (e: Exception) { error = e.message }
                                                finally { busy = false }
                                            }
                                        }, enabled = !busy, modifier = Modifier.weight(1f)
                                    ) { Text(tr3("Accept", "Принять", "Kabul et")) }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                busy = true; error = null; notice = null
                                                try {
                                                    val result = api.decideStockTransfer(id, "reject")
                                                    if (!result.isSuccessful) throw IllegalStateException(result.failureMessage("Не удалось отклонить передачу"))
                                                    notice = tr3("Transfer rejected.", "Передача отклонена.", "Geçirme ret edildi.")
                                                    reload()
                                                } catch (e: Exception) { error = e.message }
                                                finally { busy = false }
                                            }
                                        }, enabled = !busy, modifier = Modifier.weight(1f)
                                    ) { Text(tr3("Reject", "Отклонить", "Ret et")) }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Text(tr3("Return unsold goods", "Возврат непроданного товара", "Satylmadyk harydy gaýtarmak"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        tr3("An intact, unopened package must be returned using its complete group QR. For opened packages, return individual unsold units; the system identifies the original supplier from the transfer history.",
                            "Целую невскрытую упаковку возвращайте по полному групповому QR. Из вскрытой упаковки возвращаются отдельные непроданные единицы; первоначального поставщика система определяет по истории передач.",
                            "Açylmadyk doly gaplamany topar QR bilen gaýtaryň. Açylan gaplamadan aýratyn satylmadyk birlikleri gaýtaryň; üpjün edijini ulgam geçirme taryhyndan kesgitleýär."),
                        color = Muted, fontSize = 13.sp
                    )
                    Text(tr3("Scan the package QR or enter its full payload", "Сканируйте QR упаковки или вставьте полный код", "Gaplama QR koduny skanirläň ýa-da doly kody giriziň"), color = Navy, fontWeight = FontWeight.SemiBold)
                    QrCameraScanner(Modifier.fillMaxWidth(), onCodeDetected = { groupPayload = it })
                    OutlinedTextField(
                        value = groupPayload,
                        onValueChange = { groupPayload = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr3("Group QR payload (TMG1|…)", "Полный групповой QR (TMG1|…)", "Topar QR (TMG1|…)")) },
                        minLines = 2
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true; error = null; notice = null
                                try {
                                    if (parsedGroupToken.isBlank()) throw IllegalArgumentException("Для возврата целой упаковки нужен полный групповой QR-код TMG1.")
                                    val result = api.createStockReturn(JsonObject().apply {
                                        addProperty("group_token", parsedGroupToken)
                                        addProperty("qr_payload", groupPayload.trim())
                                    })
                                    if (!result.isSuccessful) throw IllegalStateException(result.failureMessage("Не удалось оформить возврат упаковки"))
                                    groupPayload = ""
                                    notice = tr3("Package return request created.", "Заявка на возврат упаковки создана.", "Gaplamany gaýtarmak üçin arza döredildi.")
                                    reload()
                                } catch (e: Exception) { error = e.message }
                                finally { busy = false }
                            }
                        },
                        enabled = !busy && parsedGroupToken.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr3("Return intact package", "Вернуть целую упаковку", "Doly gaplamany gaýtar")) }

                    Divider()
                    Text(tr3("Return individual units", "Возврат отдельных единиц", "Aýratyn birlikleri gaýtarmak"), color = Navy, fontWeight = FontWeight.SemiBold)
                    var productMenu by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = productMenu, onExpandedChange = { productMenu = !productMenu }) {
                        val productName = products.firstOrNull { it.str("id") == selectedProduct }?.str("name").orEmpty()
                        OutlinedTextField(
                            value = productName, onValueChange = {}, readOnly = true,
                            label = { Text(tr3("Product", "Товар", "Haryt")) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productMenu) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = productMenu, onDismissRequest = { productMenu = false }) {
                            products.forEach { product ->
                                DropdownMenuItem(
                                    text = { Text(product.str("name").orEmpty()) },
                                    onClick = { selectedProduct = product.str("id").orEmpty(); productMenu = false }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = quantity, onValueChange = { quantity = it.filter(Char::isDigit).take(4) },
                        label = { Text(tr3("Number of individual QR codes", "Количество отдельных QR-кодов", "Aýratyn QR kodlaryň sany")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true; error = null; notice = null
                                try {
                                    val count = quantity.toIntOrNull() ?: 0
                                    if (selectedProduct.isBlank() || count !in 1..5000) throw IllegalArgumentException("Укажите товар и количество от 1 до 5000.")
                                    val result = api.createStockReturn(JsonObject().apply {
                                        addProperty("product_id", selectedProduct)
                                        addProperty("quantity", count)
                                    })
                                    if (!result.isSuccessful) throw IllegalStateException(result.failureMessage("Не удалось оформить возврат отдельных кодов"))
                                    notice = tr3("Return request created.", "Заявка на возврат создана.", "Gaýtaryş arzasy döredildi.")
                                    reload()
                                } catch (e: Exception) { error = e.message }
                                finally { busy = false }
                            }
                        },
                        enabled = !busy && selectedProduct.isNotBlank() && (quantity.toIntOrNull() ?: 0) in 1..5000,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr3("Return individual codes", "Вернуть отдельные коды", "Aýratyn kodlary gaýtar")) }

                    if (groups.isNotEmpty()) {
                        Divider()
                        Text(tr3("Packages currently in your stock", "Упаковки на вашем остатке", "Ammaryňyzdaky gaplamalar"), color = Navy, fontWeight = FontWeight.SemiBold)
                        groups.forEach { group ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(group.str("product_name").orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                                    Text("${group.str("total_count") ?: "—"} · ${group.str("status") ?: "—"}", color = Muted)
                                    Text(tr3("Group token", "Групповой токен", "Topar tokeni") + ": ${group.str("token").orEmpty()}", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(tr3("Movement history", "История движений", "Hereket taryhy"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (transfers.isEmpty()) Text(tr3("No stock movements yet.", "Движений товара пока нет.", "Haryt hereketi entek ýok."), color = Muted)
                    transfers.forEach { item ->
                        val itemRows = item.get("items")?.takeIf { it.isJsonArray }?.asJsonArray
                        val direction = when {
                            item.str("transfer_type") == "return" -> tr3("Return", "Возврат", "Gaýtaryş")
                            item.str("recipient_id") == userId -> tr3("Incoming", "Поступление", "Giriş")
                            else -> tr3("Outgoing", "Передача", "Çykyş")
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(direction, color = Navy, fontWeight = FontWeight.Bold)
                                Text(statusLabel(item.str("status").orEmpty()), color = Muted)
                                Text(tr3("Units", "Количество", "Mukdary") + ": ${itemRows?.size() ?: 0}", color = Muted)
                                itemRows?.forEach { element ->
                                    val row = runCatching { element.asJsonObject }.getOrNull()
                                    Text("• " + (row?.str("product_name") ?: "Товар"), color = Navy, fontSize = 12.sp)
                                }
                                item.get("group_tokens")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach {
                                    Text(tr3("Group QR", "Групповой QR", "Topar QR") + ": " + it.asString, color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    Text(tr3("Outgoing transfers", "Отправленные передачи", "Iberilen geçirmeler"), color = Navy, fontWeight = FontWeight.SemiBold)
                    if (outgoing.isEmpty()) Text(tr3("No outgoing transfers.", "Исходящих передач пока нет.", "Çykyş geçirmeleri ýok."), color = Muted)
                    Text(tr3("Returns", "Возвраты", "Gaýtaryşlar") + ": ${returns.size}", color = Muted)
                }
            }
        }
    }
}

@Composable
private fun RetailSellerDashboard(
    profile: BusinessProfile?,
    api: ApiService,
    language: String,
    onLanguage: (String) -> Unit,
    onScan: () -> Unit,
    onSales: () -> Unit,
    onStock: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    var totalSales by remember { mutableStateOf(0) }
    var completedSales by remember { mutableStateOf(0) }
    var pendingSales by remember { mutableStateOf(0) }
    var statsLoading by remember { mutableStateOf(true) }
    var statsError by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            val response = api.sales()
            val rows = response.body()
            if (!response.isSuccessful || rows == null) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить статистику продаж"))
            }
            val sales = rows.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
            totalSales = sales.size
            completedSales = sales.count { it.str("status") == "completed" }
            pendingSales = sales.count { it.str("status") == "pending" }
        } catch (e: Exception) {
            statsError = e.message ?: "Не удалось загрузить статистику"
        } finally {
            statsLoading = false
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Обзор") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; onScan() },
                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    label = { Text("Продажа") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; onSales() },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Продажи") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3; onStock() },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                    label = { Text("Склад") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4; onSettings() },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Профиль") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandLogo()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguagePicker(language, onLanguage)
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, "Sign out", tint = Navy)
                    }
                }
            }
            Text("Кабинет продавца", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Text(profile?.companyName.orEmpty(), color = Muted)
            Text("Показатели продаж", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (statsLoading) {
                CircularProgressIndicator(Modifier.size(22.dp))
            } else if (statsError != null) {
                Text(statsError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SellerMetricCard("Всего", totalSales.toString(), Modifier.weight(1f))
                    SellerMetricCard("Завершено", completedSales.toString(), Modifier.weight(1f))
                    SellerMetricCard("Ожидает", pendingSales.toString(), Modifier.weight(1f))
                }
            }
            Text("Рабочие операции", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            DashboardAction(Icons.Default.QrCodeScanner, "Зарегистрировать продажу",
                "Сканируйте QR товара, находящегося на вашем остатке", onScan)
            DashboardAction(Icons.Default.History, "Продажи",
                "Все продажи: завершённые и ожидающие подтверждения", onSales)
            DashboardAction(Icons.Default.Inventory2, "Приёмка и склад",
                "Примите поступивший товар, верните непроданный поставщику и просмотрите историю движений", onStock)
            Text("Продажу можно зарегистрировать только для QR-кода, закреплённого за вашим остатком. Отчёты и аудит доступны в веб-кабинете.",
                color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun SellerMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, color = Navy, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DashboardAction(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Color(0xFFE8F1FF), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Blue, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ScanPage(
    language: String,
    api: ApiService,
    startCode: String,
    sellerMode: Boolean,
    onBack: () -> Unit,
    onFound: (JsonObject, String) -> Unit,
    onGroupFound: (String, String, JsonObject?) -> Unit,
    onError: (String) -> Unit
) {
    var code by remember { mutableStateOf(startCode) }
    var busy by remember { mutableStateOf(false) }
    var lastSubmittedCode by remember { mutableStateOf("") }
    var scanError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submitCode(raw: String) {
        if (busy) return
        val parsedQr = parseBusinessQr(raw)
        if (parsedQr.payload.startsWith("TMG1|")) {
            code = raw
            scanError = null
            onGroupFound(parsedQr.token, parsedQr.payload, null)
            return
        }
        val normalized = runCatching { normalizeQrPayload(raw) }.getOrElse {
            onError(it.message ?: "Некорректный QR-код")
            return
        }
        if (normalized.isBlank() || normalized == lastSubmittedCode) return

        lastSubmittedCode = normalized
        code = raw
        scanError = null
        busy = true
        scope.launch {
            try {
                val response = api.scan(normalized)
                val body = response.body()
                if (!response.isSuccessful || body?.get("authentic")?.asBoolean != true) {
                    throw IllegalStateException(response.failureMessage("Товар не найден или QR-код недействителен"))
                }
                val packageGroup = body.get("package_group")?.takeIf { it.isJsonObject }?.asJsonObject
                val packageToken = packageGroup?.str("token")
                val packagePayload = packageGroup?.str("qr_payload")
                if (!packageToken.isNullOrBlank()) {
                    onGroupFound(packageToken, packagePayload ?: "", packageGroup)
                    return@launch
                }
                if (body.getAsJsonObject("product") == null) {
                    throw IllegalStateException("Сервер не вернул подробные сведения о товаре")
                }
                onFound(body, normalized)
            } catch (e: Exception) {
                lastSubmittedCode = ""
                val readableError = e.message ?: "Ошибка проверки товара"
                scanError = readableError
                onError(readableError)
            } finally {
                busy = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr(language, "Scan Product QR"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(tr(language, "Point your camera at a TMDealer product QR code."), color = Muted)
        QrCameraScanner(Modifier.fillMaxWidth(), onCodeDetected = { value ->
            if (!busy) submitCode(value)
        })
        OutlinedTextField(
            value = code,
            onValueChange = {
                code = it
                scanError = null
                lastSubmittedCode = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(tr(language, "QR code")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submitCode(code) })
        )
        scanError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }
        if (busy) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ProductPage(
    language: String,
    product: JsonObject?,
    qrToken: String,
    loading: Boolean,
    message: String?,
    sellerMode: Boolean,
    onBack: () -> Unit,
    onSell: (Int, String, String, String, Boolean) -> Unit,
    onPurchase: () -> Unit
) {
    var saleType by remember { mutableStateOf("anonymous") }
    var buyerConsent by remember { mutableStateOf(false) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var saleQuantity by remember(qrToken) { mutableStateOf("1") }

    // Django returns sale=null when a valid QR code has no registered sale yet.
    // Avoid casting Gson JsonNull to JsonObject.
    val details = product?.get("product")?.takeIf { it.isJsonObject }?.asJsonObject
    val sale = product?.get("sale")?.takeIf { it.isJsonObject }?.asJsonObject
    val canClaim = product?.get("can_claim")?.takeIf { it.isJsonPrimitive }?.asBoolean == true
    val imageUrl = details?.str("image")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, null, tint = Teal, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(9.dp))
            Text(tr(language, "Product verified"), color = Teal, fontWeight = FontWeight.Bold)
        }
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = details?.str("name") ?: "Product image",
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 340.dp),
                contentScale = ContentScale.Fit
            )
        }
        Text(details?.str("name") ?: "Товар", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        message?.let {
            Text(
                it,
                color = if (it.contains("ошиб", ignoreCase = true) || it.contains("не удалось", ignoreCase = true)) MaterialTheme.colorScheme.error else Teal
            )
        }
        ProductInfoField(tr(language, "Manufacturer"), details?.str("manufacturer"))
        ProductInfoField(tr(language, "Category"), details?.str("category"))
        ProductInfoField("Бренд", details?.str("brand"))
        ProductInfoField(tr(language, "Model"), details?.str("model"))
        ProductInfoField(tr(language, "Description"), details?.str("description"))
        ProductInfoField(tr(language, "QR code"), qrToken)
        if (sale?.str("status") == "completed") SoldStamp(language)

        if (sellerMode) {
            if (sale != null) {
                val status = sale.str("status").orEmpty()
                Text(
                    if (status == "pending") "Продажа зарегистрирована и ожидает подтверждения покупателем."
                    else "Этот товар уже зарегистрирован как проданный.",
                    color = Muted,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(tr(language, "Register a sale"), color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = saleQuantity,
                    onValueChange = { saleQuantity = it.filter(Char::isDigit).take(4) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr(language, "Sale quantity")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text("Выберите тип регистрации продажи:", color = Muted, fontSize = 13.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = saleType == "anonymous", onClick = { saleType = "anonymous" })
                    Text("Анонимная продажа", color = Navy, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = saleType == "registered_buyer", onClick = { saleType = "registered_buyer" })
                    Text("Покупатель подтвердит покупку в своём аккаунте", color = Navy, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = saleType == "personal_data", onClick = { saleType = "personal_data" })
                    Text("Сохранить данные покупателя с его согласия", color = Navy, fontSize = 13.sp)
                }

                if (saleType == "personal_data") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = buyerConsent, onCheckedChange = { buyerConsent = it })
                        Text(tr(language, "Buyer agrees to share contact details"), color = Navy, fontSize = 13.sp)
                    }
                    if (buyerConsent) {
                        OutlinedTextField(
                            buyerName,
                            { buyerName = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tr(language, "Buyer name (optional)")) },
                            singleLine = true
                        )
                        OutlinedTextField(
                            buyerPhone,
                            { buyerPhone = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tr(language, "Buyer phone (optional)")) },
                            singleLine = true
                        )
                    }
                }

                val count = saleQuantity.toIntOrNull() ?: 0
                val personalDataReady = count in 1..5000 && (saleType != "personal_data" ||
                    (buyerConsent && buyerName.isNotBlank() && buyerPhone.isNotBlank())
                )
                Button(
                    onClick = { onSell(count, saleType, buyerName, buyerPhone, buyerConsent) },
                    enabled = !loading && personalDataReady,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(tr(language, "Register Sale"))
                }
            }
        } else {
            if (canClaim) {
                Text("Продавец зарегистрировал продажу. Подтвердите покупку, чтобы связать товар с вашим аккаунтом.", color = Muted)
                Button(
                    onClick = onPurchase,
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(tr(language, "I bought this product"))
                }
            } else if (sale != null) {
                Text(
                    if (sale.str("status") == "completed") "Продажа уже завершена. Повторное подтверждение невозможно."
                    else "Эта продажа не ожидает подтверждения вашим аккаунтом.",
                    color = Muted
                )
            } else {
                Text("Продавец ещё не зарегистрировал продажу этого товара. Подтвердить покупку пока нельзя.", color = Muted)
            }
        }

        Text(
            "Наличие QR-кода подтверждает регистрацию кода в TMDealer, но само по себе не доказывает физическую подлинность товара.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SoldStamp(language: String) {
    val image = when (language) {
        "en" -> R.drawable.sold_stamp_en
        "tk" -> R.drawable.sold_stamp_tk
        else -> R.drawable.sold_stamp_ru
    }
    Image(
        painter = painterResource(image),
        contentDescription = tr(language, "SOLD"),
        modifier = Modifier.fillMaxWidth().height(82.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun StockGroupPage(
    language: String,
    token: String,
    payload: String,
    info: JsonObject?,
    sellerMode: Boolean,
    loading: Boolean,
    message: String?,
    onBack: () -> Unit,
    onSell: (String, String, String, Boolean) -> Unit,
    onConfirmPurchase: () -> Unit
) {
    var saleType by remember(token) { mutableStateOf("anonymous") }
    var buyerConsent by remember(token) { mutableStateOf(false) }
    var buyerName by remember(token) { mutableStateOf("") }
    var buyerPhone by remember(token) { mutableStateOf("") }
    val groupStatus = info?.str("status")
    val completed = groupStatus == "completed"
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Text(tr(language, "Group package found"), color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        info?.str("product_name")?.let { Text(it, color = Navy, fontWeight = FontWeight.SemiBold) }
        info?.let { group ->
            val units = group.get("items_count")?.toString()?.trim('"')
                ?: group.get("total_count")?.toString()?.trim('"')
            if (!units.isNullOrBlank()) Text("${tr(language, "Units in group")}: $units", color = Muted)
        }
        Text("${tr(language, "Group token")}: $token", color = Muted, fontSize = 12.sp)
        message?.let { Text(it, color = if (completed) Teal else MaterialTheme.colorScheme.error) }
        if (completed) SoldStamp(language)
        else if (groupStatus == "pending") {
            Text("Продажа упаковки ожидает подтверждения покупателем.", color = Muted)
        } else if (sellerMode) {
            Text("Выберите тип регистрации продажи:", color = Muted)
            listOf("anonymous" to "Анонимная продажа", "registered_buyer" to "Покупатель подтвердит покупку", "personal_data" to "Сохранить данные с согласия покупателя").forEach { (value, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = saleType == value, onClick = { saleType = value })
                    Text(label, color = Navy, fontSize = 13.sp)
                }
            }
            if (saleType == "personal_data") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = buyerConsent, onCheckedChange = { buyerConsent = it })
                    Text(tr(language, "Buyer agrees to share contact details"), color = Navy, fontSize = 13.sp)
                }
                if (buyerConsent) {
                    OutlinedTextField(buyerName, { buyerName = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer name (optional)")) }, singleLine = true)
                    OutlinedTextField(buyerPhone, { buyerPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer phone (optional)")) }, singleLine = true)
                }
            }
            val ready = saleType != "personal_data" || (buyerConsent && buyerName.isNotBlank() && buyerPhone.isNotBlank())
            Button(onClick = { onSell(saleType, buyerName, buyerPhone, buyerConsent) }, enabled = !loading && ready, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(tr(language, "Sell group"))
            }
        } else {
            Text("Продавец зарегистрировал продажу упаковки. Подтвердите получение покупки.", color = Muted)
            Button(onClick = onConfirmPurchase, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(tr(language, "Confirm group purchase"))
            }
        }
    }
}

@Composable
private fun PurchasesHistoryPage(language: String, api: ApiService, onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val response = api.purchases()
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить покупки"))
            }
            items = body.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки покупок"
        } finally {
            busy = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr(language, "My purchases"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!busy && error == null && items.isEmpty()) {
            Text("Подтверждённых покупок пока нет.", color = Muted)
        }
        items.forEach { item ->
            val product = item.getAsJsonObject("product")
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(product?.str("name") ?: "Товар", color = Navy, fontWeight = FontWeight.Bold)
                    ProductInfoField(tr(language, "Brand"), product?.str("brand"))
                    ProductInfoField(tr(language, "Model"), product?.str("model"))
                    ProductInfoField(tr(language, "Manufacturer"), product?.str("manufacturer"))
                    ProductInfoField(tr(language, "Category"), product?.str("category"))
                    ProductInfoField("Дата покупки", item.str("completed_at"))
                }
            }
        }
    }
}

@Composable
private fun SalesHistoryPage(language: String, api: ApiService, onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val response = api.sales()
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить историю продаж"))
            }
            items = body.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки истории продаж"
        } finally {
            busy = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("История продаж", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!busy && error == null && items.isEmpty()) {
            Text("Зарегистрированных продаж пока нет.", color = Muted)
        }
        items.forEach { item ->
            val product = item.getAsJsonObject("product")
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(product?.str("name") ?: "Товар", color = Navy, fontWeight = FontWeight.Bold)
                    ProductInfoField(tr(language, "Brand"), product?.str("brand"))
                    ProductInfoField(tr(language, "Model"), product?.str("model"))
                    ProductInfoField(tr(language, "Manufacturer"), product?.str("manufacturer"))
                    ProductInfoField(tr(language, "Category"), product?.str("category"))
                    ProductInfoField("Тип продажи", item.str("sale_type"))
                    ProductInfoField("Статус", item.str("status"))
                    ProductInfoField("Дата продажи", item.str("created_at"))
                    ProductInfoField("Дата завершения", item.str("completed_at"))
                    ProductInfoField("Покупатель", item.str("buyer_name"))
                    ProductInfoField("Телефон покупателя", item.str("buyer_phone"))
                }
            }
        }
    }
}

@Composable
private fun AccountSettingsPage(
    language: String,
    api: ApiService,
    user: AccountUser?,
    onBack: () -> Unit
) {
    var firstName by remember(user?.id) { mutableStateOf(user?.firstName.orEmpty()) }
    var lastName by remember(user?.id) { mutableStateOf(user?.lastName.orEmpty()) }
    var accountPhone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var newEmail by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var contactPosition by remember { mutableStateOf("") }
    var workEmail by remember { mutableStateOf("") }
    var workPhone by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(user?.role == "retail_seller") }
    var saving by remember { mutableStateOf(false) }
    var sendingSms by remember { mutableStateOf(false) }
    var confirmingSms by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var smsRequested by remember { mutableStateOf(false) }
    val isRetailSeller = user?.role.equals("retail_seller", ignoreCase = true)
    val scope = rememberCoroutineScope()

    LaunchedEffect(user?.id) {
        if (!isRetailSeller) {
            loading = false
            return@LaunchedEffect
        }
        try {
            val response = api.retailSellerProfile()
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить профиль продавца"))
            }
            companyName = body.str("company_name").orEmpty()
            country = body.str("country").orEmpty()
            city = body.str("city").orEmpty()
            contactPerson = body.str("contact_person").orEmpty()
            contactPosition = body.str("contact_position").orEmpty()
            workEmail = body.str("work_email").orEmpty()
            workPhone = body.str("phone").orEmpty()
            website = body.str("website").orEmpty()
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки профиля"
        } finally {
            loading = false
        }
    }

    fun runAccountAction(action: suspend () -> Response<JsonObject>, successText: String, onSuccess: (JsonObject) -> Unit = {}) {
        scope.launch {
            saving = true
            error = null
            notice = null
            try {
                val response = action()
                val body = response.body()
                if (!response.isSuccessful || body == null) {
                    throw IllegalStateException(response.failureMessage("Операция не выполнена"))
                }
                onSuccess(body)
                notice = body.str("detail") ?: successText
            } catch (e: Exception) {
                error = e.message ?: "Операция не выполнена"
            } finally {
                saving = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Профиль и настройки", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        notice?.let { Text(it, color = Teal, fontWeight = FontWeight.Medium) }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Личные данные", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(firstName, { firstName = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Имя") }, singleLine = true)
                OutlinedTextField(lastName, { lastName = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Фамилия") }, singleLine = true)
                Button(
                    onClick = {
                        runAccountAction(
                            { api.updateAccountName(AccountNameUpdateRequest(firstName.trim(), lastName.trim())) },
                            "Имя и фамилия обновлены."
                        ) {}
                    },
                    enabled = !saving && firstName.isNotBlank() && lastName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Сохранить имя") }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Email аккаунта", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                AccountReadOnlyField("Текущий Email", user?.email.orEmpty())
                AccountReadOnlyField("Статус", if (user?.emailVerified == true) "Подтверждён" else "Не подтверждён")
                OutlinedTextField(newEmail, { newEmail = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Новый Email") }, singleLine = true)
                Button(
                    onClick = {
                        runAccountAction(
                            { api.requestEmailChange(EmailChangeRequest(newEmail.trim())) },
                            "Ссылка подтверждения отправлена на новый Email."
                        ) {}
                    },
                    enabled = !saving && newEmail.contains("@"),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отправить ссылку подтверждения") }
                Text("Текущий Email изменится только после перехода по ссылке из письма.",
                    color = Muted, fontSize = 12.sp)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Номер телефона", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                AccountReadOnlyField("Подключённый номер", accountPhone)
                AccountReadOnlyField("Статус", if (user?.phoneVerified == true) "Подтверждён" else "Не подтверждён")
                OutlinedTextField(accountPhone, { accountPhone = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Номер телефона") }, singleLine = true)
                Button(
                    onClick = {
                        scope.launch {
                            sendingSms = true
                            error = null
                            notice = null
                            try {
                                val response = api.requestPhoneChange(PhoneChangeRequest(accountPhone.trim()))
                                val body = response.body()
                                if (!response.isSuccessful || body == null) {
                                    throw IllegalStateException(response.failureMessage("Не удалось отправить SMS"))
                                }
                                smsRequested = true
                                notice = body.str("detail") ?: "Код отправлен. Он действителен 5 минут."
                            } catch (e: Exception) {
                                error = e.message ?: "Не удалось отправить SMS"
                            } finally {
                                sendingSms = false
                            }
                        }
                    },
                    enabled = !sendingSms && accountPhone.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (sendingSms) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Получить SMS-код")
                }
                if (smsRequested) {
                    OutlinedTextField(smsCode, { smsCode = it.filter(Char::isDigit).take(6) },
                        modifier = Modifier.fillMaxWidth(), label = { Text("6-значный код из SMS") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Button(
                        onClick = {
                            scope.launch {
                                confirmingSms = true
                                error = null
                                notice = null
                                try {
                                    val response = api.confirmPhoneChange(PhoneChangeConfirmRequest(accountPhone.trim(), smsCode))
                                    val body = response.body()
                                    if (!response.isSuccessful || body == null) {
                                        throw IllegalStateException(response.failureMessage("Не удалось подтвердить номер"))
                                    }
                                    accountPhone = body.str("phone") ?: accountPhone
                                    smsRequested = false
                                    smsCode = ""
                                    notice = body.str("detail") ?: "Номер телефона подтверждён."
                                } catch (e: Exception) {
                                    error = e.message ?: "Ошибка подтверждения номера"
                                } finally {
                                    confirmingSms = false
                                }
                            }
                        },
                        enabled = !confirmingSms && smsCode.length == 6,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (confirmingSms) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("Подтвердить номер")
                    }
                }
                Text("Код действует 5 минут. Повторный запрос ограничен серверным интервалом.",
                    color = Muted, fontSize = 12.sp)
            }
        }

        if (isRetailSeller) {
            if (loading) {
                CircularProgressIndicator()
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Профиль розничного продавца", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        OutlinedTextField(companyName, { companyName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Компания") }, singleLine = true)
                        OutlinedTextField(country, { country = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Страна") }, singleLine = true)
                        OutlinedTextField(city, { city = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Город") }, singleLine = true)
                        OutlinedTextField(contactPerson, { contactPerson = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Контактное лицо") }, singleLine = true)
                        OutlinedTextField(contactPosition, { contactPosition = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Должность") }, singleLine = true)
                        OutlinedTextField(workEmail, { workEmail = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Рабочий Email") }, singleLine = true)
                        OutlinedTextField(workPhone, { workPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Рабочий телефон") }, singleLine = true)
                        OutlinedTextField(website, { website = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Веб-сайт") }, singleLine = true)
                        Button(
                            onClick = {
                                scope.launch {
                                    saving = true
                                    error = null
                                    notice = null
                                    try {
                                        val request = JsonObject().apply {
                                            addProperty("company_name", companyName.trim())
                                            addProperty("country", country.trim())
                                            addProperty("city", city.trim())
                                            addProperty("contact_person", contactPerson.trim())
                                            addProperty("contact_position", contactPosition.trim())
                                            addProperty("work_email", workEmail.trim())
                                            addProperty("phone", workPhone.trim())
                                            addProperty("website", website.trim())
                                        }
                                        val response = api.updateRetailSellerProfile(request)
                                        val body = response.body()
                                        if (!response.isSuccessful || body == null) {
                                            throw IllegalStateException(response.failureMessage("Не удалось сохранить профиль продавца"))
                                        }
                                        notice = "Профиль розничного продавца сохранён."
                                    } catch (e: Exception) {
                                        error = e.message ?: "Ошибка сохранения профиля"
                                    } finally {
                                        saving = false
                                    }
                                }
                            },
                            enabled = !saving && companyName.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (saving) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            else Text("Сохранить профиль продавца")
                        }
                    }
                }
            }
        }
        Text("Изменения Email и телефона вступают в силу только после подтверждения. Сброс пароля в мобильном приложении пока не реализован backend API.",
            color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun SessionErrorPage(message: String, onRetry: () -> Unit, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(48.dp))
        Text("Не удалось восстановить сессию", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, textAlign = TextAlign.Center)
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Повторить") }
        TextButton(onClick = onBack) { Text("Вернуться на главную") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusinessDashboard(
    user: AccountUser?,
    api: ApiService,
    language: String,
    onLanguage: (String) -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val role = user?.role?.lowercase().orEmpty()
    val isManufacturer = role == "manufacturer"
    val roleTitle = if (isManufacturer) "Производитель" else "Дилер"
    val tabs = if (isManufacturer) listOf("Обзор", "Мои товары", "Заявки QR", "Передачи", "Профиль")
        else listOf("Обзор", "Мои товары", "Склад", "Передачи", "Профиль")
    var selected by remember(user?.id) { mutableStateOf(0) }
    var products by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var applications by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var groups by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var transfers by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var recipients by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var profile by remember { mutableStateOf<JsonObject?>(null) }
    var loading by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showProductForm by remember { mutableStateOf(false) }
    var showGroupForm by remember { mutableStateOf(false) }
    var showTransferForm by remember { mutableStateOf(false) }
    var bulkPackageTransfer by remember { mutableStateOf(false) }
    var showRevisionForm by remember { mutableStateOf<String?>(null) }
    var productImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val productImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        productImageUri = uri
    }
    var productName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var gtin by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var packageQuantity by remember { mutableStateOf("0") }
    var selectedProductId by remember { mutableStateOf("") }
    var groupToken by remember { mutableStateOf("") }
    var groupQrPayload by remember { mutableStateOf("") }
    var recipientId by remember { mutableStateOf("") }
    var recipientMenu by remember { mutableStateOf(false) }
    var productMenu by remember { mutableStateOf(false) }
    var profileFields by remember { mutableStateOf(mapOf<String, String>()) }
    val scope = rememberCoroutineScope()
    val ru = language == "ru"
    val tk = language == "tk"
    fun tr3(en: String, ruText: String, tkText: String) = when { ru -> ruText; tk -> tkText; else -> en }
    fun statusLabel(status: String) = when (status) {
        "pending" -> tr3("Pending review", "На рассмотрении", "Seredilýar")
        "approved" -> tr3("Approved", "Одобрено", "Tassyklandy")
        "rejected" -> tr3("Rejected", "Отклонено", "Ret edildi")
        "revision_required" -> tr3("Revision required", "Требуется доработка", "Düzediş gerek")
        "confirmed" -> tr3("Confirmed", "Подтверждена", "Tassyklandy")
        else -> status.ifBlank { "—" }
    }
    fun jsonRows(array: JsonArray?): List<JsonObject> =
        array?.mapNotNull { runCatching { it.asJsonObject }.getOrNull() } ?: emptyList()

    suspend fun reload(tab: Int = selected) {
        loading = true
        error = null
        try {
            when (tab) {
                1 -> {
                    val response = api.products()
                    if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось загрузить каталог"))
                    products = jsonRows(response.body())
                    if (selectedProductId.isBlank()) selectedProductId = products.firstOrNull()?.str("id").orEmpty()
                }
                2 -> if (isManufacturer) {
                    val response = api.productApplications()
                    if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось загрузить заявки"))
                    applications = jsonRows(response.body())
                    val stock = api.stockGroups()
                    if (stock.isSuccessful) groups = jsonRows(stock.body())
                    val catalog = api.products()
                    if (catalog.isSuccessful) products = jsonRows(catalog.body())
                } else {
                    val response = api.stockGroups()
                    if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось загрузить склад"))
                    groups = jsonRows(response.body())
                    val requests = api.productApplications()
                    if (requests.isSuccessful) applications = jsonRows(requests.body())
                    val catalog = api.products()
                    if (catalog.isSuccessful) products = jsonRows(catalog.body())
                }
                3 -> {
                    if (products.isEmpty()) {
                        val catalog = api.products()
                        if (catalog.isSuccessful) products = jsonRows(catalog.body())
                    }
                    val response = api.stockTransfers()
                    if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось загрузить передачи"))
                    transfers = jsonRows(response.body())
                    val target = api.stockRecipients()
                    if (target.isSuccessful) recipients = jsonRows(target.body())
                }
                4 -> {
                    val response = api.retailSellerProfile()
                    if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось загрузить профиль"))
                    profile = response.body()
                    profileFields = listOf("company_name", "country", "city", "contact_person", "contact_position", "work_email", "phone", "website")
                        .associateWith { profile?.str(it).orEmpty() }
                }
                else -> {
                    val p = api.products()
                    if (p.isSuccessful) products = jsonRows(p.body())
                    val t = api.stockTransfers()
                    if (t.isSuccessful) transfers = jsonRows(t.body())
                }
            }
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить данные"
        } finally { loading = false }
    }
    LaunchedEffect(selected, user?.id) { reload(selected) }

    fun runAction(action: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            notice = null
            try {
                action()
            } catch (e: Exception) {
                error = e.message ?: "Операция не выполнена"
            } finally { busy = false }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index; showProductForm = false; showGroupForm = false; showTransferForm = false },
                        icon = {
                            Icon(when (index) {
                                0 -> Icons.Default.Home
                                1 -> Icons.Default.Inventory2
                                2 -> if (isManufacturer) Icons.Default.QrCode else Icons.Default.Warehouse
                                3 -> Icons.Default.LocalShipping
                                else -> Icons.Default.Person
                            }, contentDescription = null)
                        },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BrandLogo()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguagePicker(language, onLanguage)
                    IconButton(onClick = onSettings) { Icon(Icons.Default.Person, contentDescription = "Profile settings") }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, contentDescription = "Sign out") }
                }
            }
            Text("Кабинет: $roleTitle", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(user?.fullName.orEmpty(), color = Muted)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            notice?.let { Text(it, color = Teal, fontWeight = FontWeight.Medium) }
            if (loading) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else when (selected) {
                0 -> {
                    Text(if (isManufacturer) "Рабочее пространство производителя" else "Рабочее пространство дилера",
                        color = Navy, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    DashboardAction(Icons.Default.Inventory2, "Мои товары", "Каталог и доступные товары") { selected = 1 }
                    if (isManufacturer) DashboardAction(Icons.Default.QrCode, "Заявки QR", "Заявки на регистрацию товаров и получение QR") { selected = 2 }
                    else DashboardAction(Icons.Default.Warehouse, "Склад", "Остатки и создание упаковок") { selected = 2 }
                    DashboardAction(Icons.Default.LocalShipping, "Передачи", "Отправленные и входящие передачи товара") { selected = 3 }
                    Text("Остатки, QR-коды и движения учитываются сервером TMDealer.", color = Muted, fontSize = 12.sp)
                }
                1 -> {
                    Text("Каталог товаров", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Button(onClick = { showProductForm = !showProductForm }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp))
                        Text(if (showProductForm) "Закрыть форму" else "Подать заявку на новый товар")
                    }
                    if (showProductForm) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Text("Заявка на регистрацию товара", color = Navy, fontWeight = FontWeight.Bold)
                                OutlinedTextField(productName, { productName = it }, label = { Text("Название товара *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(brand, { brand = it }, label = { Text("Бренд") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(model, { model = it }, label = { Text("Модель") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(category, { category = it }, label = { Text("Категория") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(gtin, { gtin = it }, label = { Text("GTIN / EAN / UPC (необязательно)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(description, { description = it }, label = { Text("Описание") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                                OutlinedButton(onClick = { productImagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (productImageUri == null) "Добавить фотографию товара" else "Изменить фотографию товара")
                                }
                                productImageUri?.let { uri ->
                                    AsyncImage(model = uri, contentDescription = "Фото товара", modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Fit)
                                }
                                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество QR-кодов (1–5000) *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(packageQuantity, { packageQuantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество упаковок (0 — без упаковки)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                val requestedUnits = quantity.toIntOrNull() ?: 0
                                val requestedPackages = packageQuantity.toIntOrNull() ?: 0
                                if (requestedPackages > 0) Text("В каждой упаковке будет ${if (requestedPackages <= requestedUnits && requestedUnits % requestedPackages == 0) requestedUnits / requestedPackages else "—"} шт. QR-кодов", color = Muted, fontSize = 12.sp)
                                Button(
                                    onClick = {
                                        val count = quantity.toIntOrNull() ?: 0
                                        val packageCount = packageQuantity.toIntOrNull() ?: -1
                                        if (productName.isBlank() || count !in 1..5000 || packageCount !in 0..count || (packageCount > 0 && count % packageCount != 0)) {
                                            error = "Укажите количество кодов 1–5000 и число упаковок, которое делит это количество без остатка."
                                        } else runAction {
                                            val payload = JsonObject().apply {
                                                addProperty("name", productName.trim()); addProperty("brand", brand.trim())
                                                addProperty("model", model.trim()); addProperty("category", category.trim())
                                                addProperty("description", description.trim()); addProperty("gtin", gtin.trim())
                                                addProperty("quantity", count)
                                                addProperty("package_quantity", packageCount)
                                            }
                                            val response = if (productImageUri != null) {
                                                api.createProductApplicationWithImage(
                                                    name = productName.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    brand = brand.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    model = model.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    category = category.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    description = description.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    gtin = gtin.trim().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    quantity = count.toString().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    packageQuantity = packageCount.toString().toRequestBody("text/plain".toMediaTypeOrNull()),
                                                    image = createProductImagePart(context, productImageUri!!)
                                                )
                                            } else {
                                                api.createProductApplication(payload)
                                            }
                                            if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось отправить заявку"))
                                            productName = ""; brand = ""; model = ""; category = ""; description = ""; gtin = ""; quantity = "1"; packageQuantity = "0"; productImageUri = null
                                            showProductForm = false
                                            notice = "Заявка отправлена администратору на проверку."
                                            reload(1)
                                        }
                                    },
                                    enabled = !busy, modifier = Modifier.fillMaxWidth()
                                ) { Text(if (busy) "Отправка..." else "Отправить заявку") }
                                Text("Товар и QR-коды появятся в каталоге после проверки администратором.", color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                    if (products.isEmpty()) Text("Товары не найдены", color = Muted)
                    products.forEach { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.str("name") ?: "Товар", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(listOf(item.str("brand"), item.str("model")).filterNotNull().filter { it.isNotBlank() }.joinToString(" • "), color = Muted, fontSize = 12.sp)
                                Text(item.str("category").orEmpty(), color = Muted, fontSize = 12.sp)
                                item.str("gtin")?.let { Text("GTIN: $it", color = Muted, fontSize = 11.sp) }
                                Text("ID: ${item.str("id").orEmpty()}", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                2 -> if (isManufacturer) {
                    Text("Заявки на товары и QR", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Заявки на регистрацию товаров", color = Navy, fontWeight = FontWeight.SemiBold)
                    if (applications.isEmpty()) Text("Заявок пока нет", color = Muted)
                    applications.forEach { item ->
                        val id = item.str("id").orEmpty()
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.str("name").orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                                Text("Количество: ${item.get("quantity")?.toString()?.trim('"') ?: "—"}", color = Muted)
                                Text("Количество упаковок: ${item.get("package_quantity")?.toString()?.trim('"') ?: "0"}", color = Muted, fontSize = 12.sp)
                                Text("Статус: ${statusLabel(item.str("status").orEmpty())}", color = Blue, fontWeight = FontWeight.Medium)
                                item.str("review_comment")?.takeIf { it.isNotBlank() }?.let { Text("Комментарий: $it", color = Orange, fontSize = 12.sp) }
                                if (item.str("status") == "revision_required") {
                                    OutlinedButton(onClick = { showRevisionForm = id; quantity = item.get("quantity")?.asInt?.toString() ?: "1"; packageQuantity = item.get("package_quantity")?.asInt?.toString() ?: "0" }) {
                                        Text("Исправить заявку")
                                    }
                                }
                            }
                        }
                    }
                    Divider()
                    Text("Складские упаковки", color = Navy, fontWeight = FontWeight.SemiBold)
                    Button(onClick = { showGroupForm = !showGroupForm }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp))
                        Text(if (showGroupForm) "Закрыть" else "Создать упаковку из QR-кодов")
                    }
                    if (showGroupForm) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box {
                                    OutlinedButton(onClick = { productMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text(products.firstOrNull { it.str("id") == selectedProductId }?.str("name") ?: "Выберите товар")
                                    }
                                    DropdownMenu(expanded = productMenu, onDismissRequest = { productMenu = false }) {
                                        products.forEach { p -> DropdownMenuItem(text = { Text(p.str("name").orEmpty()) }, onClick = { selectedProductId = p.str("id").orEmpty(); productMenu = false }) }
                                    }
                                }
                                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество QR-кодов (1–5000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                Button(onClick = {
                                    val count = quantity.toIntOrNull() ?: 0
                                    if (selectedProductId.isBlank() || count !in 1..5000) error = "Выберите товар и количество от 1 до 5000."
                                    else runAction {
                                        val payload = JsonObject().apply { addProperty("product_id", selectedProductId); addProperty("quantity", count) }
                                        val response = api.createStockGroup(payload)
                                        if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось создать упаковку"))
                                        groupToken = response.body()!!.str("token").orEmpty()
                                        groupQrPayload = response.body()!!.str("qr_payload").orEmpty()
                                        showGroupForm = false
                                        notice = "Упаковка создана. QR-данные готовы."
                                        reload(2)
                                    }
                                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Создать упаковку") }
                            }
                        }
                    }
                    if (groups.isEmpty()) Text("Упаковок пока нет", color = Muted)
                    groups.forEach { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.str("product_name").orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                                Text("Всего: ${item.get("total_count")?.toString() ?: "—"} • Доступно: ${item.get("available_count")?.toString() ?: "—"}", color = Muted)
                                Text("QR: ${item.str("token").orEmpty()}", color = Blue, fontSize = 11.sp)
                                TextButton(onClick = {
                                    groupToken = ""
                                    groupQrPayload = ""
                                    selectedProductId = item.str("product_id").orEmpty()
                                    quantity = "1"
                                    bulkPackageTransfer = true
                                    showTransferForm = true
                                    selected = 3
                                }) { Text("Передать упаковку") }
                            }
                        }
                    }
                    if (groupToken.isNotBlank()) {
                        PackageQrLabel(api = api, token = groupToken, payload = groupQrPayload)
                    }
                    showRevisionForm?.let { id ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF5FF))) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Исправление заявки", color = Navy, fontWeight = FontWeight.Bold)
                                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество QR-кодов") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(packageQuantity, { packageQuantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество упаковок (0 — без упаковки)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { showRevisionForm = null }) { Text("Отмена") }
                                    Button(onClick = {
                                        val count = quantity.toIntOrNull() ?: 0
                                        val packageCount = packageQuantity.toIntOrNull() ?: -1
                                        if (count !in 1..5000 || packageCount !in 0..count || (packageCount > 0 && count % packageCount != 0)) error = "Проверьте количество кодов и упаковок. Количество кодов должно делиться на число упаковок."
                                        else runAction {
                                            val payload = JsonObject().apply { addProperty("quantity", count); addProperty("package_quantity", packageCount) }
                                            val response = api.updateProductApplication(id, payload)
                                            if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось обновить заявку"))
                                            showRevisionForm = null
                                            notice = "Исправленная заявка отправлена повторно."
                                            reload(2)
                                        }
                                    }, enabled = !busy) { Text("Отправить") }
                                }
                            }
                        }
                    }
                } else {
                    Text("Заявки на регистрацию товаров", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    if (applications.isEmpty()) Text("Заявок пока нет", color = Muted)
                    applications.forEach { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.str("name").orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                                Text("Количество QR: ${item.get("quantity")?.toString()?.trim('"') ?: "—"}", color = Muted)
                                Text("Количество упаковок: ${item.get("package_quantity")?.toString()?.trim('"') ?: "0"}", color = Muted, fontSize = 12.sp)
                                Text("Статус: ${statusLabel(item.str("status").orEmpty())}", color = Blue)
                                item.str("review_comment")?.takeIf { it.isNotBlank() }?.let { Text("Комментарий: $it", color = Orange, fontSize = 12.sp) }
                                if (item.str("status") == "revision_required") {
                                    OutlinedButton(onClick = { showRevisionForm = item.str("id"); quantity = item.get("quantity")?.asInt?.toString() ?: "1"; packageQuantity = item.get("package_quantity")?.asInt?.toString() ?: "0" }) {
                                        Text("Исправить заявку")
                                    }
                                }
                            }
                        }
                    }
                    showRevisionForm?.let { id ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF5FF))) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Исправление заявки", color = Navy, fontWeight = FontWeight.Bold)
                                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество QR-кодов") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(packageQuantity, { packageQuantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество упаковок (0 — без упаковки)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { showRevisionForm = null }) { Text("Отмена") }
                                    Button(onClick = {
                                        val count = quantity.toIntOrNull() ?: 0
                                        val packageCount = packageQuantity.toIntOrNull() ?: -1
                                        if (count !in 1..5000 || packageCount !in 0..count || (packageCount > 0 && count % packageCount != 0)) error = "Проверьте количество кодов и упаковок. Количество кодов должно делиться на число упаковок."
                                        else runAction {
                                            val response = api.updateProductApplication(id, JsonObject().apply { addProperty("quantity", count); addProperty("package_quantity", packageCount) })
                                            if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось обновить заявку"))
                                            showRevisionForm = null
                                            notice = "Исправленная заявка отправлена повторно."
                                            reload(2)
                                        }
                                    }, enabled = !busy) { Text("Отправить") }
                                }
                            }
                        }
                    }
                    Divider()
                    Text("Складские упаковки", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Button(onClick = { showGroupForm = !showGroupForm }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp))
                        Text(if (showGroupForm) "Закрыть" else "Создать упаковку")
                    }
                    if (showGroupForm) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box {
                                    OutlinedButton(onClick = { productMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text(products.firstOrNull { it.str("id") == selectedProductId }?.str("name") ?: "Выберите товар")
                                    }
                                    DropdownMenu(expanded = productMenu, onDismissRequest = { productMenu = false }) {
                                        products.forEach { p -> DropdownMenuItem(text = { Text(p.str("name").orEmpty()) }, onClick = { selectedProductId = p.str("id").orEmpty(); productMenu = false }) }
                                    }
                                }
                                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text("Количество QR-кодов (1–5000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                Button(onClick = {
                                    val count = quantity.toIntOrNull() ?: 0
                                    if (selectedProductId.isBlank() || count !in 1..5000) error = "Выберите товар и количество от 1 до 5000."
                                    else runAction {
                                        val payload = JsonObject().apply { addProperty("product_id", selectedProductId); addProperty("quantity", count) }
                                        val response = api.createStockGroup(payload)
                                        if (!response.isSuccessful || response.body() == null) throw IllegalStateException(response.failureMessage("Не удалось создать упаковку"))
                                        groupToken = response.body()!!.str("token").orEmpty()
                                        groupQrPayload = response.body()!!.str("qr_payload").orEmpty()
                                        showGroupForm = false
                                        notice = "Упаковка создана. QR-данные готовы для передачи/печати."
                                        reload(2)
                                    }
                                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Создать упаковку") }
                            }
                        }
                    }
                    if (groups.isEmpty()) Text("Упаковок пока нет", color = Muted)
                    groups.forEach { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.str("product_name").orEmpty(), color = Navy, fontWeight = FontWeight.Bold)
                                Text("Всего: ${item.get("total_count")?.toString() ?: "—"} • Доступно: ${item.get("available_count")?.toString() ?: "—"}", color = Muted)
                                Text("Статус: ${item.str("status").orEmpty()}", color = Muted)
                                Text("QR: ${item.str("token").orEmpty()}", color = Blue, fontSize = 11.sp)
                                TextButton(onClick = {
                                    groupToken = ""
                                    groupQrPayload = ""
                                    selectedProductId = item.str("product_id").orEmpty()
                                    quantity = "1"
                                    bulkPackageTransfer = true
                                    showTransferForm = true
                                    selected = 3
                                }) { Text("Передать упаковку") }
                            }
                        }
                    }
                    if (groupToken.isNotBlank()) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF5FF))) {
                            Column(Modifier.padding(12.dp)) {
                                Text("QR payload", color = Navy, fontWeight = FontWeight.Bold)
                                Text(groupQrPayload.ifBlank { groupToken }, color = Blue, fontSize = 11.sp)
                            }
                        }
                    }
                }
                3 -> {
                    Text("Передачи товара", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Button(onClick = { showTransferForm = !showTransferForm }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp))
                        Text(if (showTransferForm) "Закрыть" else "Новая передача")
                    }
                    if (showTransferForm) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box {
                                    OutlinedButton(onClick = { recipientMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text(recipients.firstOrNull { it.str("id") == recipientId }?.str("name") ?: "Выберите получателя")
                                    }
                                    DropdownMenu(expanded = recipientMenu, onDismissRequest = { recipientMenu = false }) {
                                        recipients.forEach { p ->
                                            DropdownMenuItem(text = { Text("${p.str("name").orEmpty()} • ${p.str("role").orEmpty()}") }, onClick = { recipientId = p.str("id").orEmpty(); recipientMenu = false })
                                        }
                                    }
                                }
                                if (groupToken.isBlank()) {
                                    Box {
                                        OutlinedButton(onClick = { productMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                            Text(products.firstOrNull { it.str("id") == selectedProductId }?.str("name") ?: "Выберите товар")
                                        }
                                        DropdownMenu(expanded = productMenu, onDismissRequest = { productMenu = false }) {
                                            products.forEach { p -> DropdownMenuItem(text = { Text(p.str("name").orEmpty()) }, onClick = { selectedProductId = p.str("id").orEmpty(); productMenu = false }) }
                                        }
                                    }
                                    OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(4) }, label = { Text(if (bulkPackageTransfer) "Количество упаковок" else "Количество отдельных QR-кодов") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                } else {
                                    Text("Будет передана упаковка: $groupToken", color = Blue, fontSize = 12.sp)
                                    TextButton(onClick = { groupToken = "" }) { Text("Вместо упаковки выбрать отдельные QR") }
                                }
                                Button(onClick = {
                                    if (recipientId.isBlank()) error = "Выберите получателя."
                                    else runAction {
                                        val response = if (bulkPackageTransfer) {
                                            val count = quantity.toIntOrNull() ?: 0
                                            if (selectedProductId.isBlank() || count !in 1..5000) throw IllegalArgumentException("Выберите товар и количество упаковок от 1 до 5000.")
                                            api.createStockGroupTransfer(JsonObject().apply {
                                                addProperty("recipient_id", recipientId)
                                                addProperty("product_id", selectedProductId)
                                                addProperty("package_count", count)
                                            })
                                        } else if (groupToken.isNotBlank()) {
                                            api.transferStockGroup(groupToken, JsonObject().apply {
                                                addProperty("recipient_id", recipientId)
                                                addProperty("qr_payload", groupQrPayload)
                                            })
                                        } else {
                                            val count = quantity.toIntOrNull() ?: 0
                                            if (selectedProductId.isBlank() || count !in 1..5000) throw IllegalArgumentException("Выберите товар и количество от 1 до 5000.")
                                            api.createStockTransfer(JsonObject().apply {
                                                addProperty("recipient_id", recipientId); addProperty("product_id", selectedProductId); addProperty("quantity", count)
                                            })
                                        }
                                        if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось создать передачу"))
                                        groupToken = ""
                                        bulkPackageTransfer = false
                                        showTransferForm = false
                                        notice = "Передача создана и ожидает подтверждения получателем."
                                        reload(3)
                                    }
                                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Отправить передачу") }
                            }
                        }
                    }
                    if (transfers.isEmpty()) Text("Передач пока нет", color = Muted)
                    transfers.forEach { item ->
                        val id = item.str("id").orEmpty()
                        val incoming = item.str("recipient_id") == user?.id
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (incoming) "Входящая передача" else "Исходящая передача", color = Navy, fontWeight = FontWeight.Bold)
                                Text("Статус: ${statusLabel(item.str("status").orEmpty())}", color = Blue)
                                Text("Количество: ${item.get("items")?.takeIf { it.isJsonArray }?.asJsonArray?.size() ?: 0}", color = Muted)
                                val itemNames = item.get("items")?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { it.asJsonObject.str("product_name") }?.distinct().orEmpty()
                                if (itemNames.isNotEmpty()) Text(itemNames.joinToString(", "), color = Muted, fontSize = 12.sp)
                                if (incoming && item.str("status") == "pending") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { runAction {
                                            val response = api.decideStockTransfer(id, "confirm")
                                            if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось принять передачу"))
                                            notice = "Приёмка подтверждена сервером."
                                            reload(3)
                                        } }, enabled = !busy) { Text("Принять") }
                                        OutlinedButton(onClick = { runAction {
                                            val response = api.decideStockTransfer(id, "reject")
                                            if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось отклонить передачу"))
                                            notice = "Передача отклонена."
                                            reload(3)
                                        } }, enabled = !busy) { Text("Отклонить") }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    Text("Профиль компании", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    val labels = listOf("company_name" to "Компания", "country" to "Страна", "city" to "Город",
                        "contact_person" to "Контактное лицо", "contact_position" to "Должность",
                        "work_email" to "Рабочий Email", "phone" to "Телефон", "website" to "Сайт")
                    labels.forEach { (key, label) ->
                        OutlinedTextField(profileFields[key].orEmpty(), { value -> profileFields = profileFields.toMutableMap().apply { put(key, value) } },
                            label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    Button(onClick = { runAction {
                        val payload = JsonObject().apply { profileFields.forEach { (key, value) -> addProperty(key, value) } }
                        val response = api.updateRetailSellerProfile(payload)
                        if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Не удалось сохранить профиль"))
                        notice = "Профиль компании обновлён."
                        reload(4)
                    } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Сохранить профиль") }
                }
            }
        }
    }
}

@Composable
private fun PackageQrLabel(api: ApiService, token: String, payload: String) {
    val context = LocalContext.current
    var bitmap by remember(token) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var loading by remember(token) { mutableStateOf(true) }
    var error by remember(token) { mutableStateOf<String?>(null) }

    LaunchedEffect(token) {
        loading = true
        error = null
        bitmap = null
        try {
            val response = api.stockGroupQr(token)
            if (!response.isSuccessful) {
                val message = runCatching { response.errorBody()?.string() }.getOrNull()
                throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "Не удалось получить QR-этикетку (HTTP ${response.code()}).")
            }
            val bytes = response.body()?.bytes() ?: throw IllegalStateException("Сервер не вернул изображение QR.")
            bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IllegalStateException("Не удалось обработать QR-изображение.")
        } catch (e: Exception) {
            error = e.message ?: "Не удалось загрузить QR-этикетку."
        } finally {
            loading = false
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("QR-этикетка упаковки", color = Navy, fontWeight = FontWeight.Bold)
            if (loading) CircularProgressIndicator()
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "QR-код упаковки",
                    modifier = Modifier.size(240.dp),
                    contentScale = ContentScale.Fit
                )
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            Text("Код упаковки: $token", color = Muted, fontSize = 11.sp)
            if (payload.isNotBlank()) {
                TextButton(onClick = {
                    val manager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    manager.setPrimaryClip(android.content.ClipData.newPlainText("TMDealer package QR", payload))
                }) { Text("Копировать полный QR-код") }
            }
        }
    }
}

@Composable
private fun RoleDeniedPage(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("Доступ запрещён", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Мобильное приложение предназначено только для покупателей и розничных продавцов. Dealer и Manufacturer используют веб-платформу TMDealer.",
            color = Muted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Вернуться на главную") }
    }
}

@Composable
private fun AccountReadOnlyField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        Text(value.ifBlank { "—" }, color = Navy, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ProductInfoField(label: String, value: String?) {
    if (!value.isNullOrBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Text(value, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun BrandLogo() {
    Image(
        painter = painterResource(R.drawable.tmdealer_logo),
        contentDescription = "TMDealer",
        modifier = Modifier.width(78.dp).height(92.dp)
    )
}

