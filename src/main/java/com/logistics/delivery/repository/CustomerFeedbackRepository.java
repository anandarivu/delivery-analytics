package com.logistics.delivery.repository;

import com.logistics.delivery.model.CustomerFeedback;
import com.logistics.delivery.model.Sentiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CustomerFeedbackRepository extends JpaRepository<CustomerFeedback, Long> {
    
    List<CustomerFeedback> findByOrderId(String orderId);
    
    List<CustomerFeedback> findBySentiment(Sentiment sentiment);
    
    @Query("SELECT cf FROM CustomerFeedback cf WHERE cf.orderId IN :orderIds")
    List<CustomerFeedback> findByOrderIdIn(@Param("orderIds") List<String> orderIds);
    
    @Query("SELECT cf FROM CustomerFeedback cf WHERE cf.sentiment = :sentiment AND cf.createdAt >= :startDate AND cf.createdAt <= :endDate")
    List<CustomerFeedback> findBySentimentAndDateRange(@Param("sentiment") Sentiment sentiment, 
                                                       @Param("startDate") LocalDateTime startDate, 
                                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT cf FROM CustomerFeedback cf WHERE cf.rating <= :maxRating AND cf.createdAt >= :startDate")
    List<CustomerFeedback> findByRatingLessThanEqualAndDateAfter(@Param("maxRating") Integer maxRating, 
                                                                @Param("startDate") LocalDateTime startDate);
    
    // Additional query method for AI services
    @Query("SELECT cf FROM CustomerFeedback cf WHERE cf.createdAt >= :startDate AND cf.createdAt <= :endDate")
    List<CustomerFeedback> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
}
