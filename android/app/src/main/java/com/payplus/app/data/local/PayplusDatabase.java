package com.payplus.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.payplus.app.mesh.MeshPacketDao;
import com.payplus.app.mesh.MeshPacketEntity;

@Database(entities = {WalletCacheEntity.class, MeshPacketEntity.class}, version = 2, exportSchema = false)
public abstract class PayplusDatabase extends RoomDatabase {

    private static PayplusDatabase instance;

    public abstract WalletCacheDao walletCacheDao();

    public abstract MeshPacketDao meshPacketDao();

    public static synchronized PayplusDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    PayplusDatabase.class,
                    "payplus_local.db"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
