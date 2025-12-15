package com.example.ecommerce.repo;

import com.example.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;


public interface OrderRepository extends JpaRepository<Order, Long> {

    Order findFirstByUserId(Long id);

}
