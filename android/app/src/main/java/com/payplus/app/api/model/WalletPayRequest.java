package com.payplus.app.api.model;

import java.math.BigDecimal;

public class WalletPayRequest {
    public String senderVpa;
    public String receiverVpa;
    public BigDecimal amount;
    public String pin;

    public WalletPayRequest(String senderVpa, String receiverVpa, BigDecimal amount, String pin) {
        this.senderVpa = senderVpa;
        this.receiverVpa = receiverVpa;
        this.amount = amount;
        this.pin = pin;
    }
}
