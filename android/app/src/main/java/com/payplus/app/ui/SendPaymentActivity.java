package com.payplus.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.Transaction;
import com.payplus.app.api.model.WalletPayRequest;
import com.payplus.app.data.SessionManager;
import com.payplus.app.databinding.ActivitySendPaymentBinding;
import com.payplus.app.util.ApiHelper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SendPaymentActivity extends AppCompatActivity {

    private static final String[] DEMO_VPAS = {
            "alice@demo", "bob@demo", "carol@demo", "dave@demo"
    };

    private ActivitySendPaymentBinding binding;
    private SessionManager session;
    private final List<String> receiverOptions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = SessionManager.getInstance(this);
        binding = ActivitySendPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Send payment");
        }

        for (String vpa : DEMO_VPAS) {
            if (!vpa.equals(session.getVpa())) {
                receiverOptions.add(vpa);
            }
        }

        binding.receiverSpinner.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, receiverOptions));

        binding.payButton.setOnClickListener(v -> payFromWallet());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void payFromWallet() {
        if (receiverOptions.isEmpty()) {
            ApiHelper.toast(this, "No receivers available");
            return;
        }

        String receiver = binding.receiverSpinner.getSelectedItem().toString();
        String amountStr = binding.amountInput.getText().toString().trim();
        String pin = binding.pinInput.getText().toString().trim();

        if (TextUtils.isEmpty(amountStr) || TextUtils.isEmpty(pin)) {
            ApiHelper.toast(this, "Enter amount and PIN");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            ApiHelper.toast(this, "Invalid amount");
            return;
        }

        setLoading(true);
        WalletPayRequest request = new WalletPayRequest(session.getVpa(), receiver, amount, pin);
        ApiHelper.enqueue(this,
                ApiClient.getApi(this).payFromWallet(request),
                new ApiHelper.ApiCallback<Transaction>() {
                    @Override
                    public void onSuccess(Transaction data) {
                        setLoading(false);
                        ApiHelper.toast(SendPaymentActivity.this,
                                "Paid " + ApiHelper.formatRupee(data.amount) + " to " + data.receiverVpa);
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        ApiHelper.toast(SendPaymentActivity.this, "Payment failed: " + message);
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.payButton.setEnabled(!loading);
    }
}
