package com.housing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class BatchPredictionRequest {
    @NotNull(message = "Features list is required")
    private List<List<Double>> features;
}