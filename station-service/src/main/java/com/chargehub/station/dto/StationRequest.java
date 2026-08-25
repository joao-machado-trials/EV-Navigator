package com.chargehub.station.dto;

import com.chargehub.station.model.ConnectorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StationRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private Double latitude;
    private Double longitude;

    @NotNull
    private ConnectorType connectorType;

    @Positive
    private Double powerKw;

    @NotNull
    @Positive
    private BigDecimal pricePerKwh;
}
