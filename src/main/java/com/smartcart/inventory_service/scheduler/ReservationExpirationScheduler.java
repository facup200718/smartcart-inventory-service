package com.smartcart.inventory_service.scheduler;

import com.smartcart.inventory_service.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpirationScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(ReservationExpirationScheduler.class);

    private final ReservationService reservationService;

    public ReservationExpirationScheduler(
            ReservationService reservationService
    ) {
        this.reservationService = reservationService;
    }

    @Scheduled(fixedDelayString = "${inventory.reservations.expiration-interval-ms:60000}")
    public void expireReservations() {
        int expiredCount = reservationService.expireReservations();

        if (expiredCount > 0) {
            log.info("Expired {} stock reservations", expiredCount);
        }
    }
}