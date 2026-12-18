package ai.complead.examples.bank

import android.content.Context

class ConsentPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("consent", Context.MODE_PRIVATE)

    // null until the user has chosen.
    var granted: Boolean?
        get() = if (prefs.contains(KEY)) prefs.getBoolean(KEY, false) else null
        set(value) {
            prefs.edit().putBoolean(KEY, value == true).apply()
        }

    private companion object {
        const val KEY = "signals_consent"
    }
}
