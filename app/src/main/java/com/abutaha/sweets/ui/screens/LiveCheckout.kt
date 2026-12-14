package com.abutaha.sweets.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import com.abutaha.sweets.data.StorefrontApi
import com.abutaha.sweets.data.StorefrontException
import com.abutaha.sweets.data.StorefrontSession
import com.abutaha.sweets.data.objects
import java.util.UUID
import kotlinx.coroutines.launch
import org.json.JSONObject

internal class OrderAttempt(val body: JSONObject, val key: String = UUID.randomUUID().toString())
internal class StoreReceipt(val number: String, val token: String, val totalMinor: Long)

@Composable
internal fun LiveCheckout(
    cart: List<StoreLine>,
    updateCart: (List<StoreLine>) -> Unit,
    pending: OrderAttempt?,
    setPending: (OrderAttempt?) -> Unit,
    session: StorefrontSession?,
    onOrder: (StoreReceipt) -> Unit
) {
    var zone by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var slot by remember { mutableStateOf("asap") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var coupon by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf<JSONObject?>(null) }
    var quoteKey by remember { mutableStateOf("") }
    var quoteError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var quoteRetry by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    BackHandler(submitting) { }

    fun submit(attempt: OrderAttempt) {
        if (submitting) return
        submitting = true
        submitError = null
        setPending(attempt)
        scope.launch {
            try {
                val response = storefrontCall({ submitError = it }) {
                    try {
                        if (session == null) {
                            StorefrontApi.request("/api/v1/orders", "POST", attempt.body, idempotencyKey = attempt.key)
                        } else {
                            session.call("/api/v1/orders", "POST", attempt.body, attempt.key)
                        }
                    } catch (error: StorefrontException) {
                        if (error.status == 400 || error.status == 422) setPending(null)
                        throw error
                    }
                }
                if (response != null) {
                    val receipt = storefrontCall({ submitError = it }) {
                        val token = response.getString("trackingToken")
                        val number = response.getString("orderNumber")
                        if (token.isBlank() || number.isBlank()) throw org.json.JSONException("Missing receipt")
                        StoreReceipt(number, token, response.getJSONObject("totals").getLong("totalMinor"))
                    }
                    if (receipt != null) {
                        setPending(null)
                        onOrder(receipt)
                    }
                }
            } finally {
                submitting = false
            }
        }
    }

    if (pending != null) {
        Text("جارٍ التحقق من نتيجة الطلب السابق. إعادة المحاولة تستخدم نفس رقم المحاولة.")
        Button(enabled = !submitting, onClick = { submit(pending) }) { Text("التحقق من الطلب") }
        StoreError(submitError)
        return
    }
    if (cart.isEmpty()) {
        Text("السلة فارغة")
        return
    }
    val quoteBody = JSONObject().put("items", cart.toApiItems())
        .put("zoneId", zone.ifBlank { null } ?: JSONObject.NULL)
        .put("couponCode", coupon.trim().ifBlank { null } ?: JSONObject.NULL)
    val currentQuoteKey = quoteBody.toString()
    LaunchedEffect(currentQuoteKey, quoteRetry) {
        quote = null
        quoteError = null
        kotlinx.coroutines.delay(350)
        quote = storefrontCall({ quoteError = it }) { StorefrontApi.request("/api/v1/cart/quote", "POST", quoteBody) }
        quoteKey = currentQuoteKey
    }

    ServerContent("delivery-properties", {
        Triple(
            StorefrontApi.request("/api/v1/site-config"),
            StorefrontApi.request("/api/v1/delivery-zones").objects(),
            StorefrontApi.branches()
        )
    }) { (config, zones, branches) ->
        val acceptsOrders = config.optBoolean("acceptOrders") && !config.optBoolean("maintenanceMode", true) &&
            config.optJSONObject("payments")?.optBoolean("cod") == true
        SideEffect { open = acceptsOrders }
        if (!acceptsOrders) Text("استقبال الطلبات النقدية غير متاح حالياً")
        StorePicker("منطقة التوصيل", zones.map { it.getString("id") to it.getString("district") }, zone) { zone = it }
        StorePicker("الفرع", branches.map { it.id to it.nameAr }, branch) { branch = it }
        StorePicker("موعد التوصيل", listOf(
            "asap" to "في أقرب وقت", "12-15" to "١٢–٣ م", "15-18" to "٣–٦ م", "18-21" to "٦–٩ م"
        ), slot) { slot = it }
    }
    if (session != null) {
        ServerContent("saved-addresses", { session.call("/api/v1/me/addresses").objects() }) { addresses ->
            var saved by remember { mutableStateOf("") }
            if (addresses.isNotEmpty()) StorePicker("عنوان محفوظ",
                addresses.map { it.getString("id") to it.getString("label") }, saved) { id ->
                val entry = addresses.first { it.getString("id") == id }
                zone = entry.getString("zoneId")
                address = entry.getString("details")
                saved = id
            }
        }
    }
    cart.forEachIndexed { index, item ->
        Row {
            Text("${item.name} × ${item.quantity}", modifier = androidx.compose.ui.Modifier.weight(1f))
            TextButton(onClick = { updateCart(cart.mapIndexed { i, row ->
                if (index == i) row.copy(quantity = row.quantity + 1) else row
            }) }) { Text("+") }
            TextButton(onClick = { updateCart(cart.mapIndexedNotNull { i, row ->
                if (index != i) row else if (row.quantity > 1) row.copy(quantity = row.quantity - 1) else null
            }) }) { Text("−") }
        }
    }
    OutlinedTextField(name, { name = it.take(100) }, label = { Text("الاسم") })
    OutlinedTextField(phone, { phone = it.take(24) }, label = { Text("رقم الهاتف") })
    OutlinedTextField(address, { address = it.take(400) }, label = { Text("عنوان التوصيل") })
    OutlinedTextField(notes, { notes = it.take(400) }, label = { Text("ملاحظات الطلب") })
    OutlinedTextField(coupon, { coupon = it.take(50) }, label = { Text("كود الخصم") })
    val currentQuote = quote.takeIf { quoteKey == currentQuoteKey }
    if (currentQuote != null) {
        val totals = currentQuote.getJSONObject("totals")
        Text("التوصيل · ${money(totals.getLong("deliveryMinor"))}")
        Text("الخصم · ${money(totals.getLong("discountMinor"))}")
        Text("الإجمالي · ${money(totals.getLong("totalMinor"))}")
        currentQuote.objects("problems").forEach { Text(it.getString("messageAr")) }
    } else if (quoteError == null) {
        CircularProgressIndicator()
    } else {
        StoreError(quoteError)
        TextButton(onClick = { quoteRetry++ }) { Text("إعادة حساب الإجمالي") }
    }
    StoreError(submitError)
    Button(
        enabled = open && !submitting && currentQuote?.optBoolean("canCheckout") == true &&
            zone.isNotBlank() && branch.isNotBlank() && name.isNotBlank() && address.isNotBlank() &&
            phone.trim().matches(Regex("\\+?[0-9]{10,15}")),
        onClick = {
            val order = JSONObject().put("items", cart.toApiItems())
                .put("customer", JSONObject().put("name", name.trim()).put("phone", phone.trim()))
                .put("delivery", JSONObject().put("zoneId", zone).put("branchId", branch)
                    .put("address", address.trim()).put("slot", slot))
                .put("couponCode", coupon.trim().ifBlank { null } ?: JSONObject.NULL)
                .put("notes", notes.trim().ifBlank { null } ?: JSONObject.NULL)
                .put("paymentMethod", "cod")
            submit(OrderAttempt(order))
        }
    ) { Text("تأكيد الطلب · الدفع عند الاستلام") }
}

