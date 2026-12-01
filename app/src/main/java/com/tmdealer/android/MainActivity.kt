package com.tmdealer.android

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
    "For Manufacturers" to listOf("For Manufacturers", "Для производителей", "Öndürijiler üçin"),
    "Manage products and QR codes" to listOf("Manage products and QR codes", "Управление товарами и QR-кодами", "Önümleri we QR kodlary dolandyrmak"),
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
    "Full name" to listOf("Full name", "Полное имя", "Doly ady"),
    "Username" to listOf("Username", "Имя пользователя", "Ulanyjy ady"),
    "Email address" to listOf("Email address", "Email", "Email salgysy"),
    "Phone number" to listOf("Phone number", "Телефон (необязательно)", "Telefon belgisi"),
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
    "Scan History" to listOf("Scan History", "История сканирований", "Skan taryhy"),
    "View your recent activity" to listOf("View your recent activity", "Последние действия", "Soňky hereketler"),
    "My purchases" to listOf("My purchases", "Мои покупки", "Meniň satyn alan zatlarym"),
    "View products you confirmed buying" to listOf("View products you confirmed buying", "Просмотр подтверждённых вами покупок", "Tassyklanan satyn alyşlaryňyzy görüň"),
    "Statistics" to listOf("Statistics", "Статистика", "Statistika"),
    "Review account statistics" to listOf("Review account statistics", "Просмотр статистики аккаунта", "Hasap statistikasyny gör"),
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
    "Your activity" to listOf("Your activity", "Ваша активность", "Siziň işjeňligiňiz"),
    "Total scans" to listOf("Total scans", "Всего сканирований", "Jemi skanlar"),
    "Found" to listOf("Found", "Найдено", "Tapylan"),
    "Not found" to listOf("Not found", "Не найдено", "Tapylmady"),
    "Last scan" to listOf("Last scan", "Последнее сканирование", "Soňky skan"),
    "No scan history yet." to listOf("No scan history yet.", "История сканирований пока пуста.", "Skan taryhy entek ýok."),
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
    "Purchase confirmed" to listOf("Purchase confirmed", "Покупка подтверждена", "Satyn alyş tassyklandy")
)

private fun tr(language: String, key: String): String {
    val index = when (language) { "en" -> 0; "tk" -> 2; else -> 1 }
    return translations[key]?.get(index) ?: key
}

data class AccountUser(
    val id: Long,
    val fullName: String,
    val username: String,
    val email: String,
    val role: String
)

data class BusinessProfile(
    val id: Long,
    val profileType: String,
    val companyName: String,
    val status: String
)

private fun JsonObject.accountUser(): AccountUser = AccountUser(
    id = get("id")?.asLong ?: 0L,
    fullName = get("full_name")?.asString ?: "",
    username = get("username")?.asString ?: "",
    email = get("email")?.asString ?: "",
    role = get("role")?.asString ?: "user"
)

private fun JsonObject.str(name: String): String? =
    get(name)?.takeUnless { it.isJsonNull }?.let { runCatching { it.asString }.getOrNull() }

// Android access is limited to User and approved Retail Seller accounts.
// Pending applications do not change access. Approved Dealer/Manufacturer roles are web-only.
/**
 * QR labels encode a public verification URL, while the API expects only
 * product_codes.code_value (for example: TM-261201-8212CB1E6986502D).
 * Accept raw codes and URLs from our own verification domain only.
 */
private fun normalizeQrPayload(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty()) return value
    if (!value.startsWith("http://", ignoreCase = true) &&
        !value.startsWith("https://", ignoreCase = true)) return value

    val uri = android.net.Uri.parse(value)
    val host = uri.host?.lowercase()
    require(host == "tmdealer.nstruebel.com") { "QR-код содержит неизвестную ссылку" }
    val segments = uri.pathSegments
    require(segments.size == 2 && segments[0].equals("verify", ignoreCase = true)) {
        "Некорректная ссылка QR-кода TMDealer"
    }
    return segments[1].trim()
}

private fun isMobileAccountRole(role: String): Boolean =
    role.trim().equals("user", ignoreCase = true) ||
        role.trim().equals("retail_seller", ignoreCase = true)

private fun hasNoApprovedWebOnlyProfiles(profiles: List<BusinessProfile>): Boolean =
    profiles.none {
        val type = it.profileType.trim()
        val status = it.status.trim()
        type in listOf("dealer", "manufacturer") && status in listOf("approved", "suspended")
    }

private fun <T> Response<T>.failureMessage(fallback: String): String {
    val text = try { errorBody()?.string() } catch (_: Exception) { null }
    val message = runCatching { text?.let { com.google.gson.JsonParser.parseString(it).asJsonObject.get("message")?.asString } }.getOrNull()
    return message?.takeIf { it.isNotBlank() } ?: "$fallback (HTTP ${code()})"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.WHITE
        window.navigationBarColor = AndroidColor.WHITE
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true
        val tokenStore = SecureTokenStore(this)
        ApiClient.accessToken = tokenStore.read()
        setContent { TMDealerApp(tokenStore) }
    }
}

