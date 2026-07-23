package com.user_account_service.repository;

import com.user_account_service.entity.Role;
import com.user_account_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User>findByEmail(String email);
    boolean existsByEmail(String email);

    long countByEnabledTrue();

    List<User>findByEnabledTrue();

    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.name = :roleName")
    long countByRoleName(@Param("roleName") String roleName);

    @Query(" SELECT u FROM User u JOIN u.roles r WHERE r = :role")
    List<User>findByRolesContains(@Param("role") Role role);

}