@Composable
internal fun LiveTracking(receipt: StoreReceipt?) {
    var number by remember { mutableStateOf("") }
    var lastDigits by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var submitted by remember { mutableStateOf<Pair<String, String>?>(null) }
    if (receipt == null) {
        OutlinedTextField(number, { number = it.take(40) }, label = { Text("رقم الطلب") })
        OutlinedTextField(lastDigits, { lastDigits = it.filter { c -> c in '0'..'9' }.take(4) },
            label = { Text("آخر أربعة أرقام من الموبايل") })
        Button(enabled = number.isNotBlank() && lastDigits.length == 4, onClick = {
            submitted = number.trim() to lastDigits
            refresh++
        }) { Text("تتبع") }
    } else {
        Text("تم تأكيد الطلب · ${receipt.number}")
        Text("الإجمالي · ${money(receipt.totalMinor)}")
        TextButton(onClick = { refresh++ }) { Text("تحديث حالة الطلب") }
    }
    val lookup = submitted
    if (receipt != null || lookup != null) {
        ServerContent(refresh, {
            if (receipt != null) {
                StorefrontApi.request("/api/v1/orders/track/${android.net.Uri.encode(receipt.token)}")
            } else {
                val (orderNumber, phoneLast4) = checkNotNull(lookup)
                StorefrontApi.request("/api/v1/orders/track", "POST",
                    JSONObject().put("orderNumber", orderNumber).put("phoneLast4", phoneLast4))
            }
        }) { order ->
            Text("رقم الطلب · ${order.getString("orderNumber")}")
            Text(orderStatus(order.getString("status")))
            order.objects("timeline").forEach { Text(orderStatus(it.getString("status"))) }
            Text("الإجمالي · ${money(order.getJSONObject("totals").getLong("totalMinor"))}")
        }
    }
}

internal fun orderStatus(status: String) = when (status) {
    "new" -> "تم استلام الطلب"
    "confirmed" -> "تم تأكيد الطلب"
    "preparing" -> "قيد التجهيز"
    "delivering" -> "قيد التوصيل"
    "done" -> "تم التسليم"
    "cancelled" -> "ملغي"
    else -> "الحالة غير متاحة"
}