@Composable
private fun TMDealerApp(tokenStore: SecureTokenStore) {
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
    var pendingEmail by remember { mutableStateOf("") }
    var globalError by remember { mutableStateOf<String?>(null) }
    var product by remember { mutableStateOf<JsonObject?>(null) }
    var scanCode by remember { mutableStateOf("") }
    var buyerConsent by remember { mutableStateOf(false) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun navigate(target: String) {
        backStack.add(page)
        page = target
        globalError = null
    }
    fun goBack() {
        if (backStack.isNotEmpty()) {
            page = backStack.removeAt(backStack.lastIndex)
            globalError = null
        } else if (user != null && page in listOf("dashboard", "seller")) {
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
        val response = api.profiles()
        val body = response.body()
        if (!response.isSuccessful || body?.get("success")?.asBoolean != true) {
            throw IllegalStateException(response.failureMessage("Не удалось загрузить бизнес-профили"))
        }
        val list = body.getAsJsonArray("profiles") ?: JsonArray()
        profiles = list.mapNotNull { item ->
            runCatching {
                val json = item.asJsonObject
                BusinessProfile(
                    id = json.get("id").asLong,
                    profileType = json.get("profile_type").asString,
                    companyName = json.get("company_name").asString,
                    status = json.get("status").asString
                )
            }.getOrNull()
        }
        // No profile switcher in Android. Bind the only mobile business role
        // (approved Retail Seller) to this API token automatically.
        val sellerProfile = profiles.firstOrNull {
            it.profileType.equals("retail_seller", ignoreCase = true) &&
                it.status.equals("approved", ignoreCase = true)
        }
        if (sellerProfile != null) {
            val currentId = body.get("active_profile_id")?.takeUnless { it.isJsonNull }?.asLong
            if (currentId != sellerProfile.id) {
                val selected = api.selectProfile(ProfileSelectRequest(sellerProfile.id))
                val selectedBody = selected.body()
                if (!selected.isSuccessful || selectedBody?.get("success")?.asBoolean != true) {
                    throw IllegalStateException(selected.failureMessage("Не удалось активировать профиль розничного продавца"))
                }
            }
        }
        activeProfile = sellerProfile
    }
    fun clearSession() {
        ApiClient.accessToken = null
        tokenStore.clear()
        user = null
        profiles = emptyList()
        activeProfile = null
        product = null
        page = "home"
        backStack.clear()
    }
    BackHandler(
        enabled = backStack.isNotEmpty() ||
            (user != null && page in listOf("dashboard", "seller")) ||
            (user == null && page != "home")
    ) { goBack() }

    LaunchedEffect(Unit) {
        if (ApiClient.accessToken != null) {
            try {
                val response = api.me()
                val body = response.body()
                val account = body?.getAsJsonObject("user")
                if (!response.isSuccessful || body?.get("success")?.asBoolean != true || account == null) {
                    if (response.code() == 401 || response.code() == 403) {
                        clearSession()
                        return@LaunchedEffect
                    }
                    throw IllegalStateException(response.failureMessage("Не удалось восстановить сессию"))
                }
                val restored = account.accountUser()
                if (!isMobileAccountRole(restored.role)) {
                    clearSession()
                    page = "role_denied"
                    return@LaunchedEffect
                }
                user = restored
                loadProfiles()
                if (!hasNoApprovedWebOnlyProfiles(profiles)) {
                    clearSession()
                    page = "role_denied"
                    return@LaunchedEffect
                }
                page = if (activeProfile?.profileType == "retail_seller") "seller" else "dashboard"
            } catch (e: Exception) {
                globalError = e.message ?: "Нет соединения с сервером"
                page = "session_error"
            }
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
                        onProfile = { navigate("dashboard") }
                    )
                    "login" -> LoginPage(
                        language = language,
                        onBack = ::goBack,
                        onRegister = { navigate("register") },
                        onForgotPassword = { email, setBusy, setError, setSuccess ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.forgotPassword(ResendCodeRequest(email.trim()))
                                    val body = response.body()
                                    if (!response.isSuccessful || body?.success != true) {
                                        throw IllegalStateException(response.failureMessage("Не удалось отправить ссылку для сброса пароля"))
                                    }
                                    setSuccess(tr(language, "Password reset email sent"))
                                } catch (e: Exception) {
                                    setError(e.message ?: "Не удалось отправить ссылку для сброса пароля")
                                } finally {
                                    setBusy(false)
                                }
                            }
                        },
                        onSubmit = { login, password, setError, setBusy ->
                            if (login.isBlank() || password.isBlank()) {
                                setError("Введите email/имя пользователя и пароль.")
                            } else {
                                setBusy(true)
                                scope.launch {
                                    try {
                                        val response = api.login(LoginRequest(login.trim(), password))
                                        val body = response.body()
                                        if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Ошибка авторизации"))
                                        if (body?.success != true || body.access_token.isNullOrBlank() || body.user == null) {
                                            throw IllegalStateException(body?.message ?: "Сервер не вернул токен авторизации")
                                        }
                                        val account = body.user.accountUser()
                                        if (!isMobileAccountRole(account.role)) {
                                            clearSession()
                                            page = "role_denied"
                                            return@launch
                                        }
                                        // The profile list is part of the authorization decision:
                                        // fail closed if it cannot be loaded or contains a Dealer/Manufacturer profile.
                                        ApiClient.accessToken = body.access_token
                                        user = account
                                        loadProfiles()
                                        if (!hasNoApprovedWebOnlyProfiles(profiles)) {
                                            clearSession()
                                            page = "role_denied"
                                            return@launch
                                        }
                                        tokenStore.save(body.access_token)
                                        backStack.clear()
                                        page = if (activeProfile?.profileType == "retail_seller") "seller" else "dashboard"
                                    } catch (e: Exception) {
                                        setError(e.message ?: "Не удалось выполнить вход")
                                    } finally { setBusy(false) }
                                }
                            }
                        }
                    )
                    "register" -> RegisterPage(
                        language = language,
                        onBack = ::goBack,
                        onSubmit = { fullName, username, email, phone, password, confirm, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    if (password.length < 12) throw IllegalArgumentException("Пароль должен содержать не менее 12 символов")
                                    if (password != confirm) throw IllegalArgumentException("Пароли не совпадают")
                                    val response = api.register(RegisterRequest(fullName.trim(), username.trim(), email.trim(), phone.trim().ifBlank { null }, password, confirm))
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать аккаунт"))
                                    pendingEmail = email.trim()
                                    navigate("verify")
                                } catch (e: Exception) { setError(e.message ?: "Ошибка регистрации") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "verify" -> VerifyPage(
                        language = language,
                        email = pendingEmail,
                        onBack = ::goBack,
                        onVerify = { code, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.verifyEmail(VerifyEmailRequest(pendingEmail, code))
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Код неверный или истёк"))
                                    page = "login"
                                    backStack.clear()
                                } catch (e: Exception) { setError(e.message ?: "Ошибка подтверждения email") }
                                finally { setBusy(false) }
                            }
                        },
                        onResend = { setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val response = api.resendVerification(ResendCodeRequest(pendingEmail))
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось отправить код"))
                                } catch (e: Exception) { setError(e.message ?: "Ошибка отправки кода") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "session_error" -> SessionErrorPage(globalError ?: "Не удалось связаться с сервером", onRetry = { page = "checking" }, onBack = ::clearSession)
                    "role_denied" -> RoleDeniedPage(onBack = ::clearSession)
                    "dashboard" -> UserDashboard(
                        user = user,
                        profiles = profiles,
                        language = language,
                        onLanguage = ::setLanguage,
                        onScan = { scanCode = ""; product = null; navigate("scan") },
                        onHistory = { navigate("history") },
                        onPurchases = { navigate("purchases") },
                        onStatistics = { navigate("statistics") },
                        onSettings = { navigate("account") },
                        onLogout = {
                            scope.launch { runCatching { api.logout() }; clearSession() }
                        }
                    )
                    "seller" -> RetailSellerDashboard(
                        profile = activeProfile,
                        language = language,
                        onLanguage = ::setLanguage,
                        onScan = { scanCode = ""; product = null; navigate("seller_scan") },
                        onHistory = { navigate("history") },
                        onSales = { navigate("sales") },
                        onStatistics = { navigate("statistics") },
                        onSettings = { navigate("account") },
                        onLogout = {
                            scope.launch { runCatching { api.logout() }; clearSession() }
                        }
                    )
                    "scan", "seller_scan" -> ScanPage(
                        language = language,
                        api = api,
                        startCode = scanCode,
                        sellerMode = page == "seller_scan",
                        onBack = ::goBack,
                        onFound = { found ->
                            product = found
                            page = "product"
                        },
                        onError = { globalError = it }
                    )
                    "product" -> ProductPage(
                        language = language,
                        product = product,
                        loading = busy,
                        message = globalError,
                        sellerMode = activeProfile?.profileType == "retail_seller",
                        buyerConsent = buyerConsent,
                        onConsent = { buyerConsent = it },
                        onBack = ::goBack,
                        onSell = { buyerNameValue, buyerPhoneValue ->
                            val code = product?.str("code_value") ?: ""
                            scope.launch {
                                busy = true
                                try {
                                    val request = SellRequest(
                                        code = code,
                                        buyer_name = if (buyerConsent) buyerNameValue.takeIf { it.isNotBlank() } else null,
                                        buyer_phone = if (buyerConsent) buyerPhoneValue.takeIf { it.isNotBlank() } else null
                                    )
                                    val response = api.registerSale(request)
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать продажу"))
                                    globalError = response.body()?.message ?: "Продажа зарегистрирована"
                                    page = "seller"
                                } catch (e: Exception) { globalError = e.message ?: "Ошибка регистрации продажи" }
                                finally { busy = false }
                            }
                        },
                        onPurchase = {
                            val code = product?.str("code_value") ?: ""
                            scope.launch {
                                busy = true
                                try {
                                    val response = api.confirmPurchase(PurchaseRequest(code))
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось подтвердить покупку"))
                                    globalError = response.body()?.message ?: tr(language, "Purchase confirmed")
                                    val scan = api.scan(ScanRequest(code))
                                    if (scan.isSuccessful) product = scan.body()?.getAsJsonObject("product") ?: product
                                } catch (e: Exception) { globalError = e.message ?: "Ошибка подтверждения покупки" }
                                finally { busy = false }
                            }
                        }
                    )
                    "seller_result" -> SellerResultPage(
                        language = language,
                        product = product,
                        busy = busy,
                        error = globalError,
                        onBack = ::goBack,
                        onSell = { buyerNameValue, buyerPhoneValue ->
                            val code = product?.str("code_value") ?: ""
                            scope.launch {
                                busy = true
                                try {
                                    val request = SellRequest(
                                        code = code,
                                        buyer_name = if (buyerConsent) buyerNameValue.takeIf { it.isNotBlank() } else null,
                                        buyer_phone = if (buyerConsent) buyerPhoneValue.takeIf { it.isNotBlank() } else null
                                    )
                                    val response = api.registerSale(request)
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать продажу"))
                                    globalError = response.body()?.message ?: "Продажа зарегистрирована"
                                    page = "seller"
                                } catch (e: Exception) { globalError = e.message ?: "Ошибка регистрации продажи" }
                                finally { busy = false }
                            }
                        },
                        buyerConsent = buyerConsent,
                        onConsent = { buyerConsent = it }
                    )
                    "history" -> HistoryPage(
                        language = language,
                        api = api,
                        purchasesOnly = false,
                        scanFilter = "all",
                        onBack = ::goBack
                    )
                    "purchases" -> HistoryPage(
                        language = language,
                        api = api,
                        purchasesOnly = true,
                        onBack = ::goBack
                    )
                    "sales" -> SalesHistoryPage(language, api, ::goBack)
                    "scan_found" -> HistoryPage(language, api, purchasesOnly = false, scanFilter = "found", onBack = ::goBack)
                    "scan_not_found" -> HistoryPage(language, api, purchasesOnly = false, scanFilter = "not_found", onBack = ::goBack)
                    "scan_recent" -> HistoryPage(language, api, purchasesOnly = false, scanFilter = "recent", onBack = ::goBack)
                    "statistics" -> StatisticsPage(language, api, ::goBack) { target -> navigate(target) }
                    "account" -> AccountSettingsPage(language, api, ::goBack) { updated -> user = updated }
                    else -> SessionErrorPage("Экран пока не реализован", onRetry = { page = "dashboard" }, onBack = ::goBack)
                }
            }
        }
    }
}

