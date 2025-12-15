//package com.example.ecommerce.User.service;
//
//import com.example.ecommerce.User.DTO.UserDTO;
//import com.example.ecommerce.User.domain.User;
//import com.example.ecommerce.User.repo.UserRepository;
//import com.example.ecommerce.events.BeforeDeleteUser;
//import com.example.ecommerce.util.NotFoundException;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.data.domain.Sort;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//
//@Service
//public class UserService {
//
//    private final UserRepository userRepository;
//    private final ApplicationEventPublisher publisher;
//
//    public UserService(final UserRepository userRepository,
//            final ApplicationEventPublisher publisher) {
//        this.userRepository = userRepository;
//        this.publisher = publisher;
//    }
//
//    public List<UserDTO> findAll() {
//        final List<User> users = userRepository.findAll(Sort.by("id"));
//        return users.stream()
//                .map(user -> mapToDTO(user, new UserDTO()))
//                .toList();
//    }
//
//    public UserDTO get(final Long id) {
//        return userRepository.findById(id)
//                .map(user -> mapToDTO(user, new UserDTO()))
//                .orElseThrow(NotFoundException::new);
//    }
//
//    public Long create(final UserDTO userDTO) {
//        final User user = new User();
//        mapToEntity(userDTO, user);
//        return userRepository.save(user).getId();
//    }
//
//    public void update(final Long id, final UserDTO userDTO) {
//        final User user = userRepository.findById(id)
//                .orElseThrow(NotFoundException::new);
//        mapToEntity(userDTO, user);
//        userRepository.save(user);
//    }
//
//    public void delete(final Long id) {
//        final User user = userRepository.findById(id)
//                .orElseThrow(NotFoundException::new);
//        publisher.publishEvent(new BeforeDeleteUser(id));
//        userRepository.delete(user);
//    }
//
//    private UserDTO mapToDTO(final User user, final UserDTO userDTO) {
//        userDTO.setId(user.getId());
//        userDTO.setName(user.getName());
//        userDTO.setUserName(user.getUserName());
//        userDTO.setAge(user.getAge());
//        userDTO.setEmail(user.getEmail());
//        userDTO.setPhone(user.getPhone());
//        userDTO.setRole(user.getRole());
//        userDTO.setAddress(user.getAddress());
//        userDTO.setPassword(user.getPassword());
//        userDTO.setSubId(user.getSubId());
//        userDTO.setProvider(user.getProvider());
//        userDTO.setProfilePublicId(user.getProfilePublicId());
//        userDTO.setProfileUrl(user.getProfileUrl());
//        userDTO.setIsconfirmed(user.getIsconfirmed());
//        userDTO.setIsbanned(user.getIsbanned());
//        userDTO.setCreatedAt(user.getCreatedAt());
//        userDTO.setUpdatedAt(user.getUpdatedAt());
//        return userDTO;
//    }
//
//    private User mapToEntity(final UserDTO userDTO, final User user) {
//        user.setName(userDTO.getName());
//        user.setUserName(userDTO.getUserName());
//        user.setAge(userDTO.getAge());
//        user.setEmail(userDTO.getEmail());
//        user.setPhone(userDTO.getPhone());
//        user.setRole(userDTO.getRole());
//        user.setAddress(userDTO.getAddress());
//        user.setPassword(userDTO.getPassword());
//        user.setSubId(userDTO.getSubId());
//        user.setProvider(userDTO.getProvider());
//        user.setProfilePublicId(userDTO.getProfilePublicId());
//        user.setProfileUrl(userDTO.getProfileUrl());
//        user.setIsconfirmed(userDTO.getIsconfirmed());
//        user.setIsbanned(userDTO.getIsbanned());
//        user.setCreatedAt(userDTO.getCreatedAt());
//        user.setUpdatedAt(userDTO.getUpdatedAt());
//        return user;
//    }
//
//}
