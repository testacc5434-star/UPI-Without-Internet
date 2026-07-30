package com.payplus.app.mesh;

import com.payplus.app.api.model.MeshPacket;
import com.payplus.app.api.model.PaymentInstruction;
import com.payplus.app.crypto.HybridCryptoService;
import com.payplus.app.crypto.ServerKeyCache;

import java.math.BigDecimal;
import java.security.PublicKey;
import java.util.UUID;

public class MeshPacketFactory {

    private final HybridCryptoService crypto = new HybridCryptoService();

    public MeshPacket create(PublicKey serverKey, String senderVpa, String receiverVpa,
                             BigDecimal amount, String pin, int ttl) throws Exception {
        PaymentInstruction instruction = new PaymentInstruction(
                senderVpa,
                receiverVpa,
                amount,
                ServerKeyCache.sha256Hex(pin),
                UUID.randomUUID().toString(),
                System.currentTimeMillis());

        String ciphertext = crypto.encrypt(instruction, serverKey);

        MeshPacket packet = new MeshPacket();
        packet.packetId = UUID.randomUUID().toString();
        packet.ttl = ttl;
        packet.createdAt = System.currentTimeMillis();
        packet.ciphertext = ciphertext;
        return packet;
    }
}
