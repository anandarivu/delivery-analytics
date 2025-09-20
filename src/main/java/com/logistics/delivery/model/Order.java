package com.logistics.delivery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_id", unique = true, nullable = false)
    private String orderId;
    
    @Column(name = "client_id", nullable = false)
    private String clientId;
    
    @Column(name = "customer_name")
    private String customerName;
    
    @Column(name = "customer_phone")
    private String customerPhone;
    
    @Column(name = "delivery_address_line1")
    private String deliveryAddressLine1;
    
    @Column(name = "delivery_address_line2")
    private String deliveryAddressLine2;
    
    @Column(name = "city", nullable = false)
    private String city;
    
    @Column(name = "state")
    private String state;
    
    @Column(name = "pincode")
    private String pincode;
    
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    
    @Column(name = "promised_delivery_date")
    private LocalDateTime promisedDeliveryDate;
    
    @Column(name = "actual_delivery_date")
    private LocalDateTime actualDeliveryDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;
    
    @Column(name = "payment_mode")
    private String paymentMode;
    
    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "warehouse")
    private String warehouse;  // For backward compatibility
    
    @Column(name = "pickup_time")
    private LocalDateTime pickupTime;  // For backward compatibility
    
    // Constructors
    public Order() {}
    
    public Order(String orderId, String clientId, String customerName, String city, 
                 LocalDateTime orderDate, OrderStatus status, BigDecimal amount) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.customerName = customerName;
        this.city = city;
        this.orderDate = orderDate;
        this.status = status;
        this.amount = amount;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    
    public String getDeliveryAddressLine1() { return deliveryAddressLine1; }
    public void setDeliveryAddressLine1(String deliveryAddressLine1) { 
        this.deliveryAddressLine1 = deliveryAddressLine1; 
    }
    
    public String getDeliveryAddressLine2() { return deliveryAddressLine2; }
    public void setDeliveryAddressLine2(String deliveryAddressLine2) { 
        this.deliveryAddressLine2 = deliveryAddressLine2; 
    }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    
    public LocalDateTime getPromisedDeliveryDate() { return promisedDeliveryDate; }
    public void setPromisedDeliveryDate(LocalDateTime promisedDeliveryDate) { 
        this.promisedDeliveryDate = promisedDeliveryDate; 
    }
    
    public LocalDateTime getActualDeliveryDate() { return actualDeliveryDate; }
    public void setActualDeliveryDate(LocalDateTime actualDeliveryDate) { 
        this.actualDeliveryDate = actualDeliveryDate; 
    }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getWarehouse() { return warehouse; }
    public void setWarehouse(String warehouse) { this.warehouse = warehouse; }
    
    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }
    
    // Helper methods for backward compatibility
    public String getDestinationCity() { return city; }
    public void setDestinationCity(String city) { this.city = city; }
    
    public BigDecimal getOrderValue() { return amount; }
    public void setOrderValue(BigDecimal amount) { this.amount = amount; }
    
    public LocalDateTime getScheduledDelivery() { return promisedDeliveryDate; }
    public void setScheduledDelivery(LocalDateTime promisedDeliveryDate) { 
        this.promisedDeliveryDate = promisedDeliveryDate; 
    }
    
    public LocalDateTime getActualDelivery() { return actualDeliveryDate; }
    public void setActualDelivery(LocalDateTime actualDeliveryDate) { 
        this.actualDeliveryDate = actualDeliveryDate; 
    }
    
    // Helper methods
    public boolean isDelayed() {
        return actualDeliveryDate != null && promisedDeliveryDate != null && 
               actualDeliveryDate.isAfter(promisedDeliveryDate);
    }
    
    public boolean isFailed() {
        return status == OrderStatus.FAILED || status == OrderStatus.RETURNED || 
               status == OrderStatus.CANCELLED;
    }
    
    public long getDelayInHours() {
        if (actualDeliveryDate != null && promisedDeliveryDate != null && isDelayed()) {
            return java.time.Duration.between(promisedDeliveryDate, actualDeliveryDate).toHours();
        }
        return 0;
    }
}
