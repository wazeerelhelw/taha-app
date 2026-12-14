package com.abutaha.sweets.data

import com.abutaha.sweets.BuildConfig
import com.abutaha.sweets.model.Branch
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class StorefrontException(val status: Int, val code: String) : IOException()

object StorefrontApi {
    val isConfigured = BuildConfig.STOREFRONT_API_ORIGIN.isNotEmpty()

    suspend fun request(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        token: String? = null,
        idempotencyKey: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {
        check(isConfigured)
        require(path.startsWith("/api/v1/"))
        val connection = URI(BuildConfig.STOREFRONT_API_ORIGIN + path).toURL()
            .openConnection() as HttpsURLConnection
        try {
            connection.requestMethod = method
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Client-Channel", "app")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            if (idempotencyKey != null) connection.setRequestProperty("Idempotency-Key", idempotencyKey)
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                val bytes = body.toString().toByteArray(Charsets.UTF_8)
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.outputStream.use { it.write(bytes) }
            }
            val status = connection.responseCode
            if (status == 204) return@withContext JSONObject()
            val successful = status in 200..299
            val stream = if (successful) connection.inputStream else connection.errorStream
            val payload = stream?.buffered()?.use { input ->
                val buffer = ByteArray(8_192)
                val result = ByteArrayOutputStream()
                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    if (result.size() + count > 1_048_576) throw IOException("Response too large")
                    result.write(buffer, 0, count)
                }
                result.toString(Charsets.UTF_8.name())
            }
            if (!successful) {
                val code = runCatching { JSONObject(payload.orEmpty()).optString("code") }.getOrDefault("")
                throw StorefrontException(status, code)
            }
            JSONObject(payload ?: throw IOException("Empty API response"))
        } finally {
            connection.disconnect()
        }
    }

    suspend fun branches(): List<Branch> = request("/api/v1/branches").objects().map { row ->
        val city = row.getString("city")
        Branch(
            id = row.getString("id"),
            nameAr = row.getString("name"),
            nameEn = row.getString("name"),
            cityAr = when (city) {
                "cairo" -> "القاهرة"
                "giza" -> "الجيزة"
                else -> throw IOException("Unknown branch city")
            },
            cityEn = city,
            addressAr = row.getString("address"),
            addressEn = row.getString("address"),
            workingHoursAr = row.getString("hours"),
            workingHoursEn = row.getString("hours"),
            phone = row.getString("phone"),
            latitude = row.optDouble("lat").takeIf { it in -90.0..90.0 },
            longitude = row.optDouble("lng").takeIf { it in -180.0..180.0 }
        )
    }
}

fun JSONObject.objects(key: String = "data"): List<JSONObject> {
    val array = getJSONArray(key)
    return List(array.length()) { array.getJSONObject(it) }
}
