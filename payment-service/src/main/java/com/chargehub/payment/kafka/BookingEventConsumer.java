package com.chargehub.payment.kafka;

import com.chargehub.payment.event.BookingEvent;
import com.chargehub.payment.model.Payment;
import com.chargehub.payment.model.PaymentStatus;
import com.chargehub.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Consome eventos de reserva e processa (simula) o pagamento correspondente.
 * Numa integracao real, aqui seria chamado um gateway de pagamentos (Stripe,
 * Adyen, etc). Para efeitos de demonstracao, o processamento e simulado com
 * uma taxa de sucesso de 90%.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    @KafkaListener(topics = "booking-events", groupId = "payment-service")
    @Transactional
    public void consume(BookingEvent event) {
        if (event.getEventType() != BookingEvent.EventType.BOOKING_CREATED) {
            return;
        }

        log.info("A processar pagamento para a reserva {}", event.getBookingId());

        boolean success = ThreadLocalRandom.current().nextDouble() < 0.9;

        Payment payment = Payment.builder()
                .bookingId(event.getBookingId())
                .userId(event.getUserId())
                .amount(event.getEstimatedCost())
                .currency("EUR")
                .status(success ? PaymentStatus.COMPLETED : PaymentStatus.FAILED)
                .build();

        Payment saved = paymentRepository.save(payment);
        paymentEventProducer.publish(saved);
    }
}
