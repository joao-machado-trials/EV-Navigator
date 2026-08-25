package com.chargehub.booking.event;

import com.chargehub.booking.model.ConnectorType;
import com.chargehub.booking.model.StationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Espelha o evento publicado pelo station-service no topico "station-events". */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StationEvent {

    public enum EventType { STATION_CREATED, STATUS_CHANGED }

    private EventType eventType;
    private UUID stationId;
    private String name;
    private ConnectorType connectorType;
    private StationStatus status;
    private BigDecimal pricePerKwh;
    private Instant timestamp;
}
