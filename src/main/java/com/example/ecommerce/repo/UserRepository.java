package com.example.ecommerce.repo;

import com.example.ecommerce.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUserName(String userName);
    
    Boolean existsByEmail(String email);
    
    Boolean existsByUserName(String userName);
    
//    List<User> findByRoleAndIsBanned(User.Role role, Boolean isBanned);
//    @Query("SELECT u FROM User u WHERE u.name LIKE %:name%")
//    List<User> findByNameContaining(@Param("name") String name);
//    long countByRoleAndIsBanned(User.Role role, Boolean isBanned);
//    Page<User> findByIsBanned(boolean yes, Pageable pageable);

}