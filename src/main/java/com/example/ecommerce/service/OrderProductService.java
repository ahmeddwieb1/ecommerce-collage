package com.example.ecommerce.service;

import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderProduct;
import com.example.ecommerce.domain.Product;
import com.example.ecommerce.events.BeforeDeleteOrder;
import com.example.ecommerce.events.BeforeDeleteProduct;
import com.example.ecommerce.model.OrderProductDTO;
import com.example.ecommerce.repos.OrderProductRepository;
import com.example.ecommerce.repos.OrderRepository;
import com.example.ecommerce.repos.ProductRepository;
import com.example.ecommerce.util.NotFoundException;
import com.example.ecommerce.util.ReferencedException;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class OrderProductService {

    private final OrderProductRepository orderProductRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderProductService(final OrderProductRepository orderProductRepository,
            final OrderRepository orderRepository, final ProductRepository productRepository) {
        this.orderProductRepository = orderProductRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public List<OrderProductDTO> findAll() {
        final List<OrderProduct> orderProducts = orderProductRepository.findAll(Sort.by("id"));
        return orderProducts.stream()
                .map(orderProduct -> mapToDTO(orderProduct, new OrderProductDTO()))
                .toList();
    }

    public OrderProductDTO get(final Long id) {
        return orderProductRepository.findById(id)
                .map(orderProduct -> mapToDTO(orderProduct, new OrderProductDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final OrderProductDTO orderProductDTO) {
        final OrderProduct orderProduct = new OrderProduct();
        mapToEntity(orderProductDTO, orderProduct);
        return orderProductRepository.save(orderProduct).getId();
    }

    public void update(final Long id, final OrderProductDTO orderProductDTO) {
        final OrderProduct orderProduct = orderProductRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(orderProductDTO, orderProduct);
        orderProductRepository.save(orderProduct);
    }

    public void delete(final Long id) {
        final OrderProduct orderProduct = orderProductRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        orderProductRepository.delete(orderProduct);
    }

    private OrderProductDTO mapToDTO(final OrderProduct orderProduct,
            final OrderProductDTO orderProductDTO) {
        orderProductDTO.setId(orderProduct.getId());
        orderProductDTO.setQuantity(orderProduct.getQuantity());
        orderProductDTO.setPrice(orderProduct.getPrice());
        orderProductDTO.setOrder(orderProduct.getOrder() == null ? null : orderProduct.getOrder().getId());
        orderProductDTO.setProduct(orderProduct.getProduct() == null ? null : orderProduct.getProduct().getId());
        return orderProductDTO;
    }

    private OrderProduct mapToEntity(final OrderProductDTO orderProductDTO,
            final OrderProduct orderProduct) {
        orderProduct.setQuantity(orderProductDTO.getQuantity());
        orderProduct.setPrice(orderProductDTO.getPrice());
        final Order order = orderProductDTO.getOrder() == null ? null : orderRepository.findById(orderProductDTO.getOrder())
                .orElseThrow(() -> new NotFoundException("order not found"));
        orderProduct.setOrder(order);
        final Product product = orderProductDTO.getProduct() == null ? null : productRepository.findById(orderProductDTO.getProduct())
                .orElseThrow(() -> new NotFoundException("product not found"));
        orderProduct.setProduct(product);
        return orderProduct;
    }

    @EventListener(BeforeDeleteOrder.class)
    public void on(final BeforeDeleteOrder event) {
        final ReferencedException referencedException = new ReferencedException();
        final OrderProduct orderOrderProduct = orderProductRepository.findFirstByOrderId(event.getId());
        if (orderOrderProduct != null) {
            referencedException.setKey("order.orderProduct.order.referenced");
            referencedException.addParam(orderOrderProduct.getId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteProduct.class)
    public void on(final BeforeDeleteProduct event) {
        final ReferencedException referencedException = new ReferencedException();
        final OrderProduct productOrderProduct = orderProductRepository.findFirstByProductId(event.getId());
        if (productOrderProduct != null) {
            referencedException.setKey("product.orderProduct.product.referenced");
            referencedException.addParam(productOrderProduct.getId());
            throw referencedException;
        }
    }

}
