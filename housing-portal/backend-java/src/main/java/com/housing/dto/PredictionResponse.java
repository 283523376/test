package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@Builder
public class PredictionResponse {
    private double prediction;
    private List<Double> features;
    private Date timestamp;
}