@Composable
private fun LandingPage(
    language: String,
    authenticated: Boolean,
    onLanguageChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onProfile: () -> Unit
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
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.QrCodeScanner, tr(language, "QR Verification"), tr(language, "Verify products instantly"), Blue, Modifier.weight(1f))
                LandingFeatureCard(Icons.Default.Verified, tr(language, "Product Trust"), tr(language, "Reliable product information"), Teal, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.Factory, tr(language, "For Manufacturers"), tr(language, "Manage products and QR codes"), Purple, Modifier.weight(1f))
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
    onForgotPassword: (String, (Boolean) -> Unit, (String) -> Unit, (String) -> Unit) -> Unit,
    onSubmit: (String, String, (String) -> Unit, (Boolean) -> Unit) -> Unit
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf<String?>(null) }
    var resetSuccess by remember { mutableStateOf<String?>(null) }
    var resetBusy by remember { mutableStateOf(false) }
    AuthFrame(
        title = tr(language, "Welcome back"),
        subtitle = tr(language, "Sign in to your TMDealer account"),
        onBack = onBack
    ) {
        OutlinedTextField(login, { login = it; error = null }, label = { Text(tr(language, "Email or username")) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        PasswordInputField(password, { password = it; error = null }, tr(language, "Password"))
        TextButton(
            onClick = {
                resetEmail = login.takeIf { it.contains("@") } ?: ""
                resetError = null
                resetSuccess = null
                showForgotDialog = true
            },
            modifier = Modifier.align(Alignment.End),
            enabled = !busy
        ) { Text(tr(language, "Forgot password?")) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        Button(
            onClick = {
                if (login.isBlank() || password.isBlank()) error = "Введите email/имя пользователя и пароль."
                else onSubmit(login, password, { error = it }, { busy = it })
            },
            enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(tr(language, "Sign In"), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
            Text(tr(language, "Don't have an account? Create one"))
        }
    }
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!resetBusy) showForgotDialog = false },
            title = { Text(tr(language, "Forgot password?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr(language, "Enter your account email. We will send a password reset link if the account is eligible."))
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it; resetError = null; resetSuccess = null },
                        label = { Text(tr(language, "Email address")) },
                        singleLine = true,
                        enabled = !resetBusy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    resetError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                    resetSuccess?.let { Text(it, color = Teal, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !resetBusy && resetSuccess == null,
                    onClick = {
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(resetEmail.trim()).matches()) {
                            resetError = tr(language, "Enter a valid email address.")
                        } else {
                            onForgotPassword(resetEmail.trim(), { resetBusy = it }, { resetError = it }, { resetSuccess = it })
                        }
                    }
                ) {
                    if (resetBusy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(tr(language, "Send reset link"))
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!resetBusy) showForgotDialog = false }) {
                    Text(tr(language, "Back to sign in"))
                }
            }
        )
    }
}

