package com.housing.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.housing.dto.*;
import com.housing.model.PropertyData;
import com.housing.repository.PropertyDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarketAnalysisService {

    private final PropertyDataRepository propertyDataRepository;
    private final PredictionService predictionService;
    private final ObjectMapper objectMapper;

    @Cacheable(value = "marketStats", unless = "#result == null")
    public MarketStatsResponse getMarketStats() {
        List<PropertyData> properties = propertyDataRepository.findAll();

        if (properties.isEmpty()) {
            return createEmptyStats();
        }

        double avgPrice = properties.stream()
                .mapToDouble(PropertyData::getPrice)
                .average()
                .orElse(0.0);

        double minPrice = properties.stream()
                .mapToDouble(PropertyData::getPrice)
                .min()
                .orElse(0.0);

        double maxPrice = properties.stream()
                .mapToDouble(PropertyData::getPrice)
                .max()
                .orElse(0.0);

        double[] priceArray = properties.stream()
                .mapToDouble(PropertyData::getPrice)
                .sorted()
                .toArray();
        double medianPrice = calculateMedian(priceArray);

        Map<String, Double> featureStats = calculateFeatureStats(properties);

        Map<String, Long> locationDistribution = properties.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getLocation() != null ? p.getLocation() : "Unknown",
                        Collectors.counting()
                ));

        return MarketStatsResponse.builder()
                .totalProperties(properties.size())
                .averagePrice(avgPrice)
                .medianPrice(medianPrice)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .priceRange(maxPrice - minPrice)
                .featureStats(featureStats)
                .locationDistribution(locationDistribution)
                .timestamp(new Date())
                .build();
    }

    public List<DistributionPoint> getDistribution(String field, Integer bins) {
        List<PropertyData> properties = propertyDataRepository.findAll();

        if (properties.isEmpty()) {
            return Collections.emptyList();
        }

        if (bins == null || bins <= 0) {
            bins = 10;
        }

        List<Double> values = properties.stream()
                .map(p -> getFieldValue(p, field))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (values.isEmpty()) {
            return Collections.emptyList();
        }

        double min = values.stream().min(Double::compare).orElse(0.0);
        double max = values.stream().max(Double::compare).orElse(1.0);

        if (min == max) {
            max = min + 1;
        }

        double binWidth = (max - min) / bins;

        List<DistributionPoint> distribution = new ArrayList<>();
        for (int i = 0; i < bins; i++) {
            double lowerBound = min + i * binWidth;
            double upperBound = min + (i + 1) * binWidth;

            long count = values.stream()
                    .filter(v -> v >= lowerBound && v < upperBound)
                    .count();

            distribution.add(DistributionPoint.builder()
                    .range(String.format("%.2f - %.2f", lowerBound, upperBound))
                    .count(count)
                    .lowerBound(lowerBound)
                    .upperBound(upperBound)
                    .build());
        }

        return distribution;
    }

    public List<TrendPoint> getMarketTrends(String period) {
        List<PropertyData> properties = propertyDataRepository.findAll();

        if (properties.isEmpty()) {
            return Collections.emptyList();
        }

        // 生成模拟趋势数据
        List<TrendPoint> trends = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < 12; i++) {
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.add(Calendar.MONTH, -i);

            double avgPrice = properties.stream()
                    .mapToDouble(PropertyData::getPrice)
                    .average()
                    .orElse(200000.0);

            // 添加一些随机变化
            double variation = 1.0 + (Math.random() - 0.5) * 0.1;
            double value = avgPrice * variation;

            trends.add(TrendPoint.builder()
                    .date(cal.getTime())
                    .value(value)
                    .label(String.format("Month %d", 12 - i))
                    .build());
        }

        Collections.reverse(trends);
        return trends;
    }

    public AnalysisResult analyzeProperty(PropertyAnalysisRequest request) {
        // 获取预测
        PredictionResponse prediction = predictionService.predict(
            PredictionRequest.builder()
                .features(request.getFeatures())
                .build()
        );

        // 查找相似房产
        List<PropertyData> similarProperties = findSimilarProperties(
            request.getFeatures(),
            request.getMaxSimilarProperties() != null ? request.getMaxSimilarProperties() : 5
        );

        // 计算市场百分位
        MarketStatsResponse stats = getMarketStats();
        double marketPercentile = calculateMarketPercentile(
            prediction.getPrediction(),
            stats
        );

        return AnalysisResult.builder()
                .estimatedPrice(prediction.getPrediction())
                .confidenceScore(0.85)
                .similarProperties(similarProperties)
                .marketPercentile(marketPercentile)
                .recommendations(generateRecommendations(
                    prediction.getPrediction(),
                    marketPercentile,
                    similarProperties
                ))
                .build();
    }

    public ComparisonResult compareProperties(List<Long> propertyIds) {
        List<PropertyData> properties = propertyDataRepository.findAllById(propertyIds);

        List<PropertyComparison> comparisons = properties.stream()
                .map(p -> PropertyComparison.builder()
                        .propertyId(p.getId())
                        .price(p.getPrice())
                        .features(extractFeatures(p))
                        .build())
                .collect(Collectors.toList());

        double priceSpread = 0.0;
        if (!comparisons.isEmpty()) {
            double max = comparisons.stream().mapToDouble(PropertyComparison::getPrice).max().orElse(0.0);
            double min = comparisons.stream().mapToDouble(PropertyComparison::getPrice).min().orElse(0.0);
            priceSpread = max - min;
        }

        return ComparisonResult.builder()
                .properties(comparisons)
                .totalCompared(comparisons.size())
                .priceSpread(priceSpread)
                .build();
    }

    public WhatIfResponse whatIfAnalysis(List<Double> features, String scenario) {
        // 获取基础预测
        PredictionResponse basePrediction = predictionService.predict(
            PredictionRequest.builder()
                .features(features)
                .build()
        );

        // 生成场景
        List<ScenarioResult> scenarioResults = generateScenarios(features, scenario);

        return WhatIfResponse.builder()
                .basePrice(basePrediction.getPrediction())
                .scenarios(scenarioResults)
                .bestScenario(findBestScenario(scenarioResults))
                .worstScenario(findWorstScenario(scenarioResults))
                .build();
    }

    // Helper methods
    private Double getFieldValue(PropertyData property, String field) {
        if (field == null) return null;

        switch (field.toLowerCase()) {
            case "price": return property.getPrice();
            case "crim": return property.getCrim();
            case "zn": return property.getZn();
            case "indus": return property.getIndus();
            case "chas": return property.getChas();
            case "nox": return property.getNox();
            case "rm": return property.getRm();
            case "age": return property.getAge();
            case "dis": return property.getDis();
            case "rad": return property.getRad();
            case "tax": return property.getTax();
            case "ptratio": return property.getPtRatio();
            case "b": return property.getB();
            case "lstat": return property.getLstat();
            default: return null;
        }
    }

    private double calculateMedian(double[] sortedValues) {
        int n = sortedValues.length;
        if (n == 0) return 0.0;
        if (n % 2 == 1) {
            return sortedValues[n / 2];
        } else {
            return (sortedValues[n / 2 - 1] + sortedValues[n / 2]) / 2.0;
        }
    }

    private Map<String, Double> calculateFeatureStats(List<PropertyData> properties) {
        if (properties.isEmpty()) {
            return new HashMap<>();
        }

        Map<String, Double> stats = new HashMap<>();
        stats.put("avgRooms", properties.stream().mapToDouble(PropertyData::getRm).average().orElse(0.0));
        stats.put("avgCrime", properties.stream().mapToDouble(PropertyData::getCrim).average().orElse(0.0));
        stats.put("avgTax", properties.stream().mapToDouble(PropertyData::getTax).average().orElse(0.0));
        stats.put("avgAge", properties.stream().mapToDouble(PropertyData::getAge).average().orElse(0.0));
        stats.put("avgLstat", properties.stream().mapToDouble(PropertyData::getLstat).average().orElse(0.0));
        stats.put("avgNox", properties.stream().mapToDouble(PropertyData::getNox).average().orElse(0.0));
        return stats;
    }

    private List<PropertyData> findSimilarProperties(List<Double> features, int limit) {
        // 简单的相似度查找
        List<PropertyData> allProperties = propertyDataRepository.findAll();
        if (allProperties.isEmpty()) {
            return new ArrayList<>();
        }

        // 按价格排序，返回最接近的
        return allProperties.stream()
                .sorted((p1, p2) -> {
                    double diff1 = Math.abs(p1.getPrice() - (features.size() > 0 ? features.get(0) * 100000 : 0));
                    double diff2 = Math.abs(p2.getPrice() - (features.size() > 0 ? features.get(0) * 100000 : 0));
                    return Double.compare(diff1, diff2);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double calculateMarketPercentile(double price, MarketStatsResponse stats) {
        List<PropertyData> allProperties = propertyDataRepository.findAll();
        if (allProperties.isEmpty()) {
            return 50.0;
        }

        List<Double> prices = allProperties.stream()
                .map(PropertyData::getPrice)
                .sorted()
                .collect(Collectors.toList());

        long count = prices.stream().filter(p -> p <= price).count();
        return (double) count / prices.size() * 100.0;
    }

    private List<String> generateRecommendations(double price, double percentile,
                                                 List<PropertyData> similarProperties) {
        List<String> recommendations = new ArrayList<>();

        if (percentile < 25) {
            recommendations.add("Property is priced below market average - good value opportunity");
        } else if (percentile > 75) {
            recommendations.add("Property is priced above market average - consider negotiation");
        } else {
            recommendations.add("Property is priced in line with market expectations");
        }

        if (!similarProperties.isEmpty() &&
            similarProperties.stream().anyMatch(p -> p.getPrice() < price * 0.8)) {
            recommendations.add("Similar properties available at lower prices nearby");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Property appears to be reasonably priced");
        }

        return recommendations;
    }

    private Map<String, Double> extractFeatures(PropertyData property) {
        Map<String, Double> features = new HashMap<>();
        features.put("CRIM", property.getCrim());
        features.put("ZN", property.getZn());
        features.put("INDUS", property.getIndus());
        features.put("CHAS", property.getChas());
        features.put("NOX", property.getNox());
        features.put("RM", property.getRm());
        features.put("AGE", property.getAge());
        features.put("DIS", property.getDis());
        features.put("RAD", property.getRad());
        features.put("TAX", property.getTax());
        features.put("PTRATIO", property.getPtRatio());
        features.put("B", property.getB());
        features.put("LSTAT", property.getLstat());
        return features;
    }

    private List<ScenarioResult> generateScenarios(List<Double> features, String scenarioType) {
        List<ScenarioResult> results = new ArrayList<>();

        // 基础场景
        results.add(createScenario("Base", features));

        // 根据场景类型生成不同的变化
        if ("all".equalsIgnoreCase(scenarioType) || "crime".equalsIgnoreCase(scenarioType)) {
            List<Double> lowCrime = new ArrayList<>(features);
            if (lowCrime.size() > 0) lowCrime.set(0, lowCrime.get(0) * 0.5);
            results.add(createScenario("Low Crime", lowCrime));

            List<Double> highCrime = new ArrayList<>(features);
            if (highCrime.size() > 0) highCrime.set(0, highCrime.get(0) * 2.0);
            results.add(createScenario("High Crime", highCrime));
        }

        if ("all".equalsIgnoreCase(scenarioType) || "rooms".equalsIgnoreCase(scenarioType)) {
            List<Double> moreRooms = new ArrayList<>(features);
            if (moreRooms.size() > 5) moreRooms.set(5, moreRooms.get(5) * 1.3);
            results.add(createScenario("More Rooms", moreRooms));

            List<Double> fewerRooms = new ArrayList<>(features);
            if (fewerRooms.size() > 5) fewerRooms.set(5, fewerRooms.get(5) * 0.7);
            results.add(createScenario("Fewer Rooms", fewerRooms));
        }

        if ("all".equalsIgnoreCase(scenarioType) || "location".equalsIgnoreCase(scenarioType)) {
            List<Double> betterLocation = new ArrayList<>(features);
            if (betterLocation.size() > 10) betterLocation.set(10, betterLocation.get(10) * 0.8);
            results.add(createScenario("Better Location", betterLocation));

            List<Double> worseLocation = new ArrayList<>(features);
            if (worseLocation.size() > 10) worseLocation.set(10, worseLocation.get(10) * 1.5);
            results.add(createScenario("Worse Location", worseLocation));
        }

        return results;
    }

    private ScenarioResult createScenario(String name, List<Double> features) {
        PredictionResponse prediction = predictionService.predict(
            PredictionRequest.builder()
                .features(features)
                .build()
        );

        return ScenarioResult.builder()
                .name(name)
                .features(new ArrayList<>(features))
                .price(prediction.getPrediction())
                .build();
    }

    private ScenarioResult findBestScenario(List<ScenarioResult> scenarios) {
        if (scenarios == null || scenarios.isEmpty()) {
            return null;
        }
        return scenarios.stream()
                .max(Comparator.comparing(ScenarioResult::getPrice))
                .orElse(null);
    }

    private ScenarioResult findWorstScenario(List<ScenarioResult> scenarios) {
        if (scenarios == null || scenarios.isEmpty()) {
            return null;
        }
        return scenarios.stream()
                .min(Comparator.comparing(ScenarioResult::getPrice))
                .orElse(null);
    }

    private MarketStatsResponse createEmptyStats() {
        return MarketStatsResponse.builder()
                .totalProperties(0)
                .averagePrice(0.0)
                .medianPrice(0.0)
                .minPrice(0.0)
                .maxPrice(0.0)
                .priceRange(0.0)
                .featureStats(new HashMap<>())
                .locationDistribution(new HashMap<>())
                .timestamp(new Date())
                .build();
    }
}