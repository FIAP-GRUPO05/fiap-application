package com.safiap.techchallengeoficinamecanica.modules.register.presentation.controllers;

import com.safiap.techchallengeoficinamecanica.modules.register.domain.repositories.VehicleRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/customer/vehicles")
public class CustomerVehicleOwnershipController {
    private final VehicleRepository vehicles;

    public CustomerVehicleOwnershipController(VehicleRepository vehicles) {
        this.vehicles = vehicles;
    }

    @GetMapping("/{id}/ownership")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> check(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        UUID customerId;
        try {
            customerId = UUID.fromString(jwt.getClaimAsString("customerId"));
        } catch (RuntimeException error) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer identity is required");
        }
        if (vehicles.findByVehicleId(id)
                .filter(vehicle -> customerId.equals(vehicle.getCustomerId())).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