@Composable
private fun RegisterPage(
    language: String,
    onBack: () -> Unit,
    onSubmit: (String, String, String, String, String, String, (Boolean) -> Unit, (String) -> Unit) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AuthFrame(tr(language, "Create account"), tr(language, "Register your TMDealer account"), onBack) {
        OutlinedTextField(fullName, { fullName = it }, label = { Text(tr(language, "Full name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(username, { username = it }, label = { Text(tr(language, "Username")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text(tr(language, "Email address")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(phone, { phone = it }, label = { Text(tr(language, "Phone number")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        PasswordInputField(password, { password = it }, tr(language, "Password (minimum 12 characters)"))
        PasswordInputField(confirm, { confirm = it }, tr(language, "Confirm password"))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onSubmit(fullName, username, email, phone, password, confirm, { busy = it }, { error = it }) },
            enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(tr(language, "Create account"))
        }
    }
}

@Composable
private fun VerifyPage(
    language: String,
    email: String,
    onBack: () -> Unit,
    onVerify: (String, (Boolean) -> Unit, (String) -> Unit) -> Unit,
    onResend: ((Boolean) -> Unit, (String) -> Unit) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AuthFrame(tr(language, "Verify your email"), "Код отправлен на $email", onBack) {
        OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6); error = null },
            label = { Text(tr(language, "Verification code")) }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onVerify(code, { busy = it }, { error = it }) },
            enabled = !busy && code.length == 6, modifier = Modifier.fillMaxWidth()) {
            Text(tr(language, "Verify Email"))
        }
        TextButton(onClick = { onResend({ busy = it }, { error = it }) }) {
            Text(tr(language, "Resend verification code"))
        }
    }
}

