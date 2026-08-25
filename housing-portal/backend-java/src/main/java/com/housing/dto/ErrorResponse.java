package com.housing.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;
import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private String message;
    private int status;
    private Date timestamp;
    private String path;
    private Map<String, String> errors;
}