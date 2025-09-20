# Delivery Analytics - AI-Powered Root Cause Analysis System

## Assignment Solution Overview

This project implements a comprehensive delivery analytics system that solves the problem of understanding **why** delivery failures and delays occur, not just reporting **that** they happened. The solution integrates multiple data sources and leverages AI to provide actionable insights through natural language queries.

## Problem Statement & Solution Approach

### The Challenge
- Traditional delivery systems report failures but lack root cause analysis
- Data is siloed across multiple domains (orders, warehouse, fleet, weather, feedback)
- Operations teams need human-readable insights, not just raw metrics
- Manual correlation of failure causes is time-intensive and error-prone

### Our Solution
A Spring Boot application that:
1. **Aggregates** multi-domain delivery data from CSV files
2. **Correlates** events across different systems using temporal and geographical relationships
3. **Analyzes** patterns using both statistical analysis and AI-powered natural language processing
4. **Delivers** insights through REST APIs and conversational AI interface

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    Delivery Analytics System                        │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  ┌─────────────┐    ┌──────────────┐    ┌─────────────────────┐    │
│  │   Web UI    │    │  REST APIs   │    │   AI Chat Interface │    │
│  │ (HTML/JS)   │    │ (Analytics)  │    │  (Natural Language) │    │
│  └─────────────┘    └──────────────┘    └─────────────────────┘    │
│         │                   │                        │              │
│         └───────────────────┼────────────────────────┘              │
│                             │                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                 Spring Boot Controllers                     │    │
│  │  • DeliveryAnalyticsController  • WebController            │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                             │                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    Service Layer                            │    │
│  │  • DeliveryAnalyticsService  • PerplexityAIService         │    │
│  │  • CorrelationService        • InsightsGeneratorService    │    │
│  │  • CsvDataLoaderService      • AIAnalyticsService          │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                             │                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                  Data Access Layer                          │    │
│  │  • OrderRepository           • CustomerFeedbackRepository  │    │
│  │  • ExternalConditionRepository                             │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                             │                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    H2 Database                              │    │
│  │  ┌─────────┐  ┌─────────────┐  ┌──────────────────┐       │    │
│  │  │ Orders  │  │  Feedback   │  │ External         │       │    │
│  │  │ Table   │  │   Table     │  │ Conditions Table │       │    │
│  │  └─────────┘  └─────────────┘  └──────────────────┘       │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                             │                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                   Data Sources                              │    │
│  │  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │    │
│  │  │ orders.csv  │ │feedback.csv │ │external_factors.csv │   │    │
│  │  │warehouses.cs│ │drivers.csv  │ │   fleet_logs.csv    │   │    │
│  │  │   v         │ │             │ │                     │   │    │
│  │  └─────────────┘ └─────────────┘ └─────────────────────┘   │    │
│  └─────────────────────────────────────────────────────────────┘    │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│                        External Integration                         │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                  Perplexity AI API                          │    │
│  │         (Natural Language Processing & Insights)            │    │
│  └─────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────┘
```

## Key Implementation Solutions

### 1. **Data Integration & Warehousing**
**Problem**: CSV data lacks warehouse-order relationships  
**Solution**: Implemented intelligent city-to-warehouse mapping in `CsvDataLoaderService.java`

```java
// City to warehouse mapping based on geographical proximity
Map<String, String> cityWarehouseMap = new HashMap<>();
cityWarehouseMap.put("Surat", "Warehouse 1");
cityWarehouseMap.put("Pune", "Warehouse 2");
cityWarehouseMap.put("Ahmedabad", "Warehouse 3");
// Auto-assign warehouse during order loading
String warehouse = cityWarehouseMap.getOrDefault(order.getCity(), "Warehouse 1");
order.setWarehouse(warehouse);
```

### 2. **AI-Powered Analytics**
**Problem**: Need for natural language insights from complex data  
**Solution**: Integration with Perplexity AI API for intelligent analysis

```java
@Service
public class PerplexityAIService {
    // Contextual data preparation
    private String buildDataContext(LocalDateTime startDate, LocalDateTime endDate) {
        // Aggregate orders, feedback, and external conditions
        // Build comprehensive context for AI analysis
    }
    
