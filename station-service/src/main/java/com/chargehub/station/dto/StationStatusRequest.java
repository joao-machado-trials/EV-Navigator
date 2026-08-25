package com.chargehub.station.dto;

import com.chargehub.station.model.StationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StationStatusRequest {
    @NotNull
    private StationStatus status;
}
