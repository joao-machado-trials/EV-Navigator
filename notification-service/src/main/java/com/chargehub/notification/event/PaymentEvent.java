package com.chargehub.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent {

    private UUID paymentId;
    private UUID bookingId;
    private String userId;
    private BigDecimal amount;
    private String status;
    private Instant timestamp;
}
