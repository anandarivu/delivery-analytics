package com.logistics.delivery.config;

import com.logistics.delivery.service.CsvDataLoaderService;
import com.logistics.delivery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CustomerFeedbackRepository feedbackRepository;
    
    @Autowired
    private ExternalConditionRepository conditionRepository;
    
    @Autowired
    private CsvDataLoaderService csvDataLoaderService;
    
    @Override
    public void run(String... args) {
        if (orderRepository.count() == 0) {
            System.out.println("Initializing sample data from CSV files...");
            
            try {
                csvDataLoaderService.loadAllCsvData();
                
                System.out.println("Sample data initialization completed!");
                System.out.println("Orders: " + orderRepository.count());
                System.out.println("Feedback: " + feedbackRepository.count());
                System.out.println("External Conditions: " + conditionRepository.count());
            } catch (Exception e) {
                System.err.println("Error loading CSV data: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
