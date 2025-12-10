package com.ejemplo.gestorusuarios.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "USUARIOS")
public class Usuario {

    @Id
    @Column(name = "IdUsuario", length = 50, nullable = false)
    private String idUsuario;

    @Column(name = "Nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "Apellidos", length = 150, nullable = false)
    private String apellidos;

    @Column(name = "Rol", length = 100, nullable = false)
    private String rol;

    @Column(name = "Agencia", length = 100, nullable = false)
    private String agencia;

    @Column(name = "Fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "Fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "Sistema", length = 100, nullable = false)
    private String sistema;

    public Usuario() {
        // Constructor vacío requerido por JPA
    }
}