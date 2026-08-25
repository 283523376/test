package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class WhatIfResponse {
    private double basePrice;
    private List<ScenarioResult> scenarios;
    private ScenarioResult bestScenario;
    private ScenarioResult worstScenario;
}