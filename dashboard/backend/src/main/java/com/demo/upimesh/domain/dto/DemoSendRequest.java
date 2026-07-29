package com.demo.upimesh.domain.dto;

import java.math.BigDecimal;

public class DemoSendRequest {
    public String senderVpa;
    public String receiverVpa;
    public BigDecimal amount;
    public String pin;
    public Integer ttl;
    public String startDevice;
}
