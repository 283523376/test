package com.housing.dto;

import com.housing.model.PropertyData;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PropertyListResponse {
    private List<PropertyData> properties;
    private int total;
    private int page;
    private int pageSize;
    private int totalPages;
}