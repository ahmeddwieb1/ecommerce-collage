package com.example.ecommerce.repo;


import com.example.ecommerce.domain.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    ProductImage findFirstByProductId(Long id);

}
