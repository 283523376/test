package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class BatchPredictionResponse {
    private List<Double> predictions;
    private int count;
}