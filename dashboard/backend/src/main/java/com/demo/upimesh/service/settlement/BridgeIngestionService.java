package com.demo.upimesh.service.settlement;

import com.demo.upimesh.domain.dto.MeshPacket;
import com.demo.upimesh.domain.dto.PaymentInstruction;
import com.demo.upimesh.domain.entity.Transaction;
import com.demo.upimesh.service.crypto.HybridCryptoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class BridgeIngestionService {

    private static final Logger log = LoggerFactory.getLogger(BridgeIngestionService.class);

    @Autowired private HybridCryptoService crypto;
    @Autowired private IdempotencyService idempotency;
    @Autowired private SettlementService settlement;

    @Value("${upi.mesh.packet-max-age-seconds:86400}")
    private long maxAgeSeconds;

    @Value("${upi.mesh.settlement-window-seconds:600}")
    private long settlementWindowSeconds;

    public IngestResult ingest(MeshPacket packet, String bridgeNodeId, int hopCount) {
        try {
            String packetHash = crypto.hashCiphertext(packet.getCiphertext());

            if (!idempotency.claim(packetHash)) {
                log.info("DUPLICATE packet {} from bridge {} — dropped",
                        packetHash.substring(0, 12) + "...", bridgeNodeId);
                return IngestResult.duplicate(packetHash);
            }

            PaymentInstruction instruction;
            try {
                instruction = crypto.decrypt(packet.getCiphertext());
            } catch (Exception e) {
                log.warn("Decryption failed: {}", e.getMessage());
                return IngestResult.invalid(packetHash, "decryption_failed");
            }

            long ageSeconds = (Instant.now().toEpochMilli() - instruction.getSignedAt()) / 1000;
            if (ageSeconds > settlementWindowSeconds) {
                log.warn("Packet expired ({}s > {}s window)", ageSeconds, settlementWindowSeconds);
                Transaction tx = settlement.recordExpired(instruction, packetHash, bridgeNodeId, hopCount);
                return IngestResult.expired(packetHash, tx.getId());
            }
            if (ageSeconds > maxAgeSeconds) {
                return IngestResult.invalid(packetHash, "stale_packet");
            }
            if (ageSeconds < -300) {
                return IngestResult.invalid(packetHash, "future_dated");
            }

            Transaction tx = settlement.settleMesh(instruction, packetHash, bridgeNodeId, hopCount);
            if (tx.getStatus().name().equals("REJECTED")) {
                return IngestResult.rejected(packetHash, tx.getId());
            }
            return IngestResult.settled(packetHash, tx);

        } catch (Exception e) {
            log.error("Ingestion error: {}", e.getMessage(), e);
            return IngestResult.invalid("?", "internal_error: " + e.getMessage());
        }
    }

    public record IngestResult(String outcome, String packetHash, String reason, String transactionId) {
        public static IngestResult settled(String hash, Transaction tx) {
            return new IngestResult("SETTLED", hash, null, tx.getId());
        }
        public static IngestResult duplicate(String hash) {
            return new IngestResult("DUPLICATE_DROPPED", hash, null, null);
        }
        public static IngestResult invalid(String hash, String reason) {
            return new IngestResult("INVALID", hash, reason, null);
        }
        public static IngestResult expired(String hash, String txId) {
            return new IngestResult("EXPIRED", hash, "settlement_window_exceeded", txId);
        }
        public static IngestResult rejected(String hash, String txId) {
            return new IngestResult("REJECTED", hash, "insufficient_balance", txId);
        }
    }
}
