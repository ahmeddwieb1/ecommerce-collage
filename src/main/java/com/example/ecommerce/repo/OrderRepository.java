package com.example.ecommerce.repo;

import com.example.ecommerce.domain.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // للاستخدام في cancelOrder و getOrder
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    // للاستخدام في getUserOrders
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    // للاستخدام في getPendingOrders و getConfirmedOrders
    List<Order> findByStatus(String status, Sort sort);

    // إحصائيات يومية
    @Query("SELECT DAY(o.createdAt) as day, " +
            "MONTH(o.createdAt) as month, " +
            "YEAR(o.createdAt) as year, " +
            "COUNT(o) as count, " +
            "SUM(o.totalPrice) as totalRevenue " +
            "FROM Order o " +
            "WHERE o.status = :status " +
            "GROUP BY DAY(o.createdAt), MONTH(o.createdAt), YEAR(o.createdAt) "
    )
    List<Object[]> getDailyOrderStats(@Param("status") String status);

    // إحصائيات شهرية
    @Query("SELECT MONTH(o.createdAt) as month, " +
            "YEAR(o.createdAt) as year, " +
            "COUNT(o) as count, " +
            "SUM(o.totalPrice) as totalRevenue " +
            "FROM Order o " +
            "WHERE o.status = :status " +
            "GROUP BY MONTH(o.createdAt), YEAR(o.createdAt) ")
    List<Object[]> getMonthlyOrderStats(@Param("status") String status);
}