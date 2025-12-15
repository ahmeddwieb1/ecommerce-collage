package com.example.ecommerce.repo;


import com.example.ecommerce.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CartRepository extends JpaRepository<Cart, Long> {

    Cart findFirstByUserId(Long id);

}
