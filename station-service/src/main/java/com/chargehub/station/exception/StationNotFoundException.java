package com.chargehub.station.exception;

import java.util.UUID;

public class StationNotFoundException extends RuntimeException {
    public StationNotFoundException(UUID id) {
        super("Posto de carregamento nao encontrado: " + id);
    }
}
