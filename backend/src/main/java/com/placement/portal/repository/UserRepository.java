package com.placement.portal.repository;

import com.placement.portal.entity.User;
import java.util.Optional;
import com.placement.portal.entity.User.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    long countByRole(Role role);
    boolean existsByEmail(String email);
}
