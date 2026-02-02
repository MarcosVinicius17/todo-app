package com.todo.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todo.demo.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
  
    
    Optional <User> findByUsername(String username);


    // ← Método que faltava – Spring Data JPA gera a query automaticamente
    Optional<User> findByKeycloakId(String keycloakId);

    // Opcional: para evitar duplicatas no futuro
    boolean existsByKeycloakId(String keycloakId);

}