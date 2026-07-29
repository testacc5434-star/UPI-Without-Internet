package com.payplus.app.api.model;

import java.math.BigDecimal;

public class WalletLoadRequest {
    public String vpa;
    public BigDecimal amount;

    public WalletLoadRequest(String vpa, BigDecimal amount) {
        this.vpa = vpa;
        this.amount = amount;
    }
}
