package com.logistics.delivery.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InsightsGeneratorService {
    
    /**
     * Generate human-readable insights from analysis data
     */
    public String generateDeliveryInsight(String analysisType, Map<String, Object> data) {
        switch (analysisType.toUpperCase()) {
            case "CITY_DELAY_ANALYSIS":
                return generateCityDelayInsight(data);
            case "CLIENT_FAILURE_ANALYSIS":
                return generateClientFailureInsight(data);
            case "WAREHOUSE_FAILURE_ANALYSIS":
                return generateWarehouseFailureInsight(data);
            case "CITY_COMPARISON_ANALYSIS":
                return generateCityComparisonInsight(data);
            default:
                return "Analysis completed with available data.";
        }
    }
    
    private String generateCityDelayInsight(Map<String, Object> data) {
        StringBuilder insight = new StringBuilder();
        
        Double trafficCorrelation = (Double) data.get("traffic_correlation");
        Double weatherCorrelation = (Double) data.get("weather_correlation");
        String weatherImpact = (String) data.get("weather_impact");
        
        insight.append("Delivery delay analysis reveals ");
        
        if (trafficCorrelation != null && trafficCorrelation > 0.7) {
            insight.append("a strong correlation with traffic conditions (")
                   .append(String.format("%.1f%%", trafficCorrelation * 100))
                   .append(" correlation). ");
        }
        
        if (weatherCorrelation != null && weatherCorrelation > 0.6) {
            insight.append("Weather conditions significantly impacted deliveries with ")
                   .append(String.format("%.1f%%", weatherCorrelation * 100))
                   .append(" correlation. ");
        }
        
        if ("HIGH".equals(weatherImpact)) {
            insight.append("Severe weather conditions were a primary contributing factor. ");
        }
        
        @SuppressWarnings("unchecked")
        List<Integer> peakHours = (List<Integer>) data.get("peak_hours");
        if (peakHours != null && !peakHours.isEmpty()) {
            insight.append("Peak delay periods occurred during hours: ")
                   .append(peakHours.stream().map(String::valueOf).collect(Collectors.joining(", ")))
                   .append(". ");
        }
        
        return insight.toString();
    }
    
    private String generateClientFailureInsight(Map<String, Object> data) {
        StringBuilder insight = new StringBuilder();
        
        @SuppressWarnings("unchecked")
        Map<String, Long> failureReasons = (Map<String, Long>) data.get("failure_reasons");
        
        if (failureReasons != null && !failureReasons.isEmpty()) {
            String topReason = failureReasons.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Unknown");
            
            Long topReasonCount = failureReasons.get(topReason);
            
            insight.append("Client-specific failure analysis shows '")
                   .append(topReason)
                   .append("' as the primary failure cause (")
                   .append(topReasonCount)
                   .append(" occurrences). ");
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Long> cityFailures = (Map<String, Long>) data.get("city_failures");
        if (cityFailures != null && cityFailures.size() > 1) {
            String worstCity = cityFailures.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Unknown");
            
            insight.append("Geographic analysis indicates ")
                   .append(worstCity)
                   .append(" has the highest failure concentration for this client. ");
        }
        
        return insight.toString();
    }
    
    private String generateWarehouseFailureInsight(Map<String, Object> data) {
        StringBuilder insight = new StringBuilder();
        
        @SuppressWarnings("unchecked")
        Map<String, Long> warehouseReasons = (Map<String, Long>) data.get("warehouse_specific_reasons");
        
        if (warehouseReasons != null && !warehouseReasons.isEmpty()) {
            insight.append("Warehouse operational analysis identifies ");
            
            String primaryIssue = warehouseReasons.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("operational inefficiencies");
            
            insight.append("'").append(primaryIssue).append("' as the predominant warehouse-related failure cause. ");
        }
        
        Double processingImpact = (Double) data.get("processing_time_impact");
        if (processingImpact != null && processingImpact > 4.0) {
            insight.append("Extended processing times (average ")
                   .append(String.format("%.1f", processingImpact))
                   .append(" hours) contribute significantly to delivery failures. ");
        }
        
        return insight.toString();
    }
    
    private String generateCityComparisonInsight(Map<String, Object> data) {
        StringBuilder insight = new StringBuilder();
        
        Double cityARate = (Double) data.get("city_a_failure_rate");
        Double cityBRate = (Double) data.get("city_b_failure_rate");
        Double difference = (Double) data.get("failure_rate_difference");
        
        if (cityARate != null && cityBRate != null && difference != null) {
            insight.append("Comparative analysis reveals a ")
                   .append(String.format("%.1f%%", difference * 100))
                   .append(" difference in failure rates between cities. ");
            
            if (difference > 0.1) { // 10% difference
                String betterCity = cityARate < cityBRate ? "City A" : "City B";
                insight.append(betterCity).append(" demonstrates superior delivery performance. ");
            }
        }
        
        @SuppressWarnings("unchecked")
        Set<String> cityAUnique = (Set<String>) data.get("city_a_unique_reasons");
        @SuppressWarnings("unchecked")
        Set<String> cityBUnique = (Set<String>) data.get("city_b_unique_reasons");
        
        if (cityAUnique != null && !cityAUnique.isEmpty()) {
            insight.append("City A exhibits unique failure patterns: ")
                   .append(String.join(", ", cityAUnique))
                   .append(". ");
        }
        
        if (cityBUnique != null && !cityBUnique.isEmpty()) {
            insight.append("City B shows distinct failure characteristics: ")
                   .append(String.join(", ", cityBUnique))
                   .append(". ");
        }
        
        return insight.toString();
    }
    
    /**
     * Generate actionable recommendations based on analysis
     */
    public List<String> generateRecommendations(String analysisType, Map<String, Object> data) {
        switch (analysisType.toUpperCase()) {
            case "CITY_DELAY_ANALYSIS":
                return generateCityDelayRecommendations(data);
            case "CLIENT_FAILURE_ANALYSIS":
                return generateClientFailureRecommendations(data);
            case "WAREHOUSE_FAILURE_ANALYSIS":
                return generateWarehouseFailureRecommendations(data);
            case "CITY_COMPARISON_ANALYSIS":
                return generateCityComparisonRecommendations(data);
            default:
                return Arrays.asList("Continue monitoring delivery performance metrics");
        }
    }
    
    private List<String> generateCityDelayRecommendations(Map<String, Object> data) {
        List<String> recommendations = new ArrayList<>();
        
        Double trafficCorrelation = (Double) data.get("traffic_correlation");
        if (trafficCorrelation != null && trafficCorrelation > 0.7) {
            recommendations.add("Implement dynamic routing to avoid high-traffic corridors during peak hours");
            recommendations.add("Consider partnerships with local logistics providers for last-mile delivery");
        }
        
        String weatherImpact = (String) data.get("weather_impact");
        if ("HIGH".equals(weatherImpact)) {
            recommendations.add("Develop weather-contingent delivery protocols");
            recommendations.add("Invest in weather-resistant packaging and vehicles");
            recommendations.add("Implement proactive customer communication during adverse weather");
        }
        
        @SuppressWarnings("unchecked")
        List<Integer> peakHours = (List<Integer>) data.get("peak_hours");
        if (peakHours != null && !peakHours.isEmpty()) {
            recommendations.add("Reschedule deliveries outside peak delay hours: " + 
                             peakHours.stream().map(String::valueOf).collect(Collectors.joining(", ")));
        }
        
        return recommendations;
    }
    
    private List<String> generateClientFailureRecommendations(Map<String, Object> data) {
        List<String> recommendations = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        Map<String, Long> failureReasons = (Map<String, Long>) data.get("failure_reasons");
        
        if (failureReasons != null) {
            if (failureReasons.containsKey("Address not found")) {
                recommendations.add("Implement enhanced address verification system for this client");
                recommendations.add("Conduct pre-delivery address validation calls");
            }
            
            if (failureReasons.containsKey("Customer unavailable")) {
                recommendations.add("Establish preferred delivery time windows with customer");
                recommendations.add("Implement SMS/email notifications with delivery tracking");
            }
            
            if (failureReasons.containsKey("Damaged package")) {
                recommendations.add("Review packaging standards for this client's products");
                recommendations.add("Implement additional quality checks at warehouse");
            }
        }
        
        recommendations.add("Assign dedicated customer success manager for high-failure clients");
        
        return recommendations;
    }
    
    private List<String> generateWarehouseFailureRecommendations(Map<String, Object> data) {
        List<String> recommendations = new ArrayList<>();
        
        Double processingImpact = (Double) data.get("processing_time_impact");
        if (processingImpact != null && processingImpact > 4.0) {
            recommendations.add("Optimize warehouse workflow to reduce processing time");
            recommendations.add("Implement automated sorting and picking systems");
            recommendations.add("Review staffing levels during peak processing periods");
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Long> warehouseReasons = (Map<String, Long>) data.get("warehouse_specific_reasons");
        if (warehouseReasons != null && warehouseReasons.containsKey("stockout")) {
            recommendations.add("Implement predictive inventory management");
            recommendations.add("Establish safety stock levels for high-demand items");
        }
        
        recommendations.add("Conduct comprehensive warehouse operational audit");
        recommendations.add("Implement real-time warehouse performance monitoring");
        
        return recommendations;
    }
    
    private List<String> generateCityComparisonRecommendations(Map<String, Object> data) {
        List<String> recommendations = new ArrayList<>();
        
        Double difference = (Double) data.get("failure_rate_difference");
        if (difference != null && difference > 0.1) {
            recommendations.add("Analyze and replicate successful practices from better-performing city");
            recommendations.add("Implement city-specific operational adjustments");
            recommendations.add("Increase resources and training in underperforming city");
        }
        
        recommendations.add("Develop city-specific delivery protocols");
        recommendations.add("Establish regular performance benchmarking between cities");
        
        return recommendations;
    }
}
