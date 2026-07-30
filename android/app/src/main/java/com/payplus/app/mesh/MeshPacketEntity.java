package com.payplus.app.mesh;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "mesh_packets",
        indices = {@Index(value = {"packetId", "holderDeviceId"}, unique = true)})
public class MeshPacketEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String packetId;
    @NonNull
    public String ciphertext;
    public int ttl;
    public long createdAt;
    /** Simulated device holding this packet, e.g. phone-self, stranger-1, phone-bridge */
    @NonNull
    public String holderDeviceId;
    public int hopCount;

    public MeshPacketEntity() {}
}
