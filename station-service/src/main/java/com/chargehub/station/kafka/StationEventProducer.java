package com.chargehub.station.kafka;

import com.chargehub.station.event.StationEvent;
import com.chargehub.station.model.Station;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class StationEventProducer {

    private static final String TOPIC = "station-events";

    private final KafkaTemplate<String, StationEvent> kafkaTemplate;

    public void publishCreated(Station station) {
        publish(station, StationEvent.EventType.STATION_CREATED);
    }

    public void publishStatusChanged(Station station) {
        publish(station, StationEvent.EventType.STATUS_CHANGED);
    }

    private void publish(Station station, StationEvent.EventType eventType) {
        StationEvent event = StationEvent.builder()
                .eventType(eventType)
                .stationId(station.getId())
                .name(station.getName())
                .connectorType(station.getConnectorType())
                .status(station.getStatus())
                .pricePerKwh(station.getPricePerKwh())
                .timestamp(Instant.now())
                .build();

        // chave = stationId garante ordenacao de eventos por posto na mesma particao
        kafkaTemplate.send(TOPIC, station.getId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Falha ao publicar evento para o posto {}", station.getId(), ex);
                    } else {
                        log.info("Evento {} publicado para o posto {}", eventType, station.getId());
                    }
                });
    }
}
