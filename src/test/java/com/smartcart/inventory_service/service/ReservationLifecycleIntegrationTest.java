package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.dto.request.CreateStockReservationRequest;
import com.smartcart.inventory_service.dto.request.ReservationItemRequest;
import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.entity.ReservationStatus;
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

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
class ReservationLifecycleIntegrationTest {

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
    void shouldCreateReservationAndReserveStock() {
        Inventory inventory = createInventory(10);
        UUID orderId = UUID.randomUUID();

        var response = reservationService.createReservation(
                createRequest(orderId, inventory.getProductId(), 3)
        );

        Inventory updatedInventory = findInventory(inventory.getProductId());

        assertThat(response.status()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(response.orderId()).isEqualTo(orderId);
        assertThat(updatedInventory.getTotalQuantity()).isEqualTo(10);
        assertThat(updatedInventory.getReservedQuantity()).isEqualTo(3);
        assertThat(updatedInventory.getAvailableQuantity()).isEqualTo(7);
    }

    @Test
    void shouldConfirmReservationAndDeductStock() {
        Inventory inventory = createInventory(10);

        var reservation = reservationService.createReservation(
                createRequest(UUID.randomUUID(), inventory.getProductId(), 3)
        );

        reservationService.confirmReservation(reservation.id());

        Inventory updatedInventory = findInventory(inventory.getProductId());

        var updatedReservation = reservationRepository
                .findById(reservation.id())
                .orElseThrow();

        assertThat(updatedReservation.getStatus())
                .isEqualTo(ReservationStatus.CONFIRMED);

        assertThat(updatedInventory.getTotalQuantity()).isEqualTo(7);
        assertThat(updatedInventory.getReservedQuantity()).isZero();
        assertThat(updatedInventory.getAvailableQuantity()).isEqualTo(7);
    }

    @Test
    void shouldReleaseReservationAndRestoreAvailableStock() {
        Inventory inventory = createInventory(10);

        var reservation = reservationService.createReservation(
                createRequest(UUID.randomUUID(), inventory.getProductId(), 3)
        );

        reservationService.releaseReservation(reservation.id());

        Inventory updatedInventory = findInventory(inventory.getProductId());

        var updatedReservation = reservationRepository
                .findById(reservation.id())
                .orElseThrow();

        assertThat(updatedReservation.getStatus())
                .isEqualTo(ReservationStatus.RELEASED);

        assertThat(updatedInventory.getTotalQuantity()).isEqualTo(10);
        assertThat(updatedInventory.getReservedQuantity()).isZero();
        assertThat(updatedInventory.getAvailableQuantity()).isEqualTo(10);
    }

    @Test
    void shouldNotReserveStockWhenAvailableQuantityIsInsufficient() {
        Inventory inventory = createInventory(2);

        assertThatThrownBy(() ->
                reservationService.createReservation(
                        createRequest(UUID.randomUUID(), inventory.getProductId(), 3)
                )
        ).isInstanceOf(RuntimeException.class);

        Inventory updatedInventory = findInventory(inventory.getProductId());

        assertThat(updatedInventory.getTotalQuantity()).isEqualTo(2);
        assertThat(updatedInventory.getReservedQuantity()).isZero();
        assertThat(updatedInventory.getAvailableQuantity()).isEqualTo(2);
    }

    @Test
    void shouldNotAllowDuplicateReservationsForSameOrder() {
        Inventory inventory = createInventory(10);
        UUID orderId = UUID.randomUUID();

        CreateStockReservationRequest request = createRequest(orderId, inventory.getProductId(), 3);

        reservationService.createReservation(request);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("A reservation already exists");

        Inventory updatedInventory = findInventory(inventory.getProductId());

        assertThat(updatedInventory.getTotalQuantity()).isEqualTo(10);
        assertThat(updatedInventory.getReservedQuantity()).isEqualTo(3);
        assertThat(updatedInventory.getAvailableQuantity()).isEqualTo(7);
    }

    private Inventory createInventory(int quantity) {
        Inventory inventory = new Inventory(UUID.randomUUID(), quantity);
        return inventoryRepository.saveAndFlush(inventory);
    }

    private Inventory findInventory(UUID productId) {
        return inventoryRepository.findById(productId).orElseThrow();
    }

    private CreateStockReservationRequest createRequest(
            UUID orderId,
            UUID productId,
            int quantity
    ) {
        return new CreateStockReservationRequest(
                orderId,
                List.of(new ReservationItemRequest(productId, quantity))
        );
    }
}
