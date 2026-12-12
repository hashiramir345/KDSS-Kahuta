package com.kdss.portal.security;

import android.content.Context;
import android.content.SharedPreferences;

public class SecurityManager {
    private static final String PREF_SEC = "KDSS_SECURITY_PREFS";
    private final SharedPreferences prefs;

    public SecurityManager(Context context) {
        prefs = context.getSharedPreferences(PREF_SEC, Context.MODE_PRIVATE);
    }

    public boolean isBiometricEnabled() {
        return prefs.getBoolean("biometric_enabled", false);
    }

    public void setBiometricEnabled(boolean enabled) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply();
    }

    public void recordFailedLogin(String email) {
        int attempts = prefs.getInt("failed_" + email, 0) + 1;
        prefs.edit().putInt("failed_" + email, attempts).apply();
    }

    public int getFailedLogins(String email) {
        return prefs.getInt("failed_" + email, 0);
    }

    public void clearFailedLogins(String email) {
        prefs.edit().remove("failed_" + email).apply();
    }
}
