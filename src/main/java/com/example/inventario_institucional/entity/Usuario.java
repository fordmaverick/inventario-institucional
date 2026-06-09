package com.example.inventario_institucional.entity;

import jakarta.persistence.*; // <-- Importante que sea jakarta.persistence
import lombok.*;

@Entity
@Table(name = "USUARIOS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id // <-- ESTO ES LO QUE FALTA (La Llave Primaria)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_USUARIO")
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "PASSWORD_HASH", nullable = false)
    private String password;

    @Column(nullable = false)
    private String rol;
}