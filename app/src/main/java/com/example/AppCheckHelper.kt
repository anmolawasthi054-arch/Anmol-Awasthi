package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"
private const val APPCHECK_META_PREFS = "laxmi_appcheck_meta"
private const val KEY_HARNESS_DEBUG_ACTIVE = "harness_debug_active"
private const val KEY_ACTIVE_MODE = "active_provider_mode"

fun getActiveAppCheckMode(context: Context): String =
    context.applicationContext
        .getSharedPreferences(APPCHECK_META_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_ACTIVE_MODE, "uninitialized")
        .orEmpty()

fun configureAppCheck(context: Context, intent: Intent?) {
    val appContext = context.applicationContext ?: context
    try {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = appContext.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        val metaPrefs = appContext.getSharedPreferences(APPCHECK_META_PREFS, Context.MODE_PRIVATE)
        val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

        val resId = appContext.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            appContext.packageName
        )
        val siteKey = (if (resId != 0) {
            appContext.getString(resId)
        } else {
            runCatching { appContext.getString(R.string.recaptcha_site_key) }.getOrDefault("")
        }).trim()

        if (BuildConfig.DEBUG && !debugToken.isNullOrEmpty()) {
            // Emulator / AI Studio test harness supplied a registered debug token: commit synchronously.
            debugPrefs.edit()
                .putString(DEBUG_SECRET_KEY, debugToken)
                .commit()
            metaPrefs.edit()
                .putBoolean(KEY_HARNESS_DEBUG_ACTIVE, true)
                .putString(KEY_ACTIVE_MODE, "debug_harness")
                .commit()
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance(),
                true
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed with harness debug token.")
        } else if (BuildConfig.DEBUG && metaPrefs.getBoolean(KEY_HARNESS_DEBUG_ACTIVE, false)) {
            metaPrefs.edit().putString(KEY_ACTIVE_MODE, "debug_harness_cached").commit()
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance(),
                true
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed from harness session.")
        } else if (siteKey.isNotBlank()) {
            // Real physical devices running Debug or Release APKs have no harness Intent extra;
            // use the provisioned reCAPTCHA Enterprise site key instead of an unregistered random UUID.
            if (debugPrefs.contains(DEBUG_SECRET_KEY)) {
                debugPrefs.edit().remove(DEBUG_SECRET_KEY).commit()
            }
            metaPrefs.edit().putString(KEY_ACTIVE_MODE, "recaptcha").commit()
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                true
            )
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        } else if (BuildConfig.DEBUG) {
            metaPrefs.edit().putString(KEY_ACTIVE_MODE, "debug_fallback").commit()
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance(),
                true
            )
            Log.w(TAG, "No recaptcha_site_key or harness debug token found; falling back to DebugAppCheckProviderFactory.")
        } else {
            metaPrefs.edit().putString(KEY_ACTIVE_MODE, "missing_site_key").commit()
            Log.e(TAG, "recaptcha_site_key resource string is missing or blank.")
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
