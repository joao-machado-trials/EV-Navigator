package com.chargehub.booking.repository;

import com.chargehub.booking.model.StationView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StationViewRepository extends JpaRepository<StationView, UUID> {
}
