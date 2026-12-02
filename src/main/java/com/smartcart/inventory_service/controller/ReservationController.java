package com.smartcart.inventory_service.controller;

import com.smartcart.inventory_service.dto.request.CreateStockReservationRequest;
import com.smartcart.inventory_service.dto.response.StockReservationResponse;
import com.smartcart.inventory_service.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<StockReservationResponse> createReservation(
            @Valid @RequestBody CreateStockReservationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(request));
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<StockReservationResponse> getReservation(
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(
                reservationService.getReservation(reservationId)
        );
    }

    @PatchMapping("/{reservationId}/confirm")
    public ResponseEntity<StockReservationResponse> confirmReservation(
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(
                reservationService.confirmReservation(reservationId)
        );
    }

    @PatchMapping("/{reservationId}/release")
    public ResponseEntity<StockReservationResponse> releaseReservation(
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(
                reservationService.releaseReservation(reservationId)
        );
    }
}