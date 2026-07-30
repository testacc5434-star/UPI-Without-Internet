package com.payplus.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(tableName = "wallet_cache")
public class WalletCacheEntity {

    @NonNull
    @PrimaryKey
    public String vpa;

    public String holderName;
    public String bankBalance;
    public String walletBalance;
    public long updatedAt;

    public WalletCacheEntity() {}

    public WalletCacheEntity(String vpa, String holderName, BigDecimal bank, BigDecimal wallet) {
        this.vpa = vpa;
        this.holderName = holderName;
        this.bankBalance = bank != null ? bank.toPlainString() : "0";
        this.walletBalance = wallet != null ? wallet.toPlainString() : "0";
        this.updatedAt = System.currentTimeMillis();
    }
}
