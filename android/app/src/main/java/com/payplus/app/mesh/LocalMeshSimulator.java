package com.payplus.app.mesh;

import android.content.Context;

import com.payplus.app.api.model.MeshPacket;
import com.payplus.app.data.local.PayplusDatabase;

import java.util.Arrays;
import java.util.List;

/**
 * Software mesh simulator on the phone — mirrors backend MeshSimulatorService.
 * Virtual devices gossip packets until a bridge uploads when online.
 */
public class LocalMeshSimulator {

    public static final String DEVICE_SELF = "phone-self";
    public static final String DEVICE_STRANGER_1 = "stranger-1";
    public static final String DEVICE_STRANGER_2 = "stranger-2";
    public static final String DEVICE_BRIDGE = "phone-bridge";

    public static final List<String> ALL_DEVICES = Arrays.asList(
            DEVICE_SELF, DEVICE_STRANGER_1, DEVICE_STRANGER_2, DEVICE_BRIDGE);

    private final MeshPacketDao dao;

    public LocalMeshSimulator(Context context) {
        dao = PayplusDatabase.getInstance(context).meshPacketDao();
    }

    public void inject(MeshPacket packet, String deviceId, int hopCount) {
        if (dao.holds(packet.packetId, deviceId)) return;
        MeshPacketEntity e = new MeshPacketEntity();
        e.packetId = packet.packetId;
        e.ciphertext = packet.ciphertext;
        e.ttl = packet.ttl;
        e.createdAt = packet.createdAt;
        e.holderDeviceId = deviceId;
        e.hopCount = hopCount;
        dao.insert(e);
    }

    public int gossipOnce() {
        int transfers = 0;
        List<MeshPacketEntity> snapshot = dao.findAll();

        for (MeshPacketEntity pkt : snapshot) {
            if (pkt.ttl <= 0) continue;
            for (String dst : ALL_DEVICES) {
                if (dst.equals(pkt.holderDeviceId)) continue;
                if (dao.holds(pkt.packetId, dst)) continue;

                MeshPacketEntity copy = new MeshPacketEntity();
                copy.packetId = pkt.packetId;
                copy.ciphertext = pkt.ciphertext;
                copy.ttl = pkt.ttl - 1;
                copy.createdAt = pkt.createdAt;
                copy.holderDeviceId = dst;
                copy.hopCount = pkt.hopCount + 1;
                if (dao.insert(copy) > 0) transfers++;
            }
        }
        return transfers;
    }

    public List<MeshPacketEntity> getBridgePackets() {
        return dao.findByDevice(DEVICE_BRIDGE);
    }

    public int countForDevice(String deviceId) {
        return dao.countByDevice(deviceId);
    }

    public void clear() {
        dao.clearAll();
    }

    public MeshPacket toWire(MeshPacketEntity entity) {
        MeshPacket p = new MeshPacket();
        p.packetId = entity.packetId;
        p.ciphertext = entity.ciphertext;
        p.ttl = entity.ttl;
        p.createdAt = entity.createdAt;
        return p;
    }
}
