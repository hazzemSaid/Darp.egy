package com.example.darp.core.sharedpreferences

import android.content.Context
import com.example.darp.core.utils.Constants

/**
 * Stores whether the user has finished the first-run onboarding flow.
 * Backed by a private SharedPreferences file; a single boolean does not need DataStore.
 */
class OnboardingStore(context: Context) {

    private val sharedPreferences = context.applicationContext.getSharedPreferences(
        Constants.ONBOARDING_PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun setOnboardingCompleted(completed: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.ONBOARDING_COMPLETED, completed)
            .apply()
    }

    fun isOnboardingCompleted(): Boolean {
        return sharedPreferences.getBoolean(Constants.ONBOARDING_COMPLETED, false)
    }
}
