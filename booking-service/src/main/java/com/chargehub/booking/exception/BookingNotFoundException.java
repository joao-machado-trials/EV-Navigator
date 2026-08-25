package com.chargehub.booking.exception;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(UUID id) {
        super("Reserva nao encontrada: " + id);
    }
}
