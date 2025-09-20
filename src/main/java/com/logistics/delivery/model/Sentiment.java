package com.logistics.delivery.model;

public enum Sentiment {
    POSITIVE("Positive"),
    NEUTRAL("Neutral"),
    NEGATIVE("Negative");
    
    private final String displayName;
    
    Sentiment(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static Sentiment fromString(String sentiment) {
        if (sentiment == null) return null;
        
        for (Sentiment s : Sentiment.values()) {
            if (s.displayName.equalsIgnoreCase(sentiment) || 
                s.name().equalsIgnoreCase(sentiment)) {
                return s;
            }
        }
        return null;
    }
}
