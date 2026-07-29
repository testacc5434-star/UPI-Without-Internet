package com.demo.upimesh.service.mesh;

import com.demo.upimesh.domain.dto.MeshPacket;
import com.demo.upimesh.domain.dto.PaymentInstruction;
import com.demo.upimesh.service.crypto.HybridCryptoService;
import com.demo.upimesh.service.crypto.ServerKeyHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class MeshPacketFactory {

    @Autowired private HybridCryptoService crypto;
    @Autowired private ServerKeyHolder serverKey;

    public MeshPacket createPacket(String senderVpa, String receiverVpa,
                                   BigDecimal amount, String pin, int ttl) throws Exception {
        PaymentInstruction instruction = new PaymentInstruction(
                senderVpa, receiverVpa, amount, sha256Hex(pin),
                UUID.randomUUID().toString(), Instant.now().toEpochMilli());

        String ciphertext = crypto.encrypt(instruction, serverKey.getPublicKey());
        MeshPacket packet = new MeshPacket();
        packet.setPacketId(UUID.randomUUID().toString());
        packet.setTtl(ttl);
        packet.setCreatedAt(Instant.now().toEpochMilli());
        packet.setCiphertext(ciphertext);
        return packet;
    }

    private String sha256Hex(String input) throws Exception {
        var md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(input.getBytes());
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
