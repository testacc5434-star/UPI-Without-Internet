package com.payplus.app.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.Account;
import com.payplus.app.api.model.MeshAvailabilityResponse;
import com.payplus.app.api.model.Transaction;
import com.payplus.app.data.SessionManager;
import com.payplus.app.data.local.PayplusDatabase;
import com.payplus.app.data.local.WalletCacheEntity;
import com.payplus.app.databinding.ActivityHomeBinding;
import com.payplus.app.util.ApiHelper;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private SessionManager session;
    private TransactionAdapter transactionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = SessionManager.getInstance(this);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setTitle("Payplus");
        setSupportActionBar(binding.toolbar);

        binding.greetingText.setText("Hello, " + session.getHolderName());
        binding.vpaText.setText(session.getVpa());

        transactionAdapter = new TransactionAdapter();
        binding.transactionsList.setLayoutManager(new LinearLayoutManager(this));
        binding.transactionsList.setAdapter(transactionAdapter);

        binding.swipeRefresh.setOnRefreshListener(this::refreshAll);

        binding.loadWalletButton.setOnClickListener(v ->
                startActivity(new Intent(this, LoadWalletActivity.class)));

        binding.sendPaymentButton.setOnClickListener(v ->
                startActivity(new Intent(this, SendPaymentActivity.class)));

        binding.meshPayButton.setOnClickListener(v ->
                startActivity(new Intent(this, MeshPayActivity.class)));

        binding.meshHubButton.setOnClickListener(v ->
                startActivity(new Intent(this, MeshHubActivity.class)));

        binding.logoutButton.setOnClickListener(v -> {
            session.clear();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        showCachedBalance();
        refreshAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAll();
    }

    private void showCachedBalance() {
        Executors.newSingleThreadExecutor().execute(() -> {
            WalletCacheEntity cached = PayplusDatabase.getInstance(this)
                    .walletCacheDao().findByVpa(session.getVpa());
            if (cached != null) {
                runOnUiThread(() -> applyBalance(cached.bankBalance, cached.walletBalance));
            }
        });
    }

    private void refreshAll() {
        binding.swipeRefresh.setRefreshing(true);
        fetchMeshStatus();
        fetchAccount();
        fetchTransactions();
    }

    private void fetchMeshStatus() {
        ApiHelper.enqueue(this,
                ApiClient.getApi(this).meshAvailability(0),
                new ApiHelper.ApiCallback<MeshAvailabilityResponse>() {
                    @Override
                    public void onSuccess(MeshAvailabilityResponse data) {
                        applyMeshIndicator(data);
                    }

                    @Override
                    public void onError(String message) {
                        binding.meshStatusText.setText("Mesh: unavailable");
                        binding.meshIndicator.setBackgroundColor(Color.GRAY);
                    }
                });
    }

    private void applyMeshIndicator(MeshAvailabilityResponse data) {
        binding.meshStatusText.setText(data.message);
        binding.meshDevicesText.setText(data.nearbyDevices + " nearby device(s)");

        int color;
        if ("GREEN".equals(data.status)) {
            color = Color.parseColor("#22c55e");
        } else if ("YELLOW".equals(data.status)) {
            color = Color.parseColor("#eab308");
        } else {
            color = Color.parseColor("#ef4444");
        }
        binding.meshIndicator.setBackgroundColor(color);

        binding.sendPaymentButton.setEnabled(true);
        if ("RED".equals(data.status)) {
            binding.meshHintText.setText("Mesh offline — use Mesh pay + hub, or wallet payment");
        } else if ("GREEN".equals(data.status)) {
            binding.meshHintText.setText("Mesh available — try Mesh pay, gossip, then bridge upload");
        } else {
            binding.meshHintText.setText("Weak mesh — Mesh pay works offline; bridge when online");
        }
    }

    private void fetchAccount() {
        ApiHelper.enqueue(this,
                ApiClient.getApi(this).getAccounts(),
                new ApiHelper.ApiCallback<List<Account>>() {
                    @Override
                    public void onSuccess(List<Account> data) {
                        binding.swipeRefresh.setRefreshing(false);
                        for (Account account : data) {
                            if (session.getVpa().equals(account.vpa)) {
                                BigDecimal bank = account.bankBalance != null ? account.bankBalance
                                        : (account.balance != null ? account.balance : BigDecimal.ZERO);
                                BigDecimal wallet = account.walletBalance != null
                                        ? account.walletBalance : BigDecimal.ZERO;
                                applyBalance(bank.toPlainString(), wallet.toPlainString());
                                cacheAccount(account);
                                break;
                            }
                        }
                    }

                    @Override
                    public void onError(String message) {
                        binding.swipeRefresh.setRefreshing(false);
                        ApiHelper.toast(HomeActivity.this, "Could not load balances");
                    }
                });
    }

    private void fetchTransactions() {
        ApiHelper.enqueue(this,
                ApiClient.getApi(this).getTransactions(),
                new ApiHelper.ApiCallback<List<Transaction>>() {
                    @Override
                    public void onSuccess(List<Transaction> data) {
                        transactionAdapter.submitList(data);
                        binding.emptyTransactions.setVisibility(
                                data.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onError(String message) {
                        binding.emptyTransactions.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void applyBalance(String bank, String wallet) {
        binding.bankBalanceText.setText(ApiHelper.formatRupee(new BigDecimal(bank)));
        binding.walletBalanceText.setText(ApiHelper.formatRupee(new BigDecimal(wallet)));
    }

    private void cacheAccount(Account account) {
        Executors.newSingleThreadExecutor().execute(() -> {
            BigDecimal bank = account.bankBalance != null ? account.bankBalance
                    : (account.balance != null ? account.balance : BigDecimal.ZERO);
            BigDecimal wallet = account.walletBalance != null
                    ? account.walletBalance : BigDecimal.ZERO;
            PayplusDatabase.getInstance(this).walletCacheDao().upsert(
                    new WalletCacheEntity(account.vpa, account.holderName, bank, wallet));
        });
    }
}
