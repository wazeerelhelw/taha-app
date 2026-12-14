package com.abutaha.sweets.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.abutaha.sweets.data.StorefrontApi
import com.abutaha.sweets.data.StorefrontSession
import com.abutaha.sweets.data.objects
import kotlinx.coroutines.launch
import org.json.JSONObject

private enum class AccountAction(val label: String) {
    Login("تسجيل الدخول"), Register("إنشاء حساب"), Verify("تأكيد الحساب"),
    Forgot("استعادة كلمة المرور"), Reset("إعادة تعيين كلمة المرور")
}

@Composable
internal fun LiveAccount(
    session: StorefrontSession,
    signedIn: Boolean,
    setSignedIn: (Boolean) -> Unit,
    onProduct: (String) -> Unit,
    onReorder: (List<StoreLine>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    BackHandler(busy) { }
    if (signedIn) {
        TextButton(enabled = !busy, onClick = {
            busy = true
            scope.launch {
                try {
                    storefrontCall({ error = it }) { session.logout() }
                } finally {
                    setSignedIn(false)
                    busy = false
                }
            }
        }) { Text("تسجيل الخروج") }
        StoreError(error)
        ServerContent("account", { session.call("/api/v1/me") }) {
            Text(it.getString("name"))
            Text(it.getString("phone"))
        }
        Text("العناوين المحفوظة")
        var addressRevision by remember { mutableIntStateOf(0) }
        var addAddress by remember { mutableStateOf(false) }
        ServerContent(addressRevision, { session.call("/api/v1/me/addresses").objects() }) { addresses ->
            if (addresses.isEmpty()) Text("لا توجد عناوين محفوظة")
            addresses.forEach { Text(it.getString("label") + " · " + it.getString("details")) }
        }
        TextButton(enabled = !busy, onClick = { addAddress = !addAddress }) {
            Text(if (addAddress) "إلغاء" else "إضافة عنوان")
        }
        if (addAddress) {
            var label by remember { mutableStateOf("") }
            var details by remember { mutableStateOf("") }
            var zone by remember { mutableStateOf("") }
            ServerContent("account-zones", { StorefrontApi.request("/api/v1/delivery-zones").objects() }) { zones ->
                StorePicker("منطقة التوصيل", zones.map { it.getString("id") to it.getString("district") }, zone) {
                    if (!busy) zone = it
                }
            }
            OutlinedTextField(label, { label = it.take(50) }, enabled = !busy, label = { Text("اسم العنوان") })
            OutlinedTextField(details, { details = it.take(400) }, enabled = !busy, label = { Text("تفاصيل العنوان") })
            Button(enabled = !busy && label.isNotBlank() && details.isNotBlank() && zone.isNotBlank(), onClick = {
                busy = true
                error = null
                val body = JSONObject().put("label", label.trim()).put("details", details.trim()).put("zoneId", zone)
                scope.launch {
                    try {
                        if (storefrontCall({ error = it }) { session.call("/api/v1/me/addresses", "POST", body) } != null) {
                            addressRevision++
                            addAddress = false
                        }
                    } finally {
                        busy = false
                    }
                }
            }) { Text("حفظ العنوان") }
        }
        HorizontalDivider()
        Text("المفضلة")
        ServerContent("favorites", { session.call("/api/v1/me/favorites").objects() }) { favorites ->
            if (favorites.isEmpty()) Text("لا توجد منتجات مفضلة")
            favorites.forEach { product ->
                TextButton(onClick = { onProduct(product.getString("slug")) }) { Text(product.getString("name")) }
            }
        }
        HorizontalDivider()
        Text("طلباتي")
        var orderNumber by remember { mutableStateOf<String?>(null) }
        if (orderNumber != null) {
            TextButton(enabled = !busy, onClick = { orderNumber = null }) { Text("العودة إلى الطلبات") }
            val number = checkNotNull(orderNumber)
            ServerContent(number, { session.call("/api/v1/me/orders/${Uri.encode(number)}") }) { order ->
                Text(order.getString("orderNumber"))
                Text(orderStatus(order.getString("status")))
                Text(order.getString("address"))
                order.objects("items").forEach { Text(it.getString("name") + " × " + it.getInt("qty")) }
                Text(money(order.getJSONObject("totals").getLong("totalMinor")))
            }
            var reorder by remember(number) { mutableStateOf<Pair<List<StoreLine>, List<String>>?>(null) }
            Button(enabled = !busy, onClick = {
                busy = true
                error = null
                scope.launch {
                    try {
                        reorder = storefrontCall({ error = it }) {
                            val result = session.call("/api/v1/me/orders/${Uri.encode(number)}/reorder", "POST")
                            val lines = result.objects("items").map { item ->
                                val addons = item.getJSONArray("addonIds")
                                StoreLine(item.getString("productId"), item.getString("name"),
                                    item.optString("sizeId").takeUnless { it.isBlank() || item.isNull("sizeId") },
                                    item.optString("weightId").takeUnless { it.isBlank() || item.isNull("weightId") },
                                    List(addons.length()) { addons.getString(it) }.sorted(),
                                    item.getInt("qty"))
                            }
                            lines to result.objects("skipped").map { it.getString("messageAr") }
                        }
                    } finally {
                        busy = false
                    }
                }
            }) { Text("تحقق من إمكانية إعادة الطلب") }
            reorder?.let { (lines, skipped) ->
                skipped.forEach { Text(it) }
                if (lines.isNotEmpty()) Button(onClick = { onReorder(lines) }) { Text("أضف الأصناف المتاحة إلى السلة") }
                else Text("لا توجد أصناف متاحة لإعادة الطلب")
            }
        } else {
            var page by remember { mutableIntStateOf(1) }
            ServerContent(page, { session.call("/api/v1/me/orders?page=$page&limit=20") }) { result ->
                val orders = result.objects()
                if (orders.isEmpty()) Text("لا توجد طلبات")
                orders.forEach { order ->
                    TextButton(onClick = { orderNumber = order.getString("orderNumber") }) {
                        Text(order.getString("orderNumber") + " · " + orderStatus(order.getString("status")))
                    }
                }
                TextButton(enabled = page > 1, onClick = { page-- }) { Text("السابق") }
                TextButton(enabled = page < result.getJSONObject("meta").getInt("totalPages"), onClick = { page++ }) {
                    Text("التالي")
                }
            }
        }
        return
    }

    var action by remember { mutableStateOf(AccountAction.Login) }
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    val needsPassword = action in listOf(AccountAction.Login, AccountAction.Register, AccountAction.Reset)
    val needsCode = action in listOf(AccountAction.Verify, AccountAction.Reset)
    OutlinedTextField(phone, { phone = it.take(24) }, label = { Text("رقم الهاتف") },
        enabled = !busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth())
    if (action == AccountAction.Register) {
        OutlinedTextField(name, { name = it.take(100) }, label = { Text("الاسم") }, enabled = !busy)
    }
    if (needsPassword) {
        OutlinedTextField(password, { password = it.take(128) }, label = { Text("كلمة المرور") }, enabled = !busy,
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation())
    }
    if (needsCode) {
        OutlinedTextField(code, { code = it.filter { c -> c in '0'..'9' }.take(6) },
            enabled = !busy, singleLine = true, label = { Text("رمز التحقق") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
    }
    StoreError(error)
    Button(
        enabled = !busy && phone.trim().matches(Regex("\\+?[0-9]{10,15}")) &&
            (!needsPassword || password.isNotBlank()) && (!needsCode || code.length == 6) &&
            (action != AccountAction.Register || name.isNotBlank()),
        onClick = {
            busy = true
            error = null
            val request = JSONObject().put("phone", phone.trim())
            if (needsPassword) request.put("password", password)
            if (needsCode) request.put("code", code)
            if (action == AccountAction.Register) request.put("name", name.trim())
            scope.launch {
                try {
                    storefrontCall({ error = it }) {
                        when (action) {
                            AccountAction.Login -> {
                                session.authenticate("/api/v1/auth/login", request)
                                setSignedIn(true)
                            }
                            AccountAction.Register -> {
                                StorefrontApi.request("/api/v1/auth/register", "POST", request)
                                action = AccountAction.Verify
                            }
                            AccountAction.Verify -> {
                                session.authenticate("/api/v1/auth/register/verify", request)
                                setSignedIn(true)
                            }
                            AccountAction.Forgot -> {
                                StorefrontApi.request("/api/v1/auth/password/forgot", "POST", request)
                                action = AccountAction.Reset
                            }
                            AccountAction.Reset -> {
                                StorefrontApi.request("/api/v1/auth/password/reset", "POST", request)
                                action = AccountAction.Login
                            }
                        }
                        password = ""
                        code = ""
                    }
                } finally {
                    busy = false
                }
            }
        }
    ) { Text(action.label) }
    val otherActions = if (action == AccountAction.Login) {
        listOf(AccountAction.Register, AccountAction.Verify, AccountAction.Forgot)
    } else {
        listOf(AccountAction.Login)
    }
    otherActions.forEach { next ->
        TextButton(enabled = !busy, onClick = { action = next; error = null; password = ""; code = "" }) {
            Text(next.label)
        }
    }
}
