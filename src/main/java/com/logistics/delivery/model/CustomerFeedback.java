package com.logistics.delivery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_feedback")
public class CustomerFeedback {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "feedback_id", unique = true, nullable = false)
    private String feedbackId;
    
    @Column(name = "order_id", nullable = false)
    private String orderId;
    
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    
    @Column(name = "feedback_text", length = 2000)
    private String feedbackText;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sentiment")
    private Sentiment sentiment;
    
    @Column(name = "rating")
    private Integer rating; // 1-5 scale
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    // Constructors
    public CustomerFeedback() {}
    
    public CustomerFeedback(String feedbackId, String orderId, String customerName, 
                           String feedbackText, Sentiment sentiment, Integer rating, 
                           LocalDateTime createdAt) {
        this.feedbackId = feedbackId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.feedbackText = feedbackText;
        this.sentiment = sentiment;
        this.rating = rating;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFeedbackId() { return feedbackId; }
    public void setFeedbackId(String feedbackId) { this.feedbackId = feedbackId; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getFeedbackText() { return feedbackText; }
    public void setFeedbackText(String feedbackText) { this.feedbackText = feedbackText; }
    
    public Sentiment getSentiment() { return sentiment; }
    public void setSentiment(Sentiment sentiment) { this.sentiment = sentiment; }
    
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // Helper methods for backward compatibility
    public String getCustomerId() { return customerName; }
    public void setCustomerId(String customerName) { this.customerName = customerName; }
    
    public LocalDateTime getFeedbackDate() { return createdAt; }
    public void setFeedbackDate(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getComment() { return feedbackText; }
    public void setComment(String feedbackText) { this.feedbackText = feedbackText; }
    
    // Helper methods
    public boolean isNegative() {
        return sentiment == Sentiment.NEGATIVE || (rating != null && rating <= 2);
    }
    
    public boolean isPositive() {
        return sentiment == Sentiment.POSITIVE || (rating != null && rating >= 4);
    }
}
