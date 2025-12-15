package com.example.ecommerce.User.repo;

import com.example.ecommerce.User.domain.AppRole;
import com.example.ecommerce.User.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRolename(AppRole appRole);

}
