package com.logistics.delivery.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AnalysisResult {
    
    private String analysisType;
    private String title;
    private String summary;
    private List<String> keyFindings;
    private List<String> recommendations;
    private Map<String, Object> metrics;
    private LocalDateTime analysisTimestamp;
    private String methodology;
    private String location;
    private String period;
    private List<String> correlations;
    
    // Constructors
    public AnalysisResult() {
        this.analysisTimestamp = LocalDateTime.now();
    }
    
    public AnalysisResult(String analysisType, String title, String summary) {
        this();
        this.analysisType = analysisType;
        this.title = title;
        this.summary = summary;
    }
    
    // Getters and Setters
    public String getAnalysisType() { return analysisType; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    
    public List<String> getKeyFindings() { return keyFindings; }
    public void setKeyFindings(List<String> keyFindings) { this.keyFindings = keyFindings; }
    
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
    
    public Map<String, Object> getMetrics() { return metrics; }
    public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
    
    public LocalDateTime getAnalysisTimestamp() { return analysisTimestamp; }
    public void setAnalysisTimestamp(LocalDateTime analysisTimestamp) { this.analysisTimestamp = analysisTimestamp; }
    
    public String getMethodology() { return methodology; }
    public void setMethodology(String methodology) { this.methodology = methodology; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    
    public List<String> getCorrelations() { return correlations; }
    public void setCorrelations(List<String> correlations) { this.correlations = correlations; }
}
