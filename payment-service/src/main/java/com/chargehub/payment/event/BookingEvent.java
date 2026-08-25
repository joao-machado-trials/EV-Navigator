package com.chargehub.payment.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Espelha o evento publicado pelo booking-service no topico "booking-events". */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingEvent {

    public enum EventType { BOOKING_CREATED, BOOKING_CANCELLED }

    private EventType eventType;
    private UUID bookingId;
    private UUID stationId;
    private String userId;
    private BigDecimal estimatedCost;
    private Instant timestamp;
}
