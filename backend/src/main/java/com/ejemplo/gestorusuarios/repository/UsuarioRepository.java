package com.ejemplo.gestorusuarios.repository;

import com.ejemplo.gestorusuarios.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    /**
     * Método personalizado para verificar existencia sin usar count_big de H2
     */
    @Query("SELECT u FROM Usuario u WHERE u.idUsuario = :idUsuario")
    List<Usuario> findByIdUsuario(@Param("idUsuario") String idUsuario);
}