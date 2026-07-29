package com.demo.upimesh.service.settlement;

import com.demo.upimesh.domain.dto.PaymentInstruction;
import com.demo.upimesh.domain.entity.Account;
import com.demo.upimesh.domain.entity.Transaction;
import com.demo.upimesh.domain.enums.PaymentMode;
import com.demo.upimesh.domain.enums.TransactionStatus;
import com.demo.upimesh.repository.AccountRepository;
import com.demo.upimesh.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);

    @Autowired private AccountRepository accounts;
    @Autowired private TransactionRepository transactions;

    @Transactional
    public Transaction settleMesh(PaymentInstruction instruction, String packetHash,
                                  String bridgeNodeId, int hopCount) {
        Account sender = accounts.findById(instruction.getSenderVpa())
                .orElseThrow(() -> new IllegalArgumentException("Unknown sender: " + instruction.getSenderVpa()));
        Account receiver = accounts.findById(instruction.getReceiverVpa())
                .orElseThrow(() -> new IllegalArgumentException("Unknown receiver: " + instruction.getReceiverVpa()));

        BigDecimal amount = instruction.getAmount();
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");

        if (sender.getBankBalance().compareTo(amount) < 0) {
            log.warn("Insufficient bank balance: {} has ₹{}, tried ₹{}",
                    sender.getVpa(), sender.getBankBalance(), amount);
            return record(instruction, packetHash, bridgeNodeId, hopCount, PaymentMode.MESH, TransactionStatus.REJECTED);
        }

        sender.setBankBalance(sender.getBankBalance().subtract(amount));
        receiver.setBankBalance(receiver.getBankBalance().add(amount));
        accounts.save(sender);
        accounts.save(receiver);

        Transaction tx = record(instruction, packetHash, bridgeNodeId, hopCount, PaymentMode.MESH, TransactionStatus.SETTLED);
        log.info("MESH SETTLED ₹{} from {} to {} (hash={})", amount, sender.getVpa(), receiver.getVpa(),
                packetHash.substring(0, 12) + "...");
        return tx;
    }

    @Transactional
    public Transaction settleWallet(String senderVpa, String receiverVpa, BigDecimal amount) {
        Account sender = accounts.findById(senderVpa)
                .orElseThrow(() -> new IllegalArgumentException("Unknown sender: " + senderVpa));
        Account receiver = accounts.findById(receiverVpa)
                .orElseThrow(() -> new IllegalArgumentException("Unknown receiver: " + receiverVpa));

        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (sender.getWalletBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient wallet balance");
        }

        sender.setWalletBalance(sender.getWalletBalance().subtract(amount));
        receiver.setBankBalance(receiver.getBankBalance().add(amount));
        accounts.save(sender);
        accounts.save(receiver);

        PaymentInstruction stub = new PaymentInstruction(senderVpa, receiverVpa, amount, "", "", System.currentTimeMillis());
        String hash = "wallet-" + java.util.UUID.randomUUID().toString().replace("-", "");
        Transaction tx = record(stub, hash, "wallet-instant", 0, PaymentMode.WALLET, TransactionStatus.SETTLED);
        log.info("WALLET SETTLED ₹{} from {} to {}", amount, senderVpa, receiverVpa);
        return tx;
    }

    @Transactional
    public Transaction recordExpired(PaymentInstruction instruction, String packetHash,
                                     String bridgeNodeId, int hopCount) {
        return record(instruction, packetHash, bridgeNodeId, hopCount, PaymentMode.MESH, TransactionStatus.EXPIRED);
    }

    private Transaction record(PaymentInstruction instruction, String packetHash, String bridgeNodeId,
                               int hopCount, PaymentMode mode, TransactionStatus status) {
        Transaction tx = new Transaction();
        tx.setId(java.util.UUID.randomUUID().toString());
        tx.setPacketHash(packetHash);
        tx.setSenderVpa(instruction.getSenderVpa());
        tx.setReceiverVpa(instruction.getReceiverVpa());
        tx.setAmount(instruction.getAmount());
        tx.setPaymentMode(mode);
        tx.setSignedAt(Instant.ofEpochMilli(instruction.getSignedAt()));
        tx.setSettledAt(Instant.now());
        tx.setBridgeNodeId(bridgeNodeId);
        tx.setHopCount(hopCount);
        tx.setStatus(status);
        return transactions.save(tx);
    }
}
