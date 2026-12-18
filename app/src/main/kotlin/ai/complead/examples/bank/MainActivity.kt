package ai.complead.examples.bank

import ai.complead.signals.CompleadSignals
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : Activity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + CoroutineExceptionHandler { _, error -> showText("error: ${error.message}") })
    private val api = BankApi(
        baseUrl = BuildConfig.BANK_API_URL,
        sessionId = { CompleadSignals.sessionId },
        flush = { CompleadSignals.flush() },
        sdkLogout = { CompleadSignals.logout() },
    )
    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val consent = ConsentPrefs(this)
        val banner = findViewById<View>(R.id.consentBanner)
        banner.visibility = if (consent.granted == null) View.VISIBLE else View.GONE
        findViewById<Button>(R.id.consentAccept).setOnClickListener {
            chooseConsent(consent, banner, true)
        }
        findViewById<Button>(R.id.consentDecline).setOnClickListener {
            chooseConsent(consent, banner, false)
        }

        findViewById<Button>(R.id.signUp).setOnClickListener { signUp() }
        findViewById<Button>(R.id.login).setOnClickListener { login() }
        findViewById<Button>(R.id.transfer).setOnClickListener { transfer() }
        findViewById<Button>(R.id.signOut).setOnClickListener { signOut() }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun chooseConsent(consent: ConsentPrefs, banner: View, granted: Boolean) {
        consent.granted = granted
        CompleadSignals.setConsent(granted)
        banner.visibility = View.GONE
    }

    private fun text(id: Int): String = findViewById<EditText>(id).text.toString()

    private fun showText(message: String) {
        findViewById<TextView>(R.id.output).text = message
    }

    private fun show(result: ApiResult) {
        showText("${result.status} ${result.body}")
    }

    private fun signUp() {
        val customer = JSONObject()
            .put("fullName", text(R.id.fullName))
            .put("username", text(R.id.username))
            .put("password", text(R.id.password))
        scope.launch { show(api.signUp(customer.toString())) }
    }

    private fun login() {
        scope.launch {
            val result = api.login(text(R.id.username), text(R.id.password))
            if (result.status == 200) {
                token = JSONObject(result.body).getString("token")
            }
            show(result)
        }
    }

    private fun transfer() {
        val current = token ?: return
        val amount = text(R.id.amount).toDoubleOrNull()
        if (amount == null) {
            showText("amount must be a number")
            return
        }
        val payment = JSONObject()
            .put("toIban", text(R.id.toIban))
            .put("toName", text(R.id.toName))
            .put("amount", amount)
            .put("currency", text(R.id.currency))
        scope.launch { show(api.transfer(current, payment.toString())) }
    }

    private fun signOut() {
        val current = token ?: return
        token = null
        scope.launch {
            try {
                api.signOut(current)
                showText("signed out")
            } catch (error: java.io.IOException) {
                showText("signed out of the SDK, bank logout failed: ${error.message}")
            }
        }
    }
}
