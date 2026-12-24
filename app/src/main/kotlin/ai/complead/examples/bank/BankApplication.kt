package ai.complead.examples.bank

import ai.complead.signals.CompleadSignals
import ai.complead.signals.Region
import android.app.Application

class BankApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // pk_test_ keys belong to the sandbox region; set signals.region to DEFAULT or EU for pk_live_ keys.
        CompleadSignals.init(this, BuildConfig.SIGNALS_KEY, Region.valueOf(BuildConfig.SIGNALS_REGION))
        val granted = ConsentPrefs(this).granted
        if (granted != null) {
            CompleadSignals.setConsent(granted)
        }
    }
}
