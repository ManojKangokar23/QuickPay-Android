package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.models.AppLanguage
import com.example.models.CustomerProfile
import com.example.models.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.quickPayDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quickpay_preferences"
)

@Immutable
data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val profile: CustomerProfile = CustomerProfile(
        name = "Aarav Gowda",
        mobile = "+91 98450 12345",
        email = "aarav.demo@quickpay.in",
        isLoggedIn = false,
        isDemoUser = true
    ),
    val selectedStoreId: String = "store_mysuru",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val shoppingBudgetInr: Double = 2000.0,
    val notificationsEnabled: Boolean = true,
    val scanFeedbackEnabled: Boolean = true
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_DEMO_USER = booleanPreferencesKey("is_demo_user")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_MOBILE = stringPreferencesKey("customer_mobile")
        val CUSTOMER_EMAIL = stringPreferencesKey("customer_email")
        val SELECTED_STORE_ID = stringPreferencesKey("selected_store_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val BUDGET_INR = doublePreferencesKey("budget_inr")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SCAN_FEEDBACK_ENABLED = booleanPreferencesKey("scan_feedback_enabled")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.quickPayDataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val langName = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            profile = CustomerProfile(
                name = prefs[Keys.CUSTOMER_NAME] ?: "Aarav Gowda",
                mobile = prefs[Keys.CUSTOMER_MOBILE] ?: "+91 98450 12345",
                email = prefs[Keys.CUSTOMER_EMAIL] ?: "aarav.demo@quickpay.in",
                isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
                isDemoUser = prefs[Keys.IS_DEMO_USER] ?: true
            ),
            selectedStoreId = prefs[Keys.SELECTED_STORE_ID] ?: "store_mysuru",
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            language = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.ENGLISH),
            shoppingBudgetInr = prefs[Keys.BUDGET_INR] ?: 2000.0,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            scanFeedbackEnabled = prefs[Keys.SCAN_FEEDBACK_ENABLED] ?: true
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.quickPayDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun saveLoginProfile(
        name: String,
        mobile: String,
        email: String,
        isDemoUser: Boolean
    ) {
        context.quickPayDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.IS_DEMO_USER] = isDemoUser
            prefs[Keys.CUSTOMER_NAME] = name.trim()
            prefs[Keys.CUSTOMER_MOBILE] = mobile.trim()
            prefs[Keys.CUSTOMER_EMAIL] = email.trim()
        }
    }

    suspend fun logout() {
        context.quickPayDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun setSelectedStore(storeId: String) {
        context.quickPayDataStore.edit { it[Keys.SELECTED_STORE_ID] = storeId }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.quickPayDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.quickPayDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setBudgetInr(budget: Double) {
        context.quickPayDataStore.edit { it[Keys.BUDGET_INR] = budget.coerceAtLeast(100.0) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.quickPayDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setScanFeedbackEnabled(enabled: Boolean) {
        context.quickPayDataStore.edit { it[Keys.SCAN_FEEDBACK_ENABLED] = enabled }
    }

    suspend fun resetDemoPreferences() {
        context.quickPayDataStore.edit { prefs ->
            prefs[Keys.SELECTED_STORE_ID] = "store_mysuru"
            prefs[Keys.BUDGET_INR] = 2000.0
            prefs[Keys.NOTIFICATIONS_ENABLED] = true
            prefs[Keys.SCAN_FEEDBACK_ENABLED] = true
        }
    }
}
