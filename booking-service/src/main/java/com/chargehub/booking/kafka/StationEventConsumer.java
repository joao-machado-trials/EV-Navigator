package com.chargehub.booking.kafka;

import com.chargehub.booking.event.StationEvent;
import com.chargehub.booking.model.StationView;
import com.chargehub.booking.repository.StationViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StationEventConsumer {

    private final StationViewRepository stationViewRepository;

    @KafkaListener(topics = "station-events", groupId = "booking-service")
    public void consume(StationEvent event) {
        log.info("Evento de posto recebido: {} para o posto {}", event.getEventType(), event.getStationId());

        StationView view = StationView.builder()
                .stationId(event.getStationId())
                .name(event.getName())
                .connectorType(event.getConnectorType())
                .status(event.getStatus())
                .pricePerKwh(event.getPricePerKwh())
                .build();

        // upsert: cria ou atualiza a replica local do posto
        stationViewRepository.save(view);
    }
}
