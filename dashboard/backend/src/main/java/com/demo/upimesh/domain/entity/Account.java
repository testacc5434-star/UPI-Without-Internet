package com.demo.upimesh.domain.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "accounts")
public class Account {

    @Id
    private String vpa;

    private String holderName;
    private BigDecimal bankBalance;
    private BigDecimal walletBalance;

    @Version
    private Long version;

    public Account() {}

    public Account(String vpa, String holderName, BigDecimal bankBalance) {
        this.vpa = vpa;
        this.holderName = holderName;
        this.bankBalance = bankBalance;
        this.walletBalance = BigDecimal.ZERO;
    }

    public String getVpa() { return vpa; }
    public void setVpa(String vpa) { this.vpa = vpa; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public BigDecimal getBankBalance() { return bankBalance; }
    public void setBankBalance(BigDecimal bankBalance) { this.bankBalance = bankBalance; }

    public BigDecimal getWalletBalance() { return walletBalance; }
    public void setWalletBalance(BigDecimal walletBalance) { this.walletBalance = walletBalance; }

    public BigDecimal getBalance() { return bankBalance; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
