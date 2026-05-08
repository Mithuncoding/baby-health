package com.shishusneh.health.util

import android.content.Context

class PreferenceStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingAccepted(): Boolean = prefs.getBoolean(KEY_ONBOARDING, false)

    fun setOnboardingAccepted(accepted: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING, accepted).apply()
    }

    fun getLanguageTag(): String = prefs.getString(KEY_LANGUAGE, "en") ?: "en"

    fun setLanguageTag(tag: String) {
        prefs.edit().putString(KEY_LANGUAGE, tag).apply()
    }

    companion object {
        private const val PREFS_NAME = "shishu_sneh_prefs"
        private const val KEY_ONBOARDING = "onboarding_accepted"
        private const val KEY_LANGUAGE = "language_tag"
    }
}
