package com.chargehub.notification.kafka;

import com.chargehub.notification.event.BookingEvent;
import com.chargehub.notification.model.Notification;
import com.chargehub.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final NotificationRepository repository;

    @KafkaListener(topics = "booking-events", groupId = "notification-service")
    public void consume(BookingEvent event) {
        String message = switch (event.getEventType()) {
            case BOOKING_CREATED -> "A sua reserva no posto " + event.getStationId()
                    + " foi criada. Custo estimado: " + event.getEstimatedCost() + " EUR.";
            case BOOKING_CANCELLED -> "A sua reserva " + event.getBookingId() + " foi cancelada.";
        };

        Notification notification = Notification.builder()
                .userId(event.getUserId())
                .type("BOOKING")
                .message(message)
                .build();

        repository.save(notification);
        // Em producao: integrar com SES, SNS ou provedor de email/push.
        log.info("Notificacao enviada a {}: {}", event.getUserId(), message);
    }
}
