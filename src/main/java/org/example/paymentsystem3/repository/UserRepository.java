package org.example.paymentsystem3.repository;

import org.example.paymentsystem3.model.entity.UserEntity;
import org.example.paymentsystem3.model.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    
    Optional<UserEntity> findByUsername(String username);
    
    Optional<UserEntity> findByUserIdentifier(String userIdentifier);
    
    List<UserEntity> findByStatus(UserStatus status);
    
    boolean existsByUsername(String username);
    
    boolean existsByUserIdentifier(String userIdentifier);
}