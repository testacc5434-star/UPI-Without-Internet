package com.payplus.app;

import android.app.Application;

import com.payplus.app.data.SessionManager;

public class PayplusApp extends Application {

    private static PayplusApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static PayplusApp getInstance() {
        return instance;
    }

    public SessionManager getSessionManager() {
        return SessionManager.getInstance(this);
    }
}
