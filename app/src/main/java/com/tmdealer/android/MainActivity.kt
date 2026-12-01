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
private val Muted = Color(0xFF526482)
private val PageBg = Color(0xFFF5F8FC)


private fun <T> Response<T>.failureMessage(fallback: String): String {
    val raw = try { errorBody()?.string() } catch (_: Exception) { null }
    val serverMessage = try {
        raw?.let { JSONObject(it).optString("message").takeIf { value -> value.isNotBlank() } }
    } catch (_: Exception) { null }
    return serverMessage ?: "$fallback (HTTP ${code()})"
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

private enum class Page { LOADING, HOME, LOGIN, REGISTER, VERIFY, DASHBOARD, SCAN, PRODUCT, SELLER }


@Composable
private fun TMDealerApp(store: SecureTokenStore) {
    val scope = rememberCoroutineScope()
    val api = remember { ApiClient.service }
    var page by remember { mutableStateOf(if (ApiClient.accessToken == null) Page.HOME else Page.LOADING) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var user by remember { mutableStateOf<LoginUser?>(null) }
    var profiles by remember { mutableStateOf<List<ProfileDto>>(emptyList()) }
    var activeProfile by remember { mutableStateOf<ProfileDto?>(null) }
    var productCode by remember { mutableStateOf("") }
    var product by remember { mutableStateOf<ProductDto?>(null) }
    var buyerConsent by remember { mutableStateOf(false) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }

    fun runRequest(action: suspend () -> Unit) {
        scope.launch {
            loading = true
            message = ""
            try { action() }
            catch (e: Exception) { message = e.message ?: "Не удалось выполнить запрос" }
            finally { loading = false }
        }
    }

    fun clearSession() {
        ApiClient.accessToken = null
        store.clear()
        user = null
        profiles = emptyList()
        activeProfile = null
        product = null
        page = Page.HOME
    }


    LaunchedEffect(Unit) {
        if (ApiClient.accessToken != null) {
            try {
                val meResponse = api.me()
                val restoredUser = meResponse.body()?.user
                if (!meResponse.isSuccessful || meResponse.body()?.success != true || restoredUser == null) {
                    throw IllegalStateException(meResponse.failureMessage("Сессия истекла"))
                }
                user = restoredUser
                val profileResponse = api.profiles()
                val profileBody = profileResponse.body()
                if (!profileResponse.isSuccessful || profileBody?.success != true) {
                    throw IllegalStateException(profileResponse.failureMessage("Не удалось загрузить профили"))
                }
                profiles = profileBody.profiles
                activeProfile = profiles.firstOrNull { it.id == profileBody.activeProfileId && it.status == "approved" }
                page = if (activeProfile?.profileType == "retail_seller") Page.SELLER else Page.DASHBOARD
            } catch (e: Exception) {
                ApiClient.accessToken = null
                store.clear()
                user = null
                profiles = emptyList()
                activeProfile = null
                page = Page.HOME
                message = e.message ?: "Не удалось восстановить сессию"
            }
        }
    }

    MaterialTheme(
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)),
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Green,
            background = PageBg,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = Navy,
            onSurface = Navy
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), color = PageBg) {
            when (page) {
                Page.LOADING -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Blue) }
                Page.HOME -> HomeScreen(
                    onLogin = { page = Page.LOGIN },
                    onRegister = { page = Page.REGISTER }
                )
                Page.LOGIN -> AuthFrame("Вход в TMDealer", onBack = { page = Page.HOME }) {
                    OutlinedTextField(username, { username = it }, label = { Text("Email или имя пользователя") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(password, { password = it }, label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(14.dp))
                    Button(
                        onClick = {
                            runRequest {
                                val response = api.login(LoginRequest(username.trim(), password))
                                val body = response.body()
                                if (!response.isSuccessful) {
                                    throw IllegalStateException(response.failureMessage("Не удалось войти"))
                                }
                                if (body?.success != true || body.accessToken.isNullOrBlank() || body.user == null) {
                                    throw IllegalStateException(body?.message ?: "Сервер не вернул токен авторизации")
                                }
                                if (body.user.role != "user") {
                                    throw IllegalStateException("Мобильное приложение предназначено для User и Retail Seller. Для Manufacturer используйте веб-платформу.")
                                }
                                ApiClient.accessToken = body.accessToken
                                store.save(body.accessToken)
                                user = body.user
                                val profileResponse = api.profiles()
                                val profileBody = profileResponse.body()
                                if (!profileResponse.isSuccessful || profileBody?.success != true) {
                                    ApiClient.accessToken = null
                                    store.clear()
                                    throw IllegalStateException(profileResponse.failureMessage("Не удалось загрузить профили"))
                                }
                                profiles = profileBody.profiles
                                activeProfile = profiles.firstOrNull { it.id == profileBody.activeProfileId && it.status == "approved" }
                                page = if (activeProfile?.profileType == "retail_seller") Page.SELLER else Page.DASHBOARD
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(28.dp),
                        enabled = !loading
                    ) { Text(if (loading) "Выполняется..." else "Войти", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { page = Page.REGISTER }) { Text("Создать аккаунт") }
                    TextButton(onClick = { message = "Восстановление пароля пока выполняется через веб-форму TMDealer." }) { Text("Забыли пароль?") }
                }
                Page.REGISTER -> AuthFrame("Создать аккаунт", onBack = { page = Page.HOME }) {
                    OutlinedTextField(fullName, { fullName = it }, label = { Text("Полное имя") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(username, { username = it }, label = { Text("Имя пользователя") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Телефон (необязательно)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(password, { password = it }, label = { Text("Пароль (не менее 12 символов)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                    OutlinedTextField(confirmPassword, { confirmPassword = it }, label = { Text("Повторите пароль") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                    Button(onClick = {
                        runRequest {
                            if (password.length < 12) throw IllegalArgumentException("Пароль должен содержать не менее 12 символов")
                            if (password != confirmPassword) throw IllegalArgumentException("Пароли не совпадают")
                            val response = api.register(RegisterRequest(fullName.trim(), username.trim(), email.trim(), phone.trim().ifBlank { null }, password, confirmPassword))
                            val body = response.body()
                            if (!response.isSuccessful || body?.success != true) throw IllegalStateException(body?.message ?: "Не удалось зарегистрировать аккаунт")
                            
                            message = body.message ?: "Код подтверждения отправлен на email"
                            page = Page.VERIFY
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !loading) { Text("Зарегистрироваться") }
                }
                Page.VERIFY -> AuthFrame("Подтверждение Email", onBack = { page = Page.LOGIN }) {
                    Text("Введите шестизначный код из письма. Код действует 5 минут.", color = Muted)
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(code, { code = it.filter(Char::isDigit).take(6) }, label = { Text("Код подтверждения") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Button(onClick = {
                        runRequest {
                            val response = api.verifyEmail(VerifyEmailRequest(email.trim(), code.trim()))
                            val body = response.body()
                            if (!response.isSuccessful || body?.success != true) throw IllegalStateException(body?.message ?: "Код неверный или истёк")
                            message = body.message ?: "Email подтверждён. Теперь войдите."
                            page = Page.LOGIN
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !loading && code.length == 6) { Text("Подтвердить Email") }
                    TextButton(onClick = {
                        runRequest {
                            val response = api.resendVerification(mapOf("email" to email.trim()))
                            if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.body()?.message ?: "Не удалось отправить код")
                            message = response.body()?.message ?: "Новый код отправлен"
                        }
                    }) { Text("Отправить код повторно") }
                }
                Page.DASHBOARD -> DashboardScreen(
                    user = user,
                    profiles = profiles,
                    onScan = { productCode = ""; product = null; page = Page.SCAN },
                    onSeller = { profile ->
                        runRequest {
                            val response = api.selectProfile(SelectProfileRequest(profileId = profile.id))
                            if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.body()?.message ?: "Не удалось выбрать профиль")
                            activeProfile = profile
                            page = Page.SELLER
                        }
                    },
                    onLogout = {
                        runRequest { try { api.logout() } finally { clearSession() } }
                    }
                )
                Page.SELLER -> SellerScreen(
                    profile = activeProfile,
                    code = productCode,
                    onCodeChange = { productCode = it },
                    consent = buyerConsent,
                    onConsentChange = { buyerConsent = it },
                    buyerName = buyerName,
                    onBuyerName = { buyerName = it },
                    buyerPhone = buyerPhone,
                    onBuyerPhone = { buyerPhone = it },
                    loading = loading,
                    onCameraScan = { page = Page.SCAN },
                    onScan = {
                        runRequest {
                            val response = api.scan(ScanRequest(productCode.trim()))
                            val body = response.body()
                            if (!response.isSuccessful || body?.success != true || body.product == null) throw IllegalStateException(body?.message ?: "Товар не найден")
                            product = body.product
                            page = Page.PRODUCT
                        }
                    },
                    onSell = {
                        runRequest {
                            if (productCode.isBlank()) throw IllegalArgumentException("Введите QR-код")
                            val response = api.registerSale(SellRequest(productCode.trim(), if (buyerConsent) buyerName.trim().ifBlank { null } else null, if (buyerConsent) buyerPhone.trim().ifBlank { null } else null))
                            if (!response.isSuccessful || response.body()?.success != true) throw IllegalStateException(response.body()?.message ?: "Не удалось зарегистрировать продажу")
                            message = "Продажа зарегистрирована"
                            productCode = ""
                            buyerName = ""
                            buyerPhone = ""
                            buyerConsent = false
                        }
                    },
                    onBuyerMode = {
                        activeProfile = null
                        page = Page.DASHBOARD
                    }
                )
                Page.SCAN -> ScanScreen(
                    code = productCode,
                    onCodeChange = { productCode = it },
                    loading = loading,
                    onBack = { page = Page.DASHBOARD },
                    onCodeDetected = { productCode = it },
                    onVerify = {
                        runRequest {
                            val response = api.scan(ScanRequest(productCode.trim()))
                            val body = response.body()
                            if (!response.isSuccessful || body?.success != true || body.product == null) throw IllegalStateException(body?.message ?: "Товар не найден")
                            product = body.product
                            page = Page.PRODUCT
                        }
                    }
                )
                Page.PRODUCT -> ProductScreen(
                    product = product,
                    loading = loading,
                    onBack = { page = if (activeProfile?.profileType == "retail_seller") Page.SELLER else Page.SCAN },
                    canPurchase = activeProfile?.profileType != "retail_seller",
                    onPurchase = {
                        runRequest {
                            val response = api.confirmPurchase(ScanRequest(product?.codeValue.orEmpty()))
                            val body = response.body()
                            if (!response.isSuccessful || body?.success != true) throw IllegalStateException(body?.message ?: "Не удалось подтвердить покупку")
                            message = body.message ?: "Покупка подтверждена"
                            val refreshed = api.scan(ScanRequest(product?.codeValue.orEmpty())).body()?.product
                            product = refreshed ?: product
                        }
                    }
                )
            }
            if (message.isNotBlank()) {
                SnackbarHost(hostState = remember { SnackbarHostState() }, modifier = Modifier.padding(12.dp)) {
                    Snackbar { Text(message) }
                }
            }
        }
    }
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
