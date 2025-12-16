package com.example.ecommerce.service;

import com.example.ecommerce.domain.*;
import com.example.ecommerce.dto.OrderDTO;
import com.example.ecommerce.repo.*;
import com.example.ecommerce.util.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderProductRepository orderProductRepository;
    private final ApplicationEventPublisher publisher;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository,
                        CartRepository cartRepository, ProductRepository productRepository,
                        OrderProductRepository orderProductRepository,
                        ApplicationEventPublisher publisher) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderProductRepository = orderProductRepository;
        this.publisher = publisher;
    }

    // إنشاء طلب جديد (مثل createOrder في JavaScript)
    @Transactional
    public Long createOrder(Long userId, OrderDTO orderDTO) {
        // 1. التحقق من اكتمال ملف المستخدم
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // التحقق من بيانات المستخدم (مثل JavaScript)
        if (user.getPassword() == null || user.getPhone() == null || user.getAddress() == null) {
            throw new IllegalArgumentException("Please complete your profile");
        }

        // 2. الحصول على عربة التسوق
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));

        // التحقق من أن العربة ليست فارغة
        if (cart.getCartCartProducts().isEmpty()) {
            throw new IllegalArgumentException("Please select products");
        }

        // 3. التحقق من طريقة الدفع
        if (orderDTO.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Please choose payment method");
        }

        // 4. إنشاء الطلب
        Order order = new Order();
        order.setPhone(orderDTO.getPhone() != null ? orderDTO.getPhone() : user.getPhone());
        order.setAddress(orderDTO.getAddress() != null ? orderDTO.getAddress() : user.getAddress());
        order.setUser(user);
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        order.setStatus("pending");
        order.setCreatedAt(OffsetDateTime.now());
        order.setUpdatedAt(OffsetDateTime.now());
        order.setOrderOrderProducts(new HashSet<>()); // Initialize the set

        // 5. حساب السعر الإجمالي ونقل المنتجات من العربة
        BigDecimal totalPrice = BigDecimal.ZERO;

        // استخدام cartCartProducts بدلاً من cartItems
        for (CartProduct cartProduct : cart.getCartCartProducts()) {
            Product product = cartProduct.getProduct();

            if (product == null) {
                throw new NotFoundException("Product not found in cart");
            }

            // التحقق من المخزون
            if (product.getStock() < cartProduct.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for product: " + product.getName());
            }

            // خصم الكمية من المخزون
            product.setStock(product.getStock() - cartProduct.getQuantity());
            productRepository.save(product);

            // إضافة إلى OrderProduct
            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setOrder(order);
            orderProduct.setProduct(product);
            orderProduct.setQuantity(cartProduct.getQuantity());
            orderProduct.setPrice(cartProduct.getPrice());

            order.getOrderOrderProducts().add(orderProduct);

            // حساب السعر الإجمالي
            BigDecimal itemTotal = cartProduct.getPrice().multiply(
                    BigDecimal.valueOf(cartProduct.getQuantity())
            );
            totalPrice = totalPrice.add(itemTotal);
        }

        order.setTotalPrice(totalPrice);

        // 6. حفظ الطلب
        Order savedOrder = orderRepository.save(order);

        // 7. تفريغ العربة
        cart.getCartCartProducts().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cart.setUpdatedAt(OffsetDateTime.now());
        cartRepository.save(cart);

        // 8. إرسال إشعار

        return savedOrder.getId();
    }

    // إلغاء الطلب (مثل cancelOrder في JavaScript)
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if ("canceled".equals(order.getStatus())) {
            throw new IllegalArgumentException("Order already canceled");
        }

        if (!"pending".equals(order.getStatus())) {
            throw new IllegalArgumentException("Cannot cancel order, it is already confirmed");
        }

        // إرجاع المنتجات إلى المخزون
        for (OrderProduct orderProduct : order.getOrderOrderProducts()) {
            Product product = orderProduct.getProduct();
            if (product != null) {
                product.setStock(product.getStock() + orderProduct.getQuantity());
                productRepository.save(product);
            }
        }

        // تحديث حالة الطلب
        order.setStatus("canceled");
        order.setUpdatedAt(OffsetDateTime.now());
        orderRepository.save(order);
    }

    // الحصول على طلبات المستخدم (مثل getOrders في JavaScript)
    public List<OrderDTO> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(this::mapToDTO)
                .toList();
    }

    // الحصول على طلب محدد للمستخدم (مثل getOrder في JavaScript)
    public OrderDTO getUserOrder(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        return mapToDTO(order);
    }


    // طرق CRUD الأساسية (التي كانت موجودة)
    public List<OrderDTO> findAll() {
        final List<Order> orders = orderRepository.findAll(Sort.by("id"));
        return orders.stream()
                .map(order -> mapToDTO(order, new OrderDTO()))
                .toList();
    }

    public OrderDTO get(final Long id) {
        return orderRepository.findById(id)
                .map(order -> mapToDTO(order, new OrderDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final OrderDTO orderDTO) {
        final Order order = new Order();
        mapToEntity(orderDTO, order);
        return orderRepository.save(order).getId();
    }

    public void update(final Long id, final OrderDTO orderDTO) {
        final Order order = orderRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(orderDTO, order);
        orderRepository.save(order);
    }

    public void delete(final Long id) {
        final Order order = orderRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        orderRepository.delete(order);
    }

    private OrderDTO mapToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setPhone(order.getPhone());
        dto.setAddress(order.getAddress());
        dto.setPaymentId(order.getPaymentId());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setUser(order.getUser().getId());
        return dto;
    }

    private OrderDTO mapToDTO(final Order order, final OrderDTO orderDTO) {
        orderDTO.setId(order.getId());
        orderDTO.setPhone(order.getPhone());
        orderDTO.setAddress(order.getAddress());
        orderDTO.setPaymentId(order.getPaymentId());
        orderDTO.setPaymentMethod(order.getPaymentMethod());
        orderDTO.setTotalPrice(order.getTotalPrice());
        orderDTO.setStatus(order.getStatus());
        orderDTO.setCreatedAt(order.getCreatedAt());
        orderDTO.setUpdatedAt(order.getUpdatedAt());
        orderDTO.setUser(order.getUser() == null ? null : order.getUser().getId());
        return orderDTO;
    }

    private Order mapToEntity(final OrderDTO orderDTO, final Order order) {
        order.setPhone(orderDTO.getPhone());
        order.setAddress(orderDTO.getAddress());
        order.setPaymentId(orderDTO.getPaymentId());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        order.setTotalPrice(orderDTO.getTotalPrice());
        order.setStatus(orderDTO.getStatus());
        order.setCreatedAt(orderDTO.getCreatedAt());
        order.setUpdatedAt(orderDTO.getUpdatedAt());
        final User user = orderDTO.getUser() == null ? null : userRepository.findById(orderDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user not found"));
        order.setUser(user);
        return order;
    }
}