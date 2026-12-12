package com.kdss.portal.security;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AuditLogger {
    private static final String PREF_AUDIT = "KDSS_AUDIT_LOGS";

    public static void log(Context context, String action, String details) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_AUDIT, Context.MODE_PRIVATE);
        try {
            JSONArray logs = new JSONArray(prefs.getString("logs", "[]"));
            JSONObject log = new JSONObject();
            log.put("action", action);
            log.put("details", details);
            log.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(new Date()));
            logs.put(log);
            prefs.edit().putString("logs", logs.toString()).apply();
        } catch (JSONException ignored) {}
    }

    public static JSONArray getLogs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_AUDIT, Context.MODE_PRIVATE);
        try {
            return new JSONArray(prefs.getString("logs", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }
}
