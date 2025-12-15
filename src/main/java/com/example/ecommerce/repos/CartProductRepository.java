package com.example.ecommerce.repos;

import com.example.ecommerce.domain.CartProduct;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CartProductRepository extends JpaRepository<CartProduct, Long> {

    CartProduct findFirstByCartId(Long id);

    CartProduct findFirstByProductId(Long id);

}
