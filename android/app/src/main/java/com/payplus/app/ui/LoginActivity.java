package com.payplus.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.AuthResponse;
import com.payplus.app.api.model.LoginRequest;
import com.payplus.app.data.SessionManager;
import com.payplus.app.databinding.ActivityLoginBinding;
import com.payplus.app.util.ApiHelper;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = SessionManager.getInstance(this);

        if (session.isLoggedIn()) {
            openHome();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String savedUrl = session.getBaseUrl();
        if (savedUrl != null) {
            binding.serverUrlInput.setText(savedUrl);
        }

        binding.loginButton.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String vpa = binding.vpaInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();
        String serverUrl = binding.serverUrlInput.getText().toString().trim();

        if (TextUtils.isEmpty(vpa) || TextUtils.isEmpty(password)) {
            ApiHelper.toast(this, "Enter VPA and password");
            return;
        }

        if (!TextUtils.isEmpty(serverUrl)) {
            session.setBaseUrl(serverUrl);
            ApiClient.reset();
        }

        setLoading(true);

        ApiHelper.enqueue(this,
                ApiClient.getApi(this).login(new LoginRequest(vpa, password)),
                new ApiHelper.ApiCallback<AuthResponse>() {
                    @Override
                    public void onSuccess(AuthResponse data) {
                        setLoading(false);
                        session.saveLogin(data.token, data.vpa, data.holderName);
                        openHome();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        ApiHelper.toast(LoginActivity.this, "Login failed: " + message);
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.loginButton.setEnabled(!loading);
    }

    private void openHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
