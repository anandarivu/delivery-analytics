package com.logistics.delivery.dto;

public class CapacityImpactRequest {
    private String clientName;
    private int monthlyOrderVolume;
    private String primaryCity;
    private String orderType;
    private Double averageOrderValue;
    
    // Constructors
    public CapacityImpactRequest() {}
    
    public CapacityImpactRequest(String clientName, int monthlyOrderVolume, String primaryCity, String orderType, Double averageOrderValue) {
        this.clientName = clientName;
        this.monthlyOrderVolume = monthlyOrderVolume;
        this.primaryCity = primaryCity;
        this.orderType = orderType;
        this.averageOrderValue = averageOrderValue;
    }
    
    // Getters and setters
    public String getClientName() { 
        return clientName; 
    }
    
    public void setClientName(String clientName) { 
        this.clientName = clientName; 
    }
    
    public int getMonthlyOrderVolume() { 
        return monthlyOrderVolume; 
    }
    
    public void setMonthlyOrderVolume(int monthlyOrderVolume) { 
        this.monthlyOrderVolume = monthlyOrderVolume; 
    }
    
    public String getPrimaryCity() { 
        return primaryCity; 
    }
    
    public void setPrimaryCity(String primaryCity) { 
        this.primaryCity = primaryCity; 
    }
    
    public String getOrderType() { 
        return orderType; 
    }
    
    public void setOrderType(String orderType) { 
        this.orderType = orderType; 
    }
    
    public Double getAverageOrderValue() { 
        return averageOrderValue; 
    }
    
    public void setAverageOrderValue(Double averageOrderValue) { 
        this.averageOrderValue = averageOrderValue; 
    }
}