@Composable
private fun AuthFrame(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE7F0FF), Color(0xFFF8FAFF), Color(0xFFE9FBF5))))
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        BrandLogo()
        Text(title, color = Navy, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Muted)
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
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
    onHistory: () -> Unit,
    onPurchases: () -> Unit,
    onStatistics: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BrandLogo()
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguagePicker(language, onLanguage)
                IconButton(onClick = onSettings) { Icon(Icons.Default.Person, "Account settings", tint = Navy, modifier = Modifier.size(25.dp)) }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Sign out", tint = Navy, modifier = Modifier.size(25.dp)) }
            }
        }
        Text(tr(language, "Welcome to TMDealer"), color = Navy, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(user?.fullName ?: user?.username ?: "TMDealer", color = Muted, fontSize = 16.sp)
            val displayRole = if (profiles.any { it.profileType.equals("retail_seller", ignoreCase = true) && it.status.equals("approved", ignoreCase = true) }) {
                tr(language, "Retail Seller role")
            } else {
                tr(language, "User role")
            }
            Text("· $displayRole", color = Blue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), shadowElevation = 1.dp) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(user?.email ?: "", color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(tr(language, "Customer account"), color = Muted, fontSize = 12.sp)
                }
            }
        }
        Text("Сканируйте QR-код товара для проверки информации и подлинности.", color = Muted, fontSize = 15.sp, lineHeight = 23.sp)
        DashboardAction(Icons.Default.QrCodeScanner, tr(language, "Scan QR Code"), tr(language, "Verify a product"), onScan)
        DashboardAction(Icons.Default.History, tr(language, "Scan History"), tr(language, "View your recent activity"), onHistory)
        DashboardAction(Icons.Default.History, tr(language, "My purchases"), tr(language, "View products you confirmed buying"), onPurchases)
        DashboardAction(Icons.Default.BarChart, tr(language, "Statistics"), tr(language, "Review account statistics"), onStatistics)
    }
}

