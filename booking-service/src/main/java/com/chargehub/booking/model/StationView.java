package com.chargehub.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Replica local (read model) do estado dos postos de carregamento,
 * mantida atualizada por consumo assincrono do topico "station-events"
 * publicado pelo station-service. Permite validar disponibilidade
 * de um posto sem chamadas sincronas entre servicos (padrao CQRS /
 * event-carried state transfer).
 */
@Entity
@Table(name = "station_view")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StationView {

    @Id
    private UUID stationId;

    private String name;

    @Enumerated(EnumType.STRING)
    private ConnectorType connectorType;

    @Enumerated(EnumType.STRING)
    private StationStatus status;

    private BigDecimal pricePerKwh;
}
