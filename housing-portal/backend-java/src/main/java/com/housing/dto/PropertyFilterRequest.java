package com.housing.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PropertyFilterRequest {
    private Double minPrice;
    private Double maxPrice;
    private Double minRooms;
    private Double maxRooms;
    private String location;
    private Double minCrime;
    private Double maxCrime;
    private Integer minTax;
    private Integer maxTax;
    private Integer limit;
    private Integer offset;
}