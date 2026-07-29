package com.demo.upimesh.service.mesh;

import com.demo.upimesh.domain.dto.MeshPacket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Demo helper: simulates sender phone creating an encrypted mesh packet. */
@Service
public class DemoService {

    @Autowired private MeshPacketFactory packetFactory;

    public MeshPacket createPacket(String senderVpa, String receiverVpa,
                                   BigDecimal amount, String pin, int ttl) throws Exception {
        return packetFactory.createPacket(senderVpa, receiverVpa, amount, pin, ttl);
    }
}
