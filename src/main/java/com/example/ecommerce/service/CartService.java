package com.example.ecommerce.service;

import com.example.ecommerce.domain.*;
import com.example.ecommerce.dto.CartDTO;
import com.example.ecommerce.dto.CartProductDTO;
import com.example.ecommerce.repo.*;
import com.example.ecommerce.util.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartProductRepository cartProductRepository;

    public CartService(final CartRepository cartRepository,
                       final UserRepository userRepository,
                       final ProductRepository productRepository,
                       final CartProductRepository cartProductRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartProductRepository = cartProductRepository;
    }

    // ✅ 1. إضافة منتج إلى العربة
    @Transactional
    public void addToCart(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Not enough stock available");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        // البحث عن عربة المستخدم باستخدام query مخصص لتحميل المنتجات
        Cart cart = cartRepository.findByUserIdWithProducts(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setTotalPrice(BigDecimal.ZERO);
                    newCart.setCartCartProducts(new HashSet<>());
                    newCart.setCreatedAt(OffsetDateTime.now());
                    newCart.setUpdatedAt(OffsetDateTime.now());
                    return cartRepository.save(newCart);
                });

        // البحث عن المنتج في العربة
        Optional<CartProduct> existingProduct = cart.getCartCartProducts().stream()
                .filter(cp -> cp.getProduct().getId().equals(productId))
                .findFirst();

        if (existingProduct.isPresent()) {
            // تحديث الكمية إذا المنتج موجود
            CartProduct cartProduct = existingProduct.get();
            int newQuantity = cartProduct.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new IllegalArgumentException("Not enough stock available");
            }
            cartProduct.setQuantity(newQuantity);
            cartProduct.setPrice(product.getPrice());

            cartProductRepository.save(cartProduct);
        } else {
            // إضافة منتج جديد
            CartProduct cartProduct = new CartProduct();
            cartProduct.setCart(cart);
            cartProduct.setProduct(product);
            cartProduct.setQuantity(quantity);
            cartProduct.setPrice(product.getPrice());
            cart.getCartCartProducts().add(cartProduct);
            cartProductRepository.save(cartProduct);
        }

        // تحديث السعر الإجمالي
        updateTotalPrice(cart);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);
    }

    // ✅ 2. تحديث كمية منتج في العربة
    @Transactional
    public void updateCartItem(Long userId, Long productId, Integer quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Not enough stock available");
        }

        Cart cart = cartRepository.findByUserIdWithProducts(userId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));

        CartProduct cartProduct = cart.getCartCartProducts().stream()
                .filter(cp -> cp.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Product not found in cart"));

        if (quantity == 0) {
            // إذا كانت الكمية 0، إزالة المنتج من العربة
            removeFromCart(userId, productId);
            return;
        }

        cartProduct.setQuantity(quantity);
        cartProduct.setPrice(product.getPrice());
        cartProductRepository.save(cartProduct);

        updateTotalPrice(cart);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);
    }

    // ✅ 3. إزالة منتج من العربة
    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserIdWithProducts(userId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));

        CartProduct cartProduct = cart.getCartCartProducts().stream()
                .filter(cp -> cp.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Product not found in cart"));

        cart.getCartCartProducts().remove(cartProduct);
        cartProductRepository.delete(cartProduct);

        updateTotalPrice(cart);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);
    }

    // ✅ 4. إفراغ العربة بالكامل
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));

        cartProductRepository.deleteAllByCartId(cart.getId());
        cart.getCartCartProducts().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);
    }

    // ✅ 5. الحصول على عربة المستخدم
    public CartDTO getUserCart(Long userId) {
        Cart cart = cartRepository.findByUserIdWithProducts(userId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));

        return mapToDTO(cart);
    }

    // ⬇️ ⬇️ ⬇️ طرق المساعدة ⬇️ ⬇️ ⬇️

    private void updateTotalPrice(Cart cart) {
        BigDecimal total = cart.getCartCartProducts().stream()
                .map(cp -> cp.getPrice().multiply(BigDecimal.valueOf(cp.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotalPrice(total);
    }

    // ⬇️ ⬇️ ⬇️ الـ CRUD الأساسي ⬇️ ⬇️ ⬇️

    public List<CartDTO> findAll() {
        final List<Cart> carts = cartRepository.findAllWithProducts(Sort.by("id"));
        return carts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public CartDTO get(final Long id) {
        return cartRepository.findByIdWithProducts(id)
                .map(this::mapToDTO)
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CartDTO cartDTO) {
        final Cart cart = new Cart();
        mapToEntity(cartDTO, cart);
        cart.setCreatedAt(OffsetDateTime.now());
        cart.setUpdatedAt(OffsetDateTime.now());
        return cartRepository.save(cart).getId();
    }

    public void update(final Long id, final CartDTO cartDTO) {
        final Cart cart = cartRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(cartDTO, cart);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);
    }

    public void delete(final Long id) {
        cartRepository.deleteById(id);
    }

    // ✅ تحسين دالة التحويل إلى DTO
    private CartDTO mapToDTO(final Cart cart) {
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId(cart.getId());
        cartDTO.setTotalPrice(cart.getTotalPrice());
        cartDTO.setCreatedAt(cart.getCreatedAt());
        cartDTO.setUpdatedAt(cart.getUpdatedAt());
        cartDTO.setUser(cart.getUser() == null ? null : cart.getUser().getId());

        // إضافة تفاصيل المنتجات في العربة
        if (cart.getCartCartProducts() != null) {
            Set<CartProductDTO> cartProductDTOs = cart.getCartCartProducts().stream()
                    .map(this::mapCartProductToDTO)
                    .collect(Collectors.toSet());
        }

        return cartDTO;
    }

    private CartProductDTO mapCartProductToDTO(CartProduct cartProduct) {
        CartProductDTO dto = new CartProductDTO();
        dto.setId(cartProduct.getId());
        dto.setQuantity(cartProduct.getQuantity());
        dto.setPrice(cartProduct.getPrice());
        return dto;
    }

    private Cart mapToEntity(final CartDTO cartDTO, final Cart cart) {
        cart.setTotalPrice(cartDTO.getTotalPrice());
        cart.setCreatedAt(cartDTO.getCreatedAt());
        cart.setUpdatedAt(cartDTO.getUpdatedAt());

        if (cartDTO.getUser() != null) {
            final User user = userRepository.findById(cartDTO.getUser())
                    .orElseThrow(() -> new NotFoundException("user not found"));
            cart.setUser(user);
        }

        return cart;
    }
}