package com.example.ecommerce.service;

import com.example.ecommerce.domain.Product;
import com.example.ecommerce.domain.ProductImage;
import com.example.ecommerce.events.BeforeDeleteProduct;
import com.example.ecommerce.model.ProductImageDTO;
import com.example.ecommerce.repos.ProductImageRepository;
import com.example.ecommerce.repos.ProductRepository;
import com.example.ecommerce.util.NotFoundException;
import com.example.ecommerce.util.ReferencedException;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductImageService {

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;

    public ProductImageService(final ProductImageRepository productImageRepository,
            final ProductRepository productRepository) {
        this.productImageRepository = productImageRepository;
        this.productRepository = productRepository;
    }

    public List<ProductImageDTO> findAll() {
        final List<ProductImage> productImages = productImageRepository.findAll(Sort.by("id"));
        return productImages.stream()
                .map(productImage -> mapToDTO(productImage, new ProductImageDTO()))
                .toList();
    }

    public ProductImageDTO get(final Long id) {
        return productImageRepository.findById(id)
                .map(productImage -> mapToDTO(productImage, new ProductImageDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final ProductImageDTO productImageDTO) {
        final ProductImage productImage = new ProductImage();
        mapToEntity(productImageDTO, productImage);
        return productImageRepository.save(productImage).getId();
    }

    public void update(final Long id, final ProductImageDTO productImageDTO) {
        final ProductImage productImage = productImageRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(productImageDTO, productImage);
        productImageRepository.save(productImage);
    }

    public void delete(final Long id) {
        final ProductImage productImage = productImageRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        productImageRepository.delete(productImage);
    }

    private ProductImageDTO mapToDTO(final ProductImage productImage,
            final ProductImageDTO productImageDTO) {
        productImageDTO.setId(productImage.getId());
        productImageDTO.setPublicId(productImage.getPublicId());
        productImageDTO.setUrl(productImage.getUrl());
        productImageDTO.setProduct(productImage.getProduct() == null ? null : productImage.getProduct().getId());
        return productImageDTO;
    }

    private ProductImage mapToEntity(final ProductImageDTO productImageDTO,
            final ProductImage productImage) {
        productImage.setPublicId(productImageDTO.getPublicId());
        productImage.setUrl(productImageDTO.getUrl());
        final Product product = productImageDTO.getProduct() == null ? null : productRepository.findById(productImageDTO.getProduct())
                .orElseThrow(() -> new NotFoundException("product not found"));
        productImage.setProduct(product);
        return productImage;
    }

    @EventListener(BeforeDeleteProduct.class)
    public void on(final BeforeDeleteProduct event) {
        final ReferencedException referencedException = new ReferencedException();
        final ProductImage productProductImage = productImageRepository.findFirstByProductId(event.getId());
        if (productProductImage != null) {
            referencedException.setKey("product.productImage.product.referenced");
            referencedException.addParam(productProductImage.getId());
            throw referencedException;
        }
    }

}