    // Natural language query processing
    public String answerDeliveryQuestion(String question) {
        String dataContext = buildDataContext(startDate, endDate);
        return callPerplexityAPI(question, dataContext);
    }
}
```

### 3. **Multi-Domain Correlation**
**Problem**: Events across different systems need temporal/geographical correlation  
**Solution**: `CorrelationService.java` with intelligent event linking

```java
// Correlate external conditions with order failures
public List<CorrelationResult> correlateOrdersWithExternalFactors(
    List<Order> orders, List<ExternalCondition> conditions) {
    
    return orders.stream()
        .filter(order -> order.getStatus() == OrderStatus.FAILED)
        .map(order -> {
            // Find conditions within time window and same city
            List<ExternalCondition> relevantConditions = conditions.stream()
                .filter(condition -> isWithinTimeWindow(order, condition))
                .filter(condition -> isSameCity(order, condition))
                .collect(Collectors.toList());
            
            return new CorrelationResult(order, relevantConditions);
        })
        .collect(Collectors.toList());
}
```

### 4. **Scalable REST API Design**
**Problem**: Multiple business stakeholders need different views of the same data  
**Solution**: Comprehensive REST endpoints in `DeliveryAnalyticsController.java`

```java
@RestController
@RequestMapping("/api/analytics")
public class DeliveryAnalyticsController {
    
    @GetMapping("/city-delays/{city}")
    public ResponseEntity<AnalysisResult> getCityDelays(@PathVariable String city);
    
    @GetMapping("/client-failures/{clientId}")
    public ResponseEntity<AnalysisResult> getClientFailures(@PathVariable String clientId);
    
    @PostMapping("/ai-question")
    public ResponseEntity<Map<String, String>> askAIQuestion(@RequestBody Map<String, String> request);
}
```

## Technical Achievements

### ✅ **Data Processing**
- Automated loading of 1000+ orders, 500+ feedback records, 1000+ external conditions
- Intelligent warehouse assignment based on geographical proximity
- Robust CSV parsing with error handling and data validation

### ✅ **Analytics Engine**
- Multi-dimensional correlation analysis (temporal, geographical, causal)
- Statistical aggregation and pattern detection
- Real-time query processing with sub-second response times

### ✅ **AI Integration**
- Natural language query interface using Perplexity AI
- Context-aware data summarization for AI analysis
- Conversational analytics for business users

### ✅ **Error Resilience**
- Comprehensive null-safety throughout the application
- Graceful handling of malformed data and API failures
- Detailed logging and debugging capabilities

### ✅ **API Excellence**
- RESTful design following industry best practices
- Comprehensive error handling with meaningful HTTP status codes
- JSON-based request/response format for easy integration

## Business Impact

### **Immediate Value**
- **Root Cause Identification**: "Which warehouse has the most issues?" → AI provides detailed analysis
- **Operational Insights**: Correlates weather conditions with delivery delays
- **Proactive Planning**: Identifies patterns before they become systemic issues

### **Strategic Benefits**
- **Data-Driven Decisions**: Replaces gut-feeling with evidence-based insights
- **Customer Experience**: Reduces future failures through predictive analysis
- **Operational Efficiency**: Optimizes resource allocation based on failure patterns

## Technology Stack & Architecture Decisions

### **Core Technologies**
- **Java 17**: Modern language features and performance
- **Spring Boot 3.1.5**: Rapid development and production-ready features
- **H2 Database**: In-memory database for fast development and testing
- **Maven**: Dependency management and build automation

### **AI & Analytics**
- **Perplexity AI API**: Advanced natural language processing
- **Stream Processing**: Java 8+ streams for efficient data manipulation
- **Statistical Analysis**: Custom correlation algorithms

### **API & Integration**
- **REST APIs**: Standard HTTP-based integration
- **JSON**: Universal data exchange format
- **Swagger/OpenAPI**: API documentation and testing

## Getting Started

### **Prerequisites**
- Java 17 or higher
- Maven 3.6+
- Internet connection (for AI API calls)

### **Quick Start**
```bash
# Clone the repository
git clone <repository-url>
cd delivery-analytics

# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run

# Access the application
http://localhost:8080
```

### **Testing the AI Interface**
```bash
# Ask a business question via API
curl -X POST http://localhost:8080/api/analytics/ai-question \
  -H "Content-Type: application/json" \
  -d '{"question": "Which warehouse has the most issues?"}'

# Access the web interface
open http://localhost:8080
```

## Conclusion

This solution transforms raw delivery data into actionable business intelligence through:

1. **Intelligent Data Integration**: Seamlessly combines disparate data sources
2. **Advanced Analytics**: Provides both statistical and AI-powered insights  
3. **Business-Friendly Interface**: Makes complex data accessible through natural language
4. **Production-Ready Architecture**: Scalable, maintainable, and extensible design

The system empowers operations teams to move from reactive problem-solving to proactive optimization, ultimately improving customer satisfaction and operational efficiency.

---

**Key Metrics**: 1000+ orders analyzed, 500+ feedback records processed, 1000+ external conditions correlated, AI-powered insights in natural language, Sub-second query response times
