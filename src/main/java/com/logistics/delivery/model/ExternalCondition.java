package com.logistics.delivery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "external_conditions")
public class ExternalCondition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "factor_id", unique = true, nullable = false)
    private String factorId;
    
    @Column(name = "order_id", nullable = false)
    private String orderId;
    
    @Column(name = "traffic_condition")
    private String trafficCondition;
    
    @Column(name = "weather_condition")
    private String weatherCondition;
    
    @Column(name = "event_type")
    private String eventType;
    
    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
    
    // Constructors
    public ExternalCondition() {}
    
    public ExternalCondition(String factorId, String orderId, String trafficCondition, 
                           String weatherCondition, String eventType, LocalDateTime recordedAt) {
        this.factorId = factorId;
        this.orderId = orderId;
        this.trafficCondition = trafficCondition;
        this.weatherCondition = weatherCondition;
        this.eventType = eventType;
        this.recordedAt = recordedAt;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFactorId() { return factorId; }
    public void setFactorId(String factorId) { this.factorId = factorId; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getTrafficCondition() { return trafficCondition; }
    public void setTrafficCondition(String trafficCondition) { this.trafficCondition = trafficCondition; }
    
    public String getWeatherCondition() { return weatherCondition; }
    public void setWeatherCondition(String weatherCondition) { 
        this.weatherCondition = weatherCondition; 
    }
    
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
    
    // Helper methods for backward compatibility
    public String getConditionId() { return factorId; }
    public void setConditionId(String factorId) { this.factorId = factorId; }
    
    public LocalDateTime getTimestamp() { return recordedAt; }
    public void setTimestamp(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
    
    public String getSpecialEvents() { return eventType; }
    public void setSpecialEvents(String eventType) { this.eventType = eventType; }
    
    // Helper methods
    public boolean isBadWeather() {
        return weatherCondition != null && 
               (weatherCondition.equalsIgnoreCase("Rain") || 
                weatherCondition.equalsIgnoreCase("Storm") || 
                weatherCondition.equalsIgnoreCase("Fog"));
    }
    
    public boolean isHighTraffic() {
        return trafficCondition != null && trafficCondition.equalsIgnoreCase("Heavy");
    }
    
    public String getCity() {
        // This will need to be derived from order data
        return null;
    }
    
    public void setCity(String city) {
        // City info comes from order data
    }
    
    public Double getTrafficIndex() {
        // Convert string to numeric value
        if (trafficCondition == null) return null;
        switch (trafficCondition.toLowerCase()) {
            case "clear": return 0.2;
            case "moderate": return 0.5;
            case "heavy": return 0.9;
            default: return 0.5;
        }
    }
    
    public void setTrafficIndex(Double trafficIndex) {
        // Convert back to string for compatibility
        if (trafficIndex == null) {
            this.trafficCondition = null;
        } else if (trafficIndex < 0.3) {
            this.trafficCondition = "Clear";
        } else if (trafficIndex < 0.7) {
            this.trafficCondition = "Moderate";
        } else {
            this.trafficCondition = "Heavy";
        }
    }
}
