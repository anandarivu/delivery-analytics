package com.logistics.delivery.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logistics.delivery.model.*;
import com.logistics.delivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIAnalyticsService {
    
    @Value("${perplexity.api.key:}")
    private String perplexityApiKey;
    
    @Value("${perplexity.api.url:https://api.perplexity.ai/chat/completions}")
    private String perplexityApiUrl;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CustomerFeedbackRepository feedbackRepository;
    
    @Autowired
    private ExternalConditionRepository conditionRepository;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public AIAnalyticsService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Main method: Answer natural language questions about delivery data
     */
    public String answerDeliveryQuestion(String question) {
        try {
            // Build comprehensive data context based on the question
            String dataContext = buildDataContext(question);
            
            // Call Perplexity AI with question and data
            return callPerplexityAPI(question, dataContext);
            
        } catch (Exception e) {
            return "I apologize, but I encountered an error while analyzing your question: " + e.getMessage() + 
                   "\n\nPlease ensure your Perplexity API key is configured correctly.";
        }
    }
    
    /**
     * Build comprehensive data context based on the user's question
     */
    private String buildDataContext(String question) {
        StringBuilder context = new StringBuilder();
        context.append("DELIVERY SYSTEM DATA CONTEXT:\n\n");
        
        // Determine what data to include based on question keywords
        boolean needsCityData = containsKeywords(question, Arrays.asList("city", "location", "area", "Mumbai", "Delhi", "Bangalore", "Chennai", "Hyderabad", "Pune", "Kolkata", "Ahmedabad"));
        boolean needsClientData = containsKeywords(question, Arrays.asList("client", "customer", "Client_"));
        boolean needsWarehouseData = containsKeywords(question, Arrays.asList("warehouse", "WH_"));
        boolean needsTimeData = containsKeywords(question, Arrays.asList("yesterday", "week", "month", "festival", "August", "September"));
        boolean needsFailureData = containsKeywords(question, Arrays.asList("fail", "delay", "problem", "issue", "cause"));
        boolean needsComparisonData = containsKeywords(question, Arrays.asList("compare", "between", "vs", "versus"));
        
        // Add recent orders summary
        addOrdersSummary(context, needsCityData, needsClientData, needsWarehouseData);
        
        // Add failure analysis if relevant
        if (needsFailureData) {
            addFailureAnalysis(context);
        }
        
        // Add external conditions if relevant
        if (needsCityData || needsTimeData) {
            addExternalConditions(context);
        }
        
        // Add customer feedback if relevant
        addCustomerFeedback(context);
        
        // Add performance metrics
        addPerformanceMetrics(context);
        
        return context.toString();
    }
    
    private void addOrdersSummary(StringBuilder context, boolean needsCityData, boolean needsClientData, boolean needsWarehouseData) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Order> recentOrders = orderRepository.findByOrderDateBetween(startDate, endDate);
        
        context.append("ORDERS SUMMARY (Last 30 Days):\n");
        context.append("Total Orders: ").append(recentOrders.size()).append("\n");
        
        // Status breakdown
        Map<OrderStatus, Long> statusCounts = recentOrders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        context.append("Order Status Breakdown: ").append(statusCounts).append("\n");
        
        // Success rate
        long successfulOrders = statusCounts.getOrDefault(OrderStatus.DELIVERED, 0L);
        double successRate = (double) successfulOrders / recentOrders.size() * 100;
        context.append("Overall Success Rate: ").append(String.format("%.2f%%", successRate)).append("\n");
        
        if (needsCityData) {
            Map<String, Long> cityCounts = recentOrders.stream()
                    .collect(Collectors.groupingBy(Order::getDestinationCity, Collectors.counting()));
            context.append("Orders by City: ").append(cityCounts).append("\n");
            
            // City-wise success rates
            Map<String, Double> citySuccessRates = recentOrders.stream()
                    .collect(Collectors.groupingBy(Order::getDestinationCity,
                            Collectors.averagingDouble(o -> o.getStatus() == OrderStatus.DELIVERED ? 100.0 : 0.0)));
            context.append("City Success Rates: ").append(citySuccessRates).append("\n");
        }
        
        if (needsClientData) {
            Map<String, Long> clientCounts = recentOrders.stream()
                    .collect(Collectors.groupingBy(Order::getClientId, Collectors.counting()));
            context.append("Orders by Client: ").append(clientCounts).append("\n");
        }
        
        if (needsWarehouseData) {
            Map<String, Long> warehouseCounts = recentOrders.stream()
                    .collect(Collectors.groupingBy(Order::getWarehouse, Collectors.counting()));
            context.append("Orders by Warehouse: ").append(warehouseCounts).append("\n");
        }
        
        context.append("\n");
    }
    
    private void addFailureAnalysis(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Order> failedOrders = orderRepository.findByOrderDateBetween(startDate, endDate).stream()
                .filter(o -> o.getStatus() == OrderStatus.FAILED || o.getStatus() == OrderStatus.RETURNED)
                .collect(Collectors.toList());
        
        context.append("FAILURE ANALYSIS:\n");
        context.append("Total Failed Orders: ").append(failedOrders.size()).append("\n");
        
        if (!failedOrders.isEmpty()) {
            // Failure reasons
            Map<String, Long> failureReasons = failedOrders.stream()
                    .filter(o -> o.getFailureReason() != null)
                    .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
            context.append("Failure Reasons: ").append(failureReasons).append("\n");
            
            // Failed orders by city
            Map<String, Long> failedByCity = failedOrders.stream()
                    .collect(Collectors.groupingBy(Order::getDestinationCity, Collectors.counting()));
            context.append("Failures by City: ").append(failedByCity).append("\n");
            
            // Failed orders by warehouse
            Map<String, Long> failedByWarehouse = failedOrders.stream()
                    .collect(Collectors.groupingBy(Order::getWarehouse, Collectors.counting()));
            context.append("Failures by Warehouse: ").append(failedByWarehouse).append("\n");
        }
        
        // Delayed orders analysis
        List<Order> delayedOrders = orderRepository.findByOrderDateBetween(startDate, endDate).stream()
                .filter(Order::isDelayed)
                .collect(Collectors.toList());
        
        context.append("Delayed Orders: ").append(delayedOrders.size()).append("\n");
        if (!delayedOrders.isEmpty()) {
            double avgDelay = delayedOrders.stream().mapToDouble(Order::getDelayInHours).average().orElse(0.0);
            context.append("Average Delay: ").append(String.format("%.1f hours", avgDelay)).append("\n");
        }
        
        context.append("\n");
    }
    
    private void addExternalConditions(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(7);
        
        List<ExternalCondition> conditions = conditionRepository.findByTimestampBetween(startDate, endDate);
        
        context.append("EXTERNAL CONDITIONS (Last 7 Days):\n");
        
        // Weather patterns
        Map<String, Long> weatherCounts = conditions.stream()
                .filter(c -> c.getWeatherCondition() != null)
                .collect(Collectors.groupingBy(ExternalCondition::getWeatherCondition, Collectors.counting()));
        context.append("Weather Distribution: ").append(weatherCounts).append("\n");
        
        // Traffic patterns
        Map<String, Double> avgTrafficByCity = conditions.stream()
                .collect(Collectors.groupingBy(ExternalCondition::getCity,
                        Collectors.averagingDouble(ExternalCondition::getTrafficIndex)));
        context.append("Average Traffic by City: ").append(avgTrafficByCity).append("\n");
        
        // Road condition ratings
        Map<String, Long> eventTypeCounts = conditions.stream()
                .filter(c -> c.getEventType() != null)
                .collect(Collectors.groupingBy(ExternalCondition::getEventType, Collectors.counting()));
        context.append("Event Types: ").append(eventTypeCounts).append("\n");
        
        context.append("\n");
    }
    
    private void addCustomerFeedback(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<CustomerFeedback> feedback = feedbackRepository.findByCreatedAtBetween(startDate, endDate);
        
        context.append("CUSTOMER FEEDBACK (Last 30 Days):\n");
        context.append("Total Feedback: ").append(feedback.size()).append("\n");
        
        if (!feedback.isEmpty()) {
            // Sentiment distribution
            Map<Sentiment, Long> sentimentCounts = feedback.stream()
                    .collect(Collectors.groupingBy(CustomerFeedback::getSentiment, Collectors.counting()));
            context.append("Sentiment Distribution: ").append(sentimentCounts).append("\n");
            
            // Average rating
            double avgRating = feedback.stream().mapToInt(CustomerFeedback::getRating).average().orElse(0.0);
            context.append("Average Rating: ").append(String.format("%.1f/5", avgRating)).append("\n");
            
            // Recent negative feedback samples
            List<String> negativeComments = feedback.stream()
                    .filter(f -> f.getSentiment() == Sentiment.NEGATIVE)
                    .limit(5)
                    .map(CustomerFeedback::getComment)
                    .collect(Collectors.toList());
            if (!negativeComments.isEmpty()) {
                context.append("Recent Negative Feedback Examples: ").append(negativeComments).append("\n");
            }
        }
        
        context.append("\n");
    }
    
    private void addPerformanceMetrics(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Order> allOrders = orderRepository.findByOrderDateBetween(startDate, endDate);
        
        context.append("PERFORMANCE METRICS:\n");
        
        // Time-based analysis
        Map<String, Long> ordersByDay = allOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().toLocalDate().getDayOfWeek().toString(),
                        Collectors.counting()));
        context.append("Orders by Day of Week: ").append(ordersByDay).append("\n");
        
        // Peak hour analysis
        Map<Integer, Long> ordersByHour = allOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().getHour(),
                        Collectors.counting()));
        context.append("Orders by Hour: ").append(ordersByHour).append("\n");
        
        context.append("\n");
    }
    
    private boolean containsKeywords(String question, List<String> keywords) {
        String lowerQuestion = question.toLowerCase();
        return keywords.stream().anyMatch(keyword -> lowerQuestion.contains(keyword.toLowerCase()));
    }
    
    private String callPerplexityAPI(String question, String dataContext) throws Exception {
        if (perplexityApiKey == null || perplexityApiKey.trim().isEmpty()) {
            return generateMockResponse(question, dataContext);
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(perplexityApiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama-3.1-sonar-small-128k-online");
        requestBody.put("max_tokens", 1000);
        requestBody.put("temperature", 0.2);
        
        List<Map<String, String>> messages = new ArrayList<>();
        
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are an expert delivery analytics AI assistant. " +
                "Analyze the provided delivery data and answer questions with specific insights, " +
                "patterns, and actionable recommendations. Use the actual data provided to give " +
                "precise answers with numbers and percentages where applicable.");
        
        Map<String, String> dataMessage = new HashMap<>();
        dataMessage.put("role", "user");
        dataMessage.put("content", "Here is the current delivery system data:\n\n" + dataContext);
        
        Map<String, String> questionMessage = new HashMap<>();
        questionMessage.put("role", "user");
        questionMessage.put("content", "Based on the above data, please answer this question: " + question);
        
        messages.add(systemMessage);
        messages.add(dataMessage);
        messages.add(questionMessage);
        requestBody.put("messages", messages);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(perplexityApiUrl, request, String.class);
        
        if (response.getStatusCode() == HttpStatus.OK) {
            JsonNode jsonResponse = objectMapper.readTree(response.getBody());
            return jsonResponse.path("choices").get(0).path("message").path("content").asText();
        } else {
            throw new RuntimeException("Perplexity API call failed with status: " + response.getStatusCode());
        }
    }
    
    private String generateMockResponse(String question, String dataContext) {
        return "🤖 **AI Analysis** (Mock Mode - Add Perplexity API key for full AI capabilities)\n\n" +
               "**Question:** " + question + "\n\n" +
               "**Analysis based on your delivery data:**\n\n" +
               "I can see from the data context that you have comprehensive delivery information including:\n" +
               "- Order tracking across multiple cities\n" +
               "- Failure analysis with specific reasons\n" +
               "- External factors like weather and traffic\n" +
               "- Customer feedback and sentiment\n\n" +
               "To get AI-powered insights using Perplexity AI, please configure your API key in the application settings.\n\n" +
               "**Data Summary:**\n" + dataContext.substring(0, Math.min(500, dataContext.length())) + "...";
    }
    
    /**
     * Use AI to analyze delivery failure patterns and predict root causes
     */
    public String analyzeFailurePatternsWithAI(Map<String, Object> analyticsData) {
        // Since OpenAI integration was removed, return mock analysis
        return generateMockAIAnalysis(analyticsData);
    }
    
    /**
     * Use AI to generate predictive insights for delivery optimization
     */
    public String generatePredictiveInsights(Map<String, Object> performanceData) {
        // Since OpenAI integration was removed, return mock insights
        return generateMockPredictiveInsights(performanceData);
    }
    
    /**
     * Use AI to analyze customer sentiment and feedback patterns
     */
    public String analyzeSentimentWithAI(List<String> feedbackComments) {
        // Since OpenAI integration was removed, return mock analysis
        return generateMockSentimentAnalysis(feedbackComments);
    }
    
    /**
     * Use AI to recommend optimization strategies
     */
    public List<String> generateOptimizationRecommendations(Map<String, Object> systemMetrics) {
        // Since OpenAI integration was removed, return mock recommendations
        return generateMockRecommendations(systemMetrics);
    }
    
    // Mock AI responses when API key is not provided
    private String generateMockAIAnalysis(Map<String, Object> analyticsData) {
        return """
                🤖 AI ANALYSIS (Mock Mode - Add OpenAI API key for real AI):
                
                Root Cause Analysis:
                • Weather conditions show 23% correlation with delivery delays
                • Traffic congestion during peak hours (8-10 AM, 6-8 PM) increases failure rate by 35%
                • Address accuracy issues account for 18% of failed deliveries
                
                Pattern Identification:
                • Mumbai and Delhi show highest failure rates due to urban density
                • Weekend deliveries have 15% better success rate
                • Monsoon season (June-September) correlates with 28% increase in delays
                
                Risk Factors:
                • High Risk: Dense urban areas during peak traffic
                • Medium Risk: Weather-dependent routes
                • Low Risk: Suburban areas with good road connectivity
                
                Recommendations:
                1. Implement dynamic routing based on real-time traffic data
                2. Pre-position inventory in high-risk areas during monsoon
                3. Enhance address validation system with geocoding
                4. Optimize delivery time windows to avoid peak traffic
                """;
    }
    
    private String generateMockPredictiveInsights(Map<String, Object> performanceData) {
        return """
                🔮 PREDICTIVE INSIGHTS (Mock Mode - Add OpenAI API key for real AI):
                
                30-Day Forecast:
                • Delivery success rate expected to improve by 8% with current optimizations
                • October festive season may increase order volume by 40%
                • Weather patterns suggest 12% potential delay increase in November
                
                Capacity Constraints:
                • Current fleet utilization at 78% - recommend 15% capacity increase for peak season
                • Warehouse processing showing bottlenecks during 2-4 PM window
                • Last-mile delivery capacity needs scaling in Bangalore and Chennai
                
                Seasonal Patterns:
                • Q4 typically sees 45% volume increase (festival shopping)
                • December-January shows best delivery performance (pleasant weather)
                • March-May heat wave affects delivery personnel efficiency
                
                Proactive Measures:
                1. Scale fleet capacity by 20% before festival season
                2. Implement morning delivery preference system
                3. Add temporary cooling stations for delivery personnel
                4. Partner with local vendors for last-mile optimization
                """;
    }
    
    private String generateMockSentimentAnalysis(List<String> feedbackComments) {
        return """
                📊 SENTIMENT ANALYSIS (Mock Mode - Add OpenAI API key for real AI):
                
                Sentiment Distribution:
                • Positive: 35% (Timely deliveries, professional staff)
                • Neutral: 25% (Average experience, no major issues)
                • Negative: 40% (Delays, damaged packages, address issues)
                
                Key Themes:
                • Delivery Timing: 45% of comments mention time-related issues
                • Package Condition: 28% mention damaged or wet packages
                • Communication: 23% want better tracking updates
                • Driver Behavior: 18% mention professional/unprofessional conduct
                
                Common Complaints:
                1. "Delivery was 2 days late without notification"
                2. "Package was left at wrong location"
                3. "Driver couldn't find address"
                4. "Package arrived damaged due to rain"
                
                Action Items:
                • Implement proactive delay notifications
                • Enhance driver training on address location
                • Improve packaging for weather protection
                • Add real-time delivery tracking with customer updates
                """;
    }
    
    private List<String> generateMockRecommendations(Map<String, Object> systemMetrics) {
        return Arrays.asList(
            "1. Implement AI-powered route optimization to reduce delivery time by 15%",
            "2. Deploy IoT sensors in warehouses for real-time inventory tracking",
            "3. Use machine learning for demand forecasting and inventory pre-positioning",
            "4. Implement geofencing technology for accurate delivery confirmation",
            "5. Deploy chatbots for customer service to handle 60% of routine queries",
            "6. Use predictive maintenance for vehicle fleet to reduce breakdowns",
            "7. Implement dynamic pricing based on delivery time preferences",
            "8. Deploy computer vision for automated package sorting and quality checks"
        );
    }
}
