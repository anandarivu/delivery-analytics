package com.logistics.delivery.service;

import com.logistics.delivery.model.*;
import com.logistics.delivery.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CsvDataLoaderService {
    
    private static final Logger logger = LoggerFactory.getLogger(CsvDataLoaderService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CustomerFeedbackRepository feedbackRepository;
    
    @Autowired
    private ExternalConditionRepository conditionRepository;
    
    // City to warehouse mapping based on warehouse locations
    private Map<String, String> getCityWarehouseMapping() {
        Map<String, String> cityWarehouseMap = new HashMap<>();
        cityWarehouseMap.put("Surat", "Warehouse 1");
        cityWarehouseMap.put("Pune", "Warehouse 2");
        cityWarehouseMap.put("Ahmedabad", "Warehouse 3");
        cityWarehouseMap.put("Mysuru", "Warehouse 4");
        cityWarehouseMap.put("New Delhi", "Warehouse 5");
        cityWarehouseMap.put("Bengaluru", "Warehouse 6");
        cityWarehouseMap.put("Nagpur", "Warehouse 7");
        cityWarehouseMap.put("Chennai", "Warehouse 8");
        cityWarehouseMap.put("Coimbatore", "Warehouse 9");
        // Add default mapping for other cities
        cityWarehouseMap.put("Mumbai", "Warehouse 2"); // Map to nearby Pune warehouse
        return cityWarehouseMap;
    }
    
    @Transactional
    public void loadAllCsvData() {
        logger.info("Starting CSV data loading...");
        
        try {
            loadOrders();
            loadFeedback();
            loadExternalFactors();
            
            logger.info("CSV data loading completed successfully!");
        } catch (Exception e) {
            logger.error("Error loading CSV data: ", e);
            throw new RuntimeException("Failed to load CSV data", e);
        }
    }
    
    private void loadOrders() throws IOException {
        logger.info("Loading orders from CSV...");
        
        ClassPathResource resource = new ClassPathResource("static/data/csv/orders.csv");
        if (!resource.exists()) {
            resource = new ClassPathResource("data/csv/orders.csv");
        }
        
        List<Order> orders = new ArrayList<>();
        Map<String, String> cityWarehouseMap = getCityWarehouseMapping();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            
            while ((line = reader.readLine()) != null && count < 1000) { // Limit to 1000 for performance
                try {
                    String[] fields = parseCsvLine(line);
                    if (fields.length >= 17) {
                        Order order = new Order();
                        order.setOrderId(fields[0]);
                        order.setClientId(fields[1]);
                        order.setCustomerName(fields[2]);
                        order.setCustomerPhone(fields[3]);
                        order.setDeliveryAddressLine1(fields[4]);
                        order.setDeliveryAddressLine2(fields[5]);
                        order.setCity(fields[6]);
                        order.setState(fields[7]);
                        order.setPincode(fields[8]);
                        
                        // Map city to warehouse
                        String warehouse = cityWarehouseMap.getOrDefault(fields[6], "Warehouse 1"); // Default warehouse
                        order.setWarehouse(warehouse);
                        
                        if (!fields[9].isEmpty()) {
                            order.setOrderDate(LocalDateTime.parse(fields[9], DATE_FORMATTER));
                        }
                        if (!fields[10].isEmpty()) {
                            order.setPromisedDeliveryDate(LocalDateTime.parse(fields[10], DATE_FORMATTER));
                        }
                        if (!fields[11].isEmpty()) {
                            order.setActualDeliveryDate(LocalDateTime.parse(fields[11], DATE_FORMATTER));
                        }
                        
                        OrderStatus status = OrderStatus.fromString(fields[12]);
                        order.setStatus(status != null ? status : OrderStatus.PENDING);
                        
                        order.setPaymentMode(fields[13]);
                        
                        if (!fields[14].isEmpty()) {
                            order.setAmount(new BigDecimal(fields[14]));
                        }
                        
                        order.setFailureReason(fields[15].isEmpty() ? null : fields[15]);
                        
                        if (!fields[16].isEmpty()) {
                            order.setCreatedAt(LocalDateTime.parse(fields[16], DATE_FORMATTER));
                        }
                        
                        orders.add(order);
                        count++;
                    }
                } catch (Exception e) {
                    logger.warn("Error parsing order line: " + line, e);
                }
            }
        }
        
        orderRepository.saveAll(orders);
        logger.info("Loaded {} orders", orders.size());
    }
    
    private void loadFeedback() throws IOException {
        logger.info("Loading feedback from CSV...");
        
        ClassPathResource resource = new ClassPathResource("static/data/csv/feedback.csv");
        if (!resource.exists()) {
            resource = new ClassPathResource("data/csv/feedback.csv");
        }
        
        List<CustomerFeedback> feedbackList = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            
            while ((line = reader.readLine()) != null && count < 500) { // Limit to 500 for performance
                try {
                    String[] fields = parseCsvLine(line);
                    if (fields.length >= 7) {
                        CustomerFeedback feedback = new CustomerFeedback();
                        feedback.setFeedbackId(fields[0]);
                        feedback.setOrderId(fields[1]);
                        feedback.setCustomerName(fields[2]);
                        feedback.setFeedbackText(fields[3]);
                        
                        Sentiment sentiment = Sentiment.fromString(fields[4]);
                        feedback.setSentiment(sentiment != null ? sentiment : Sentiment.NEUTRAL);
                        
                        if (!fields[5].isEmpty()) {
                            feedback.setRating(Integer.parseInt(fields[5]));
                        }
                        
                        if (!fields[6].isEmpty()) {
                            feedback.setCreatedAt(LocalDateTime.parse(fields[6], DATE_FORMATTER));
                        }
                        
                        feedbackList.add(feedback);
                        count++;
                    }
                } catch (Exception e) {
                    logger.warn("Error parsing feedback line: " + line, e);
                }
            }
        }
        
        feedbackRepository.saveAll(feedbackList);
        logger.info("Loaded {} feedback entries", feedbackList.size());
    }
    
    private void loadExternalFactors() throws IOException {
        logger.info("Loading external factors from CSV...");
        
        ClassPathResource resource = new ClassPathResource("static/data/csv/external_factors.csv");
        if (!resource.exists()) {
            resource = new ClassPathResource("data/csv/external_factors.csv");
        }
        
        List<ExternalCondition> conditions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line = reader.readLine(); // Skip header
            int count = 0;
            
            while ((line = reader.readLine()) != null && count < 1000) { // Limit to 1000 for performance
                try {
                    String[] fields = parseCsvLine(line);
                    if (fields.length >= 6) {
                        ExternalCondition condition = new ExternalCondition();
                        condition.setFactorId(fields[0]);
                        condition.setOrderId(fields[1]);
                        condition.setTrafficCondition(fields[2]);
                        condition.setWeatherCondition(fields[3]);
                        condition.setEventType(fields[4].isEmpty() ? null : fields[4]);
                        
                        if (!fields[5].isEmpty()) {
                            condition.setRecordedAt(LocalDateTime.parse(fields[5], DATE_FORMATTER));
                        }
                        
                        conditions.add(condition);
                        count++;
                    }
                } catch (Exception e) {
                    logger.warn("Error parsing external factor line: " + line, e);
                }
            }
        }
        
        conditionRepository.saveAll(conditions);
        logger.info("Loaded {} external conditions", conditions.size());
    }
    
    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(currentField.toString().trim());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        result.add(currentField.toString().trim());
        return result.toArray(new String[0]);
    }
}
