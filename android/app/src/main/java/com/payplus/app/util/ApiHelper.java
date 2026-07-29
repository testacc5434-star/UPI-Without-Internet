package com.payplus.app.util;

import android.content.Context;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class ApiHelper {

    private ApiHelper() {}

    public interface ApiCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public static <T> void enqueue(Context context, Call<T> call, ApiCallback<T> callback) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    String msg = "Request failed (" + response.code() + ")";
                    callback.onError(msg);
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable t) {
                String msg = t.getMessage() != null ? t.getMessage() : "Network error";
                callback.onError(msg);
            }
        });
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static String formatRupee(java.math.BigDecimal amount) {
        if (amount == null) return "₹0.00";
        return "₹" + amount.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
