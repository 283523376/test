package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class FeatureImportanceResponse {
    private List<FeatureImportanceItem> features;
    private int totalFeatures;

    @Data
    @Builder
    public static class FeatureImportanceItem {
        private String feature;
        private double coefficient;
        private double absoluteImportance;
    }
}