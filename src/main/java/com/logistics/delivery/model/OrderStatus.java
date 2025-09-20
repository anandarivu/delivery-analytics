package com.logistics.delivery.model;

public enum OrderStatus {
    PENDING("Pending"),
    PICKED_UP("Picked-Up"),
    IN_TRANSIT("In-Transit"),
    DELIVERED("Delivered"),
    FAILED("Failed"),
    RETURNED("Returned"),
    CANCELLED("Cancelled");
    
    private final String displayName;
    
    OrderStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static OrderStatus fromString(String status) {
        if (status == null) return null;
        
        for (OrderStatus orderStatus : OrderStatus.values()) {
            if (orderStatus.displayName.equalsIgnoreCase(status) || 
                orderStatus.name().equalsIgnoreCase(status)) {
                return orderStatus;
            }
        }
        return null;
    }
}
