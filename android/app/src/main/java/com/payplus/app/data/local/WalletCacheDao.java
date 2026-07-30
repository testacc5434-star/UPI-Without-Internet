package com.payplus.app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface WalletCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(WalletCacheEntity entity);

    @Query("SELECT * FROM wallet_cache WHERE vpa = :vpa LIMIT 1")
    WalletCacheEntity findByVpa(String vpa);
}
