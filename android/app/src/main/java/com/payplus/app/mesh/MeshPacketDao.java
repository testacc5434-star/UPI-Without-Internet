package com.payplus.app.mesh;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MeshPacketDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(MeshPacketEntity entity);

    @Query("SELECT * FROM mesh_packets WHERE holderDeviceId = :deviceId")
    List<MeshPacketEntity> findByDevice(String deviceId);

    @Query("SELECT * FROM mesh_packets")
    List<MeshPacketEntity> findAll();

    @Query("SELECT COUNT(*) FROM mesh_packets WHERE holderDeviceId = :deviceId")
    int countByDevice(String deviceId);

    @Query("SELECT EXISTS(SELECT 1 FROM mesh_packets WHERE packetId = :packetId AND holderDeviceId = :deviceId)")
    boolean holds(String packetId, String deviceId);

    @Query("DELETE FROM mesh_packets")
    void clearAll();
}
