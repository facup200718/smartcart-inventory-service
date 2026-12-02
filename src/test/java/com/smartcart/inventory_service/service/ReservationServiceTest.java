
package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.entity.ReservationStatus;
import com.smartcart.inventory_service.entity.StockReservation;
import com.smartcart.inventory_service.repository.InventoryRepository;
import com.smartcart.inventory_service.repository.StockReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private StockReservationRepository reservationRepository;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                inventoryRepository,
                reservationRepository
        );
    }

    @Test
    void expireReservations_shouldExpireExpiredActiveReservationsAndReleaseStock() {
        // Arrange
        UUID productId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        Inventory inventory = new Inventory(productId, 10);
        inventory.reserve(3);

        StockReservation reservation = new StockReservation(
                orderId,
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );

        reservation.addItem(inventory, 3);

        when(reservationRepository.findExpiredReservationsForUpdate(
                eq(ReservationStatus.ACTIVE),
                any(Instant.class)
        )).thenReturn(List.of(reservation));

        when(inventoryRepository.findAllByProductIdsForUpdate(anyList()))
                .thenReturn(List.of(inventory));

        // Act
        int expiredCount = reservationService.expireReservations();

        // Assert
        assertEquals(1, expiredCount);
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        assertEquals(10, inventory.getAvailableQuantity());

        verify(reservationRepository).findExpiredReservationsForUpdate(
                eq(ReservationStatus.ACTIVE),
                any(Instant.class)
        );
    }

    @Test
    void expireReservations_shouldNotModifyInventoryWhenThereAreNoExpiredReservations() {
        // Arrange
        Inventory inventory = new Inventory(UUID.randomUUID(), 10);
        inventory.reserve(3);

        when(reservationRepository.findExpiredReservationsForUpdate(
                eq(ReservationStatus.ACTIVE),
                any(Instant.class)
        )).thenReturn(List.of());

        // Act
        int expiredCount = reservationService.expireReservations();

        // Assert
        assertEquals(0, expiredCount);
        assertEquals(7, inventory.getAvailableQuantity());

        verify(reservationRepository).findExpiredReservationsForUpdate(
                eq(ReservationStatus.ACTIVE),
                any(Instant.class)
        );
    }

    @Test
    void expireReservations_shouldReleaseStockOnlyOnceWhenExecutedRepeatedly() {
        // Arrange
        UUID productId = UUID.randomUUID();

        Inventory inventory = new Inventory(productId, 10);
        inventory.reserve(3);

        StockReservation reservation = new StockReservation(
                UUID.randomUUID(),
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );

        reservation.addItem(inventory, 3);

        when(reservationRepository.findExpiredReservationsForUpdate(
                eq(ReservationStatus.ACTIVE),
                any(Instant.class)
        ))
                .thenReturn(List.of(reservation))
                .thenReturn(List.of());
        when(inventoryRepository.findAllByProductIdsForUpdate(anyList()))
                .thenReturn(List.of(inventory));

        // Act
        int firstExecution = reservationService.expireReservations();
        int secondExecution = reservationService.expireReservations();

        // Assert
        assertEquals(1, firstExecution);
        assertEquals(0, secondExecution);
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        assertEquals(10, inventory.getAvailableQuantity());

        verify(reservationRepository, times(2))
                .findExpiredReservationsForUpdate(
                        eq(ReservationStatus.ACTIVE),
                        any(Instant.class)
                );
    }
}