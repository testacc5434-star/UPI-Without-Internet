package com.demo.upimesh.controller.api;

import com.demo.upimesh.domain.dto.MeshAvailabilityResponse;
import com.demo.upimesh.service.mesh.MeshAvailabilityService;
import com.demo.upimesh.service.mesh.MeshSimulatorService;
import com.demo.upimesh.service.mesh.VirtualDevice;
import com.demo.upimesh.service.settlement.IdempotencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mesh")
public class MeshController {

    @Autowired private MeshSimulatorService mesh;
    @Autowired private IdempotencyService idempotency;
    @Autowired private MeshAvailabilityService availability;

    @GetMapping("/state")
    public Map<String, Object> meshState() {
        List<Map<String, Object>> deviceData = new ArrayList<>();
        for (VirtualDevice d : mesh.getDevices()) {
            deviceData.add(Map.of(
                    "deviceId", d.getDeviceId(),
                    "hasInternet", d.hasInternet(),
                    "packetCount", d.packetCount(),
                    "packetIds", d.getHeldPackets().stream()
                            .map(p -> p.getPacketId().substring(0, 8))
                            .toList()
            ));
        }
        return Map.of(
                "devices", deviceData,
                "idempotencyCacheSize", idempotency.size()
        );
    }

    @GetMapping("/availability")
    public MeshAvailabilityResponse availability(
            @RequestParam(defaultValue = "0") int nearbyDevices) {
        return availability.evaluate(nearbyDevices);
    }

    @PostMapping("/gossip")
    public Map<String, Object> meshGossip() {
        MeshSimulatorService.GossipResult r = mesh.gossipOnce();
        return Map.of("transfers", r.transfers(), "deviceCounts", r.deviceCounts());
    }

    @PostMapping("/reset")
    public Map<String, Object> meshReset() {
        mesh.resetMesh();
        idempotency.clear();
        return Map.of("status", "mesh and idempotency cache cleared");
    }
}
