package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ModelInfoResponse {
    private List<Double> coefficients;
    private double intercept;
    private double r2Score;
    private double mse;
    private double mae;
    private List<String> featureNames;
    private boolean isTrained;
    private String modelType;
    private String targetColumn;
    private int trainingSamples;
}