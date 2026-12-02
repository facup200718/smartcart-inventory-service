
package com.smartcart.inventory_service.scheduler;

import com.smartcart.inventory_service.service.ReservationService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class ReservationExpirationSchedulerTest {

    @Test
    void expireReservations_shouldInvokeReservationService() {
        // Arrange
        ReservationService reservationService =
                mock(ReservationService.class);

        ReservationExpirationScheduler scheduler =
                new ReservationExpirationScheduler(reservationService);

        when(reservationService.expireReservations()).thenReturn(2);

        // Act
        scheduler.expireReservations();

        // Assert
        verify(reservationService, times(1)).expireReservations();
    }

    @Test
    void expireReservations_shouldInvokeServiceWhenNoReservationsExpire() {
        // Arrange
        ReservationService reservationService =
                mock(ReservationService.class);

        ReservationExpirationScheduler scheduler =
                new ReservationExpirationScheduler(reservationService);

        when(reservationService.expireReservations()).thenReturn(0);

        // Act
        scheduler.expireReservations();

        // Assert
        verify(reservationService, times(1)).expireReservations();
    }
}