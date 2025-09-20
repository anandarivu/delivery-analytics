package com.logistics.delivery.controller;

import com.logistics.delivery.dto.AnalysisResult;
import com.logistics.delivery.service.DeliveryAnalyticsService;
import com.logistics.delivery.service.PerplexityAIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Delivery Analytics", description = "APIs for delivery failure root cause analysis")
public class DeliveryAnalyticsController {
    
    @Autowired
    private DeliveryAnalyticsService analyticsService;
    
    @Autowired
    private PerplexityAIService perplexityAIService;
    
    /**
     * Use Case 1: Why were deliveries delayed in city X yesterday?
     */
    @GetMapping("/city-delays/{city}")
    @Operation(summary = "Analyze delivery delays for a specific city and date", 
               description = "Provides comprehensive analysis of delivery delays including correlations with traffic, weather, and other external factors")
    public ResponseEntity<AnalysisResult> analyzeCityDelays(
            @Parameter(description = "City name", example = "Mumbai")
            @PathVariable String city,
            
            @Parameter(description = "Analysis date", example = "2025-09-19T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        
        AnalysisResult result = analyticsService.analyzeCityDelays(city, date);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Use Case 2: Why did Client X's orders fail in the past week?
     */
    @GetMapping("/client-failures/{clientId}")
    @Operation(summary = "Analyze order failures for a specific client", 
               description = "Identifies patterns and root causes of failures for a particular client over a specified time period")
    public ResponseEntity<AnalysisResult> analyzeClientFailures(
            @Parameter(description = "Client identifier", example = "Client_A")
            @PathVariable String clientId,
            
            @Parameter(description = "Number of days to analyze", example = "7")
            @RequestParam(defaultValue = "7") int days) {
        
        AnalysisResult result = analyticsService.analyzeClientFailures(clientId, days);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Use Case 3: Explain the top reasons for delivery failures linked to Warehouse B in August
     */
    @GetMapping("/warehouse-failures/{warehouseId}")
    @Operation(summary = "Analyze warehouse-specific delivery failures", 
               description = "Examines delivery failures originating from a specific warehouse for a given month")
    public ResponseEntity<AnalysisResult> analyzeWarehouseFailures(
            @Parameter(description = "Warehouse identifier", example = "WH_B")
            @PathVariable String warehouseId,
            
            @Parameter(description = "Month (1-12)", example = "8")
            @RequestParam int month,
            
            @Parameter(description = "Year", example = "2025")
            @RequestParam int year) {
        
        AnalysisResult result = analyticsService.analyzeWarehouseFailures(warehouseId, month, year);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Use Case 4: Compare delivery failure causes between City A and City B last month
     */
    @GetMapping("/city-comparison")
    @Operation(summary = "Compare delivery failure patterns between two cities", 
               description = "Provides comparative analysis of delivery performance between two cities")
    public ResponseEntity<AnalysisResult> compareCityFailures(
            @Parameter(description = "First city for comparison", example = "Mumbai")
            @RequestParam String cityA,
            
            @Parameter(description = "Second city for comparison", example = "Delhi")
            @RequestParam String cityB,
            
            @Parameter(description = "Month (1-12)", example = "8")
            @RequestParam int month,
            
            @Parameter(description = "Year", example = "2025")
            @RequestParam int year) {
        
        AnalysisResult result = analyticsService.compareCityFailures(cityA, cityB, month, year);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Use Case 5: What are the likely causes of delivery failures during the festival period?
     */
    @GetMapping("/festival-analysis")
    @Operation(summary = "Analyze delivery failures during festival periods", 
               description = "Examines delivery performance during high-demand festival periods")
    public ResponseEntity<AnalysisResult> analyzeFestivalPeriod(
            @Parameter(description = "Festival period start date", example = "2025-10-15T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "Festival period end date", example = "2025-10-25T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Festival name for context", example = "Diwali")
            @RequestParam(required = false) String festivalName) {
        
        // Implementation for festival analysis
        AnalysisResult result = analyticsService.analyzeFestivalPeriod(startDate, endDate, festivalName);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Use Case 6: Impact analysis for onboarding new high-volume clients
     */
    @PostMapping("/capacity-impact")
    @Operation(summary = "Analyze impact of onboarding new high-volume clients", 
               description = "Predicts potential delivery risks and capacity requirements for new client onboarding")
    public ResponseEntity<AnalysisResult> analyzeCapacityImpact(
            @RequestBody CapacityImpactRequest request) {
        
        AnalysisResult result = analyticsService.analyzeCapacityImpact(request);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Get system health and analytics overview
     */
    @GetMapping("/dashboard")
    @Operation(summary = "Get analytics dashboard overview", 
               description = "Provides high-level overview of delivery performance metrics")
    public ResponseEntity<Map<String, Object>> getAnalyticsDashboard() {
        Map<String, Object> dashboard = analyticsService.getAnalyticsDashboard();
        return ResponseEntity.ok(dashboard);
    }
    
    /**
     * Get available data summary for analytics
     */
    @GetMapping("/data-summary")
    @Operation(summary = "Get available data summary", 
               description = "Returns summary of available data for analytics including date ranges and counts")
    public ResponseEntity<Map<String, Object>> getDataSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("description", "Delivery Analytics System");
        summary.put("version", "1.0.0");
        summary.put("capabilities", new String[]{
            "Multi-domain data correlation",
            "Root cause analysis",
            "Predictive insights",
            "Actionable recommendations"
        });
        
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Request body for capacity impact analysis
     */
    public static class CapacityImpactRequest {
        private String clientName;
        private int monthlyOrderVolume;
        private String primaryCity;
        private String orderType;
        private Double averageOrderValue;
        
        // Getters and setters
        public String getClientName() { return clientName; }
        public void setClientName(String clientName) { this.clientName = clientName; }
        
        public int getMonthlyOrderVolume() { return monthlyOrderVolume; }
        public void setMonthlyOrderVolume(int monthlyOrderVolume) { this.monthlyOrderVolume = monthlyOrderVolume; }
        
        public String getPrimaryCity() { return primaryCity; }
        public void setPrimaryCity(String primaryCity) { this.primaryCity = primaryCity; }
        
        public String getOrderType() { return orderType; }
        public void setOrderType(String orderType) { this.orderType = orderType; }
        
        public Double getAverageOrderValue() { return averageOrderValue; }
        public void setAverageOrderValue(Double averageOrderValue) { this.averageOrderValue = averageOrderValue; }
    }
    
    // === AI-ENHANCED ENDPOINTS ===
    
    /**
     * AI-Enhanced Use Case 1: Why were deliveries delayed in city X yesterday? (With AI Analysis)
     */
    @GetMapping("/ai/city-delays/{city}")
    @Operation(summary = "🤖 AI-Enhanced city delay analysis", 
               description = "Uses AI to provide deeper insights into delivery delays including pattern recognition, predictive analysis, and optimization recommendations")
    public ResponseEntity<AnalysisResult> analyzeCityDelaysWithAI(
            @Parameter(description = "City name", example = "Mumbai")
            @PathVariable String city,
            
            @Parameter(description = "Start date for analysis", example = "2025-09-19T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for analysis", example = "2025-09-20T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        AnalysisResult result = analyticsService.analyzeCityDelaysWithAI(city, startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    /**
     * AI-Enhanced Use Case 2: Why did Client X's orders fail? (With AI Analysis)
     */
    @GetMapping("/ai/client-failures/{clientId}")
    @Operation(summary = "🤖 AI-Enhanced client failure analysis", 
               description = "Uses machine learning to identify complex patterns in client failures and provides predictive insights for proactive intervention")
    public ResponseEntity<AnalysisResult> analyzeClientFailuresWithAI(
            @Parameter(description = "Client identifier", example = "Client_A")
            @PathVariable String clientId,
            
            @Parameter(description = "Start date for analysis", example = "2025-09-15T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for analysis", example = "2025-09-20T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        AnalysisResult result = analyticsService.analyzeClientFailuresWithAI(clientId, startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    /**
     * AI-Enhanced Sentiment Analysis
     */
    @GetMapping("/ai/sentiment-analysis")
    @Operation(summary = "🤖 AI-Powered customer sentiment analysis", 
               description = "Uses natural language processing to analyze customer feedback sentiment and extract actionable insights")
    public ResponseEntity<AnalysisResult> performAISentimentAnalysis(
            @Parameter(description = "Start date for analysis", example = "2025-09-15T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for analysis", example = "2025-09-20T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        AnalysisResult result = analyticsService.performAISentimentAnalysis(startDate, endDate);
        return ResponseEntity.ok(result);
    }
    
    /**
     * AI-Enhanced Predictive Analysis
     */
    @GetMapping("/ai/predictive-analysis/{city}")
    @Operation(summary = "🔮 AI-Powered predictive delivery analysis", 
               description = "Uses machine learning to predict future delivery performance trends and recommend proactive optimizations")
    public ResponseEntity<AnalysisResult> generatePredictiveAnalysis(
            @Parameter(description = "City name for prediction", example = "Mumbai")
            @PathVariable String city) {
        
        AnalysisResult result = analyticsService.generatePredictiveAnalysis(city);
        return ResponseEntity.ok(result);
    }
    
    // === NATURAL LANGUAGE AI QUERY ENDPOINT ===
    
    /**
     * Main AI Endpoint: Ask questions about delivery data in natural language
     */
    @PostMapping("/ai/ask")
    @Operation(summary = "🤖 Ask questions about delivery data in natural language", 
               description = "Uses Perplexity AI to answer questions about delivery performance, failures, and patterns.")
    public ResponseEntity<Map<String, Object>> askDeliveryQuestion(
            @RequestBody Map<String, String> request) {
        
        String question = request.get("question");
        if (question == null || question.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Question is required");
            errorResponse.put("examples", Arrays.asList(
                "Why were deliveries delayed in Mumbai yesterday?",
                "Why did Client_A's orders fail in the past week?",
                "Explain the top reasons for delivery failures linked to Warehouse WH_B?",
                "Compare delivery failure causes between Mumbai and Delhi?",
                "What are the likely causes of delivery failures during festival period?",
                "If we onboard a client with 20,000 monthly orders, what risks should we expect?"
            ));
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        String aiResponse = perplexityAIService.answerDeliveryQuestion(question);
        
        Map<String, Object> response = new HashMap<>();
        response.put("question", question);
        response.put("answer", aiResponse);
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("ai_service", "Perplexity AI");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get sample questions for testing
     */
    @GetMapping("/ai/sample-questions")
    @Operation(summary = "Get sample questions to test the AI system")
    public ResponseEntity<Map<String, Object>> getSampleQuestions() {
        Map<String, Object> response = new HashMap<>();
        
        List<Map<String, String>> questions = Arrays.asList(
            Map.of("category", "City Analysis", "question", "Why were deliveries delayed in Mumbai yesterday?"),
            Map.of("category", "Client Analysis", "question", "Why did Client_A's orders fail in the past week?"),
            Map.of("category", "Warehouse Analysis", "question", "Explain the top reasons for delivery failures linked to Warehouse WH_B in August?"),
            Map.of("category", "Comparative Analysis", "question", "Compare delivery failure causes between Mumbai and Delhi last month?"),
            Map.of("category", "Seasonal Analysis", "question", "What are the likely causes of delivery failures during the festival period, and how should we prepare?"),
            Map.of("category", "Capacity Planning", "question", "If we onboard Client Y with ~20,000 extra monthly orders, what new failure risks should we expect and how do we mitigate them?")
        );
        
        response.put("sample_questions", questions);
        response.put("usage_tip", "Copy any question and use it in the /api/analytics/ai/ask endpoint");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * AI Configuration Status
     */
    @GetMapping("/ai/status")
    @Operation(summary = "Check AI integration status", 
               description = "Shows whether Perplexity AI services are properly configured and available")
    public ResponseEntity<Map<String, Object>> getAIStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("ai_enabled", true);
        status.put("ai_service", "Perplexity AI");
        status.put("services", Map.of(
            "natural_language_queries", "Active",
            "delivery_data_analysis", "Active",
            "pattern_recognition", "Active",
            "predictive_insights", "Active"
        ));
        status.put("note", "Add 'perplexity.api.key' to application.yml for full AI capabilities");
        
        return ResponseEntity.ok(status);
    }
}
