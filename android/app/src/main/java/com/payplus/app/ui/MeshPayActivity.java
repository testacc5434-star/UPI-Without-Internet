package com.payplus.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.payplus.app.api.model.MeshPacket;
import com.payplus.app.crypto.ServerKeyCache;
import com.payplus.app.data.SessionManager;
import com.payplus.app.databinding.ActivityMeshPayBinding;
import com.payplus.app.mesh.LocalMeshSimulator;
import com.payplus.app.mesh.MeshPacketFactory;
import com.payplus.app.util.ApiHelper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;

public class MeshPayActivity extends AppCompatActivity {

    private static final List<String> RECEIVERS = Arrays.asList(
            "alice@demo", "bob@demo", "carol@demo", "dave@demo");

    private ActivityMeshPayBinding binding;
    private SessionManager session;
    private final MeshPacketFactory packetFactory = new MeshPacketFactory();
    private final ServerKeyCache keyCache = new ServerKeyCache(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = SessionManager.getInstance(this);
        binding = ActivityMeshPayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mesh payment");
        }

        List<String> options = new java.util.ArrayList<>();
        for (String vpa : RECEIVERS) {
            if (!vpa.equals(session.getVpa())) options.add(vpa);
        }
        binding.receiverSpinner.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, options));

        binding.createButton.setOnClickListener(v -> createMeshPayment());
        binding.openHubButton.setOnClickListener(v ->
                startActivity(new Intent(this, MeshHubActivity.class)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void createMeshPayment() {
        String receiver = binding.receiverSpinner.getSelectedItem().toString();
        String amountStr = binding.amountInput.getText().toString().trim();
        String pin = binding.pinInput.getText().toString().trim();
        int ttl = 5;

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

        keyCache.fetchAndCache(this, new ApiHelper.ApiCallback<java.security.PublicKey>() {
            @Override
            public void onSuccess(java.security.PublicKey publicKey) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    try {
                        MeshPacket packet = packetFactory.create(
                                publicKey, session.getVpa(), receiver, amount, pin, ttl);
                        LocalMeshSimulator mesh = new LocalMeshSimulator(MeshPayActivity.this);
                        mesh.inject(packet, LocalMeshSimulator.DEVICE_SELF, 0);

                        runOnUiThread(() -> {
                            setLoading(false);
                            ApiHelper.toast(MeshPayActivity.this,
                                    "Encrypted packet created — open Mesh Hub to gossip & upload");
                            binding.statusText.setText(
                                    "Packet " + packet.packetId.substring(0, 8) + "… on your phone (offline)");
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            ApiHelper.toast(MeshPayActivity.this, "Encrypt failed: " + e.getMessage());
                        });
                    }
                });
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                ApiHelper.toast(MeshPayActivity.this, "Server key failed: " + message);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.createButton.setEnabled(!loading);
    }
}
