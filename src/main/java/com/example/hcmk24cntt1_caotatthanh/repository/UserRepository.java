package com.example.hcmk24cntt1_caotatthanh.repository;

import com.example.hcmk24cntt1_caotatthanh.entity.Role;
import com.example.hcmk24cntt1_caotatthanh.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Page<User> findByRoleAndUsernameContainingIgnoreCaseOrRoleAndEmailContainingIgnoreCase(
            Role role1, String username, Role role2, String email, Pageable pageable);
}
