package com.payplus.app.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "payplus_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_VPA = "vpa";
    private static final String KEY_NAME = "holder_name";
    private static final String KEY_BASE_URL = "base_url";

    private static SessionManager instance;
    private final SharedPreferences prefs;

    private SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void saveLogin(String token, String vpa, String holderName) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_VPA, vpa)
                .putString(KEY_NAME, holderName)
                .apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        return getToken() != null && !getToken().isEmpty();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getVpa() {
        return prefs.getString(KEY_VPA, "");
    }

    public String getHolderName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getBaseUrl() {
        return prefs.getString(KEY_BASE_URL, null);
    }

    public void setBaseUrl(String baseUrl) {
        prefs.edit().putString(KEY_BASE_URL, baseUrl).apply();
    }
}
