package com.payplus.app.api.model;

import java.math.BigDecimal;

public class Transaction {
    public String id;
    public String senderVpa;
    public String receiverVpa;
    public BigDecimal amount;
    public String paymentMode;
    public String status;
    public String bridgeNodeId;
    public String settledAt;
}
