package com.logistics.delivery.repository;

import com.logistics.delivery.model.Order;
import com.logistics.delivery.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByClientId(String clientId);
    
    List<Order> findByCity(String city);
    
    List<Order> findByWarehouse(String warehouse);
    
    List<Order> findByStatus(OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.city = :city AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByCityAndDateRange(@Param("city") String city, 
                                      @Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.clientId = :clientId AND o.orderDate >= :startDate")
    List<Order> findByClientIdAndDateAfter(@Param("clientId") String clientId, 
                                          @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT o FROM Order o WHERE o.warehouse = :warehouse AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByWarehouseAndDateRange(@Param("warehouse") String warehouse, 
                                           @Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.status IN :statuses AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByStatusInAndDateRange(@Param("statuses") List<OrderStatus> statuses, 
                                          @Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.actualDeliveryDate > o.promisedDeliveryDate AND o.city = :city AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findDelayedOrdersByCityAndDateRange(@Param("city") String city, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.city = :city AND o.status = :status")
    Long countByCityAndStatus(@Param("city") String city, @Param("status") OrderStatus status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.warehouse = :warehouse AND o.status IN :statuses")
    Long countByWarehouseAndStatusIn(@Param("warehouse") String warehouse, @Param("statuses") List<OrderStatus> statuses);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :startDate")
    List<Order> findByOrderDateAfter(@Param("startDate") LocalDateTime startDate);
    
    // Additional query methods for AI services
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, 
                                     @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.city = :city AND o.orderDate >= :startDate AND o.orderDate <= :endDate")
    List<Order> findByCityAndOrderDateBetween(@Param("city") String city,
                                             @Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);
}
