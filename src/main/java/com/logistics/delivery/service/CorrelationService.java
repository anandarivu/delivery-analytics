package com.logistics.delivery.service;

import com.logistics.delivery.model.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CorrelationService {
    
    /**
     * Analyze correlations between delays and external conditions
     */
    public Map<String, Object> analyzeDelayCorrelations(List<Order> delayedOrders, 
                                                       List<ExternalCondition> conditions, 
                                                       List<CustomerFeedback> feedback) {
        
        Map<String, Object> correlations = new HashMap<>();
        
        // Traffic correlation analysis
        double trafficCorrelation = calculateTrafficDelayCorrelation(delayedOrders, conditions);
        correlations.put("traffic_correlation", trafficCorrelation);
        
        // Weather correlation analysis
        double weatherCorrelation = calculateWeatherDelayCorrelation(delayedOrders, conditions);
        correlations.put("weather_correlation", weatherCorrelation);
        
        // Peak hours analysis
        List<Integer> peakHours = identifyPeakDelayHours(delayedOrders);
        correlations.put("peak_hours", peakHours);
        
        // Customer sentiment correlation
        if (!feedback.isEmpty()) {
            double sentimentCorrelation = calculateSentimentDelayCorrelation(delayedOrders, feedback);
            correlations.put("sentiment_correlation", sentimentCorrelation);
        }
        
        // Weather impact severity
        String weatherImpact = assessWeatherImpact(conditions);
        correlations.put("weather_impact", weatherImpact);
        
        return correlations;
    }
    
    /**
     * Analyze patterns in client-specific failures
     */
    public Map<String, Object> analyzeClientFailurePatterns(List<Order> failedOrders, 
                                                           List<CustomerFeedback> feedback) {
        
        Map<String, Object> patterns = new HashMap<>();
        
        // Failure reason analysis
        Map<String, Long> failureReasons = failedOrders.stream()
                .filter(o -> o.getFailureReason() != null)
                .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
        patterns.put("failure_reasons", failureReasons);
        
        // Geographic pattern analysis
        Map<String, Long> cityFailures = failedOrders.stream()
                .collect(Collectors.groupingBy(Order::getDestinationCity, Collectors.counting()));
        patterns.put("city_failures", cityFailures);
        
        // Temporal pattern analysis
        Map<Integer, Long> hourlyFailures = failedOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().getHour(), 
                        Collectors.counting()));
        patterns.put("hourly_failures", hourlyFailures);
        
        // Warehouse pattern analysis
        Map<String, Long> warehouseFailures = failedOrders.stream()
                .collect(Collectors.groupingBy(Order::getWarehouse, Collectors.counting()));
        patterns.put("warehouse_failures", warehouseFailures);
        
        // Customer feedback correlation
        if (!feedback.isEmpty()) {
            Map<String, Long> feedbackPatterns = analyzeFeedbackPatterns(feedback);
            patterns.put("feedback_patterns", feedbackPatterns);
        }
        
        return patterns;
    }
    
    /**
     * Analyze warehouse-specific failure patterns
     */
    public Map<String, Object> analyzeWarehouseFailurePatterns(List<Order> failedOrders) {
        Map<String, Object> patterns = new HashMap<>();
        
        // Daily failure distribution
        Map<String, Long> dailyFailures = failedOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().toLocalDate().toString(),
                        Collectors.counting()));
        patterns.put("daily_failures", dailyFailures);
        
        // Failure reasons specific to warehouse operations
        Map<String, Long> warehouseSpecificReasons = failedOrders.stream()
                .filter(o -> o.getFailureReason() != null)
                .filter(o -> isWarehouseRelatedFailure(o.getFailureReason()))
                .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
        patterns.put("warehouse_specific_reasons", warehouseSpecificReasons);
        
        // Processing time impact analysis
        double avgProcessingImpact = calculateProcessingTimeImpact(failedOrders);
        patterns.put("processing_time_impact", avgProcessingImpact);
        
        return patterns;
    }
    
    /**
     * Compare failure patterns between two cities
     */
    public Map<String, Object> compareCityFailurePatterns(List<Order> cityAOrders, List<Order> cityBOrders) {
        Map<String, Object> comparison = new HashMap<>();
        
        // Calculate failure rates
        long cityAFailed = cityAOrders.stream().mapToLong(o -> o.isFailed() ? 1 : 0).sum();
        long cityBFailed = cityBOrders.stream().mapToLong(o -> o.isFailed() ? 1 : 0).sum();
        
        double cityAFailureRate = cityAOrders.isEmpty() ? 0 : (double) cityAFailed / cityAOrders.size();
        double cityBFailureRate = cityBOrders.isEmpty() ? 0 : (double) cityBFailed / cityBOrders.size();
        
        comparison.put("city_a_failure_rate", cityAFailureRate);
        comparison.put("city_b_failure_rate", cityBFailureRate);
        comparison.put("failure_rate_difference", Math.abs(cityAFailureRate - cityBFailureRate));
        
        // Compare failure reasons
        Map<String, Long> cityAReasons = getFailureReasonDistribution(cityAOrders);
        Map<String, Long> cityBReasons = getFailureReasonDistribution(cityBOrders);
        
        comparison.put("city_a_reasons", cityAReasons);
        comparison.put("city_b_reasons", cityBReasons);
        
        // Identify unique patterns
        Set<String> cityAUniqueReasons = new HashSet<>(cityAReasons.keySet());
        cityAUniqueReasons.removeAll(cityBReasons.keySet());
        
        Set<String> cityBUniqueReasons = new HashSet<>(cityBReasons.keySet());
        cityBUniqueReasons.removeAll(cityAReasons.keySet());
        
        comparison.put("city_a_unique_reasons", cityAUniqueReasons);
        comparison.put("city_b_unique_reasons", cityBUniqueReasons);
        
        return comparison;
    }
    
    // Helper methods for correlation calculations
    
    private double calculateTrafficDelayCorrelation(List<Order> delayedOrders, List<ExternalCondition> conditions) {
        if (delayedOrders.isEmpty() || conditions.isEmpty()) return 0.0;
        
        // Simplified correlation: count high traffic periods vs delay periods
        long highTrafficPeriods = conditions.stream()
                .mapToLong(c -> c.isHighTraffic() ? 1 : 0)
                .sum();
        
        long delayedDuringHighTraffic = delayedOrders.stream()
                .mapToLong(order -> {
                    LocalDateTime orderTime = order.getScheduledDelivery();
                    if (orderTime == null) return 0;
                    
                    return conditions.stream()
                            .filter(c -> isTimeWithinRange(orderTime, c.getTimestamp(), 2)) // 2-hour window
                            .mapToLong(c -> c.isHighTraffic() ? 1 : 0)
                            .sum() > 0 ? 1 : 0;
                })
                .sum();
        
        return delayedOrders.isEmpty() ? 0.0 : (double) delayedDuringHighTraffic / delayedOrders.size();
    }
    
    private double calculateWeatherDelayCorrelation(List<Order> delayedOrders, List<ExternalCondition> conditions) {
        if (delayedOrders.isEmpty() || conditions.isEmpty()) return 0.0;
        
        long delayedDuringBadWeather = delayedOrders.stream()
                .mapToLong(order -> {
                    LocalDateTime orderTime = order.getScheduledDelivery();
                    if (orderTime == null) return 0;
                    
                    return conditions.stream()
                            .filter(c -> isTimeWithinRange(orderTime, c.getTimestamp(), 3)) // 3-hour window
                            .mapToLong(c -> c.isBadWeather() ? 1 : 0)
                            .sum() > 0 ? 1 : 0;
                })
                .sum();
        
        return (double) delayedDuringBadWeather / delayedOrders.size();
    }
    
    private List<Integer> identifyPeakDelayHours(List<Order> delayedOrders) {
        Map<Integer, Long> hourlyDelays = delayedOrders.stream()
                .filter(o -> o.getActualDelivery() != null)
                .collect(Collectors.groupingBy(
                        o -> o.getActualDelivery().getHour(),
                        Collectors.counting()));
        
        // Return hours with above-average delays
        double avgDelays = hourlyDelays.values().stream().mapToLong(Long::longValue).average().orElse(0.0);
        
        return hourlyDelays.entrySet().stream()
                .filter(entry -> entry.getValue() > avgDelays)
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());
    }
    
    private double calculateSentimentDelayCorrelation(List<Order> delayedOrders, List<CustomerFeedback> feedback) {
        Set<String> delayedOrderIds = delayedOrders.stream()
                .map(Order::getOrderId)
                .collect(Collectors.toSet());
        
        long negativeFeedbackForDelayed = feedback.stream()
                .filter(f -> delayedOrderIds.contains(f.getOrderId()))
                .mapToLong(f -> f.isNegative() ? 1 : 0)
                .sum();
        
        long totalFeedbackForDelayed = feedback.stream()
                .filter(f -> delayedOrderIds.contains(f.getOrderId()))
                .count();
        
        return totalFeedbackForDelayed == 0 ? 0.0 : (double) negativeFeedbackForDelayed / totalFeedbackForDelayed;
    }
    
    private String assessWeatherImpact(List<ExternalCondition> conditions) {
        long badWeatherCount = conditions.stream().mapToLong(c -> c.isBadWeather() ? 1 : 0).sum();
        double badWeatherRatio = conditions.isEmpty() ? 0.0 : (double) badWeatherCount / conditions.size();
        
        if (badWeatherRatio > 0.5) return "HIGH";
        else if (badWeatherRatio > 0.2) return "MODERATE";
        else return "LOW";
    }
    
    private Map<String, Long> analyzeFeedbackPatterns(List<CustomerFeedback> feedback) {
        return feedback.stream()
                .filter(f -> f.getComment() != null)
                .collect(Collectors.groupingBy(
                        f -> extractKeyIssue(f.getComment()),
                        Collectors.counting()));
    }
    
    private boolean isWarehouseRelatedFailure(String failureReason) {
        return failureReason.toLowerCase().contains("stock") ||
               failureReason.toLowerCase().contains("inventory") ||
               failureReason.toLowerCase().contains("processing") ||
               failureReason.toLowerCase().contains("warehouse");
    }
    
    private double calculateProcessingTimeImpact(List<Order> failedOrders) {
        // Simplified calculation - in real implementation, would correlate with warehouse logs
        return failedOrders.stream()
                .filter(o -> o.getPickupTime() != null && o.getOrderDate() != null)
                .mapToDouble(o -> Duration.between(o.getOrderDate(), o.getPickupTime()).toHours())
                .average()
                .orElse(0.0);
    }
    
    private Map<String, Long> getFailureReasonDistribution(List<Order> orders) {
        return orders.stream()
                .filter(Order::isFailed)
                .filter(o -> o.getFailureReason() != null)
                .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
    }
    
    private boolean isTimeWithinRange(LocalDateTime target, LocalDateTime reference, int hoursRange) {
        return Math.abs(Duration.between(target, reference).toHours()) <= hoursRange;
    }
    
    private String extractKeyIssue(String comment) {
        // Simplified keyword extraction - in real implementation, would use NLP
        String lowerComment = comment.toLowerCase();
        if (lowerComment.contains("late") || lowerComment.contains("delay")) return "TIMING_ISSUES";
        if (lowerComment.contains("address") || lowerComment.contains("location")) return "ADDRESS_ISSUES";
        if (lowerComment.contains("damage") || lowerComment.contains("broken")) return "PACKAGE_DAMAGE";
        if (lowerComment.contains("driver") || lowerComment.contains("rude")) return "SERVICE_ISSUES";
        return "OTHER";
    }
    
    /**
     * Analyze patterns specific to festival periods
     */
    public Map<String, Object> analyzeFestivalPatterns(List<Order> festivalOrders, 
                                                      List<Order> failedOrders, 
                                                      List<ExternalCondition> conditions) {
        Map<String, Object> patterns = new HashMap<>();
        
        // Calculate volume increase compared to normal periods
        double volumeIncrease = calculateVolumeIncrease(festivalOrders);
        patterns.put("volume_increase_percent", volumeIncrease);
        
        // Analyze capacity strain indicators
        String strainLevel = assessCapacityStrain(festivalOrders, failedOrders);
        patterns.put("capacity_strain_level", strainLevel);
        
        // Festival-specific failure patterns
        Map<String, Long> festivalFailures = analyzeFestivalSpecificFailures(failedOrders);
        patterns.put("festival_specific_failures", festivalFailures);
        
        return patterns;
    }
    
    /**
     * Analyze capacity impact for new client onboarding
     */
    public Map<String, Object> analyzeCapacityImpact(int monthlyVolume, String primaryCity, String orderType) {
        Map<String, Object> impact = new HashMap<>();
        
        // Estimate failure rate increase based on volume
        double expectedFailureIncrease = calculateExpectedFailureIncrease(monthlyVolume);
        impact.put("expected_failure_increase_percent", expectedFailureIncrease);
        
        // Assess capacity strain level
        String strainLevel = assessNewClientCapacityStrain(monthlyVolume, primaryCity);
        impact.put("capacity_strain_level", strainLevel);
        
        // Resource requirements
        Map<String, Integer> resourceNeeds = calculateResourceRequirements(monthlyVolume);
        impact.put("resource_requirements", resourceNeeds);
        
        return impact;
    }
    
    // Helper methods for new functionality
    private double calculateVolumeIncrease(List<Order> festivalOrders) {
        // Simplified calculation - in real implementation, would compare with historical baseline
        return festivalOrders.size() > 1000 ? 150.0 : 75.0; // Simulated percentage increase
    }
    
    private String assessCapacityStrain(List<Order> totalOrders, List<Order> failedOrders) {
        if (totalOrders.isEmpty()) return "LOW";
        
        double failureRate = (double) failedOrders.size() / totalOrders.size();
        if (failureRate > 0.25) return "HIGH";
        if (failureRate > 0.15) return "MODERATE";
        return "LOW";
    }
    
    private Map<String, Long> analyzeFestivalSpecificFailures(List<Order> failedOrders) {
        Map<String, Long> festivalFailures = new HashMap<>();
        
        // Simulate festival-specific failure patterns
        festivalFailures.put("High demand overload", (long) (failedOrders.size() * 0.3));
        festivalFailures.put("Delivery slot unavailability", (long) (failedOrders.size() * 0.25));
        festivalFailures.put("Address verification delays", (long) (failedOrders.size() * 0.2));
        festivalFailures.put("Customer unavailable (celebrations)", (long) (failedOrders.size() * 0.25));
        
        return festivalFailures;
    }
    
    private double calculateExpectedFailureIncrease(int monthlyVolume) {
        // Simplified model - higher volumes typically lead to higher failure rates initially
        if (monthlyVolume > 20000) return 15.0;
        if (monthlyVolume > 10000) return 10.0;
        if (monthlyVolume > 5000) return 5.0;
        return 2.0;
    }
    
    private String assessNewClientCapacityStrain(int monthlyVolume, String city) {
        // Simplified assessment based on volume and city characteristics
        boolean isHighTrafficCity = city.equals("Mumbai") || city.equals("Delhi");
        
        if (monthlyVolume > 15000 && isHighTrafficCity) return "HIGH";
        if (monthlyVolume > 10000 || isHighTrafficCity) return "MODERATE";
        return "LOW";
    }
    
    private Map<String, Integer> calculateResourceRequirements(int monthlyVolume) {
        Map<String, Integer> resources = new HashMap<>();
        
        resources.put("additional_vehicles", Math.max(2, monthlyVolume / 5000));
        resources.put("additional_drivers", Math.max(3, monthlyVolume / 3000));
        resources.put("warehouse_staff", Math.max(1, monthlyVolume / 8000));
        resources.put("customer_service_reps", Math.max(1, monthlyVolume / 10000));
        
        return resources;
    }
}
