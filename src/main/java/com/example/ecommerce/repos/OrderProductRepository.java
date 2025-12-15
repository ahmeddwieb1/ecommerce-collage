package com.example.ecommerce.repos;

import com.example.ecommerce.domain.OrderProduct;
import org.springframework.data.jpa.repository.JpaRepository;


public interface OrderProductRepository extends JpaRepository<OrderProduct, Long> {

    OrderProduct findFirstByOrderId(Long id);

    OrderProduct findFirstByProductId(Long id);

}
