package com.example.stateful_authentication.repository;

import com.example.stateful_authentication.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long>
{

    Optional<UserEntity> findByUsername(String username);

}
