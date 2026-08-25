package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;
import java.util.Map;

@Data
@Builder
public class MarketStatsResponse {
    private int totalProperties;
    private double averagePrice;
    private double medianPrice;
    private double minPrice;
    private double maxPrice;
    private double priceRange;
    private Map<String, Double> featureStats;
    private Map<String, Long> locationDistribution;
    private Date timestamp;
}