package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.dto.request.CreateStockReservationRequest;
import com.smartcart.inventory_service.dto.request.ReservationItemRequest;
import com.smartcart.inventory_service.dto.response.StockReservationItemResponse;
import com.smartcart.inventory_service.dto.response.StockReservationResponse;
import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.entity.ReservationStatus;
import com.smartcart.inventory_service.entity.StockReservation;
import com.smartcart.inventory_service.entity.StockReservationItem;
import com.smartcart.inventory_service.exception.ReservationNotFoundException;
import com.smartcart.inventory_service.repository.InventoryRepository;
import com.smartcart.inventory_service.repository.StockReservationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @PersistenceContext
    private EntityManager entityManager;

    private static final long RESERVATION_TTL_MINUTES = 15;

    private final InventoryRepository inventoryRepository;
    private final StockReservationRepository reservationRepository;

    public ReservationService(
            InventoryRepository inventoryRepository,
            StockReservationRepository reservationRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public StockReservationResponse createReservation(
            CreateStockReservationRequest request
    ) {
        if (reservationRepository.findByOrderId(request.orderId()).isPresent()) {
            throw new IllegalStateException(
                    "A reservation already exists for this order"
            );
        }

        Map<UUID, Integer> requestedItems = request.items()
                .stream()
                .collect(Collectors.toMap(
                        ReservationItemRequest::productId,
                        ReservationItemRequest::quantity,
                        (first, second) -> {
                            throw new IllegalArgumentException(
                                    "Duplicate product in reservation request"
                            );
                        }
                ));

        List<UUID> productIds = requestedItems.keySet()
                .stream()
                .sorted()
                .toList();

        List<Inventory> inventories =
                inventoryRepository.findAllByProductIdsForUpdate(productIds);

        if (inventories.size() != productIds.size()) {
            throw new IllegalArgumentException(
                    "One or more products do not have inventory records"
            );
        }

        Map<UUID, Inventory> inventoryByProductId = inventories.stream()
                .collect(Collectors.toMap(
                        Inventory::getProductId,
                        Function.identity()
                ));

        for (Map.Entry<UUID, Integer> entry : requestedItems.entrySet()) {
            Inventory inventory = inventoryByProductId.get(entry.getKey());

            if (inventory.getAvailableQuantity() < entry.getValue()) {
                throw new IllegalStateException(
                        "Insufficient stock for product: " + entry.getKey()
                );
            }
        }

        Instant expiresAt = Instant.now()
                .plus(RESERVATION_TTL_MINUTES, ChronoUnit.MINUTES);

        StockReservation reservation = new StockReservation(
                request.orderId(),
                expiresAt
        );

        reservation = reservationRepository.save(reservation);

        for (Map.Entry<UUID, Integer> entry : requestedItems.entrySet()) {
            Inventory inventory = inventoryByProductId.get(entry.getKey());
            int quantity = entry.getValue();

            inventory.reserve(quantity);

            reservation.addItem(inventory, quantity);
        }

        for (StockReservationItem item : reservation.getItems()) {
            entityManager.persist(item);
        }

        return toResponse(reservation);
    }

    @Transactional
    public StockReservationResponse getReservation(UUID reservationId) {
        StockReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found: " + reservationId
                ));

        return toResponse(reservation);
    }

    private StockReservationResponse toResponse(
            StockReservation reservation
    ) {
        List<StockReservationItemResponse> items = reservation.getItems()
                .stream()
                .map(item -> new StockReservationItemResponse(
                        item.getInventory().getProductId(),
                        item.getQuantity()
                ))
                .toList();

        return new StockReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                reservation.getExpiresAt(),
                items
        );
    }

    @Transactional
    public StockReservationResponse confirmReservation(UUID reservationId) {
        StockReservation reservation = getReservationForUpdate(reservationId);

        Map<UUID, Inventory> inventories = lockInventories(reservation);
        for (StockReservationItem item : reservation.getItems()) {
            UUID productId = item.getInventory().getProductId();
            Inventory inventory = inventories.get(productId);

            System.out.println("BEFORE CONFIRM:");
            System.out.println("Managed: " + entityManager.contains(inventory));
            System.out.println("Total: " + inventory.getTotalQuantity());
            System.out.println("Reserved: " + inventory.getReservedQuantity());

            inventory.confirmReservation(item.getQuantity());

            System.out.println("AFTER CONFIRM:");
            System.out.println("Total: " + inventory.getTotalQuantity());
            System.out.println("Reserved: " + inventory.getReservedQuantity());
        }

        entityManager.flush();

        System.out.println("AFTER FLUSH");

        reservation.confirm();

        return toResponse(reservation);
    }

    @Transactional
    public StockReservationResponse releaseReservation(UUID reservationId) {
        StockReservation reservation = getReservationForUpdate(reservationId);

        Map<UUID, Inventory> inventories = lockInventories(reservation);

        for (StockReservationItem item : reservation.getItems()) {
            UUID productId = item.getInventory().getProductId();

            Inventory inventory = inventories.get(productId);

            System.out.println("BEFORE RELEASE:");
            System.out.println("Managed: " + entityManager.contains(inventory));
            System.out.println("Total: " + inventory.getTotalQuantity());
            System.out.println("Reserved: " + inventory.getReservedQuantity());

            inventory.releaseReservation(item.getQuantity());

            System.out.println("AFTER RELEASE:");
            System.out.println("Total: " + inventory.getTotalQuantity());
            System.out.println("Reserved: " + inventory.getReservedQuantity());
        }

        entityManager.flush();

        System.out.println("AFTER FLUSH");

        reservation.release();

        return toResponse(reservation);
    }

    private StockReservation getReservationForUpdate(UUID reservationId) {
        return reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found: " + reservationId
                ));
    }

    @Transactional
    public int expireReservations() {
        Instant now = Instant.now();

        List<StockReservation> expiredReservations =
                reservationRepository.findExpiredReservationsForUpdate(
                        ReservationStatus.ACTIVE,
                        now
                );

        for (StockReservation reservation : expiredReservations) {
            Map<UUID, Inventory> inventories = lockInventories(reservation);

            for (StockReservationItem item : reservation.getItems()) {
                UUID productId = item.getInventory().getProductId();

                Inventory inventory = inventories.get(productId);

                inventory.releaseReservation(item.getQuantity());
            }

            reservation.expire();
        }

        return expiredReservations.size();
    }

    private Map<UUID, Inventory> lockInventories(StockReservation reservation) {
        List<UUID> productIds = reservation.getItems().stream()
                .map(item -> item.getId().getProductId())
                .sorted()
                .toList();

        if (productIds.isEmpty()) {
            throw new IllegalStateException(
                    "Reservation has no items: " + reservation.getId()
            );
        }

        List<Inventory> inventories =
                inventoryRepository.findAllByProductIdsForUpdate(productIds);

        if (inventories.size() != productIds.size()) {
            throw new IllegalStateException(
                    "One or more inventory records no longer exist"
            );
        }

        return inventories.stream().collect(Collectors.toMap(
                Inventory::getProductId,
                Function.identity()
        ));
    }
}