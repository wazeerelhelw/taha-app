package com.abutaha.sweets.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abutaha.sweets.data.StorefrontApi
import com.abutaha.sweets.data.StorefrontSession
import com.abutaha.sweets.data.StorefrontException
import com.abutaha.sweets.data.objects
import com.abutaha.sweets.ui.components.AppTopBar
import com.abutaha.sweets.ui.theme.BackgroundScreen
import java.io.IOException
import java.math.BigDecimal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal enum class StorePage(val title: String) {
    Catalog("المنتجات"), Product("تفاصيل المنتج"), Checkout("السلة وإتمام الطلب"),
    Account("حسابي"), Tracking("تتبع الطلب"), Branches("الفروع")
}

internal data class StoreLine(
    val productId: String,
    val name: String,
    val sizeId: String?,
    val weightId: String?,
    val addonIds: List<String>,
    val quantity: Int
)

internal fun List<StoreLine>.toApiItems() = JSONArray().also { items ->
    for (line in this) items.put(
        JSONObject().put("productId", line.productId)
            .put("sizeId", line.sizeId ?: JSONObject.NULL)
            .put("weightId", line.weightId ?: JSONObject.NULL)
            .put("addonIds", JSONArray(line.addonIds))
            .put("qty", line.quantity)
    )
}

internal fun money(minor: Long): String = BigDecimal.valueOf(minor, 2).toPlainString() + " ج.م."

internal suspend fun <T> storefrontCall(onError: (String) -> Unit, action: suspend () -> T): T? {
    return try {
        action()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: StorefrontException) {
        onError(when {
            error.code == "CAPTCHA_FAILED" -> "التحقق الأمني غير متاح في التطبيق حالياً. لم يتم تأكيد الطلب."
            error.status == 401 -> "تعذر تسجيل الدخول أو انتهت الجلسة."
            error.status == 429 -> "محاولات كثيرة. حاول مرة أخرى لاحقاً."
            error.status == 404 -> "البيانات المطلوبة غير متاحة."
            error.status in 400..499 -> "لم يقبل الخادم الطلب. راجع البيانات وحاول مجدداً."
            else -> "الخدمة غير متاحة حالياً. حاول مرة أخرى."
        })
        null
    } catch (_: IOException) {
        onError("تعذر الاتصال بالخادم. حاول مرة أخرى.")
        null
    } catch (_: JSONException) {
        onError("تلقينا بيانات غير متوقعة من الخادم.")
        null
    }
}

@Composable
internal fun LiveStorefront() {
    var page by remember { mutableStateOf(StorePage.Catalog) }
    var slug by remember { mutableStateOf("") }
    var receipt by remember { mutableStateOf<StoreReceipt?>(null) }
    var cart by remember { mutableStateOf(emptyList<StoreLine>()) }
    var pending by remember { mutableStateOf<OrderAttempt?>(null) }
    var signedIn by remember { mutableStateOf(false) }
    val session = remember { StorefrontSession() }

    BackHandler(page != StorePage.Catalog) { page = StorePage.Catalog }
    if (page == StorePage.Branches) {
        BranchesScreen(onBackClick = { page = StorePage.Catalog })
        return
    }
    Scaffold(
        topBar = {
            AppTopBar(
                title = page.title,
                showBackButton = page != StorePage.Catalog,
                showCart = false,
                onBackClick = { page = StorePage.Catalog }
            )
        },
        containerColor = BackgroundScreen
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (page) {
                StorePage.Catalog -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { page = StorePage.Checkout }) { Text("السلة (${cart.sumOf { it.quantity }})") }
                        TextButton(onClick = { page = StorePage.Account }) { Text("حسابي") }
                        TextButton(onClick = { page = StorePage.Tracking }) { Text("تتبع") }
                        TextButton(onClick = { page = StorePage.Branches }) { Text("الفروع") }
                    }
                    LiveCatalog { slug = it; page = StorePage.Product }
                }
                StorePage.Product -> LiveProduct(slug, session.takeIf { signedIn }) { line ->
                    val index = cart.indexOfFirst {
                        it.productId == line.productId && it.sizeId == line.sizeId &&
                            it.weightId == line.weightId && it.addonIds == line.addonIds
                    }
                    cart = if (index < 0) cart + line else cart.mapIndexed { i, item ->
                        if (i == index) item.copy(quantity = item.quantity + 1) else item
                    }
                    page = StorePage.Checkout
                }
                StorePage.Checkout -> LiveCheckout(cart, { cart = it }, pending, { pending = it },
                    session.takeIf { signedIn }) { order ->
                    receipt = order
                    cart = emptyList()
                    page = StorePage.Tracking
                }
                StorePage.Account -> LiveAccount(
                    session, signedIn, { signedIn = it }, { slug = it; page = StorePage.Product }
                ) { lines ->
                    cart = (cart + lines).groupBy {
                        listOf(it.productId, it.sizeId, it.weightId, it.addonIds)
                    }.values.map { group -> group.first().copy(quantity = group.sumOf { it.quantity }) }
                    page = StorePage.Checkout
                }
                StorePage.Tracking -> LiveTracking(receipt)
                StorePage.Branches -> Unit
            }
        }
    }
}

@Composable
internal fun StoreError(message: String?) {
    if (message != null) Text(message, color = MaterialTheme.colorScheme.error)
}

@Composable
internal fun <T> ServerContent(key: Any, load: suspend () -> T, render: @Composable (T) -> Unit) {
    var result by remember(key) { mutableStateOf<T?>(null) }
    var error by remember(key) { mutableStateOf<String?>(null) }
    var retry by remember(key) { mutableIntStateOf(0) }
    LaunchedEffect(key, retry) {
        error = null
        result = storefrontCall({ error = it }, load)
    }
    when {
        error != null -> {
            StoreError(error)
            TextButton(onClick = { retry++ }) { Text("إعادة المحاولة") }
        }
        result != null -> result?.let { render(it) }
        else -> CircularProgressIndicator()
    }
}

