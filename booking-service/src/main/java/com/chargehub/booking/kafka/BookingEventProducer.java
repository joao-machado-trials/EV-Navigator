package com.chargehub.booking.kafka;

import com.chargehub.booking.event.BookingEvent;
import com.chargehub.booking.model.Booking;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private static final String TOPIC = "booking-events";

    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    public void publishCreated(Booking booking) {
        publish(booking, BookingEvent.EventType.BOOKING_CREATED);
    }

    public void publishCancelled(Booking booking) {
        publish(booking, BookingEvent.EventType.BOOKING_CANCELLED);
    }

    private void publish(Booking booking, BookingEvent.EventType eventType) {
        BookingEvent event = BookingEvent.builder()
                .eventType(eventType)
                .bookingId(booking.getId())
                .stationId(booking.getStationId())
                .userId(booking.getUserId())
                .estimatedCost(booking.getEstimatedCost())
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send(TOPIC, booking.getId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Falha ao publicar evento para a reserva {}", booking.getId(), ex);
                    } else {
                        log.info("Evento {} publicado para a reserva {}", eventType, booking.getId());
                    }
                });
    }
}
