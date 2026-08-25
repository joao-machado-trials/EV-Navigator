package com.chargehub.station.service;

import com.chargehub.station.dto.StationRequest;
import com.chargehub.station.dto.StationStatusRequest;
import com.chargehub.station.exception.StationNotFoundException;
import com.chargehub.station.kafka.StationEventProducer;
import com.chargehub.station.model.Station;
import com.chargehub.station.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class StationService {

    private final StationRepository repository;
    private final StationEventProducer eventProducer;

    public Station create(StationRequest request) {
        Station station = Station.builder()
                .name(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .connectorType(request.getConnectorType())
                .powerKw(request.getPowerKw())
                .pricePerKwh(request.getPricePerKwh())
                .build();

        Station saved = repository.save(station);
        eventProducer.publishCreated(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Station> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Station findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new StationNotFoundException(id));
    }

    public Station updateStatus(UUID id, StationStatusRequest request) {
        Station station = findById(id);
        station.setStatus(request.getStatus());
        Station saved = repository.save(station);
        eventProducer.publishStatusChanged(saved);
        return saved;
    }
}
