package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.entity.ReservationStatus;
import com.smartcart.inventory_service.entity.StockReservation;
import com.smartcart.inventory_service.repository.InventoryRepository;
import com.smartcart.inventory_service.repository.StockReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class ReservationExpirationIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("inventory_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private StockReservationRepository reservationRepository;

    @Test
    void expireReservations_shouldExpireReservationAndReleaseStock() {
        // Arrange
        Inventory inventory = createInventory(10);

        StockReservation reservation = createReservation(
                inventory,
                3,
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );

        // Act
        int expiredCount = reservationService.expireReservations();

        // Assert
        assertEquals(1, expiredCount);

        StockReservation persistedReservation =
                reservationRepository.findById(reservation.getId())
                        .orElseThrow();

        Inventory persistedInventory =
                inventoryRepository.findById(inventory.getProductId())
                        .orElseThrow();

        assertEquals(
                ReservationStatus.EXPIRED,
                persistedReservation.getStatus()
        );

        assertEquals(10, persistedInventory.getTotalQuantity());
        assertEquals(0, persistedInventory.getReservedQuantity());
        assertEquals(10, persistedInventory.getAvailableQuantity());
    }

    @Test
    void expireReservations_shouldNotExpireActiveReservationThatHasNotExpired() {
        // Arrange
        Inventory inventory = createInventory(10);

        StockReservation reservation = createReservation(
                inventory,
                3,
                Instant.now().plus(10, ChronoUnit.MINUTES)
        );

        // Act
        int expiredCount = reservationService.expireReservations();

        // Assert
        assertEquals(0, expiredCount);

        StockReservation persistedReservation =
                reservationRepository.findById(reservation.getId())
                        .orElseThrow();

        Inventory persistedInventory =
                inventoryRepository.findById(inventory.getProductId())
                        .orElseThrow();

        assertEquals(
                ReservationStatus.ACTIVE,
                persistedReservation.getStatus()
        );

        assertEquals(3, persistedInventory.getReservedQuantity());
        assertEquals(7, persistedInventory.getAvailableQuantity());
    }

    @Test
    void expireReservations_shouldNotModifyConfirmedReservation() {
        // Arrange
        Inventory inventory = createInventory(10);

        StockReservation reservation = createReservation(
                inventory,
                3,
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );

        reservationService.confirmReservation(reservation.getId());

        // Act
        int expiredCount = reservationService.expireReservations();

        // Assert
        assertEquals(0, expiredCount);

        StockReservation persistedReservation =
                reservationRepository.findById(reservation.getId())
                        .orElseThrow();

        Inventory persistedInventory =
                inventoryRepository.findById(inventory.getProductId())
                        .orElseThrow();

        assertEquals(
                ReservationStatus.CONFIRMED,
                persistedReservation.getStatus()
        );

        assertEquals(7, persistedInventory.getTotalQuantity());
        assertEquals(0, persistedInventory.getReservedQuantity());
        assertEquals(7, persistedInventory.getAvailableQuantity());
    }

    @Test
    void expireReservations_shouldNotReleaseStockMoreThanOnce() {
        // Arrange
        Inventory inventory = createInventory(10);

        StockReservation reservation = createReservation(
                inventory,
                3,
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );

        // Act
        int firstExecution = reservationService.expireReservations();
        int secondExecution = reservationService.expireReservations();

        // Assert
        assertEquals(1, firstExecution);
        assertEquals(0, secondExecution);

        Inventory persistedInventory =
                inventoryRepository.findById(inventory.getProductId())
                        .orElseThrow();

        assertEquals(10, persistedInventory.getTotalQuantity());
        assertEquals(0, persistedInventory.getReservedQuantity());
        assertEquals(10, persistedInventory.getAvailableQuantity());
    }

    private Inventory createInventory(int quantity) {
        Inventory inventory = new Inventory(
                UUID.randomUUID(),
                quantity
        );

        return inventoryRepository.saveAndFlush(inventory);
    }

    private StockReservation createReservation(
            Inventory inventory,
            int quantity,
            Instant expiresAt
    ) {
        inventory.reserve(quantity);
        inventoryRepository.saveAndFlush(inventory);

        StockReservation reservation = new StockReservation(
                UUID.randomUUID(),
                expiresAt
        );

        reservation.addItem(inventory, quantity);

        return reservationRepository.saveAndFlush(reservation);
    }
}