@Composable
private fun RetailSellerDashboard(
    profile: BusinessProfile?,
    language: String,
    onLanguage: (String) -> Unit,
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onSales: () -> Unit,
    onStatistics: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BrandLogo()
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguagePicker(language, onLanguage)
                IconButton(onClick = onSettings) { Icon(Icons.Default.Person, "Account settings", tint = Navy) }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Sign out", tint = Navy) }
            }
        }
        Text(tr(language, "Retail Seller workspace"), color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text(profile?.companyName.orEmpty(), color = Muted)
        DashboardAction(Icons.Default.QrCodeScanner, tr(language, "Register Sale"), "Проверить QR-код и зарегистрировать продажу", onScan)
        DashboardAction(Icons.Default.History, tr(language, "Scan History"), tr(language, "View your recent activity"), onHistory)
        DashboardAction(Icons.Default.History, "История продаж", "Зарегистрированные продажи этого продавца", onSales)
        DashboardAction(Icons.Default.BarChart, tr(language, "Statistics"), tr(language, "Review account statistics"), onStatistics)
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
    onFound: (JsonObject) -> Unit,
    onError: (String) -> Unit
) {
    var code by remember { mutableStateOf(startCode) }
    var busy by remember { mutableStateOf(false) }
    var lastSubmittedCode by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun submitCode(raw: String) {
        if (busy) return
        val normalized = runCatching { normalizeQrPayload(raw) }.getOrElse {
            onError(it.message ?: "Некорректный QR-код")
            return
        }
        if (normalized.isBlank() || normalized == lastSubmittedCode) return
        lastSubmittedCode = normalized
        code = raw
        busy = true
        scope.launch {
            try {
                val response = api.scan(ScanRequest(normalized))
                val body = response.body()
                if (!response.isSuccessful || body?.get("success")?.asBoolean != true || body.get("found")?.asBoolean != true) {
                    throw IllegalStateException(response.failureMessage("Товар не найден"))
                }
                val item = body.getAsJsonObject("product") ?: throw IllegalStateException("Сервер не вернул сведения о товаре")
                onFound(item)
            } catch (e: Exception) {
                lastSubmittedCode = ""
                onError(e.message ?: "Ошибка проверки товара")
            } finally { busy = false }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr(language, "Scan Product QR"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(tr(language, "Point your camera at a TMDealer product QR code."), color = Muted)
        QrCameraScanner(Modifier.fillMaxWidth(), onCodeDetected = { value ->
            if (!busy) submitCode(value)
        })
        OutlinedTextField(code, { code = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "QR code")) }, singleLine = true)
        // Buyer QR scans are submitted automatically by QrCameraScanner.
        // Keep manual submission only for Retail Seller as a fallback.
        if (sellerMode) {
            Button(
                onClick = { submitCode(code) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !busy && code.isNotBlank()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(tr(language, "Register Sale"))
            }
        }
    }
}

@Composable
private fun ProductPage(
    language: String,
    product: JsonObject?,
    loading: Boolean,
    message: String?,
    sellerMode: Boolean,
    buyerConsent: Boolean,
    onConsent: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSell: (String, String) -> Unit,
    onPurchase: () -> Unit
) {
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    val imageUrl = product?.str("primary_image_url")
        ?: product?.getAsJsonArray("image_urls")?.firstOrNull()?.let { runCatching { it.asString }.getOrNull() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, null, tint = Teal, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(9.dp))
            Text(tr(language, "Product verified"), color = Teal, fontWeight = FontWeight.Bold)
        }
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = product?.str("product_name") ?: "Product image",
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 340.dp),
                contentScale = ContentScale.Fit
            )
        }
        Text(product?.str("product_name") ?: "Товар", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        message?.let { Text(it, color = if (it.contains("ошиб", ignoreCase = true) || it.contains("не удалось", ignoreCase = true)) MaterialTheme.colorScheme.error else Teal) }
        ProductInfoField(tr(language, "Manufacturer"), product?.str("manufacturer_name"))
        ProductInfoField(tr(language, "Category"), product?.str("category_name"))
        ProductInfoField(tr(language, "Model"), product?.str("model"))
        ProductInfoField(tr(language, "Country of origin"), product?.str("country_of_origin"))
        ProductInfoField(tr(language, "Description"), product?.str("description"))
        ProductInfoField(tr(language, "QR code"), product?.str("code_value"))
        val isSold = product?.get("is_sold")?.asBoolean == true
        val isPurchased = product?.get("is_purchased")?.asBoolean == true
        if (isSold) {
            Text(if (isPurchased) "Покупка уже подтверждена этим аккаунтом." else "Этот QR-код уже использован.", color = Muted)
        } else if (sellerMode) {
            Text(tr(language, "Register a sale"), color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = buyerConsent, onCheckedChange = onConsent)
                Text(tr(language, "Buyer agrees to share contact details"), color = Navy, fontSize = 13.sp)
            }
            if (buyerConsent) {
                OutlinedTextField(buyerName, { buyerName = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer name (optional)")) }, singleLine = true)
                OutlinedTextField(buyerPhone, { buyerPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer phone (optional)")) }, singleLine = true)
            }
            Button(onClick = { onSell(buyerName, buyerPhone) }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(tr(language, "Register Sale"))
            }
        } else {
            Button(onClick = onPurchase, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(tr(language, "I bought this product"))
            }
        }
        Text("Регистрация кода в системе сама по себе не гарантирует физическую подлинность товара.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SellerResultPage(
    language: String,
    product: JsonObject?,
    busy: Boolean,
    error: String?,
    buyerConsent: Boolean,
    onConsent: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSell: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Text(product?.str("product_name") ?: "Товар", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        ProductInfoField(tr(language, "QR code"), product?.str("code_value"))
        Text(tr(language, "Register a sale"), color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = buyerConsent, onCheckedChange = onConsent)
            Text(tr(language, "Buyer agrees to share contact details"), color = Navy, fontSize = 13.sp)
        }
        if (buyerConsent) {
            OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer name (optional)")) }, singleLine = true)
            OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr(language, "Buyer phone (optional)")) }, singleLine = true)
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onSell(name, phone) }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(tr(language, "Register Sale"))
        }
    }
}

