package com.housing.controller;

import com.housing.dto.*;
import com.housing.service.MarketAnalysisService;
import com.housing.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MarketController {

    private final MarketAnalysisService marketAnalysisService;
    private final PredictionService predictionService;

    @GetMapping("/stats")
    public ResponseEntity<MarketStatsResponse> getMarketStats() {
        return ResponseEntity.ok(marketAnalysisService.getMarketStats());
    }

    @GetMapping("/distribution")
    public ResponseEntity<List<DistributionPoint>> getPriceDistribution(
            @RequestParam(required = false) String field,
            @RequestParam(required = false) Integer bins) {
        return ResponseEntity.ok(marketAnalysisService.getDistribution(field, bins));
    }

    @GetMapping("/trends")
    public ResponseEntity<List<TrendPoint>> getMarketTrends(
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(marketAnalysisService.getMarketTrends(period));
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResult> analyzeProperty(@Valid @RequestBody PropertyAnalysisRequest request) {
        return ResponseEntity.ok(marketAnalysisService.analyzeProperty(request));
    }

    @GetMapping("/compare")
    public ResponseEntity<ComparisonResult> compareProperties(
            @RequestParam List<Long> propertyIds) {
        return ResponseEntity.ok(marketAnalysisService.compareProperties(propertyIds));
    }

    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predict(@Valid @RequestBody PredictionRequest request) {
        return ResponseEntity.ok(predictionService.predict(request));
    }

    @PostMapping("/predict-batch")
    public ResponseEntity<BatchPredictionResponse> predictBatch(@Valid @RequestBody BatchPredictionRequest request) {
        return ResponseEntity.ok(predictionService.predictBatch(request));
    }

    @GetMapping("/what-if")
    public ResponseEntity<WhatIfResponse> whatIfAnalysis(
            @RequestParam List<Double> features,
            @RequestParam String scenario) {
        return ResponseEntity.ok(marketAnalysisService.whatIfAnalysis(features, scenario));
    }

    @GetMapping("/model-info")
    public ResponseEntity<Map<String, Object>> getModelInfo() {
        return ResponseEntity.ok(predictionService.getModelInfo());
    }

    @GetMapping("/feature-names")
    public ResponseEntity<List<String>> getFeatureNames() {
        return ResponseEntity.ok(predictionService.getFeatureNames());
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> healthCheck() {
        return ResponseEntity.ok(HealthResponse.builder()
                .status("healthy")
                .modelLoaded(predictionService.isHealthy())
                .modelTrained(true)
                .featureCount(predictionService.getFeatureNames().size())
                .timestamp(new java.util.Date())
                .build());
    }
}