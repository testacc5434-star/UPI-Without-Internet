package com.payplus.app.api.model;

import java.math.BigDecimal;

public class PaymentInstruction {
    public String senderVpa;
    public String receiverVpa;
    public BigDecimal amount;
    public String pinHash;
    public String nonce;
    public long signedAt;

    public PaymentInstruction() {}

    public PaymentInstruction(String senderVpa, String receiverVpa, BigDecimal amount,
                              String pinHash, String nonce, long signedAt) {
        this.senderVpa = senderVpa;
        this.receiverVpa = receiverVpa;
        this.amount = amount;
        this.pinHash = pinHash;
        this.nonce = nonce;
        this.signedAt = signedAt;
    }
}
