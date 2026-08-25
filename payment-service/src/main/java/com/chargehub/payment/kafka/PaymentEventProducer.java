package com.chargehub.payment.kafka;

import com.chargehub.payment.event.PaymentEvent;
import com.chargehub.payment.model.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public void publish(Payment payment) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(payment.getId())
                .bookingId(payment.getBookingId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .timestamp(Instant.now())
                .build();

        kafkaTemplate.send(TOPIC, payment.getBookingId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Falha ao publicar evento de pagamento para a reserva {}", payment.getBookingId(), ex);
                    } else {
                        log.info("Evento de pagamento {} publicado para a reserva {}", payment.getStatus(), payment.getBookingId());
                    }
                });
    }
}
