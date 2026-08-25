package com.chargehub.station.repository;

import com.chargehub.station.model.Station;
import com.chargehub.station.model.StationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StationRepository extends JpaRepository<Station, UUID> {
    List<Station> findByStatus(StationStatus status);
}
