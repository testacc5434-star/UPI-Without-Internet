package com.payplus.app.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.payplus.app.databinding.ActivityMeshHubBinding;
import com.payplus.app.mesh.BridgeUploader;
import com.payplus.app.mesh.LocalMeshSimulator;
import com.payplus.app.util.ApiHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MeshHubActivity extends AppCompatActivity {

    private ActivityMeshHubBinding binding;
    private LocalMeshSimulator mesh;
    private MeshDeviceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMeshHubBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mesh = new LocalMeshSimulator(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mesh hub");
        }

        adapter = new MeshDeviceAdapter();
        binding.deviceList.setLayoutManager(new LinearLayoutManager(this));
        binding.deviceList.setAdapter(adapter);

        binding.gossipButton.setOnClickListener(v -> runGossip());
        binding.bridgeButton.setOnClickListener(v -> bridgeUpload());
        binding.clearButton.setOnClickListener(v -> {
            mesh.clear();
            refreshState();
            ApiHelper.toast(this, "Mesh cleared");
        });

        refreshState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshState();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void refreshState() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<MeshDeviceAdapter.DeviceRow> rows = new ArrayList<>();
            for (String device : LocalMeshSimulator.ALL_DEVICES) {
                int count = mesh.countForDevice(device);
                boolean bridge = LocalMeshSimulator.DEVICE_BRIDGE.equals(device);
                rows.add(new MeshDeviceAdapter.DeviceRow(device, count, bridge));
            }
            runOnUiThread(() -> adapter.submit(rows));
        });
    }

    private void runGossip() {
        binding.progressBar.setVisibility(View.VISIBLE);
        Executors.newSingleThreadExecutor().execute(() -> {
            int transfers = mesh.gossipOnce();
            runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                binding.logText.setText("Gossip: " + transfers + " transfer(s). Packets spread across mesh.");
                refreshState();
            });
        });
    }

    private void bridgeUpload() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.bridgeButton.setEnabled(false);
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                BridgeUploader uploader = new BridgeUploader(MeshHubActivity.this);
                List<BridgeUploader.UploadResult> results = uploader.uploadAll(MeshHubActivity.this);
                StringBuilder log = new StringBuilder();
                log.append("Bridge uploads: ").append(results.size()).append("\n");
                for (BridgeUploader.UploadResult r : results) {
                    log.append("  ").append(r.packetIdShort).append(" → ")
                            .append(r.outcome);
                    if (r.detail != null && !r.detail.isEmpty()) {
                        log.append(" (").append(r.detail).append(")");
                    }
                    log.append("\n");
                }
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.bridgeButton.setEnabled(true);
                    binding.logText.setText(log.toString());
                    ApiHelper.toast(MeshHubActivity.this, "Bridge upload complete");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.bridgeButton.setEnabled(true);
                    ApiHelper.toast(MeshHubActivity.this, "Upload failed: " + e.getMessage());
                });
            }
        });
    }
}
