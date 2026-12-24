package com.example.darp

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

/**
 * Arabic is Darb's default language: every activity is wrapped in an
 * `ar` configuration so the app opens in Arabic (RTL) regardless of the
 * device locale. The English resources in `values-en` stay available for
 * a future in-app language switch.
 */
class DarbApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(wrap(base))
    }

    companion object {
        /**
         * Wraps [context] in an Arabic configuration. Activities call this from
         * their own `attachBaseContext` because AppCompat re-derives the
         * activity configuration from the system locale otherwise.
         */
        fun wrap(context: Context): Context {
            val locale = Locale("ar")
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            config.setLocales(LocaleList(locale))
            return context.createConfigurationContext(config)
        }
    }
}