@Composable
private fun HistoryPage(language: String, api: ApiService, purchasesOnly: Boolean, scanFilter: String = "all", onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<JsonObject>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(true) }
    LaunchedEffect(purchasesOnly, scanFilter) {
        try {
            val loaded = mutableListOf<JsonObject>()
            var offset = 0
            while (true) {
                val response = api.history(limit = 100, offset = offset)
                val body = response.body()
                if (!response.isSuccessful || body?.get("success")?.asBoolean != true) {
                    throw IllegalStateException(response.failureMessage("Не удалось загрузить историю"))
                }
                val rows = body.getAsJsonArray("items") ?: JsonArray()
                val batch = rows.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
                loaded.addAll(batch)
                if (batch.size < 100) break
                offset += batch.size
            }
            items = when {
                purchasesOnly -> loaded.filter { it.str("purchased_at") != null }
                scanFilter == "found" -> loaded.filter { it.str("result") == "found" }
                scanFilter == "not_found" -> loaded.filter { it.str("result") == "not_found" }
                else -> loaded
            }
        } catch (e: Exception) { error = e.message ?: "Ошибка загрузки истории" }
        finally { busy = false }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(
                when {
                    purchasesOnly -> tr(language, "My purchases")
                    scanFilter == "found" -> "Найденные товары"
                    scanFilter == "not_found" -> "Не найденные товары"
                    scanFilter == "recent" -> "Последние сканирования"
                    else -> tr(language, "Scan History")
                }, color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!busy && error == null && items.isEmpty()) Text(if (purchasesOnly) "Подтверждённых покупок пока нет." else tr(language, "No scan history yet."), color = Muted)
        items.forEach { item ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.str("product_name") ?: item.str("code_value") ?: "Товар", color = Navy, fontWeight = FontWeight.Bold)
                    ProductInfoField(tr(language, "Model"), item.str("model"))
                    ProductInfoField(tr(language, "Manufacturer"), item.str("manufacturer_name"))
                    ProductInfoField("Дата", item.str(if (purchasesOnly) "purchased_at" else "scanned_at"))
                    Text(item.str("result") ?: if (item.get("is_purchased")?.asBoolean == true) "Покупка подтверждена" else "", color = Teal, fontSize = 12.sp)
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
            val loaded = mutableListOf<JsonObject>()
            var offset = 0
            while (true) {
                val response = api.sales(limit = 100, offset = offset)
                val body = response.body()
                if (!response.isSuccessful || body?.get("success")?.asBoolean != true) {
                    throw IllegalStateException(response.failureMessage("Не удалось загрузить историю продаж"))
                }
                val rows = body.getAsJsonArray("items") ?: JsonArray()
                val batch = rows.mapNotNull { runCatching { it.asJsonObject }.getOrNull() }
                loaded.addAll(batch)
                if (batch.size < 100) break
                offset += batch.size
            }
            items = loaded
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки истории продаж"
        } finally {
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("История продаж", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (!busy && error == null && items.isEmpty()) Text("Зарегистрированных продаж пока нет.", color = Muted)
        items.forEach { item ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(item.str("product_name") ?: item.str("code_value") ?: "Товар", color = Navy, fontWeight = FontWeight.Bold)
                    ProductInfoField(tr(language, "Model"), item.str("model"))
                    ProductInfoField(tr(language, "Manufacturer"), item.str("manufacturer_name"))
                    ProductInfoField(tr(language, "Category"), item.str("category_name"))
                    ProductInfoField("QR-код", item.str("code_value"))
                    ProductInfoField("Дата продажи", item.str("sold_at"))
                    ProductInfoField("Покупатель", item.str("buyer_name"))
                    ProductInfoField("Телефон покупателя", item.str("buyer_phone"))
                }
            }
        }
    }
}