@Composable
private fun LiveCatalog(onProduct: (String) -> Unit) {
    var category by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var submittedSearch by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(1) }
    var showOffers by remember { mutableStateOf(false) }
    TextButton(onClick = { showOffers = !showOffers }) { Text(if (showOffers) "إخفاء العروض" else "عروض المتجر") }
    if (showOffers) ServerContent("offers", { StorefrontApi.request("/api/v1/offers").objects() }) { offers ->
        if (offers.isEmpty()) Text("لا توجد عروض حالياً")
        offers.forEach { offer -> Text(offer.getString("title") + " · " + offer.getString("code")) }
    }
    ServerContent("categories", { StorefrontApi.request("/api/v1/categories").objects() }) { categories ->
        StorePicker("التصنيف", listOf("" to "الكل") + categories.map { it.getString("id") to it.getString("name") }, category) {
            category = it
            page = 1
        }
    }
    androidx.compose.material3.OutlinedTextField(
        value = search, onValueChange = { search = it.take(100) }, label = { Text("بحث عن منتج") },
        modifier = Modifier.fillMaxWidth(), singleLine = true
    )
    TextButton(onClick = { submittedSearch = search.trim(); page = 1 }) { Text("بحث") }
    val path = "/api/v1/products?page=$page&limit=20&q=${Uri.encode(submittedSearch)}" +
        if (category.isBlank()) "" else "&category=${Uri.encode(category)}"
    ServerContent(path, { StorefrontApi.request(path) }) { response ->
        val products = response.objects()
        if (products.isEmpty()) Text("لا توجد منتجات")
        products.forEach { product ->
            TextButton(onClick = { onProduct(product.getString("slug")) }) {
                Text(product.getString("name") + " · " + money(product.getLong("priceMinor")))
            }
            HorizontalDivider()
        }
        Row {
            TextButton(onClick = { page-- }, enabled = page > 1) { Text("السابق") }
            TextButton(onClick = { page++ }, enabled = page < response.getJSONObject("meta").getInt("totalPages")) {
                Text("التالي")
            }
        }
    }
}

@Composable
private fun LiveProduct(slug: String, session: StorefrontSession?, add: (StoreLine) -> Unit) {
    ServerContent(slug, { StorefrontApi.request("/api/v1/products/${Uri.encode(slug)}") }) { product ->
        Text(product.getString("name"), style = MaterialTheme.typography.headlineSmall)
        Text(product.optString("description"))
        Text(money(product.getLong("priceMinor")))
        if (session != null) {
            val scope = rememberCoroutineScope()
            var favorite by remember(slug) { mutableStateOf<Boolean?>(null) }
            var favoriteError by remember(slug) { mutableStateOf<String?>(null) }
            var saving by remember(slug) { mutableStateOf(false) }
            val productId = product.getString("id")
            ServerContent(productId, {
                session.call("/api/v1/me/favorites").objects().any { it.getString("id") == productId }
            }) { initial ->
                val selectedFavorite = favorite ?: initial
                TextButton(enabled = !saving, onClick = {
                    saving = true
                    favoriteError = null
                    scope.launch {
                        try {
                            val updated = storefrontCall({ favoriteError = it }) {
                                session.call("/api/v1/me/favorites/${Uri.encode(productId)}",
                                    if (selectedFavorite) "DELETE" else "PUT")
                            }
                            if (updated != null) favorite = !selectedFavorite
                        } finally {
                            saving = false
                        }
                    }
                }) { Text(if (selectedFavorite) "إزالة من المفضلة" else "أضف إلى المفضلة") }
                StoreError(favoriteError)
            }
        }
        val sizes = product.objects("sizes")
        val weights = product.objects("weights")
        val addons = product.objects("addons")
        var size by remember(slug) { mutableStateOf(sizes.firstOrNull()?.getString("id").orEmpty()) }
        var weight by remember(slug) { mutableStateOf(weights.firstOrNull()?.getString("id").orEmpty()) }
        var selected by remember(slug) { mutableStateOf(emptySet<String>()) }
        if (sizes.isNotEmpty()) StorePicker("الحجم", sizes.map { it.getString("id") to it.getString("name") }, size) { size = it }
        if (weights.isNotEmpty()) StorePicker("الوزن", weights.map { it.getString("id") to it.getString("label") }, weight) { weight = it }
        addons.forEach { addon ->
            val id = addon.getString("id")
            Row {
                androidx.compose.material3.Checkbox(id in selected, { enabled ->
                    selected = if (enabled) selected + id else selected - id
                })
                Text(addon.getString("name"), modifier = Modifier.padding(top = 12.dp))
            }
        }
        val available = product.optString("availability") in listOf("in_stock", "low_stock")
        Button(enabled = available, onClick = {
            add(StoreLine(product.getString("id"), product.getString("name"),
                size.ifBlank { null }, weight.ifBlank { null }, selected.sorted(), 1))
        }) { Text(if (available) "أضف إلى السلة" else "غير متاح") }
    }
}

@Composable
internal fun StorePicker(label: String, options: List<Pair<String, String>>, selected: String, select: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        TextButton(onClick = { expanded = true }, enabled = options.isNotEmpty()) {
            Text("$label · ${options.firstOrNull { it.first == selected }?.second ?: "اختر"}")
        }
        androidx.compose.material3.DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, name) ->
                androidx.compose.material3.DropdownMenuItem(text = { Text(name) }, onClick = {
                    expanded = false
                    select(value)
                })
            }
        }
    }
}
