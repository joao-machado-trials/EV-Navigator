package com.chargehub.station.controller;

import com.chargehub.station.dto.StationRequest;
import com.chargehub.station.dto.StationStatusRequest;
import com.chargehub.station.model.Station;
import com.chargehub.station.service.StationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService service;

    @PostMapping
    public ResponseEntity<Station> create(@Valid @RequestBody StationRequest request) {
        Station created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<Station> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Station findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}/status")
    public Station updateStatus(@PathVariable UUID id, @Valid @RequestBody StationStatusRequest request) {
        return service.updateStatus(id, request);
    }
}
