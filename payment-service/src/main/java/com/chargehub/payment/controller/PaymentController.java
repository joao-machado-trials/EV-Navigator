package com.chargehub.payment.controller;

import com.chargehub.payment.model.Payment;
import com.chargehub.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentRepository repository;

    @GetMapping
    public List<Payment> findAll() {
        return repository.findAll();
    }

    @GetMapping("/booking/{bookingId}")
    public Payment findByBooking(@PathVariable UUID bookingId) {
        return repository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Pagamento nao encontrado para a reserva " + bookingId));
    }
}
