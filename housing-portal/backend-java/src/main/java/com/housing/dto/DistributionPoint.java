package com.housing.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DistributionPoint {
    private String range;
    private long count;
    private double lowerBound;
    private double upperBound;
}