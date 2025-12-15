//package com.example.ecommerce.service;
//
//import com.example.ecommerce.entity.User;
//import com.example.ecommerce.repo.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class UserService {
//
//    private final UserRepository userRepository;
//
//    public Page<User> getUsers(int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
//        return userRepository.findByRoleAndIsBanned(User.Role.USER, false, pageable);
//    }
//
//    public Page<User> getBannedUsers(int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("updatedAt").descending());
//        return userRepository.findByIsBanned(true, pageable);
//    }
//
//    public User getUserById(Long id) {
//        return userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
//    }
//
//    public List<User> searchUsersByName(String name) {
//        return userRepository.findByNameContaining(name);
//    }
//
//    @Transactional
//    public void deleteUser(Long id) {
//        User user = getUserById(id);
//        // Delete related entities (wishlist, cart, notifications)
//        userRepository.delete(user);
//
//        // Clear refresh tokens from Redis
//        // redisTemplate.delete("refreshToken:" + id + ":*");
//    }
//
//    @Transactional
//    public void banUser(Long id) {
//        User user = getUserById(id);
//        user.setIsBanned(true);
//        userRepository.save(user);
//
//        // Add to banned list in Redis
//        // redisTemplate.opsForValue().set("bannedUser:" + user.getEmail(), "true");
//
//        // Clear user's refresh tokens
//        // clearRefreshTokens(id);
//
//        // Send ban email notification
//        // emailQueue.add("sendEmail", Map.of("type", "ban", "email", user.getEmail()));
//    }
//
//    @Transactional
//    public void unbanUser(Long id) {
//        User user = getUserById(id);
//        if (!user.getIsBanned()) {
//            throw new RuntimeException("User is already unbanned");
//        }
//
//        user.setIsBanned(false);
//        userRepository.save(user);
//
//        // Remove from banned list in Redis
//        // redisTemplate.delete("bannedUser:" + user.getEmail());
//    }
//}