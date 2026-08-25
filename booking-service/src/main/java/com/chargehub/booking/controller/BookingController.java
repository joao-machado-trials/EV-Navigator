package com.chargehub.booking.controller;

import com.chargehub.booking.dto.BookingRequest;
import com.chargehub.booking.model.Booking;
import com.chargehub.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    @PostMapping
    public ResponseEntity<Booking> create(@Valid @RequestBody BookingRequest request) {
        Booking created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<Booking> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Booking findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping("/{id}/cancel")
    public Booking cancel(@PathVariable UUID id) {
        return service.cancel(id);
    }
}
