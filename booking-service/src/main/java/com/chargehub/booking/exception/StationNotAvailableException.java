package com.chargehub.booking.exception;

import java.util.UUID;

public class StationNotAvailableException extends RuntimeException {
    public StationNotAvailableException(UUID stationId) {
        super("O posto de carregamento " + stationId + " nao esta disponivel para reserva");
    }
}
