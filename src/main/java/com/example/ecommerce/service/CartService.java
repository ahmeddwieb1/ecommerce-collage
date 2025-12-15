package com.example.ecommerce.service;

import com.example.ecommerce.domain.Cart;
import com.example.ecommerce.User.domain.User;
import com.example.ecommerce.events.BeforeDeleteCart;
import com.example.ecommerce.events.BeforeDeleteUser;
import com.example.ecommerce.model.CartDTO;
import com.example.ecommerce.repos.CartRepository;
import com.example.ecommerce.User.repo.UserRepository;
import com.example.ecommerce.util.NotFoundException;
import com.example.ecommerce.util.ReferencedException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

    public CartService(final CartRepository cartRepository, final UserRepository userRepository,
            final ApplicationEventPublisher publisher) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.publisher = publisher;
    }

    public List<CartDTO> findAll() {
        final List<Cart> carts = cartRepository.findAll(Sort.by("id"));
        return carts.stream()
                .map(cart -> mapToDTO(cart, new CartDTO()))
                .toList();
    }

    public CartDTO get(final Long id) {
        return cartRepository.findById(id)
                .map(cart -> mapToDTO(cart, new CartDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final CartDTO cartDTO) {
        final Cart cart = new Cart();
        mapToEntity(cartDTO, cart);
        return cartRepository.save(cart).getId();
    }

    public void update(final Long id, final CartDTO cartDTO) {
        final Cart cart = cartRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(cartDTO, cart);
        cartRepository.save(cart);
    }

    public void delete(final Long id) {
        final Cart cart = cartRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteCart(id));
        cartRepository.delete(cart);
    }

    private CartDTO mapToDTO(final Cart cart, final CartDTO cartDTO) {
        cartDTO.setId(cart.getId());
        cartDTO.setTotalPrice(cart.getTotalPrice());
        cartDTO.setCreatedAt(cart.getCreatedAt());
        cartDTO.setUpdatedAt(cart.getUpdatedAt());
        cartDTO.setUser(cart.getUser() == null ? null : cart.getUser().getId());
        return cartDTO;
    }

    private Cart mapToEntity(final CartDTO cartDTO, final Cart cart) {
        cart.setTotalPrice(cartDTO.getTotalPrice());
        cart.setCreatedAt(cartDTO.getCreatedAt());
        cart.setUpdatedAt(cartDTO.getUpdatedAt());
        final User user = cartDTO.getUser() == null ? null : userRepository.findById(cartDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user not found"));
        cart.setUser(user);
        return cart;
    }

    @EventListener(BeforeDeleteUser.class)
    public void on(final BeforeDeleteUser event) {
        final ReferencedException referencedException = new ReferencedException();
        final Cart userCart = cartRepository.findFirstByUserId(event.getId());
        if (userCart != null) {
            referencedException.setKey("user.cart.user.referenced");
            referencedException.addParam(userCart.getId());
            throw referencedException;
        }
    }

}
