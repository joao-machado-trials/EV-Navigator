package com.chargehub.station.event;

import com.chargehub.station.model.ConnectorType;
import com.chargehub.station.model.StationStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento publicado no topico "station-events" sempre que um posto de
 * carregamento e criado ou o seu estado muda. Outros microservices
 * (ex: booking-service) consomem este evento para manter uma replica
 * local de leitura, evitando chamadas sincronas entre servicos.
 */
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

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
}
