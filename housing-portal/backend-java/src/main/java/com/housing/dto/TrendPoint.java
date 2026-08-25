package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class TrendPoint {
    private Date date;
    private double value;
    private String label;
}