package com.tmdealer.android

import android.os.Bundle
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tmdealer.android.data.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

private val Navy = Color(0xFF10234B)
private val Blue = Color(0xFF0866D7)
private val Green = Color(0xFF20BF63)
private val Muted = Color(0xFF64748B)
private val Pale = Color(0xFFF4F7FC)
private val Teal = Color(0xFF0D9B83)
private val Purple = Color(0xFF8755D9)
private val Orange = Color(0xFFE18A25)
private val PageBg = Color(0xFFF5F8FC)


private fun <T> Response<T>.failureMessage(fallback: String): String {
    val raw = try { errorBody()?.string() } catch (_: Exception) { null }
    val serverMessage = try {
        raw?.let { JSONObject(it).optString("message").takeIf { value -> value.isNotBlank() } }
    } catch (_: Exception) { null }
    return serverMessage ?: "$fallback (HTTP ${code()})"
}

private val LocalAppLanguage = staticCompositionLocalOf { "ru" }
private val translations = mapOf(
    "PRODUCT IDENTIFICATION PLATFORM" to listOf("PRODUCT IDENTIFICATION PLATFORM", "ПЛАТФОРМА ИДЕНТИФИКАЦИИ ПРОДУКЦИИ", "ÖNÜM ÖZLEŞDIRIŞ PLATFORMASY"),
    "Trust Every Product" to listOf("Trust Every Product", "Доверяйте каждому товару", "Her önüme ynanyň"),
    "Verify with TMDealer" to listOf("Verify with TMDealer", "Проверяйте с TMDealer", "TMDealer bilen barlaň"),
    "Identify products, verify authenticity and connect manufacturers with customers through one simple platform." to listOf("Identify products, verify authenticity and connect manufacturers with customers through one simple platform.", "Идентифицируйте товары, проверяйте подлинность и связывайте производителей с покупателями на одной платформе.", "Önümleri anyklaň, hakykylygyny barlaň we öndürijileri müşderiler bilen bir platformada birleşdiriň."),
    "QR Verification" to listOf("QR Verification", "Проверка QR-кода", "QR barlagy"),
    "Verify products instantly" to listOf("Verify products instantly", "Проверяйте товары мгновенно", "Önümleri dessine barlaň"),
    "Product Trust" to listOf("Product Trust", "Доверие к продукции", "Önüme ynam"),
    "Reliable product information" to listOf("Reliable product information", "Достоверная информация о товаре", "Önüm barada ygtybarly maglumat"),
    "For Manufacturers" to listOf("For Manufacturers", "Для производителей", "Öndürijiler üçin"),
    "Easy to Use" to listOf("Easy to Use", "Простота использования", "Ulanmak aňsat"),
    "Everything in one app" to listOf("Everything in one app", "Всё в одном приложении", "Hemmesi bir programmada"),
    "Sign In" to listOf("Sign In", "Войти", "Giriş"),
    "Welcome back" to listOf("Welcome back", "С возвращением", "Täzeden hoş geldiňiz"),
    "Sign in to your TMDealer account" to listOf("Sign in to your TMDealer account", "Войдите в аккаунт TMDealer", "TMDealer hasabyňyza giriň"),
    "Email or username" to listOf("Email or username", "Email или имя пользователя", "Email ýa-da ulanyjy ady"),
    "Password" to listOf("Password", "Пароль", "Açar söz"),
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
    "My Account" to listOf("My Account", "Мой аккаунт", "Meniň hasabym"),
    "Welcome to TMDealer" to listOf("Welcome to TMDealer", "Добро пожаловать в TMDealer", "TMDealer-e hoş geldiňiz"),
    "Customer account" to listOf("Customer account", "Аккаунт пользователя", "Ulanyjy hasaby"),
    "Scan QR Code" to listOf("Scan QR Code", "Сканировать QR-код", "QR kody skanirle"),
    "Verify a product" to listOf("Verify a product", "Проверить товар", "Önümi barla"),
    "Scan History" to listOf("Scan History", "История сканирований", "Skan taryhy"),
    "View your recent activity" to listOf("View your recent activity", "Последние действия", "Soňky hereketler"),
    "Statistics" to listOf("Statistics", "Статистика", "Statistika"),
    "Review account statistics" to listOf("Review account statistics", "Просмотр статистики аккаунта", "Hasap statistikasyny gör"),
    "Account settings" to listOf("Account settings", "Настройки аккаунта", "Hasap sazlamalary"),
    "Sign Out" to listOf("Sign Out", "Выйти", "Hasapdan çyk"),
    "QR verification" to listOf("QR verification", "Проверка QR-кода", "QR barlagy"),
    "Product details" to listOf("Product details", "Информация о товаре", "Önüm maglumatlary"),
    "Product verified" to listOf("Product verified", "Товар найден в TMDealer", "Önüm TMDealer-de tapyldy"),
    "Scan Product QR" to listOf("Scan Product QR", "Сканирование QR-кода товара", "Önümiň QR koduny skanirle"),
    "Point your camera at a TMDealer product QR code." to listOf("Point your camera at a TMDealer product QR code.", "Наведите камеру на QR-код товара TMDealer.", "Kamerany TMDealer önüm QR koduna gönükdiriň."),
    "Allow Camera" to listOf("Allow Camera", "Разрешить камеру", "Kamera rugsat ber"),
    "Try scanning again" to listOf("Try scanning again", "Повторить сканирование", "Täzeden skanirle"),
    "Scan Another Product" to listOf("Scan Another Product", "Сканировать другой товар", "Başga önümi skanirle"),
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
    "Retry" to listOf("Retry", "Повторить", "Gaýtadan synanyş")
)
@Composable private fun tr(value: String): String {
    val index = when (LocalAppLanguage.current) { "en" -> 0; "tk" -> 2; else -> 1 }
    return translations[value]?.get(index) ?: value
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.WHITE
        window.navigationBarColor = AndroidColor.WHITE
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true
        val store = SecureTokenStore(this)
        ApiClient.accessToken = store.read()
        setContent { TMDealerApp(store) }
    }
}

