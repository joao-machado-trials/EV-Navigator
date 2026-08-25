package com.chargehub.notification.kafka;

import com.chargehub.notification.event.PaymentEvent;
import com.chargehub.notification.model.Notification;
import com.chargehub.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final NotificationRepository repository;

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    public void consume(PaymentEvent event) {
        String message = "COMPLETED".equals(event.getStatus())
                ? "O pagamento de " + event.getAmount() + " EUR foi confirmado."
                : "O pagamento da sua reserva falhou. Por favor tente novamente.";

        Notification notification = Notification.builder()
                .userId(event.getUserId())
                .type("PAYMENT")
                .message(message)
                .build();

        repository.save(notification);
        log.info("Notificacao enviada a {}: {}", event.getUserId(), message);
    }
}
