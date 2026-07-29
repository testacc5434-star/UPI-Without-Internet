package com.demo.upimesh.controller.api;

import com.demo.upimesh.domain.dto.MeshPacket;
import com.demo.upimesh.service.mesh.MeshSimulatorService;
import com.demo.upimesh.service.settlement.BridgeIngestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bridge")
public class BridgeController {

    @Autowired private BridgeIngestionService bridge;
    @Autowired private MeshSimulatorService mesh;

    @PostMapping("/ingest")
    public ResponseEntity<?> ingest(
            @RequestBody MeshPacket packet,
            @RequestHeader(value = "X-Bridge-Node-Id", defaultValue = "unknown") String bridgeNodeId,
            @RequestHeader(value = "X-Hop-Count", defaultValue = "0") int hopCount) {
        return ResponseEntity.ok(bridge.ingest(packet, bridgeNodeId, hopCount));
    }
}