private enum class Page { HOME, LOGIN, REGISTER, VERIFY, CHECKING, SESSION_ERROR, DASHBOARD, SCAN, PRODUCT, HISTORY, STATS }

@Composable
private fun TMDealerApp(store: SecureTokenStore) {
    val context = LocalContext.current
    val api = remember { ApiClient.service }
    val navStack = remember {
        mutableStateListOf<String>().apply {
            add("home")
            if (ApiClient.accessToken != null) add("checking")
        }
    }
    val page = navStack.last()
    var user by remember { mutableStateOf<LoginUser?>(null) }
    var language by remember {
        mutableStateOf(context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .getString("language", "ru") ?: "ru")
    }
    var pendingEmail by remember { mutableStateOf("") }
    var sessionError by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    fun setLanguage(value: String) {
        language = value
        context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .edit().putString("language", value).apply()
    }
    fun navigate(destination: String) { navStack.add(destination) }
    fun replacePage(destination: String) { navStack[navStack.lastIndex] = destination }
    fun goBack() { if (navStack.size > 1) navStack.removeAt(navStack.lastIndex) }
    fun logout() {
        scopeLaunchLogout(api, store) { user = null; navStack.clear(); navStack.add("home") }
    }
    BackHandler(enabled = navStack.size > 1) { goBack() }

    LaunchedEffect(page) {
        if (page == "checking" && ApiClient.accessToken != null) {
            try {
                val response = api.me()
                val json = response.body()
                val account = json?.getAsJsonObject("user")
                if (!response.isSuccessful || json?.get("success")?.asBoolean != true || account == null) {
                    throw IllegalStateException(response.failureMessage("Не удалось восстановить сессию"))
                }
                val role = account.get("role")?.asString ?: "user"
                if (role != "user") throw IllegalStateException("Мобильное приложение предназначено для User и Retail Seller.")
                user = account.toLoginUser()
                replacePage("dashboard")
            } catch (e: Exception) {
                if (e is retrofit2.HttpException && e.code() in listOf(401, 403)) {
                    ApiClient.accessToken = null
                    store.clear()
                    user = null
                    replacePage("home")
                } else {
                    sessionError = e.message ?: "Нет соединения с сервером"
                    replacePage("session_error")
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, secondary = Teal, background = Pale, surface = Color.White,
            onPrimary = Color.White, onBackground = Navy, onSurface = Navy),
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp))
    ) {
        CompositionLocalProvider(LocalAppLanguage provides language) {
            Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Pale) {
                when (page) {
                    "home" -> LandingPage(language, user != null, { setLanguage(it) },
                        { navigate("login") }, { if (user != null) navigate("dashboard") else navigate("login") })
                    "login" -> LoginPage(
                        onBack = { goBack() }, onRegister = { navigate("register") },
                        loadingText = message,
                        onSubmit = { login, password, setError, setBusy ->
                            setBusy(true); message = ""
                            scope.launch {
                                try {
                                    val response = api.login(LoginRequest(login.trim(), password))
                                    val body = response.body()
                                    if (!response.isSuccessful) throw IllegalStateException(response.failureMessage("Ошибка авторизации"))
                                    if (body?.success != true || body.accessToken.isNullOrBlank() || body.user == null) {
                                        throw IllegalStateException(body?.message ?: "Сервер не вернул токен авторизации")
                                    }
                                    if (body.user.role != "user") throw IllegalStateException("Для этой роли используйте веб-платформу TMDealer.")
                                    ApiClient.accessToken = body.accessToken
                                    store.save(body.accessToken)
                                    user = body.user
                                    replacePage("dashboard")
                                } catch(e: Exception) { setError(e.message ?: "Не удалось выполнить вход") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "register" -> RegisterPage(
                        onBack = { goBack() },
                        onSubmit = { fullName, username, email, phone, password, confirm, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    if (password.length < 12) throw IllegalArgumentException("Пароль должен содержать не менее 12 символов")
                                    if (password != confirm) throw IllegalArgumentException("Пароли не совпадают")
                                    val response = api.register(RegisterRequest(fullName.trim(), username.trim(), email.trim(), phone.trim().ifBlank { null }, password, confirm))
                                    if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.failureMessage("Не удалось зарегистрировать аккаунт"))
                                    pendingEmail = email.trim()
                                    replacePage("verify")
                                } catch(e: Exception) { setError(e.message ?: "Ошибка регистрации") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "verify" -> VerifyPage(
                        email = pendingEmail, onBack = { goBack() },
                        onVerify = { code, setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val r = api.verifyEmail(VerifyEmailRequest(pendingEmail, code))
                                    if (!r.isSuccessful || r.body()?.success != true) throw IllegalStateException(r.failureMessage("Код неверный или истёк"))
                                    replacePage("login")
                                } catch(e: Exception) { setError(e.message ?: "Ошибка подтверждения") }
                                finally { setBusy(false) }
                            }
                        },
                        onResend = { setBusy, setError ->
                            setBusy(true)
                            scope.launch {
                                try {
                                    val r = api.resendVerification(ResendCodeRequest(pendingEmail))
                                    if (!r.isSuccessful || r.body()?.success != true) throw IllegalStateException(r.failureMessage("Не удалось отправить код"))
                                    message = r.body()?.message ?: "Новый код отправлен"
                                } catch(e: Exception) { setError(e.message ?: "Ошибка отправки кода") }
                                finally { setBusy(false) }
                            }
                        }
                    )
                    "session_error" -> Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(48.dp))
                        Text(tr("Your session is saved"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(sessionError ?: "Нет подключения. Попробуйте ещё раз.", color = Muted, textAlign = TextAlign.Center)
                        Button(onClick = { replacePage("checking") }) { Text(tr("Retry")) }
                    }
                    "dashboard" -> DashboardPage(user, language, { setLanguage(it) },
                        onScan = { navigate("scan") }, onHistory = { navigate("history") },
                        onStats = { navigate("stats") }, onSettings = { message = "Настройки аккаунта доступны в веб-версии TMDealer." },
                        onLogout = { logout() })
                    "scan" -> ScanPage(api, false, { goBack() })
                    "product" -> CenterMessage("Product details")
                    "history" -> DataPage("Scan History", { api.history() }, { goBack() })
                    "stats" -> DataPage("Statistics", { api.statistics() }, { goBack() })
                    else -> CenterMessage("TMDealer")
                }
            }
        }
    }
}

private fun scopeLaunchLogout(api: ApiService, store: SecureTokenStore, done: () -> Unit) {
    ApiClient.accessToken = null
    store.clear()
    done()
}

private fun JsonObject.toLoginUser(): LoginUser = LoginUser(
    id = get("id")?.asLong ?: 0L,
    fullName = get("full_name")?.asString ?: "",
    username = get("username")?.asString ?: "",
    email = get("email")?.asString ?: "",
    phone = get("phone")?.takeUnless { it.isJsonNull }?.asString,
    role = get("role")?.asString ?: "user"
)

private fun <T> retrofit2.Response<T>.failureMessage(fallback: String): String {
    val raw = try { errorBody()?.string() } catch (_: Exception) { null }
    return runCatching { raw?.let { JSONObject(it).optString("message").takeIf(String::isNotBlank) } }.getOrNull()
        ?: "$fallback (HTTP ${code()})"
}


@Composable
private fun HomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Brand()
                TextButton(onClick = onLogin) { Text("Войти") }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFF6FBFF), Color(0xFFE5F3FF), Color(0xFFF0FAFF)))).padding(horizontal = 24.dp, vertical = 42.dp)
            ) {
                Text("НАЦИОНАЛЬНАЯ ЦИФРОВАЯ ПЛАТФОРМА", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(18.dp))
                Text("Подлинность товара — в одном сканировании", color = Navy, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(14.dp))
                Text("Проверка подлинности товаров и управление цифровой маркировкой. Защита потребителей. Прозрачный рынок. Доверие к оригинальной продукции.", color = Muted, fontSize = 16.sp, lineHeight = 24.sp)
                Spacer(Modifier.height(24.dp))
                Button(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text("Создать аккаунт") }
                OutlinedButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text("Войти в аккаунт") }
                Spacer(Modifier.height(10.dp))
                Text("TMDealer — доверие в каждой покупке", color = Blue, fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Column(Modifier.padding(22.dp)) {
                Text("Возможности платформы", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(14.dp))
                FeatureCard("01", "Проверка подлинности", "Убедитесь в оригинальности товара с помощью QR-кода за несколько секунд.")
                FeatureCard("02", "Управление продукцией", "Регистрация товаров и управление информацией о продукции.")
                FeatureCard("03", "Цифровая маркировка", "Уникальная цифровая идентификация каждой единицы продукции.")
                FeatureCard("04", "Бизнес-профили", "Управление компаниями и брендами в рамках одного аккаунта.")
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Color(0xFFEAF4FB)).padding(24.dp)) {
                Text("Единая цифровая среда", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(10.dp))
                Text("TMDealer объединяет производителей, дилеров и покупателей в единой системе идентификации продукции.", color = Muted, lineHeight = 24.sp)
            }
        }
        item { Text("© 2026 TMDealer · Национальная платформа цифровой маркировки", modifier = Modifier.fillMaxWidth().padding(24.dp), color = Muted, fontSize = 12.sp) }
    }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(id = R.drawable.tmdealer_logo), contentDescription = "TMDealer", modifier = Modifier.size(44.dp))
        Spacer(Modifier.width(9.dp))
        Text("TM", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Dealer", color = Blue, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun FeatureCard(number: String, title: String, description: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(18.dp)) {
            Text(number, color = Green, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(8.dp))
            Text(title, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun AuthFrame(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFEAF6FF), PageBg, Color.White)))
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Navy) }
        Brand()
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, color = Navy)
            Text("Войдите в свой аккаунт TMDealer", fontSize = 15.sp, color = Muted)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
        }
        Text("TMDealer — доверие в каждой покупке", color = Blue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DashboardScreen(
    user: LoginUser?,
    profiles: List<ProfileDto>,
    onScan: () -> Unit,
    onSeller: (ProfileDto) -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Brand()
            IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, contentDescription = "Выйти") }
        }
        Spacer(Modifier.height(24.dp))
        Text("Добро пожаловать", color = Muted)
        Text(user?.fullName ?: "TMDealer", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Green, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text("Проверка подлинности", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Отсканируйте QR-код товара и получите сведения о его регистрации в TMDealer.", color = Muted)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onScan, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Проверить товар")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Бизнес-профили", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Navy)
        profiles.filter { it.profileType == "retail_seller" }.forEach { profile ->
            Card(Modifier.fillMaxWidth().padding(top = 10.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(profile.companyName, fontWeight = FontWeight.Bold)
                    Text("Retail Seller · ${profile.status}", color = Muted, fontSize = 13.sp)
                    if (profile.status == "approved") Button(onClick = { onSeller(profile) }) { Text("Перейти в кабинет продавца") }
                }
            }
        }
        if (profiles.none { it.profileType == "retail_seller" }) {
            Text("Если вы розничный продавец, подайте заявку на бизнес-профиль через веб-аккаунт TMDealer.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun ScanScreen(code: String, onCodeChange: (String) -> Unit, loading: Boolean, onBack: () -> Unit, onCodeDetected: (String) -> Unit, onVerify: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
        Text("Проверка товара", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Наведите камеру на QR-код или введите его вручную. Сканирование не регистрирует покупку или продажу.", color = Muted)
        QrCameraScanner(modifier = Modifier.fillMaxWidth(), onCodeDetected = onCodeDetected)
        OutlinedTextField(code, onCodeChange, label = { Text("Код TMDealer") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = onVerify, modifier = Modifier.fillMaxWidth(), enabled = !loading && code.isNotBlank()) { Text(if (loading) "Проверка..." else "Проверить код") }
    }
}

@Composable
private fun SellerScreen(
    profile: ProfileDto?,
    code: String,
    onCodeChange: (String) -> Unit,
    consent: Boolean,
    onConsentChange: (Boolean) -> Unit,
    buyerName: String,
    onBuyerName: (String) -> Unit,
    buyerPhone: String,
    onBuyerPhone: (String) -> Unit,
    loading: Boolean,
    onScan: () -> Unit,
    onCameraScan: () -> Unit,
    onSell: () -> Unit,
    onBuyerMode: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Brand()
            TextButton(onClick = onBuyerMode) { Text("Режим покупателя") }
        }
        Text("Кабинет Retail Seller", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(profile?.companyName.orEmpty(), color = Muted)
        OutlinedTextField(code, onCodeChange, label = { Text("QR-код товара") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedButton(onClick = onCameraScan, modifier = Modifier.fillMaxWidth(), enabled = !loading) { Text("Сканировать камерой") }
        OutlinedButton(onClick = onScan, modifier = Modifier.fillMaxWidth(), enabled = !loading && code.isNotBlank()) { Text("Проверить введённый код") }
        HorizontalDivider()
        Text("Регистрация продажи", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = consent, onCheckedChange = onConsentChange)
            Text("Покупатель согласен оставить контактные данные")
        }
        if (consent) {
            OutlinedTextField(buyerName, onBuyerName, label = { Text("Имя покупателя (необязательно)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(buyerPhone, onBuyerPhone, label = { Text("Телефон покупателя (необязательно)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        Button(onClick = onSell, modifier = Modifier.fillMaxWidth(), enabled = !loading && code.isNotBlank()) { Text(if (loading) "Регистрация..." else "Продано — зарегистрировать продажу") }
        Text("Данные покупателя отправляются только при включённом согласии.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ProductScreen(product: ProductDto?, loading: Boolean, canPurchase: Boolean, onBack: () -> Unit, onPurchase: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Text("Код найден в TMDealer", color = Green, fontWeight = FontWeight.Bold)
        }
        Text(product?.productName ?: "Товар", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Navy)
        ProductField("Производитель", product?.manufacturerName)
        ProductField("Категория", product?.categoryName)
        ProductField("Модель", product?.model)
        ProductField("Страна происхождения", product?.countryOfOrigin)
        ProductField("Код маркировки", product?.codeValue)
        if (!canPurchase) {
            Text("Регистрация продажи доступна только в кабинете Retail Seller.", color = Muted)
        } else if (product?.isSold == true) {
            Text(if (product.isPurchased) "Покупка уже подтверждена этим аккаунтом." else "Этот QR-код уже использован.", color = Muted)
        } else {
            Button(onClick = onPurchase, modifier = Modifier.fillMaxWidth(), enabled = !loading) { Text("Я купил этот товар") }
        }
        Text("Регистрация кода в системе сама по себе не гарантирует физическую подлинность товара.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ProductField(label: String, value: String?) {
    if (!value.isNullOrBlank()) {
        Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(10.dp)).padding(14.dp)) {
            Text(label, color = Muted, fontSize = 12.sp)
            Text(value, color = Navy, fontWeight = FontWeight.SemiBold)
        }
    }
}
