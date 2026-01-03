package com.bookstore.repository;

import com.bookstore.entity.UserRole;
import com.bookstore.entity.enums.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    List<UserRole> findByUserId(UUID userId);
    Optional<UserRole> findByUserIdAndRole(UUID userId, AppRole role);
    
    @Query("SELECT CASE WHEN COUNT(ur) > 0 THEN true ELSE false END FROM UserRole ur WHERE ur.userId = :userId AND ur.role = :role")
    boolean hasRole(@Param("userId") UUID userId, @Param("role") AppRole role);
}

