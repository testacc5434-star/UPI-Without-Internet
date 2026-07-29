package com.payplus.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.Account;
import com.payplus.app.api.model.WalletLoadRequest;
import com.payplus.app.data.SessionManager;
import com.payplus.app.databinding.ActivityLoadWalletBinding;
import com.payplus.app.util.ApiHelper;

import java.math.BigDecimal;

public class LoadWalletActivity extends AppCompatActivity {

    private ActivityLoadWalletBinding binding;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = SessionManager.getInstance(this);
        binding = ActivityLoadWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Load wallet");
        }

        binding.loadButton.setOnClickListener(v -> loadWallet());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadWallet() {
        String amountStr = binding.amountInput.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            ApiHelper.toast(this, "Enter amount");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            ApiHelper.toast(this, "Invalid amount");
            return;
        }

        if (amount.signum() <= 0) {
            ApiHelper.toast(this, "Amount must be positive");
            return;
        }

        setLoading(true);
        ApiHelper.enqueue(this,
                ApiClient.getApi(this).loadWallet(new WalletLoadRequest(session.getVpa(), amount)),
                new ApiHelper.ApiCallback<Account>() {
                    @Override
                    public void onSuccess(Account data) {
                        setLoading(false);
                        ApiHelper.toast(LoadWalletActivity.this, "Wallet loaded successfully");
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        ApiHelper.toast(LoadWalletActivity.this, "Load failed: " + message);
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.loadButton.setEnabled(!loading);
    }
}