@Composable
private fun StatisticsPage(language: String, api: ApiService, onBack: () -> Unit, onMetricClick: (String) -> Unit) {
    var stats by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        try {
            val response = api.statistics()
            val body = response.body()
            if (!response.isSuccessful || body?.get("success")?.asBoolean != true) throw IllegalStateException(response.failureMessage("Не удалось загрузить статистику"))
            stats = body.getAsJsonObject("statistics") ?: body
        } catch (e: Exception) { error = e.message ?: "Ошибка загрузки статистики" }
        finally { busy = false }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr(language, "Statistics"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        stats?.let { s ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(tr(language, "Total scans"), s.str("total_scans") ?: "0", Modifier.weight(1f)) { onMetricClick("history") }
                MetricCard(tr(language, "Found"), s.str("found_scans") ?: "0", Modifier.weight(1f)) { onMetricClick("scan_found") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(tr(language, "Not found"), s.str("not_found_scans") ?: "0", Modifier.weight(1f)) { onMetricClick("scan_not_found") }
                MetricCard(tr(language, "Last scan"), s.str("last_scanned_at") ?: "—", Modifier.weight(1f)) { onMetricClick("scan_recent") }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Text(value, color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun SessionErrorPage(message: String, onRetry: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(48.dp))
        Text("Сессия сохранена", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, textAlign = TextAlign.Center)
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Повторить") }
        TextButton(onClick = onBack) { Text("Вернуться на главную") }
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
            "Мобильное приложение предназначено только для пользователей и розничных продавцов. Для Dealer и Manufacturer используйте веб-платформу TMDealer.",
            color = Muted, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Вернуться на главную") }
    }
}

@Composable
private fun AccountSettingsPage(
    language: String,
    api: ApiService,
    onBack: () -> Unit,
    onUpdated: (AccountUser) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var emailCode by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun applySnapshot(body: JsonObject) {
        val account = body.getAsJsonObject("user") ?: throw IllegalStateException("Сервер не вернул данные аккаунта")
        fullName = account.str("full_name") ?: ""
        username = account.str("username") ?: ""
        email = account.str("email") ?: ""
        phone = account.str("phone") ?: ""
        role = account.str("role") ?: ""
        status = account.str("status") ?: ""
        onUpdated(account.accountUser())
    }

    LaunchedEffect(Unit) {
        try {
            val response = api.account()
            val body = response.body()
            if (!response.isSuccessful || body?.get("success")?.asBoolean != true) {
                throw IllegalStateException(response.failureMessage("Не удалось загрузить настройки аккаунта"))
            }
            applySnapshot(body)
        } catch (e: Exception) {
            error = e.message ?: "Ошибка загрузки настроек"
        } finally {
            loading = false
        }
    }

    fun submit(action: String, values: Map<String, String>) {
        scope.launch {
            saving = true
            error = null
            notice = null
            try {
                val request = JsonObject().apply {
                    addProperty("action", action)
                    values.forEach { (key, value) -> addProperty(key, value) }
                }
                val response = api.accountAction(request)
                val body = response.body()
                if (!response.isSuccessful || body?.get("success")?.asBoolean != true) {
                    throw IllegalStateException(response.failureMessage("Не удалось сохранить изменения"))
                }
                notice = body.str("message") ?: "Изменения сохранены"
                if (body.getAsJsonObject("user") != null) applySnapshot(body)
                if (action == "change_password") {
                    currentPassword = ""; newPassword = ""; confirmPassword = ""
                }
                if (action == "request_email_change") newEmail = ""
                if (action == "confirm_email_change") emailCode = ""
            } catch (e: Exception) {
                error = e.message ?: "Ошибка выполнения запроса"
            } finally {
                saving = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr(language, "Account settings"), color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        if (loading) CircularProgressIndicator()
        else {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            notice?.let { Text(it, color = Teal, fontWeight = FontWeight.Medium) }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Информация аккаунта", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    AccountReadOnlyField("Имя пользователя", username)
                    AccountReadOnlyField("Email", email)
                    AccountReadOnlyField("Тип аккаунта", role)
                    AccountReadOnlyField("Статус", status)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Личные данные", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    OutlinedTextField(fullName, { fullName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Полное имя") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Телефон") }, singleLine = true)
                    Button(onClick = { submit("update_profile", mapOf("full_name" to fullName.trim(), "phone" to phone.trim())) }, enabled = !saving && fullName.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Сохранить профиль") }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Изменить пароль", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    PasswordInputField(currentPassword, { currentPassword = it }, "Текущий пароль")
                    PasswordInputField(newPassword, { newPassword = it }, "Новый пароль (минимум 12 символов)")
                    PasswordInputField(confirmPassword, { confirmPassword = it }, "Подтвердите новый пароль")
                    Button(onClick = { submit("change_password", mapOf("current_password" to currentPassword, "new_password" to newPassword, "confirm_password" to confirmPassword)) }, enabled = !saving && currentPassword.isNotBlank() && newPassword.length >= 12 && newPassword == confirmPassword, modifier = Modifier.fillMaxWidth()) { Text("Изменить пароль") }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Изменить Email", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    OutlinedTextField(newEmail, { newEmail = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Новый Email") }, singleLine = true)
                    Button(onClick = { submit("request_email_change", mapOf("new_email" to newEmail.trim())) }, enabled = !saving && newEmail.contains("@"), modifier = Modifier.fillMaxWidth()) { Text("Отправить код подтверждения") }
                    OutlinedTextField(emailCode, { emailCode = it.filter(Char::isDigit).take(6) }, modifier = Modifier.fillMaxWidth(), label = { Text("Код из Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Button(onClick = { submit("confirm_email_change", mapOf("email_code" to emailCode.trim())) }, enabled = !saving && emailCode.length == 6, modifier = Modifier.fillMaxWidth()) { Text("Подтвердить новый Email") }
                }
            }
        }
        if (saving) CircularProgressIndicator()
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
