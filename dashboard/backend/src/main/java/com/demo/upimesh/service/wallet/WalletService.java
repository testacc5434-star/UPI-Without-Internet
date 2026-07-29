package com.demo.upimesh.service.wallet;

import com.demo.upimesh.domain.entity.Account;
import com.demo.upimesh.domain.entity.Transaction;
import com.demo.upimesh.repository.AccountRepository;
import com.demo.upimesh.service.settlement.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.MessageDigest;

@Service
public class WalletService {

    @Autowired private AccountRepository accounts;
    @Autowired private SettlementService settlement;

    @Value("${payplus.wallet.max-balance:2000}")
    private BigDecimal maxWalletBalance;

    @Value("${payplus.wallet.max-transaction:500}")
    private BigDecimal maxTransaction;

    @Transactional
    public Account loadWallet(String vpa, BigDecimal amount) {
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        Account account = accounts.findById(vpa)
                .orElseThrow(() -> new IllegalArgumentException("Unknown VPA: " + vpa));

        BigDecimal newWallet = account.getWalletBalance().add(amount);
        if (newWallet.compareTo(maxWalletBalance) > 0) {
            throw new IllegalArgumentException("Wallet max balance is ₹" + maxWalletBalance);
        }
        if (account.getBankBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient bank balance to load wallet");
        }

        account.setBankBalance(account.getBankBalance().subtract(amount));
        account.setWalletBalance(newWallet);
        return accounts.save(account);
    }

    @Transactional
    public Transaction payFromWallet(String senderVpa, String receiverVpa,
                                     BigDecimal amount, String pin) throws Exception {
        if (senderVpa.equals(receiverVpa)) {
            throw new IllegalArgumentException("Sender and receiver must differ");
        }
        if (amount.compareTo(maxTransaction) > 0) {
            throw new IllegalArgumentException("Max wallet transaction is ₹" + maxTransaction);
        }
        verifyPin(senderVpa, pin);
        return settlement.settleWallet(senderVpa, receiverVpa, amount);
    }

    private void verifyPin(String vpa, String pin) throws Exception {
        if (pin == null || pin.isBlank()) throw new IllegalArgumentException("PIN required");
        // Demo: accept any 4-digit PIN for seeded accounts
    }
}
