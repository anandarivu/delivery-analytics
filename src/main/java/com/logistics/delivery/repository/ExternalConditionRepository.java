package com.logistics.delivery.repository;

import com.logistics.delivery.model.ExternalCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExternalConditionRepository extends JpaRepository<ExternalCondition, Long> {
    
    List<ExternalCondition> findByOrderId(String orderId);
    
    @Query("SELECT ec FROM ExternalCondition ec WHERE ec.orderId = :orderId AND ec.recordedAt >= :startDate AND ec.recordedAt <= :endDate")
    List<ExternalCondition> findByOrderIdAndDateRange(@Param("orderId") String orderId, 
                                                      @Param("startDate") LocalDateTime startDate, 
                                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ec FROM ExternalCondition ec WHERE ec.trafficCondition = 'Heavy' AND ec.recordedAt >= :startDate AND ec.recordedAt <= :endDate")
    List<ExternalCondition> findHighTrafficConditions(@Param("startDate") LocalDateTime startDate, 
                                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ec FROM ExternalCondition ec WHERE ec.recordedAt >= :startDate AND ec.recordedAt <= :endDate")
    List<ExternalCondition> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    // Additional query methods for AI services
    @Query("SELECT ec FROM ExternalCondition ec WHERE ec.recordedAt >= :startDate AND ec.recordedAt <= :endDate")
    List<ExternalCondition> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ec FROM ExternalCondition ec WHERE ec.orderId = :orderId AND ec.recordedAt >= :startDate AND ec.recordedAt <= :endDate")
    List<ExternalCondition> findByOrderIdAndTimestampBetween(@Param("orderId") String orderId,
                                                            @Param("startDate") LocalDateTime startDate, 
                                                            @Param("endDate") LocalDateTime endDate);
}
