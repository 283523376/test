package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class HealthResponse {
    private String status;
    private boolean modelLoaded;
    private boolean modelTrained;
    private int featureCount;
    private Date timestamp;
}