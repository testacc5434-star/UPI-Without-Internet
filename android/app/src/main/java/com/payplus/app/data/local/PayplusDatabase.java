package com.payplus.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {WalletCacheEntity.class}, version = 1, exportSchema = false)
public abstract class PayplusDatabase extends RoomDatabase {

    private static PayplusDatabase instance;

    public abstract WalletCacheDao walletCacheDao();

    public static synchronized PayplusDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    PayplusDatabase.class,
                    "payplus_local.db"
            ).build();
        }
        return instance;
    }
}
