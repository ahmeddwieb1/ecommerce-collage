package com.example.ecommerce.repo;

import com.example.ecommerce.entity.CartProduct;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CartProductRepository extends JpaRepository<CartProduct, Long> {

    CartProduct findFirstByCartId(Long id);

    CartProduct findFirstByProductId(Long id);

}
