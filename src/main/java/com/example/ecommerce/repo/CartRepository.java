package com.example.ecommerce.repo;

import com.example.ecommerce.domain.Cart;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // العثور على عربة المستخدم بدون تفاصيل المنتجات
    Optional<Cart> findByUserId(Long userId);

    // العثور على عربة المستخدم مع تفاصيل المنتجات
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.cartCartProducts WHERE c.user.id = :userId")
    Optional<Cart> findByUserIdWithProducts(@Param("userId") Long userId);

    // العثور على عربة بالمعرف مع تفاصيل المنتجات
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.cartCartProducts WHERE c.id = :id")
    Optional<Cart> findByIdWithProducts(@Param("id") Long id);

    // الحصول على جميع العربات مع تفاصيل المنتجات
    @Query("SELECT DISTINCT c FROM Cart c LEFT JOIN FETCH c.cartCartProducts")
    List<Cart> findAllWithProducts(Sort sort);

    // التحقق من وجود عربة للمستخدم
    boolean existsByUserId(Long userId);
}