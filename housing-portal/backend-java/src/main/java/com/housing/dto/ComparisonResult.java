package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ComparisonResult {
    private List<PropertyComparison> properties;
    private int totalCompared;
    private double priceSpread;
}