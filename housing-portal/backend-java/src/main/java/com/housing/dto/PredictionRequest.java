package com.housing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PredictionRequest {
    @NotNull(message = "Features are required")
    @Size(min = 1, message = "At least one feature is required")
    private List<Double> features;
}