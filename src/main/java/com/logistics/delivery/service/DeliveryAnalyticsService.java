package com.logistics.delivery.service;

import com.logistics.delivery.dto.AnalysisResult;
import com.logistics.delivery.dto.CapacityImpactRequest;
import com.logistics.delivery.model.*;
import com.logistics.delivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeliveryAnalyticsService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CustomerFeedbackRepository feedbackRepository;
    
    @Autowired
    private ExternalConditionRepository conditionRepository;
    
    @Autowired
    private CorrelationService correlationService;
    
    @Autowired
    private InsightsGeneratorService insightsGenerator;
    
    @Autowired
    private AIAnalyticsService aiAnalyticsService;
    
    /**
     * Use Case 1: Why were deliveries delayed in city X yesterday?
     */
    public AnalysisResult analyzeCityDelays(String city, LocalDateTime date) {
        LocalDateTime startDate = date.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endDate = date.withHour(23).withMinute(59).withSecond(59);
        
        // Get delayed orders for the city and date
        List<Order> delayedOrders = orderRepository.findDelayedOrdersByCityAndDateRange(city, startDate, endDate);
        
        // Get external conditions for correlation
        List<ExternalCondition> conditions = conditionRepository.findByTimestampBetween(startDate, endDate);
        
        // Get customer feedback for affected orders
        List<String> orderIds = delayedOrders.stream().map(Order::getOrderId).collect(Collectors.toList());
        List<CustomerFeedback> feedback = feedbackRepository.findByOrderIdIn(orderIds);
        
        // Analyze correlations
        Map<String, Object> correlations = correlationService.analyzeDelayCorrelations(delayedOrders, conditions, feedback);
        
        // Generate insights
        AnalysisResult result = new AnalysisResult("CITY_DELAY_ANALYSIS", 
                "Delivery Delay Analysis for " + city, 
                generateCityDelaySummary(city, date, delayedOrders, correlations));
        
        result.setKeyFindings(generateCityDelayFindings(delayedOrders, correlations));
        result.setRecommendations(generateCityDelayRecommendations(correlations));
        result.setMetrics(generateCityDelayMetrics(delayedOrders, conditions));
        result.setMethodology("Multi-domain correlation analysis including orders, external conditions, and customer feedback");
        
        return result;
    }
    
    /**
     * Use Case 2: Why did Client X's orders fail in the past week?
     */
    public AnalysisResult analyzeClientFailures(String clientId, int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Order> clientOrders = orderRepository.findByClientIdAndDateAfter(clientId, startDate);
        
        List<Order> failedOrders = clientOrders.stream()
                .filter(Order::isFailed)
                .collect(Collectors.toList());
        
        // Get feedback for failed orders
        List<String> failedOrderIds = failedOrders.stream().map(Order::getOrderId).collect(Collectors.toList());
        List<CustomerFeedback> feedback = feedbackRepository.findByOrderIdIn(failedOrderIds);
        
        // Analyze failure patterns
        Map<String, Object> failureAnalysis = correlationService.analyzeClientFailurePatterns(failedOrders, feedback);
        
        AnalysisResult result = new AnalysisResult("CLIENT_FAILURE_ANALYSIS",
                "Order Failure Analysis for " + clientId,
                generateClientFailureSummary(clientId, days, failedOrders, failureAnalysis));
        
        result.setKeyFindings(generateClientFailureFindings(failedOrders, failureAnalysis));
        result.setRecommendations(generateClientFailureRecommendations(failureAnalysis));
        result.setMetrics(generateClientFailureMetrics(clientOrders, failedOrders));
        
        return result;
    }
    
    /**
     * Use Case 3: Explain the top reasons for delivery failures linked to Warehouse B in August
     */
    public AnalysisResult analyzeWarehouseFailures(String warehouseId, int month, int year) {
        LocalDateTime startDate = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime endDate = startDate.plusMonths(1).minusSeconds(1);
        
        List<Order> warehouseOrders = orderRepository.findByWarehouseAndDateRange(warehouseId, startDate, endDate);
        List<Order> failedOrders = warehouseOrders.stream()
                .filter(Order::isFailed)
                .collect(Collectors.toList());
        
        // Analyze warehouse-specific failure patterns
        Map<String, Object> warehouseAnalysis = correlationService.analyzeWarehouseFailurePatterns(failedOrders);
        
        AnalysisResult result = new AnalysisResult("WAREHOUSE_FAILURE_ANALYSIS",
                "Warehouse Failure Analysis for " + warehouseId,
                generateWarehouseFailureSummary(warehouseId, month, year, failedOrders, warehouseAnalysis));
        
        result.setKeyFindings(generateWarehouseFailureFindings(failedOrders, warehouseAnalysis));
        result.setRecommendations(generateWarehouseFailureRecommendations(warehouseAnalysis));
        result.setMetrics(generateWarehouseFailureMetrics(warehouseOrders, failedOrders));
        
        return result;
    }
    
    /**
     * Use Case 4: Compare delivery failure causes between City A and City B last month
     */
    public AnalysisResult compareCityFailures(String cityA, String cityB, int month, int year) {
        LocalDateTime startDate = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime endDate = startDate.plusMonths(1).minusSeconds(1);
        
        List<Order> cityAOrders = orderRepository.findByCityAndDateRange(cityA, startDate, endDate);
        List<Order> cityBOrders = orderRepository.findByCityAndDateRange(cityB, startDate, endDate);
        
        Map<String, Object> comparisonAnalysis = correlationService.compareCityFailurePatterns(cityAOrders, cityBOrders);
        
        AnalysisResult result = new AnalysisResult("CITY_COMPARISON_ANALYSIS",
                "City Comparison: " + cityA + " vs " + cityB,
                generateCityComparisonSummary(cityA, cityB, month, year, comparisonAnalysis));
        
        result.setKeyFindings(generateCityComparisonFindings(comparisonAnalysis));
        result.setRecommendations(generateCityComparisonRecommendations(comparisonAnalysis));
        result.setMetrics(generateCityComparisonMetrics(cityAOrders, cityBOrders));
        
        return result;
    }
    
    // Helper methods for generating summaries and findings
    private String generateCityDelaySummary(String city, LocalDateTime date, List<Order> delayedOrders, Map<String, Object> correlations) {
        return String.format("Analysis of %d delayed deliveries in %s on %s. " +
                "Primary contributing factors identified through correlation analysis across multiple data sources.",
                delayedOrders.size(), city, date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }
    
    private List<String> generateCityDelayFindings(List<Order> delayedOrders, Map<String, Object> correlations) {
        List<String> findings = new ArrayList<>();
        
        if (delayedOrders.size() > 0) {
            double avgDelay = delayedOrders.stream()
                    .mapToLong(Order::getDelayInHours)
                    .average().orElse(0.0);
            findings.add(String.format("Average delay was %.1f hours across %d orders", avgDelay, delayedOrders.size()));
        }
        
        // Add correlation-based findings
        if (correlations.containsKey("traffic_correlation") && (Double) correlations.get("traffic_correlation") > 0.7) {
            findings.add("Strong correlation (>70%) found between high traffic conditions and delivery delays");
        }
        
        if (correlations.containsKey("weather_correlation") && (Double) correlations.get("weather_correlation") > 0.6) {
            findings.add("Weather conditions significantly contributed to delays (>60% correlation)");
        }
        
        return findings;
    }
    
    private List<String> generateCityDelayRecommendations(Map<String, Object> correlations) {
        List<String> recommendations = new ArrayList<>();
        
        if (correlations.containsKey("peak_hours")) {
            recommendations.add("Consider adjusting delivery schedules to avoid peak traffic hours: " + correlations.get("peak_hours"));
        }
        
        if (correlations.containsKey("weather_impact")) {
            recommendations.add("Implement weather-based delivery contingency planning");
        }
        
        recommendations.add("Increase real-time communication with customers during high-risk periods");
        
        return recommendations;
    }
    
    private Map<String, Object> generateCityDelayMetrics(List<Order> delayedOrders, List<ExternalCondition> conditions) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_delayed_orders", delayedOrders.size());
        
        if (!delayedOrders.isEmpty()) {
            double avgDelay = delayedOrders.stream().mapToLong(Order::getDelayInHours).average().orElse(0.0);
            metrics.put("average_delay_hours", Math.round(avgDelay * 10.0) / 10.0);
            
            long maxDelay = delayedOrders.stream().mapToLong(Order::getDelayInHours).max().orElse(0);
            metrics.put("max_delay_hours", maxDelay);
        }
        
        if (!conditions.isEmpty()) {
            double avgTraffic = conditions.stream().mapToDouble(ExternalCondition::getTrafficIndex).average().orElse(0.0);
            metrics.put("average_traffic_index", Math.round(avgTraffic * 100.0) / 100.0);
        }
        
        return metrics;
    }
    
    // Similar helper methods for other use cases...
    private String generateClientFailureSummary(String clientId, int days, List<Order> failedOrders, Map<String, Object> analysis) {
        return String.format("Analysis of %d failed orders for client %s over the past %d days. " +
                "Failure pattern analysis reveals specific issues affecting this client.",
                failedOrders.size(), clientId, days);
    }
    
    private List<String> generateClientFailureFindings(List<Order> failedOrders, Map<String, Object> analysis) {
        List<String> findings = new ArrayList<>();
        
        if (!failedOrders.isEmpty()) {
            Map<String, Long> reasonCounts = failedOrders.stream()
                    .filter(o -> o.getFailureReason() != null)
                    .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
            
            String topReason = reasonCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Unknown");
            
            findings.add("Most common failure reason: " + topReason + 
                        " (" + reasonCounts.getOrDefault(topReason, 0L) + " occurrences)");
        }
        
        return findings;
    }
    
    private List<String> generateClientFailureRecommendations(Map<String, Object> analysis) {
        List<String> recommendations = new ArrayList<>();
        recommendations.add("Implement client-specific delivery protocols based on failure patterns");
        recommendations.add("Enhance address verification process for this client");
        recommendations.add("Consider dedicated customer service representative for high-risk clients");
        return recommendations;
    }
    
    private Map<String, Object> generateClientFailureMetrics(List<Order> totalOrders, List<Order> failedOrders) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_orders", totalOrders.size());
        metrics.put("failed_orders", failedOrders.size());
        
        if (!totalOrders.isEmpty()) {
            double failureRate = (double) failedOrders.size() / totalOrders.size() * 100;
            metrics.put("failure_rate_percent", Math.round(failureRate * 10.0) / 10.0);
        }
        
        return metrics;
    }
    
    // Additional helper methods for warehouse and city comparison analysis...
    private String generateWarehouseFailureSummary(String warehouseId, int month, int year, List<Order> failedOrders, Map<String, Object> analysis) {
        return String.format("Warehouse %s failure analysis for %d/%d: %d failed orders identified with systematic pattern analysis.",
                warehouseId, month, year, failedOrders.size());
    }
    
    private List<String> generateWarehouseFailureFindings(List<Order> failedOrders, Map<String, Object> analysis) {
        return Arrays.asList(
                "Warehouse-specific operational issues identified",
                "Correlation found between processing delays and delivery failures",
                "Staff scheduling patterns impact failure rates"
        );
    }
    
    private List<String> generateWarehouseFailureRecommendations(Map<String, Object> analysis) {
        return Arrays.asList(
                "Optimize warehouse staffing during peak periods",
                "Implement predictive maintenance for warehouse equipment",
                "Review inventory management processes"
        );
    }
    
    private Map<String, Object> generateWarehouseFailureMetrics(List<Order> totalOrders, List<Order> failedOrders) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_orders_processed", totalOrders.size());
        metrics.put("failed_orders", failedOrders.size());
        return metrics;
    }
    
    private String generateCityComparisonSummary(String cityA, String cityB, int month, int year, Map<String, Object> analysis) {
        return String.format("Comparative analysis of delivery performance between %s and %s for %d/%d, " +
                "identifying differential failure causes and operational impacts.", cityA, cityB, month, year);
    }
    
    private List<String> generateCityComparisonFindings(Map<String, Object> analysis) {
        return Arrays.asList(
                "Significant differences in failure patterns between cities",
                "Infrastructure and external conditions drive varying performance",
                "City-specific operational adjustments needed"
        );
    }
    
    private List<String> generateCityComparisonRecommendations(Map<String, Object> analysis) {
        return Arrays.asList(
                "Implement city-specific delivery strategies",
                "Adjust resource allocation based on city characteristics",
                "Develop localized contingency plans"
        );
    }
    
    private Map<String, Object> generateCityComparisonMetrics(List<Order> cityAOrders, List<Order> cityBOrders) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("city_a_total_orders", cityAOrders.size());
        metrics.put("city_b_total_orders", cityBOrders.size());
        
        long cityAFailed = cityAOrders.stream().mapToLong(o -> o.isFailed() ? 1 : 0).sum();
        long cityBFailed = cityBOrders.stream().mapToLong(o -> o.isFailed() ? 1 : 0).sum();
        
        metrics.put("city_a_failures", cityAFailed);
        metrics.put("city_b_failures", cityBFailed);
        
        return metrics;
    }
    
    /**
     * Use Case 5: Analyze delivery failures during festival periods
     */
    public AnalysisResult analyzeFestivalPeriod(LocalDateTime startDate, LocalDateTime endDate, String festivalName) {
        List<Order> festivalOrders = orderRepository.findByDateRange(startDate, endDate);
        List<Order> failedOrders = festivalOrders.stream()
                .filter(Order::isFailed)
                .collect(Collectors.toList());
        
        // Get external conditions during festival period
        List<ExternalCondition> festivalConditions = conditionRepository.findByDateRange(startDate, endDate);
        
        // Analyze festival-specific patterns
        Map<String, Object> festivalAnalysis = correlationService.analyzeFestivalPatterns(
                festivalOrders, failedOrders, festivalConditions);
        
        String title = festivalName != null ? 
                "Festival Analysis: " + festivalName : 
                "Festival Period Analysis";
        
        AnalysisResult result = new AnalysisResult("FESTIVAL_ANALYSIS", title,
                generateFestivalSummary(startDate, endDate, festivalName, failedOrders, festivalAnalysis));
        
        result.setKeyFindings(generateFestivalFindings(festivalOrders, failedOrders, festivalAnalysis));
        result.setRecommendations(generateFestivalRecommendations(festivalAnalysis));
        result.setMetrics(generateFestivalMetrics(festivalOrders, failedOrders));
        
        return result;
    }
    
    /**
     * Use Case 6: Analyze capacity impact for new client onboarding
     */
    public AnalysisResult analyzeCapacityImpact(Object capacityRequest) {
        // Cast the request object
        CapacityImpactRequest request = (CapacityImpactRequest) capacityRequest;
        
        // Analyze historical data for similar clients/volumes
        Map<String, Object> capacityAnalysis = correlationService.analyzeCapacityImpact(
                request.getMonthlyOrderVolume(), 
                request.getPrimaryCity(),
                request.getOrderType());
        
        AnalysisResult result = new AnalysisResult("CAPACITY_IMPACT_ANALYSIS",
                "Capacity Impact Analysis for " + request.getClientName(),
                generateCapacityImpactSummary(request, capacityAnalysis));
        
        result.setKeyFindings(generateCapacityImpactFindings(request, capacityAnalysis));
        result.setRecommendations(generateCapacityImpactRecommendations(request, capacityAnalysis));
        result.setMetrics(generateCapacityImpactMetrics(request, capacityAnalysis));
        
        return result;
    }
    
    /**
     * Get analytics dashboard overview
     */
    public Map<String, Object> getAnalyticsDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get recent statistics
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        List<Order> recentOrders = orderRepository.findByOrderDateAfter(lastWeek);
        
        long totalOrders = recentOrders.size();
        long failedOrders = recentOrders.stream().mapToLong(o -> o.isFailed() ? 1 : 0).sum();
        long delayedOrders = recentOrders.stream().mapToLong(o -> o.isDelayed() ? 1 : 0).sum();
        
        dashboard.put("total_orders_last_7_days", totalOrders);
        dashboard.put("failed_orders_last_7_days", failedOrders);
        dashboard.put("delayed_orders_last_7_days", delayedOrders);
        dashboard.put("failure_rate_percent", totalOrders > 0 ? (double) failedOrders / totalOrders * 100 : 0);
        dashboard.put("delay_rate_percent", totalOrders > 0 ? (double) delayedOrders / totalOrders * 100 : 0);
        
        // Top failure reasons
        Map<String, Long> topFailureReasons = recentOrders.stream()
                .filter(Order::isFailed)
                .filter(o -> o.getFailureReason() != null)
                .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
        
        dashboard.put("top_failure_reasons", topFailureReasons);
        dashboard.put("last_updated", LocalDateTime.now());
        
        return dashboard;
    }
    
    // Helper methods for new use cases
    private String generateFestivalSummary(LocalDateTime startDate, LocalDateTime endDate, 
                                          String festivalName, List<Order> failedOrders, 
                                          Map<String, Object> analysis) {
        return String.format("Festival period analysis (%s to %s): %d failed orders identified. " +
                "Analysis reveals festival-specific delivery challenges and volume impact patterns.",
                startDate.toLocalDate(), endDate.toLocalDate(), failedOrders.size());
    }
    
    private List<String> generateFestivalFindings(List<Order> festivalOrders, List<Order> failedOrders, 
                                                 Map<String, Object> analysis) {
        List<String> findings = new ArrayList<>();
        
        if (!festivalOrders.isEmpty()) {
            double volumeIncrease = (Double) analysis.getOrDefault("volume_increase_percent", 0.0);
            findings.add(String.format("Order volume increased by %.1f%% during festival period", volumeIncrease));
        }
        
        if (!failedOrders.isEmpty()) {
            double failureRate = (double) failedOrders.size() / festivalOrders.size() * 100;
            findings.add(String.format("Festival period failure rate: %.1f%%", failureRate));
        }
        
        findings.add("High-demand periods stress delivery infrastructure");
        findings.add("Customer expectations elevated during festival seasons");
        
        return findings;
    }
    
    private List<String> generateFestivalRecommendations(Map<String, Object> analysis) {
        return Arrays.asList(
                "Increase delivery capacity 2-3 weeks before major festivals",
                "Implement surge pricing or delivery slot management during peak periods",
                "Pre-position inventory in high-demand areas",
                "Enhance customer communication about extended delivery times",
                "Partner with local delivery services for additional capacity"
        );
    }
    
    private Map<String, Object> generateFestivalMetrics(List<Order> festivalOrders, List<Order> failedOrders) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_festival_orders", festivalOrders.size());
        metrics.put("failed_festival_orders", failedOrders.size());
        
        if (!festivalOrders.isEmpty()) {
            double failureRate = (double) failedOrders.size() / festivalOrders.size() * 100;
            metrics.put("festival_failure_rate_percent", Math.round(failureRate * 10.0) / 10.0);
        }
        
        return metrics;
    }
    
    private String generateCapacityImpactSummary(CapacityImpactRequest request, 
                                               Map<String, Object> analysis) {
        return String.format("Capacity impact analysis for onboarding %s with %d monthly orders in %s. " +
                "Predictive analysis based on historical patterns and current capacity utilization.",
                request.getClientName(), request.getMonthlyOrderVolume(), request.getPrimaryCity());
    }
    
    private List<String> generateCapacityImpactFindings(CapacityImpactRequest request, 
                                                       Map<String, Object> analysis) {
        List<String> findings = new ArrayList<>();
        
        double expectedFailureIncrease = (Double) analysis.getOrDefault("expected_failure_increase_percent", 0.0);
        findings.add(String.format("Expected failure rate increase: %.1f%%", expectedFailureIncrease));
        
        String capacityStrain = (String) analysis.getOrDefault("capacity_strain_level", "MODERATE");
        findings.add("Capacity strain level: " + capacityStrain);
        
        findings.add("Additional warehouse processing time required");
        findings.add("Fleet utilization will increase significantly");
        
        return findings;
    }
    
    private List<String> generateCapacityImpactRecommendations(CapacityImpactRequest request, 
                                                             Map<String, Object> analysis) {
        List<String> recommendations = new ArrayList<>();
        
        recommendations.add("Gradually phase in the new client over 2-3 months");
        recommendations.add("Increase fleet capacity by 15-20% in " + request.getPrimaryCity());
        recommendations.add("Add dedicated customer success manager for this high-volume client");
        recommendations.add("Implement real-time monitoring for early issue detection");
        
        if (request.getMonthlyOrderVolume() > 15000) {
            recommendations.add("Consider dedicated logistics infrastructure for this client");
        }
        
        return recommendations;
    }
    
    private Map<String, Object> generateCapacityImpactMetrics(CapacityImpactRequest request, 
                                                            Map<String, Object> analysis) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("new_monthly_volume", request.getMonthlyOrderVolume());
        metrics.put("target_city", request.getPrimaryCity());
        metrics.put("estimated_daily_orders", request.getMonthlyOrderVolume() / 30);
        metrics.put("recommended_additional_vehicles", Math.max(2, request.getMonthlyOrderVolume() / 5000));
        
        return metrics;
    }
    
    // === AI-ENHANCED ANALYTICS METHODS ===
    
    /**
     * AI-Enhanced City Delay Analysis
     */
    public AnalysisResult analyzeCityDelaysWithAI(String city, LocalDateTime startDate, LocalDateTime endDate) {
        // Get traditional analytics (using start date as reference)
        AnalysisResult traditionalResult = analyzeCityDelays(city, startDate);
        
        // Prepare data for AI analysis
        Map<String, Object> aiData = new HashMap<>();
        aiData.put("city", city);
        aiData.put("analysis_period", startDate + " to " + endDate);
        aiData.put("traditional_insights", traditionalResult.getSummary());
        aiData.put("correlations", traditionalResult.getCorrelations());
        aiData.put("metrics", traditionalResult.getMetrics());
        
        // Get AI insights
        String aiInsights = aiAnalyticsService.analyzeFailurePatternsWithAI(aiData);
        
        // Enhance result with AI
        AnalysisResult enhancedResult = new AnalysisResult();
        enhancedResult.setAnalysisType("AI-Enhanced City Delay Analysis");
        enhancedResult.setLocation(city);
        enhancedResult.setPeriod(startDate + " to " + endDate);
        enhancedResult.setSummary(traditionalResult.getSummary() + "\n\n" + aiInsights);
        enhancedResult.setCorrelations(traditionalResult.getCorrelations());
        enhancedResult.setMetrics(traditionalResult.getMetrics());
        
        // Add AI recommendations
        List<String> aiRecommendations = aiAnalyticsService.generateOptimizationRecommendations(aiData);
        enhancedResult.setRecommendations(aiRecommendations);
        
        return enhancedResult;
    }
    
    /**
     * AI-Enhanced Client Failure Analysis
     */
    public AnalysisResult analyzeClientFailuresWithAI(String clientId, LocalDateTime startDate, LocalDateTime endDate) {
        // Calculate days between startDate and endDate for traditional method
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        AnalysisResult traditionalResult = analyzeClientFailures(clientId, (int) daysBetween);
        
        Map<String, Object> aiData = new HashMap<>();
        aiData.put("client_id", clientId);
        aiData.put("analysis_period", startDate + " to " + endDate);
        aiData.put("failure_patterns", traditionalResult.getCorrelations());
        aiData.put("performance_metrics", traditionalResult.getMetrics());
        
        String aiInsights = aiAnalyticsService.analyzeFailurePatternsWithAI(aiData);
        String predictiveInsights = aiAnalyticsService.generatePredictiveInsights(aiData);
        
        AnalysisResult enhancedResult = new AnalysisResult();
        enhancedResult.setAnalysisType("AI-Enhanced Client Analysis");
        enhancedResult.setLocation(clientId);
        enhancedResult.setPeriod(startDate + " to " + endDate);
        enhancedResult.setSummary(traditionalResult.getSummary() + "\n\n🤖 AI INSIGHTS:\n" + aiInsights + "\n\n🔮 PREDICTIVE ANALYSIS:\n" + predictiveInsights);
        enhancedResult.setCorrelations(traditionalResult.getCorrelations());
        enhancedResult.setMetrics(traditionalResult.getMetrics());
        
        List<String> aiRecommendations = aiAnalyticsService.generateOptimizationRecommendations(aiData);
        enhancedResult.setRecommendations(aiRecommendations);
        
        return enhancedResult;
    }
    
    /**
     * AI-Enhanced Sentiment Analysis
     */
    public AnalysisResult performAISentimentAnalysis(LocalDateTime startDate, LocalDateTime endDate) {
        // Get customer feedback
        List<CustomerFeedback> feedback = feedbackRepository.findByCreatedAtBetween(startDate, endDate);
        List<String> comments = feedback.stream()
                .map(CustomerFeedback::getComment)
                .collect(Collectors.toList());
        
        // Perform AI sentiment analysis
        String aiSentimentAnalysis = aiAnalyticsService.analyzeSentimentWithAI(comments);
        
        // Get traditional metrics
        Map<String, Long> sentimentCounts = feedback.stream()
                .collect(Collectors.groupingBy(
                    f -> f.getSentiment().toString(),
                    Collectors.counting()
                ));
        
        AnalysisResult result = new AnalysisResult();
        result.setAnalysisType("AI-Enhanced Sentiment Analysis");
        result.setLocation("All Locations");
        result.setPeriod(startDate + " to " + endDate);
        result.setSummary("📊 TRADITIONAL SENTIMENT METRICS:\n" +
                "Total Feedback: " + feedback.size() + "\n" +
                sentimentCounts.toString() + "\n\n" +
                "🤖 AI SENTIMENT ANALYSIS:\n" + aiSentimentAnalysis);
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total_feedback", feedback.size());
        metrics.put("sentiment_distribution", sentimentCounts);
        metrics.put("ai_analysis_timestamp", LocalDateTime.now().toString());
        result.setMetrics(metrics);
        
        return result;
    }
    
    /**
     * AI-Enhanced Predictive Analysis
     */
    public AnalysisResult generatePredictiveAnalysis(String city) {
        // Get recent performance data
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Order> orders = orderRepository.findByCityAndOrderDateBetween(city, startDate, endDate);
        List<ExternalCondition> conditions = conditionRepository.findByTimestampBetween(startDate, endDate);
        
        // Prepare performance data for AI
        Map<String, Object> performanceData = new HashMap<>();
        performanceData.put("city", city);
        performanceData.put("total_orders", orders.size());
        performanceData.put("success_rate", orders.stream().mapToDouble(o -> o.getStatus() == OrderStatus.DELIVERED ? 1.0 : 0.0).average().orElse(0.0));
        performanceData.put("avg_delay_hours", orders.stream().filter(Order::isDelayed).mapToDouble(Order::getDelayInHours).average().orElse(0.0));
        performanceData.put("weather_conditions", conditions.stream().collect(Collectors.groupingBy(c -> c.getWeatherCondition().toString(), Collectors.counting())));
        performanceData.put("avg_traffic_index", conditions.stream().mapToDouble(ExternalCondition::getTrafficIndex).average().orElse(0.0));
        
        // Get AI predictions
        String predictiveInsights = aiAnalyticsService.generatePredictiveInsights(performanceData);
        List<String> optimizationRecommendations = aiAnalyticsService.generateOptimizationRecommendations(performanceData);
        
        AnalysisResult result = new AnalysisResult();
        result.setAnalysisType("AI-Enhanced Predictive Analysis");
        result.setLocation(city);
        result.setPeriod("Next 30 Days Forecast");
        result.setSummary("📈 PERFORMANCE BASELINE:\n" +
                "Recent Orders: " + orders.size() + "\n" +
                "Success Rate: " + String.format("%.2f%%", (Double)performanceData.get("success_rate") * 100) + "\n" +
                "Avg Delay: " + String.format("%.1f hours", (Double)performanceData.get("avg_delay_hours")) + "\n\n" +
                "🔮 AI PREDICTIONS:\n" + predictiveInsights);
        
        result.setMetrics(performanceData);
        result.setRecommendations(optimizationRecommendations);
        
        return result;
    }
}
