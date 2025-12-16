package com.example.ecommerce.repo;

import com.example.ecommerce.domain.CartProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface CartProductRepository extends JpaRepository<CartProduct, Long> {


    @Modifying
    @Query("DELETE FROM CartProduct cp WHERE cp.cart.id = :cartId")
    void deleteAllByCartId(@Param("cartId") Long cartId);
}
