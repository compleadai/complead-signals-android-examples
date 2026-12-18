package ai.complead.examples.bank

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class ApiResult(val status: Int, val body: String)

// Talks only to the bank's own API. The app holds no complead OAuth credential.
class BankApi(
    private val baseUrl: String,
    private val sessionId: () -> String?,
    private val flush: () -> Unit,
    private val sdkLogout: () -> Unit,
    private val client: OkHttpClient = OkHttpClient(),
) {
    suspend fun signUp(customerJson: String): ApiResult {
        flush()
        return post("/customers", customerJson)
    }

    suspend fun login(username: String, password: String): ApiResult {
        flush()
        return post("/login", """{"username":${quote(username)},"password":${quote(password)}}""")
    }

    suspend fun transfer(token: String, paymentJson: String): ApiResult {
        flush()
        return post("/transfers", paymentJson, token)
    }

    // The SDK session must end even when the bank call fails.
    suspend fun signOut(token: String) {
        try {
            post("/logout", null, token)
        } finally {
            sdkLogout()
        }
    }

    private suspend fun post(path: String, json: String?, token: String? = null): ApiResult {
        val builder = Request.Builder()
            .url(baseUrl + path)
            .post((json ?: "").toRequestBody("application/json".toMediaType()))
        // The SDK has no session id until it has started; the bank API accepts requests without it.
        val id = sessionId()
        if (id != null) {
            builder.header("X-Session-Id", id)
        }
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }
        return withContext(Dispatchers.IO) {
            client.newCall(builder.build()).execute().use { ApiResult(it.code, it.body.string()) }
        }
    }

    private fun quote(value: String): String = org.json.JSONObject.quote(value)
}
