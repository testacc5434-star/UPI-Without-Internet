package com.payplus.app.crypto;

import android.content.Context;
import android.content.SharedPreferences;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.ServerKeyResponse;
import com.payplus.app.util.ApiHelper;

import java.security.MessageDigest;
import java.security.PublicKey;

public class ServerKeyCache {

    private static final String PREFS = "payplus_server_key";
    private static final String KEY_PUBLIC = "public_key_base64";

    private final SharedPreferences prefs;
    private final HybridCryptoService crypto = new HybridCryptoService();

    public ServerKeyCache(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean hasCachedKey() {
        return prefs.getString(KEY_PUBLIC, null) != null;
    }

    public PublicKey getCachedPublicKey() throws Exception {
        String b64 = prefs.getString(KEY_PUBLIC, null);
        if (b64 == null) throw new IllegalStateException("Server key not cached");
        return crypto.parsePublicKey(b64);
    }

    public void cacheKey(String base64) {
        prefs.edit().putString(KEY_PUBLIC, base64).apply();
    }

    public void fetchAndCache(Context context, ApiHelper.ApiCallback<PublicKey> callback) {
        if (hasCachedKey()) {
            try {
                callback.onSuccess(getCachedPublicKey());
                return;
            } catch (Exception ignored) {
                // refetch
            }
        }

        ApiHelper.enqueue(context,
                ApiClient.getApi(context).getServerKey(),
                new ApiHelper.ApiCallback<ServerKeyResponse>() {
                    @Override
                    public void onSuccess(ServerKeyResponse data) {
                        cacheKey(data.publicKey);
                        try {
                            callback.onSuccess(crypto.parsePublicKey(data.publicKey));
                        } catch (Exception e) {
                            callback.onError(e.getMessage());
                        }
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
    }

    public static String sha256Hex(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(input.getBytes());
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
