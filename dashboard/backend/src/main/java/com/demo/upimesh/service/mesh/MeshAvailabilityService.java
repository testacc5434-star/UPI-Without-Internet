package com.demo.upimesh.service.mesh;

import com.demo.upimesh.domain.dto.MeshAvailabilityResponse;
import com.demo.upimesh.domain.enums.MeshIndicatorStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MeshAvailabilityService {

    @Autowired private MeshSimulatorService mesh;

    @Value("${payplus.mesh.green-threshold:5}")
    private int greenThreshold;

    @Value("${payplus.mesh.yellow-threshold:3}")
    private int yellowThreshold;

    public MeshAvailabilityResponse evaluate(int nearbyDevicesReported) {
        int count = nearbyDevicesReported > 0 ? nearbyDevicesReported : mesh.estimatedNearbyDevices();
        MeshIndicatorStatus status;
        String message;

        if (count >= greenThreshold) {
            status = MeshIndicatorStatus.GREEN;
            message = "Mesh available — bank-account payment enabled";
        } else if (count >= yellowThreshold) {
            status = MeshIndicatorStatus.YELLOW;
            message = "Weak mesh — prefer wallet payment";
        } else {
            status = MeshIndicatorStatus.RED;
            message = "Mesh unavailable — use offline wallet only";
        }

        return new MeshAvailabilityResponse(
                status, count, status == MeshIndicatorStatus.GREEN, message);
    }
}
