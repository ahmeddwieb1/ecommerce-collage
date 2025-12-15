package com.example.ecommerce.service;

import com.example.ecommerce.domain.Cart;
import com.example.ecommerce.domain.CartProduct;
import com.example.ecommerce.domain.Product;
import com.example.ecommerce.events.BeforeDeleteCart;
import com.example.ecommerce.events.BeforeDeleteProduct;
import com.example.ecommerce.model.CartProductDTO;
import com.example.ecommerce.repos.CartProductRepository;
import com.example.ecommerce.repos.CartRepository;
import com.example.ecommerce.repos.ProductRepository;
import com.example.ecommerce.util.NotFoundException;
import com.example.ecommerce.util.ReferencedException;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CartProductService {

    private final CartProductRepository cartProductRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartProductService(final CartProductRepository cartProductRepository,
            final CartRepository cartRepository, final ProductRepository productRepository) {
        this.cartProductRepository = cartProductRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public List<CartProductDTO> findAll() {
        final List<CartProduct> cartProducts = cartProductRepository.findAll(Sort.by("id"));
        return cartProducts.stream()
                .map(cartProduct -> mapToDTO(cartProduct, new CartProductDTO()))
                .toList();
    }

    public CartProductDTO get(final Long id) {
        return cartProductRepository.findById(id)
                .map(cartProduct -> mapToDTO(cartProduct, new CartProductDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CartProductDTO cartProductDTO) {
        final CartProduct cartProduct = new CartProduct();
        mapToEntity(cartProductDTO, cartProduct);
        return cartProductRepository.save(cartProduct).getId();
    }

    public void update(final Long id, final CartProductDTO cartProductDTO) {
        final CartProduct cartProduct = cartProductRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(cartProductDTO, cartProduct);
        cartProductRepository.save(cartProduct);
    }

    public void delete(final Long id) {
        final CartProduct cartProduct = cartProductRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        cartProductRepository.delete(cartProduct);
    }

    private CartProductDTO mapToDTO(final CartProduct cartProduct,
            final CartProductDTO cartProductDTO) {
        cartProductDTO.setId(cartProduct.getId());
        cartProductDTO.setQuantity(cartProduct.getQuantity());
        cartProductDTO.setPrice(cartProduct.getPrice());
        cartProductDTO.setCart(cartProduct.getCart() == null ? null : cartProduct.getCart().getId());
        cartProductDTO.setProduct(cartProduct.getProduct() == null ? null : cartProduct.getProduct().getId());
        return cartProductDTO;
    }

    private CartProduct mapToEntity(final CartProductDTO cartProductDTO,
            final CartProduct cartProduct) {
        cartProduct.setQuantity(cartProductDTO.getQuantity());
        cartProduct.setPrice(cartProductDTO.getPrice());
        final Cart cart = cartProductDTO.getCart() == null ? null : cartRepository.findById(cartProductDTO.getCart())
                .orElseThrow(() -> new NotFoundException("cart not found"));
        cartProduct.setCart(cart);
        final Product product = cartProductDTO.getProduct() == null ? null : productRepository.findById(cartProductDTO.getProduct())
                .orElseThrow(() -> new NotFoundException("product not found"));
        cartProduct.setProduct(product);
        return cartProduct;
    }

    @EventListener(BeforeDeleteCart.class)
    public void on(final BeforeDeleteCart event) {
        final ReferencedException referencedException = new ReferencedException();
        final CartProduct cartCartProduct = cartProductRepository.findFirstByCartId(event.getId());
        if (cartCartProduct != null) {
            referencedException.setKey("cart.cartProduct.cart.referenced");
            referencedException.addParam(cartCartProduct.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteProduct.class)
    public void on(final BeforeDeleteProduct event) {
        final ReferencedException referencedException = new ReferencedException();
        final CartProduct productCartProduct = cartProductRepository.findFirstByProductId(event.getId());
        if (productCartProduct != null) {
            referencedException.setKey("product.cartProduct.product.referenced");
            referencedException.addParam(productCartProduct.getId());
            throw referencedException;
        }
    }

}
