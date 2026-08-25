package com.housing.dto;

import com.housing.model.PropertyData;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AnalysisResult {
    private double estimatedPrice;
    private double confidenceScore;
    private List<PropertyData> similarProperties;
    private double marketPercentile;
    private List<String> recommendations;
}