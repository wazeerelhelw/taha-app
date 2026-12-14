package com.abutaha.sweets.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/** Session secrets are kept in process memory and never written to app backups. */
class StorefrontSession {
    private val mutex = Mutex()
    private var accessToken: String? = null
    private var refreshToken: String? = null

    suspend fun authenticate(path: String, body: JSONObject) = mutex.withLock {
        update(StorefrontApi.request(path, "POST", body))
    }

    suspend fun call(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        idempotencyKey: String? = null
    ): JSONObject = mutex.withLock {
        val access = accessToken ?: throw StorefrontException(401, "SIGN_IN_REQUIRED")
        try {
            StorefrontApi.request(path, method, body, access, idempotencyKey)
        } catch (error: StorefrontException) {
            if (error.status != 401) throw error
            val refresh = refreshToken ?: throw error
            try {
                update(StorefrontApi.request("/api/v1/auth/refresh", "POST", JSONObject().put("refreshToken", refresh)))
            } catch (failure: StorefrontException) {
                if (failure.status == 401 || failure.status == 403) {
                    accessToken = null
                    refreshToken = null
                }
                throw failure
            }
            StorefrontApi.request(path, method, body, accessToken, idempotencyKey)
        }
    }

    suspend fun logout() = mutex.withLock {
        try {
            accessToken?.let { StorefrontApi.request("/api/v1/auth/logout", "POST", token = it) }
        } finally {
            accessToken = null
            refreshToken = null
        }
    }

    private fun update(response: JSONObject) {
        val access = response.getString("accessToken")
        val refresh = response.getString("refreshToken")
        if (access.isBlank() || refresh.isBlank()) throw org.json.JSONException("Missing session token")
        accessToken = access
        refreshToken = refresh
    }
}
