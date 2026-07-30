package com.payplus.app.mesh;

import android.content.Context;

import com.payplus.app.api.ApiClient;
import com.payplus.app.api.model.IngestResult;
import com.payplus.app.api.model.MeshPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Response;

public class BridgeUploader {

    public static class UploadResult {
        public final String packetIdShort;
        public final String outcome;
        public final String detail;

        public UploadResult(String packetIdShort, String outcome, String detail) {
            this.packetIdShort = packetIdShort;
            this.outcome = outcome;
            this.detail = detail;
        }
    }

    private final LocalMeshSimulator mesh;

    public BridgeUploader(Context context) {
        mesh = new LocalMeshSimulator(context);
    }

    public List<UploadResult> uploadAll(Context context) throws InterruptedException {
        List<MeshPacketEntity> bridgePackets = mesh.getBridgePackets();
        List<UploadResult> results = new ArrayList<>();
        if (bridgePackets.isEmpty()) return results;

        ExecutorService pool = Executors.newFixedThreadPool(3);
        CountDownLatch latch = new CountDownLatch(bridgePackets.size());

        for (MeshPacketEntity entity : bridgePackets) {
            pool.submit(() -> {
                try {
                    MeshPacket packet = mesh.toWire(entity);
                    Call<IngestResult> call = ApiClient.getApi(context).bridgeIngest(
                            packet,
                            LocalMeshSimulator.DEVICE_BRIDGE,
                            entity.hopCount);
                    Response<IngestResult> response = call.execute();
                    synchronized (results) {
                        if (response.isSuccessful() && response.body() != null) {
                            IngestResult r = response.body();
                            String detail = r.reason != null ? r.reason : "";
                            results.add(new UploadResult(
                                    packet.packetId.substring(0, 8),
                                    r.outcome,
                                    detail));
                        } else {
                            results.add(new UploadResult(
                                    packet.packetId.substring(0, 8),
                                    "ERROR",
                                    "HTTP " + response.code()));
                        }
                    }
                } catch (Exception e) {
                    synchronized (results) {
                        results.add(new UploadResult("?", "ERROR", e.getMessage()));
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        pool.shutdown();
        return results;
    }
}
