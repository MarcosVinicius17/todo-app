package com.todo.demo.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = true)
    private String password;

    private boolean enabled = true;


    // ← NOVO CAMPO OBRIGATÓRIO PARA SINCRONIZAR COM KEYCLOAK
    @Column(name = "keycloak_id", unique = true, nullable = true)  // nullable=true para usuários antigos
    private String keycloakId;  // UUID do Keycloak (ex: "57c257e3-40db-4487-a1c6-52d580ab1415")

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    // Método de ajuda (conveniência)
    public void addTodo(Task task) {
        tasks.add(task);
        task.setUser(this);
    }

    public User orElseThrow(Object object) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'orElseThrow'");
    }
}