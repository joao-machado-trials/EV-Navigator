package com.chargehub.payment.event;

import com.chargehub.payment.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Evento publicado no topico "payment-events". */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent {

    private UUID paymentId;
    private UUID bookingId;
    private String userId;
    private BigDecimal amount;
    private PaymentStatus status;
    private Instant timestamp;
}
