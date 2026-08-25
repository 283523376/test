package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class PropertyComparison {
    private Long propertyId;
    private double price;
    private Map<String, Double> features;
}