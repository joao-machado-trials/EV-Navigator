package com.chargehub.booking.service;

import com.chargehub.booking.dto.BookingRequest;
import com.chargehub.booking.exception.BookingNotFoundException;
import com.chargehub.booking.exception.StationNotAvailableException;
import com.chargehub.booking.kafka.BookingEventProducer;
import com.chargehub.booking.model.Booking;
import com.chargehub.booking.model.BookingStatus;
import com.chargehub.booking.model.StationStatus;
import com.chargehub.booking.model.StationView;
import com.chargehub.booking.repository.BookingRepository;
import com.chargehub.booking.repository.StationViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final StationViewRepository stationViewRepository;
    private final BookingEventProducer eventProducer;

    public Booking create(BookingRequest request) {
        StationView station = stationViewRepository.findById(request.getStationId())
                .orElseThrow(() -> new StationNotAvailableException(request.getStationId()));

        if (station.getStatus() != StationStatus.AVAILABLE) {
            throw new StationNotAvailableException(request.getStationId());
        }

        BigDecimal estimatedCost = estimateCost(station.getPricePerKwh(), request.getStartTime(), request.getEndTime());

        Booking booking = Booking.builder()
                .stationId(request.getStationId())
                .userId(request.getUserId())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(BookingStatus.PENDING)
                .estimatedCost(estimatedCost)
                .build();

        Booking saved = bookingRepository.save(booking);
        eventProducer.publishCreated(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Booking findById(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }

    public Booking cancel(UUID id) {
        Booking booking = findById(id);
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        eventProducer.publishCancelled(saved);
        return saved;
    }

    // estimativa simplificada: assume potencia media de 22kW durante o periodo reservado
    private BigDecimal estimateCost(BigDecimal pricePerKwh, java.time.Instant start, java.time.Instant end) {
        double hours = Duration.between(start, end).toMinutes() / 60.0;
        BigDecimal estimatedKwh = BigDecimal.valueOf(hours * 22.0);
        return pricePerKwh.multiply(estimatedKwh).setScale(2, RoundingMode.HALF_UP);
    }
}
