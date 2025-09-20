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
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PerplexityAIService {
    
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
    
    public PerplexityAIService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Main method: Answer natural language questions about delivery data
     */
    public String answerDeliveryQuestion(String question) {
        try {
            // Validate input
            if (question == null || question.trim().isEmpty()) {
                return "Please provide a valid question about the delivery system.";
            }
            
            // Build comprehensive data context based on the question
            String dataContext = buildDataContext(question);
            
            // Call Perplexity AI with question and data
            return callPerplexityAPI(question, dataContext);
            
        } catch (IllegalArgumentException e) {
            return "Invalid input: " + e.getMessage();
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
        context.append("Total Orders: ").append(recentOrders != null ? recentOrders.size() : 0).append("\n");
        
        if (recentOrders == null || recentOrders.isEmpty()) {
            context.append("No recent orders found.\n");
            return;
        }
        
        // Status breakdown with null safety
        Map<OrderStatus, Long> statusCounts = recentOrders.stream()
                .filter(order -> order != null && order.getStatus() != null)
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        context.append("Order Status Breakdown: ").append(statusCounts).append("\n");
        
        // Success rate
        long successfulOrders = statusCounts.getOrDefault(OrderStatus.DELIVERED, 0L);
        double successRate = recentOrders.size() > 0 ? (double) successfulOrders / recentOrders.size() * 100 : 0.0;
        context.append("Overall Success Rate: ").append(String.format("%.2f%%", successRate)).append("\n");
        
        if (needsCityData) {
            Map<String, Long> cityCounts = recentOrders.stream()
                    .filter(order -> order != null && order.getDestinationCity() != null && !order.getDestinationCity().trim().isEmpty())
                    .collect(Collectors.groupingBy(Order::getDestinationCity, Collectors.counting()));
            context.append("Orders by City: ").append(cityCounts).append("\n");
            
            Map<String, Double> citySuccessRates = recentOrders.stream()
                    .filter(order -> order != null && order.getDestinationCity() != null && !order.getDestinationCity().trim().isEmpty())
                    .collect(Collectors.groupingBy(Order::getDestinationCity,
                            Collectors.averagingDouble(order -> order.getStatus() == OrderStatus.DELIVERED ? 1.0 : 0.0)));
            context.append("Success Rate by City: ");
            citySuccessRates.forEach((city, rate) -> 
                context.append(city).append(": ").append(String.format("%.1f%%", rate * 100)).append(" "));
            context.append("\n");
        }
        
        if (needsClientData) {
            Map<String, Long> clientCounts = recentOrders.stream()
                    .filter(order -> order != null && order.getClientId() != null && !order.getClientId().trim().isEmpty())
                    .collect(Collectors.groupingBy(Order::getClientId, Collectors.counting()));
            context.append("Orders by Client: ").append(clientCounts).append("\n");
        }
        
        if (needsWarehouseData) {
            Map<String, Long> warehouseCounts = recentOrders.stream()
                    .filter(order -> order != null && order.getWarehouse() != null && !order.getWarehouse().trim().isEmpty())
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
            Map<String, Long> failureReasons = failedOrders.stream()
                    .filter(o -> o.getFailureReason() != null)
                    .collect(Collectors.groupingBy(Order::getFailureReason, Collectors.counting()));
            context.append("Failure Reasons: ").append(failureReasons).append("\n");
            
            Map<String, Long> failedByCity = failedOrders.stream()
                    .collect(Collectors.groupingBy(Order::getDestinationCity, Collectors.counting()));
            context.append("Failures by City: ").append(failedByCity).append("\n");
            
            // Add city-wise failure reason breakdown
            Map<String, Map<String, Long>> cityWiseFailureReasons = failedOrders.stream()
                    .filter(o -> o.getFailureReason() != null)
                    .collect(Collectors.groupingBy(Order::getDestinationCity,
                            Collectors.groupingBy(Order::getFailureReason, Collectors.counting())));
            context.append("City-wise Failure Reasons: ").append(cityWiseFailureReasons).append("\n");
        }
        
        context.append("\n");
    }
    
    private void addExternalConditions(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(7);
        
        List<ExternalCondition> conditions = conditionRepository.findByTimestampBetween(startDate, endDate);
        
        context.append("EXTERNAL CONDITIONS (Last 7 Days):\n");
        
        Map<String, Long> weatherCounts = conditions.stream()
                .filter(c -> c.getWeatherCondition() != null)
                .collect(Collectors.groupingBy(ExternalCondition::getWeatherCondition, Collectors.counting()));
        context.append("Weather Distribution: ").append(weatherCounts).append("\n");
        
        Map<String, Double> avgTrafficByCondition = conditions.stream()
                .filter(c -> c.getTrafficCondition() != null)
                .collect(Collectors.groupingBy(ExternalCondition::getTrafficCondition,
                        Collectors.averagingDouble(ExternalCondition::getTrafficIndex)));
        context.append("Average Traffic by Condition: ").append(avgTrafficByCondition).append("\n");
        
        context.append("\n");
    }
    
    private void addCustomerFeedback(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<CustomerFeedback> feedback = feedbackRepository.findByCreatedAtBetween(startDate, endDate);
        
        context.append("CUSTOMER FEEDBACK (Last 30 Days):\n");
        context.append("Total Feedback: ").append(feedback.size()).append("\n");
        
        if (!feedback.isEmpty()) {
            Map<Sentiment, Long> sentimentCounts = feedback.stream()
                    .collect(Collectors.groupingBy(CustomerFeedback::getSentiment, Collectors.counting()));
            context.append("Sentiment Distribution: ").append(sentimentCounts).append("\n");
            
            double avgRating = feedback.stream().mapToInt(CustomerFeedback::getRating).average().orElse(0.0);
            context.append("Average Rating: ").append(String.format("%.1f/5", avgRating)).append("\n");
        }
        
        context.append("\n");
    }
    
    private void addPerformanceMetrics(StringBuilder context) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        
        List<Order> allOrders = orderRepository.findByOrderDateBetween(startDate, endDate);
        
        context.append("PERFORMANCE METRICS:\n");
        
        Map<String, Long> ordersByDay = allOrders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().toLocalDate().getDayOfWeek().toString(),
                        Collectors.counting()));
        context.append("Orders by Day of Week: ").append(ordersByDay).append("\n");
        
        context.append("\n");
    }
    
    private boolean containsKeywords(String question, List<String> keywords) {
        String lowerQuestion = question.toLowerCase();
        return keywords.stream().anyMatch(keyword -> lowerQuestion.contains(keyword.toLowerCase()));
    }
    
    private String callPerplexityAPI(String question, String dataContext) throws Exception {
        // Validate inputs to prevent null key issues
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Question cannot be null or empty");
        }
        if (dataContext == null) {
            dataContext = "No data context available";
        }
        
        if (perplexityApiKey == null || perplexityApiKey.trim().isEmpty()) {
            return generateMockResponse(question, dataContext);
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(perplexityApiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "sonar");
        // requestBody.put("model", "llama-3.1-sonar-small-128k-online");
        requestBody.put("max_tokens", 1000);
        requestBody.put("temperature", 0.2);
        
        List<Map<String, String>> messages = new ArrayList<>();
        
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are an expert delivery analytics AI assistant. " +
                "Analyze the provided delivery data and answer questions with specific insights, " +
                "patterns, and actionable recommendations. Use the actual data provided to give " +
                "precise answers with numbers and percentages where applicable.");
        
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", "Here is the current delivery system data:\n\n" + dataContext + 
                "\n\nBased on the above data, please answer this question: " + question);
        
        messages.add(systemMessage);
        messages.add(userMessage);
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
}
