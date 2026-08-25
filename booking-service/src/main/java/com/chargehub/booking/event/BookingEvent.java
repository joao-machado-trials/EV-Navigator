package com.chargehub.booking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Evento publicado no topico "booking-events". */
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
