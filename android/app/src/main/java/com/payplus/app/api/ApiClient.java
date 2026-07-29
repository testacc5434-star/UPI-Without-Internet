package com.payplus.app.api;

import android.content.Context;

import com.payplus.app.BuildConfig;
import com.payplus.app.data.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static PayplusApi api;

    private ApiClient() {}

    public static PayplusApi getApi(Context context) {
        if (api == null) {
            api = build(context.getApplicationContext());
        }
        return api;
    }

    /** Call after changing base URL in settings. */
    public static void reset() {
        api = null;
    }

    private static PayplusApi build(Context context) {
        SessionManager session = SessionManager.getInstance(context);
        String baseUrl = session.getBaseUrl();
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = BuildConfig.DEFAULT_BASE_URL;
        }
        if (!baseUrl.endsWith("/")) {
            baseUrl = baseUrl + "/";
        }

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(PayplusApi.class);
    }
}
