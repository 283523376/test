package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ScenarioResult {
    private String name;
    private List<Double> features;
    private double price;
}